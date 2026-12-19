package com.github.alexkist.server_eye.server;

import com.github.alexkist.server_eye.network.ModListRequestPayload;
import com.mojang.authlib.GameProfile;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.configuration.ServerConfigurationPacketListener;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import net.neoforged.neoforge.network.configuration.ICustomConfigurationTask;

import java.util.function.Consumer;

/** Holds the player on the loading screen until their mod list has been checked. */
public record NeoForgeModListTask(ServerConfigurationPacketListener listener) implements ICustomConfigurationTask {

    @Override
    public void run(Consumer<CustomPacketPayload> sender) {
        GameProfile profile = ((ServerCommonPacketListenerImpl) listener).getOwner();

        if (!listener.hasChannel(ModListRequestPayload.TYPE)) {
            ModListCheck.onClientWithoutServerEye(profile, listener::disconnect);
            return;
        }

        ModListCheck.onTaskStarted(profile, listener::disconnect);
        sender.accept(ModListRequestPayload.INSTANCE);
    }

    @Override
    public Type type() {
        return ModListCheck.TASK_TYPE;
    }
}