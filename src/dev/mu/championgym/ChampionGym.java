package dev.mu.championgym;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.DirectionalPayloadHandler;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import com.cobblemon.mod.common.api.Priority;
import com.cobblemon.mod.common.api.events.CobblemonEvents;
import com.gitlab.srcmc.rctapi.api.RCTApi;
import com.gitlab.srcmc.rctmod.world.entities.TrainerMob;
import kotlin.Unit;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.OpenDoorGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

@Mod("championgym")
public class ChampionGym {
    static final String TAG = "championgym";
    static final RCTApi API = RCTApi.initInstance(TAG);

    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(TAG);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(TAG);
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, TAG);

    static final DeferredBlock<GymBlock> BLOCK = BLOCKS.register("gym_board",
            () -> new GymBlock(BlockBehaviour.Properties.of().strength(2.0F).sound(SoundType.METAL)));
    static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GymBlockEntity>> ENTITY = ENTITIES.register("gym_board",
            () -> BlockEntityType.Builder.of(GymBlockEntity::new, BLOCK.get()).build(null));

    public ChampionGym(IEventBus bus, ModContainer container) {
        container.registerConfig(ModConfig.Type.COMMON, Settings.SPEC);
        if (FMLEnvironment.dist.isClient()) ClientSetup.register(container);
        ITEMS.register("gym_board", () -> new BlockItem(BLOCK.get(), new Item.Properties()) {
            @Override
            public Component getName(ItemStack stack) {
                return BLOCK.get().getName();
            }
        });
        BLOCKS.register(bus);
        ITEMS.register(bus);
        ENTITIES.register(bus);
        bus.addListener(RegisterPayloadHandlersEvent.class, event -> event.registrar("1").playBidirectional(
                GymPayload.TYPE, GymPayload.CODEC, new DirectionalPayloadHandler<>(
                        (state, context) -> GymScreen.open(state),
                        (payload, context) -> GymBlockEntity.act(payload, (ServerPlayer) context.player()))));
        bus.addListener(BuildCreativeModeTabContentsEvent.class, event -> {
            if (event.getTabKey().location().getPath().equals("functional_blocks")) event.accept(BLOCK.get());
        });
        NeoForge.EVENT_BUS.addListener(ServerStartingEvent.class, event -> API.getTrainerRegistry().init(event.getServer()));
        NeoForge.EVENT_BUS.addListener(EntityJoinLevelEvent.class, ChampionGym::onJoin);
        // O clique no desafiante e nosso: sem cancelar, o rctmod abriria a batalha dele.
        NeoForge.EVENT_BUS.addListener(PlayerInteractEvent.EntityInteractSpecific.class, event -> {
            if (!isChallenger(event.getTarget())) return;
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
            if (event.getHand() == InteractionHand.MAIN_HAND) GymBlockEntity.challenge(event.getEntity(), event.getTarget());
        });
        NeoForge.EVENT_BUS.addListener(PlayerInteractEvent.EntityInteract.class, event -> {
            if (!isChallenger(event.getTarget())) return;
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
        });
        CobblemonEvents.BATTLE_VICTORY.subscribe(Priority.NORMAL, event -> {
            GymBlockEntity.victory(event.getBattle().getBattleId(), event.getWinners());
            return Unit.INSTANCE;
        });
    }

    // Lado do cliente nao recebe persistentData; o cancelamento que vale e o do servidor.
    private static boolean isChallenger(net.minecraft.world.entity.Entity entity) {
        return entity instanceof TrainerMob && entity.getPersistentData().hasUUID(TAG);
    }

    // Os objetivos do rctmod (passear, forcar batalha, sumir) voltam a cada carga: troca pelos nossos.
    private static void onJoin(EntityJoinLevelEvent event) {
        // Barco de desafiante que sobrou de uma sessao anterior nao volta.
        if (event.loadedFromDisk() && event.getEntity() instanceof Boat && event.getEntity().getPersistentData().getBoolean(TAG)) {
            event.setCanceled(true);
            return;
        }
        if (event.getLevel().isClientSide() || !isChallenger(event.getEntity())) return;
        TrainerMob mob = (TrainerMob) event.getEntity();
        // O rctmod poe o nome do treinador sorteado; o nosso entra depois, tambem a cada carga.
        mob.setCustomName(Component.literal(Settings.t("Challenger", "Desafiante")));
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
