package dev.mu.runyourgym;

import fuzs.forgeconfigapiport.fabric.api.neoforge.v4.NeoForgeConfigRegistry;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.neoforged.fml.config.ModConfig;

public class RunYourGymFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        var block = Registry.register(BuiltInRegistries.BLOCK, Common.ID, Common.newBlock());
        Common.block = () -> block;
        var item = Registry.register(BuiltInRegistries.ITEM, Common.ID, Common.newItem());
        var entity = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Common.ID,
                FabricBlockEntityTypeBuilder.create(GymBlockEntity::new, block).build());
        Common.entity = () -> entity;
        Common.toClient = ServerPlayNetworking::send;

        NeoForgeConfigRegistry.INSTANCE.register(Common.TAG, ModConfig.Type.COMMON, Settings.SPEC);
        Common.listenBattles();
        PayloadTypeRegistry.playS2C().register(GymPayload.TYPE, GymPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(GymPayload.TYPE, GymPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(GymPayload.TYPE,
                (payload, context) -> GymBlockEntity.act(payload, context.player()));
        ItemGroupEvents.modifyEntriesEvent(ResourceKey.create(Registries.CREATIVE_MODE_TAB,
                ResourceLocation.withDefaultNamespace("functional_blocks"))).register(entries -> entries.accept(item));
        ServerLifecycleEvents.SERVER_STARTING.register(server -> Common.API.getTrainerRegistry().init(server));
        ServerEntityEvents.ENTITY_LOAD.register((loaded, level) -> {
            // Descartar so depois do evento, com a entidade ja carregada.
            if (Common.staleBoat(loaded)) level.getServer().execute(loaded::discard);
            else Common.onLoad(loaded);
        });
        UseEntityCallback.EVENT.register((player, level, hand, target, hit) ->
                Common.interact(player, target, hand) ? InteractionResult.SUCCESS : InteractionResult.PASS);
    }
}
