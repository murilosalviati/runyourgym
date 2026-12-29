package dev.mu.runyourgym;

import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.DirectionalPayloadHandler;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(Common.TAG)
public class RunYourGym {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Common.TAG);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Common.TAG);
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Common.TAG);

    public RunYourGym(IEventBus bus, ModContainer container) {
        var block = BLOCKS.register("gym_board", Common::newBlock);
        DeferredHolder<BlockEntityType<?>, BlockEntityType<GymBlockEntity>> entity = ENTITIES.register("gym_board",
                () -> BlockEntityType.Builder.of(GymBlockEntity::new, block.get()).build(null));
        Common.block = block;
        Common.entity = entity;
        Common.toClient = PacketDistributor::sendToPlayer;
        Common.toServer = PacketDistributor::sendToServer;
        ITEMS.register("gym_board", Common::newItem);
        BLOCKS.register(bus);
        ITEMS.register(bus);
        ENTITIES.register(bus);
        container.registerConfig(ModConfig.Type.COMMON, Settings.SPEC);
        if (FMLEnvironment.dist.isClient()) ClientSetup.register(container);
        Common.listenBattles();
        bus.addListener(RegisterPayloadHandlersEvent.class, event -> event.registrar("1").playBidirectional(
                GymPayload.TYPE, GymPayload.CODEC, new DirectionalPayloadHandler<>(
                        (state, context) -> GymScreen.open(state),
                        (payload, context) -> GymBlockEntity.act(payload, (ServerPlayer) context.player()))));
        bus.addListener(BuildCreativeModeTabContentsEvent.class, event -> {
            if (event.getTabKey().location().getPath().equals("functional_blocks")) event.accept(block.get());
        });
        NeoForge.EVENT_BUS.addListener(ServerStartingEvent.class, event -> Common.API.getTrainerRegistry().init(event.getServer()));
        NeoForge.EVENT_BUS.addListener(EntityJoinLevelEvent.class, event -> {
            if (event.getLevel().isClientSide()) return;
            if (Common.staleBoat(event.getEntity())) event.setCanceled(true);
            else Common.onLoad(event.getEntity());
        });
        NeoForge.EVENT_BUS.addListener(PlayerInteractEvent.EntityInteractSpecific.class, event -> {
            if (!Common.interact(event.getEntity(), event.getTarget(), event.getHand())) return;
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
        });
        NeoForge.EVENT_BUS.addListener(PlayerInteractEvent.EntityInteract.class, event -> {
            if (!Common.isChallenger(event.getTarget())) return;
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
        });
    }
}
