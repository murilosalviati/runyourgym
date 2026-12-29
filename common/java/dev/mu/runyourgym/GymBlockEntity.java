package dev.mu.runyourgym;

import com.cobblemon.mod.common.api.battles.model.actor.BattleActor;
import com.cobblemon.mod.common.api.battles.model.ai.BattleAI;
import com.cobblemon.mod.common.battles.BattleRegistry;
import com.cobblemon.mod.common.battles.ai.RandomBattleAI;
import com.cobblemon.mod.common.battles.ai.StrongBattleAI;
import com.gitlab.srcmc.rctapi.api.ai.RCTBattleAI;
import com.gitlab.srcmc.rctapi.api.battle.BattleFormat;
import com.gitlab.srcmc.rctapi.api.battle.BattleFormatProvider;
import com.gitlab.srcmc.rctapi.api.battle.BattleRules;
import com.gitlab.srcmc.rctapi.api.models.PokemonModel;
import com.gitlab.srcmc.rctapi.api.models.TrainerModel;
import com.gitlab.srcmc.rctapi.api.trainer.Trainer;
import com.gitlab.srcmc.rctapi.api.trainer.TrainerNPC;
import com.gitlab.srcmc.rctapi.api.trainer.TrainerRegistry;
import com.gitlab.srcmc.rctapi.api.util.JTO;
import com.gitlab.srcmc.rctapi.api.util.Text;
import com.gitlab.srcmc.rctmod.api.RCTMod;
import com.gitlab.srcmc.rctmod.api.data.pack.TrainerMobData;
import com.gitlab.srcmc.rctmod.world.entities.TrainerMob;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;

final class GymBlockEntity extends BlockEntity {
    // Tempos em segundos (o tick so age uma vez por segundo).
    private static final int FIRST_WAIT = 10, MIN_WAIT = 30, MAX_WAIT = 120, PATIENCE = 300, STUCK = 30, WALK = 240;
    private static final int NEAREST_SPAWN = 40, FARTHEST_SPAWN = 64;
    private static final Map<UUID, GymBlockEntity> BATTLES = new ConcurrentHashMap<>();

    private UUID owner, challenger;
    private String trainerId = "", name = "";
    // Nomes que ja sairam neste placar: so repetem depois que todos tiverem saido.
    private final Set<String> usedNames = new HashSet<>();
    private int badge, difficulty, wins, losses;
    private boolean open, leaving;
    private BlockPos origin = BlockPos.ZERO;
    // Nao persistidos: um reinicio encerra a batalha e zera as contagens.
    private UUID battle;
    private int ticks, wait, waited, missing, stuck;

    GymBlockEntity(BlockPos pos, BlockState state) {
        super(Common.entity.get(), pos, state);
    }

    void use(ServerPlayer player) {
        if (!allowed(player)) return;
        show(player);
    }

    // O pacote vem do cliente: confere alcance, dono e valor antes de mexer no ginasio.
    static void act(GymPayload payload, ServerPlayer player) {
        if (!player.serverLevel().isLoaded(payload.pos()) || !player.canInteractWithBlock(payload.pos(), 4)
                || !(player.serverLevel().getBlockEntity(payload.pos()) instanceof GymBlockEntity gym) || !gym.allowed(player)) return;
        if (payload.action() == GymPayload.TOGGLE) {
            gym.open = !gym.open;
            if (!gym.open && gym.battle == null) gym.leave();
            gym.wait = FIRST_WAIT;
        } else if (!gym.open && payload.action() >= 0 && payload.action() < Gym.CAPS.length) {
            gym.badge = payload.action();
        }
        gym.setChanged();
        gym.show(player);
    }

    private boolean allowed(ServerPlayer player) {
        if (!isChampion(player)) {
            tell(player, Settings.t("Only a champion can open a gym: beat the league of any series.", "Só um campeão pode abrir um ginásio: vença a liga de alguma série."));
            return false;
        }
        if (owner == null) {
            owner = player.getUUID();
            setChanged();
        }
        if (!owner.equals(player.getUUID())) tell(player, Settings.t("This gym is not yours.", "Este ginásio não é seu."));
        return owner.equals(player.getUUID());
    }

    private void show(ServerPlayer player) {
        Common.toClient.accept(player, new GymPayload(worldPosition, badge, open, wins, losses, 0));
    }

    private String status() {
        return Gym.title(badge, Settings.portuguese()) + Settings.t(" (level ", " (nível ") + Settings.cap(badge) + "), " + wins
                + Settings.t(" defenses, ", " defesas, ") + losses + Settings.t(" losses", " derrotas");
    }

    private static boolean isChampion(ServerPlayer player) {
        return RCTMod.getInstance().getTrainerManager().getData(player).getCompletedSeries().values().stream().anyMatch(n -> n > 0);
    }

    void tick() {
        if (challenger != null && battle == null) sail();
        if (++ticks % 20 != 0) return;
        if (battle != null) {
            if (BattleRegistry.getBattle(battle) == null) finish();
            return;
        }
        ServerLevel server = (ServerLevel) level;
        if (leaving) {
            walkAway(server);
            return;
        }
        if (!open || owner == null) return;
        ServerPlayer player = server.getServer().getPlayerList().getPlayer(owner);
        if (player == null || player.serverLevel() != server || player.blockPosition().distSqr(worldPosition) > 64 * 64) return;
        if (challenger == null) {
            if (--wait <= 0) spawn(player);
            return;
        }
        if (!(server.getEntity(challenger) instanceof TrainerMob mob) || !mob.isAlive()) {
            if (++missing > STUCK) leave();
            return;
        }
        missing = 0;
        if (near(mob)) {
            mob.getNavigation().stop();
            stuck = 0;
            if (waited++ == 0) tell(player, Common.challengerName(name) + Settings.t(" arrived ", " chegou ") + stars() + Settings.t(". Click them to battle.", ". Clique nele para batalhar."));
            else if (waited > PATIENCE) {
                tell(player, Settings.t("The challenger got tired of waiting and left.", "O desafiante cansou de esperar e foi embora."));
                leave();
            }
        } else if (waited == 0) {
            walk(mob, worldPosition);
            if (++stuck > WALK) {
                tell(player, Settings.t("The challenger could not reach the Gym Board. Check the path.", "O desafiante não conseguiu chegar ao Placar do Ginásio. Confira o caminho."));
                leave();
            }
        }
    }

    // No barco quem leva e o sail(); o pathfinder do NPC nao sabe pilotar.
    private static void walk(TrainerMob mob, BlockPos target) {
        if (!mob.isPassenger()) mob.getNavigation().moveTo(mob.getNavigation().createPath(target, 1), 0.6);
    }

    // Roda todo tick: embarca em agua funda, empurra o barco em linha reta e desembarca na margem.
    // shortcut: linha reta, sem contornar obstaculo no meio da agua; se encalhar muito, tracar rota na agua.
    private void sail() {
        ServerLevel server = (ServerLevel) level;
        if (!(server.getEntity(challenger) instanceof TrainerMob mob)) return;
        BlockPos target = leaving ? origin : worldPosition;
        if (!(mob.getVehicle() instanceof Boat boat)) {
            BlockPos at = mob.blockPosition();
            if (!mob.isInWater() || !server.getFluidState(at.below()).is(FluidTags.WATER) || near(mob) && !leaving) return;
            Boat fresh = new Boat(server, mob.getX(), at.getY() + 1, mob.getZ());
            fresh.addTag(Common.TAG);
            Common.BOATS.add(fresh.getUUID());
            fresh.setInvulnerable(true);
            server.addFreshEntity(fresh);
            mob.getNavigation().stop();
            mob.startRiding(fresh, true);
            return;
        }
        Vec3 way = Vec3.atBottomCenterOf(target).subtract(boat.position()).multiply(1, 0, 1);
        boolean arrived = way.lengthSqr() <= 4;
        Vec3 dir = way.normalize();
        BlockPos ahead = BlockPos.containing(boat.position().add(dir.scale(1.5)));
        boolean shore = !server.getBlockState(ahead).getCollisionShape(server, ahead).isEmpty()
                || !server.getBlockState(ahead.below()).getCollisionShape(server, ahead.below()).isEmpty()
                && server.getFluidState(ahead).isEmpty();
        if (arrived || shore || boat.horizontalCollision) {
            mob.stopRiding();
            boat.discard();
            // Sobe no primeiro vao livre da margem (ate 3 blocos acima).
            for (int dy = -1; dy <= 3; dy++) {
                BlockPos up = ahead.above(dy);
                if (server.getBlockState(up.below()).getCollisionShape(server, up.below()).isEmpty()
                        || !server.getBlockState(up).getCollisionShape(server, up).isEmpty()
                        || !server.getBlockState(up.above()).getCollisionShape(server, up.above()).isEmpty()) continue;
                mob.teleportTo(up.getX() + 0.5, up.getY(), up.getZ() + 0.5);
                break;
            }
            return;
        }
        boat.setYRot((float) Math.toDegrees(Math.atan2(-dir.x, dir.z)));
        boat.setDeltaMovement(dir.x * 0.3, boat.getDeltaMovement().y, dir.z * 0.3);
    }

    private boolean near(Entity mob) {
        return mob.blockPosition().distSqr(worldPosition) <= 9;
    }

    private String stars() {
        return "★".repeat(difficulty + 1) + "☆".repeat(4 - difficulty);
    }

    private void spawn(ServerPlayer player) {
        ServerLevel server = (ServerLevel) level;
        var random = server.getRandom();
        // So treinadores comuns de batalha simples; lideres e rivais ficam de fora.
        List<Map.Entry<String, TrainerMobData>> pool = RCTMod.getInstance().getTrainerManager().getAllData()
                .filter(e -> e.getValue().isOptional() && Names.gender(e.getKey()) != 0 && !e.getValue().getTrainerTeam().getTeam().isEmpty()
                        && e.getValue().getTrainerTeam().getBattleFormat() == BattleFormat.GEN_9_SINGLES)
                .toList();
        pool = Gym.closest(pool, e -> e.getValue().getTrainerTeam().getTeam().stream().mapToInt(PokemonModel::getLevel).max().orElse(0),
                Settings.cap(badge));
        if (pool.isEmpty()) return;
        String id = pool.get(random.nextInt(pool.size())).getKey();
        for (int attempt = 0; attempt < 40; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2;
            int distance = NEAREST_SPAWN + random.nextInt(FARTHEST_SPAWN - NEAREST_SPAWN + 1);
            BlockPos column = worldPosition.offset((int) Math.round(Math.cos(angle) * distance), 0, (int) Math.round(Math.sin(angle) * distance));
            for (int dy = 16; dy >= -16; dy--) {
                BlockPos at = column.above(dy);
                if (!server.isPositionEntityTicking(at) || !server.getBlockState(at.below()).isFaceSturdy(server, at.below(), net.minecraft.core.Direction.UP)) continue;
                TrainerMob mob = TrainerMob.getEntityType().create(server);
                mob.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0, 0);
                if (!server.noCollision(mob) || server.containsAnyLiquid(mob.getBoundingBox())) continue;
                mob.setTrainerId(id);
                mob.setPersistent(true);
                mob.setInvulnerable(true);
                mob.getAttribute(Attributes.FOLLOW_RANGE).setBaseValue(128);
                mob.addTag(Common.TAG);
                // O nome so e gasto se o desafiante realmente aparecer (abaixo).
                Set<String> used = new HashSet<>(usedNames);
                String picked = Names.pick(Names.gender(id), used, new Random(random.nextLong()));
                mob.addTag(Common.NAME_TAG + picked);
                server.addFreshEntity(mob);
                // O caminho so e calculado para quem esta no chao; a entidade recem-criada ainda nao "caiu".
                mob.setOnGround(true);
                Path path = mob.getNavigation().createPath(worldPosition, 1);
                // De longe o caminho costuma vir parcial (e e recalculado andando): basta avancar metade.
                if (path == null || !path.canReach() && path.getDistToTarget() > distance / 2.0F) {
                    mob.discard();
                    continue;
                }
                challenger = mob.getUUID();
                name = picked;
                usedNames.clear();
                usedNames.addAll(used);
                origin = at;
                trainerId = id;
                difficulty = Gym.difficulty(badge, random.nextInt(100));
                waited = stuck = missing = 0;
                setChanged();
                return;
            }
        }
        tell(player, Settings.t("No challenger found a way to the Gym Board. Leave a door or entrance open.", "Nenhum desafiante achou caminho até o Placar do Ginásio. Deixe um acesso aberto (porta ou entrada)."));
        wait = MIN_WAIT;
    }

    static void challenge(Player clicker, Entity target) {
        if (!(clicker instanceof ServerPlayer player)) return;
        BlockPos.betweenClosedStream(target.blockPosition().offset(-3, -3, -3), target.blockPosition().offset(3, 3, 3))
                .map(player.serverLevel()::getBlockEntity)
                .filter(be -> be instanceof GymBlockEntity gym && target.getUUID().equals(gym.challenger))
                .findFirst()
                .ifPresentOrElse(be -> ((GymBlockEntity) be).start(player, (TrainerMob) target),
                        () -> tell(player, Settings.t("Wait for the challenger to reach the Gym Board.", "Espere o desafiante chegar ao Placar do Ginásio.")));
    }

    private void start(ServerPlayer player, TrainerMob mob) {
        if (battle != null || leaving || !player.getUUID().equals(owner)) return;
        TrainerMobData data = RCTMod.getInstance().getTrainerManager().getData(trainerId);
        if (data == null) {
            leave();
            return;
        }
        BattleAI ai = switch (difficulty) {
            case 0 -> new RandomBattleAI();
            case 1 -> new StrongBattleAI(1);
            case 2 -> new StrongBattleAI(3);
            case 3 -> new StrongBattleAI(5);
            default -> new RCTBattleAI();
        };
        TrainerModel team = data.getTrainerTeam();
        TrainerRegistry registry = Common.API.getTrainerRegistry();
        String npcId = "npc_" + mob.getUUID(), playerId = "player_" + player.getUUID();
        registry.unregisterById(npcId);
        registry.unregisterById(playerId);
        TrainerNPC npc = registry.registerNPC(npcId, new TrainerModel(Text.literal(Common.challengerName(name)), JTO.of(() -> ai), team.getBag(), team.getTeam()));
        npc.setEntity(mob);
        Trainer self = registry.registerPlayer(playerId, player);
        if (self.getTeam().length == 0) {
            tell(player, Settings.t("You have no Pokémon in your party.", "Você não tem Pokémon no time."));
            return;
        }
        var base = BattleFormat.GEN_9_SINGLES.getCobblemonBattleFormat();
        var capped = base.copy(base.getMod(), base.getBattleType(), base.getRuleSet(), base.getGen(), Settings.cap(badge));
        BattleFormatProvider format = () -> capped;
        // healPlayers TEM de ser true: e o que faz o rctapi ajustar o nivel em copias, e nao no time de verdade.
        BattleRules rules = new BattleRules.Builder().withHealPlayers(true)
                .withAdjustPlayerLevels(true).withAdjustNPCLevels(true).withMaxItemUses(0).build();
        battle = Common.API.getBattleManager().startBattle(List.of(self), List.of(npc), format, rules);
        if (battle != null) BATTLES.put(battle, this);
    }

    static void victory(UUID battleId, List<BattleActor> winners) {
        GymBlockEntity gym = BATTLES.remove(battleId);
        if (gym == null) return;
        boolean won = winners.stream().anyMatch(actor -> actor.getPlayerUUIDs().iterator().hasNext()
                && actor.getPlayerUUIDs().iterator().next().equals(gym.owner));
        if (won) gym.wins++;
        else gym.losses++;
        gym.setChanged();
        if (((ServerLevel) gym.level).getServer().getPlayerList().getPlayer(gym.owner) instanceof ServerPlayer player) {
            tell(player, "<" + Common.challengerName(gym.name) + "> "
                    + Lines.pick(!won, gym.badge, Settings.portuguese(), new Random()));
            tell(player, (won ? Settings.t("Gym defended!", "Ginásio defendido!") : Settings.t("The challenger took the badge.", "O desafiante levou a insígnia.")) + " " + gym.status());
        }
    }

    private void finish() {
        BATTLES.remove(battle);
        battle = null;
        leave();
    }

    // Volta andando ate onde apareceu; so some ao chegar la (ou se demorar demais).
    private void leave() {
        wait = MIN_WAIT + level.getRandom().nextInt(MAX_WAIT - MIN_WAIT);
        if (challenger == null || leaving) return;
        leaving = true;
        stuck = 0;
        setChanged();
    }

    private void walkAway(ServerLevel server) {
        if (!(server.getEntity(challenger) instanceof TrainerMob mob) || mob.blockPosition().distSqr(origin) <= 4 || ++stuck > WALK) {
            dismiss();
            return;
        }
        walk(mob, origin);
    }

    // Desafiante num chunk descarregado fica orfao no mundo, parado e invulneravel.
    // shortcut: aceito na v1; se acontecer, marcar para descarte no EntityJoinLevelEvent.
    void dismiss() {
        if (challenger != null && level instanceof ServerLevel server && server.getEntity(challenger) instanceof Entity mob) {
            if (mob.getVehicle() instanceof Boat boat) boat.discard();
            mob.discard();
        }
        challenger = null;
        leaving = false;
        setChanged();
    }

    private static void tell(ServerPlayer player, String message) {
        player.sendSystemMessage(Component.literal(message));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (owner != null) tag.putUUID("owner", owner);
        if (challenger != null) tag.putUUID("challenger", challenger);
        tag.putString("trainer", trainerId);
        tag.putString("name", name);
        tag.putString("usedNames", String.join(" ", usedNames));
        tag.putInt("badge", badge);
        tag.putInt("difficulty", difficulty);
        tag.putInt("wins", wins);
        tag.putInt("losses", losses);
        tag.putBoolean("open", open);
        tag.putBoolean("leaving", leaving);
        tag.putLong("origin", origin.asLong());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        owner = tag.hasUUID("owner") ? tag.getUUID("owner") : null;
        challenger = tag.hasUUID("challenger") ? tag.getUUID("challenger") : null;
        trainerId = tag.getString("trainer");
        name = tag.getString("name");
        usedNames.clear();
        if (!tag.getString("usedNames").isEmpty()) usedNames.addAll(List.of(tag.getString("usedNames").split(" ")));
        badge = Math.clamp(tag.getInt("badge"), 0, Gym.CAPS.length - 1);
        difficulty = Math.floorMod(tag.getInt("difficulty"), 5);
        wins = tag.getInt("wins");
        losses = tag.getInt("losses");
        open = tag.getBoolean("open");
        leaving = tag.getBoolean("leaving");
        origin = BlockPos.of(tag.getLong("origin"));
    }
}
