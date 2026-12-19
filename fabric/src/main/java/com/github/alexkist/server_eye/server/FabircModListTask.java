package com.github.alexkist.server_eye.server;

import com.github.alexkist.server_eye.network.ModListRequestPayload;
import net.fabricmc.fabric.api.networking.v1.ServerConfigurationNetworking;
import net.minecraft.network.protocol.Packet;
import net.minecraft.server.network.ConfigurationTask;
import net.minecraft.server.network.ServerConfigurationPacketListenerImpl;

import java.util.function.Consumer;

/** Holds the player on the loading screen until their mod list has been checked. */
public record FabricModListTask(ServerConfigurationPacketListenerImpl handler) implements ConfigurationTask {

    @Override
    public void start(Consumer<Packet<?>> sender) {
        ModListCheck.onTaskStarted(handler.getOwner(), handler::disconnect);
        sender.accept(ServerConfigurationNetworking.createS2CPacket(ModListRequestPayload.INSTANCE));
    }

    @Override
    public Type type() {
        return ModListCheck.TASK_TYPE;
    }
}