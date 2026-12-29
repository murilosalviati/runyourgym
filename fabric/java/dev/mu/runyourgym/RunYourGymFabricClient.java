package dev.mu.runyourgym;

import fuzs.forgeconfigapiport.fabric.api.neoforge.v4.client.ConfigScreenFactoryRegistry;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;

public class RunYourGymFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Common.toServer = ClientPlayNetworking::send;
        ClientPlayNetworking.registerGlobalReceiver(GymPayload.TYPE, (state, context) -> GymScreen.open(state));
        // O botao de configurar aparece pelo Mod Menu.
        ConfigScreenFactoryRegistry.INSTANCE.register(Common.TAG, ConfigurationScreen::new);
    }
}
