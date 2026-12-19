package com.github.alexkist.server_eye.client;

import com.github.alexkist.server_eye.network.ModListRequestPayload;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationNetworking;

public class ServerEyeFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ClientConfigurationNetworking.registerGlobalReceiver(ModListRequestPayload.TYPE,
                (payload, context) -> context.responseSender().sendPacket(ClientModListCollector.createPayload()));
    }
}