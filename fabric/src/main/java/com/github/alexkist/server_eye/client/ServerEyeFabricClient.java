package com.github.alexkist.server_eye.client;

import com.github.alexkist.server_eye.network.ModListRequestPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationNetworking;

public class ServerEyeFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        // The server asks for the mod list while we are still on the loading screen: answer it.
        // Registering this receiver is also what tells the server that Server Eye is installed.
        ClientConfigurationNetworking.registerGlobalReceiver(ModListRequestPayload.TYPE,
                (payload, context) -> context.responseSender().sendPacket(ClientModListCollector.createPayload()));
    }
}