package dev.mu.runyourgym;

import com.cobblemon.mod.common.api.Priority;
import com.cobblemon.mod.common.api.events.CobblemonEvents;
import com.gitlab.srcmc.rctapi.api.RCTApi;
import com.gitlab.srcmc.rctmod.world.entities.TrainerMob;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;
import kotlin.Unit;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.OpenDoorGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.pathfinder.PathType;

/** O que NeoForge e Fabric compartilham; cada um registra as coisas e preenche os ganchos abaixo. */
final class Common {
    static final String TAG = "runyourgym";
    static final String NAME_TAG = "runyourgym.name.";
    static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(TAG, "gym_board");
    static final RCTApi API = RCTApi.initInstance(TAG);
    // Barcos criados nesta sessao: um barco marcado fora desta lista sobrou de uma anterior.
    static final Set<UUID> BOATS = ConcurrentHashMap.newKeySet();

    static Supplier<GymBlock> block;
    static Supplier<BlockEntityType<GymBlockEntity>> entity;
    static BiConsumer<ServerPlayer, GymPayload> toClient;
    static Consumer<GymPayload> toServer;

    static GymBlock newBlock() {
        return new GymBlock(BlockBehaviour.Properties.of().strength(2.0F).sound(SoundType.METAL));
    }

    static BlockItem newItem() {
        return new BlockItem(block.get(), new Item.Properties()) {
            @Override
            public Component getName(ItemStack stack) {
                return block.get().getName();
            }
        };
    }

    static void listenBattles() {
        CobblemonEvents.BATTLE_VICTORY.subscribe(Priority.NORMAL, event -> {
            GymBlockEntity.victory(event.getBattle().getBattleId(), event.getWinners());
            return Unit.INSTANCE;
        });
    }

    // As tags nao chegam ao cliente: o cancelamento que vale e o do servidor.
    static boolean isChallenger(Entity entity) {
        return entity instanceof TrainerMob && entity.getTags().contains(TAG);
    }

    // O clique no desafiante e nosso: sem cancelar, o rctmod abriria a batalha dele.
    static boolean interact(Player player, Entity target, InteractionHand hand) {
        if (!isChallenger(target)) return false;
        if (hand == InteractionHand.MAIN_HAND) GymBlockEntity.challenge(player, target);
        return true;
    }

    static boolean staleBoat(Entity entity) {
        return entity instanceof Boat && entity.getTags().contains(TAG) && !BOATS.contains(entity.getUUID());
    }

    static String challengerName(String name) {
        return (Settings.t("Challenger", "Desafiante") + " " + name).trim();
    }

    // Os objetivos do rctmod (passear, forcar batalha, sumir) voltam a cada carga: troca pelos nossos.
    static void onLoad(Entity entity) {
        if (!isChallenger(entity)) return;
        TrainerMob mob = (TrainerMob) entity;
        // O rctmod poe o nome do treinador sorteado; o nosso entra depois, tambem a cada carga.
        String name = mob.getTags().stream().filter(t -> t.startsWith(NAME_TAG)).map(t -> t.substring(NAME_TAG.length()))
                .findFirst().orElse("");
        mob.setCustomName(Component.literal(challengerName(name)));
        mob.goalSelector.removeAllGoals(goal -> true);
        mob.targetSelector.removeAllGoals(goal -> true);
        mob.goalSelector.addGoal(0, new FloatGoal(mob));
        // Agua deixa de ser evitada: atravessa (de barco, se for funda) em vez de dar a volta.
        mob.setPathfindingMalus(PathType.WATER, 0.0F);
        // Sem isto a busca de caminho desiste antes de cobrir os ~64 blocos.
        mob.getNavigation().setMaxVisitedNodesMultiplier(16.0F);
        if (mob.getNavigation() instanceof GroundPathNavigation ground) {
            ground.setCanOpenDoors(true);
            mob.goalSelector.addGoal(1, new OpenDoorGoal(mob, true));
        }
        mob.goalSelector.addGoal(2, new LookAtPlayerGoal(mob, Player.class, 8.0F));
    }
}
