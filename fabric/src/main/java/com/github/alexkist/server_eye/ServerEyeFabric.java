package com.github.alexkist.server_eye;

import com.github.alexkist.server_eye.network.ClientModListPayload;
import com.github.alexkist.server_eye.network.ModListRequestPayload;
import com.github.alexkist.server_eye.server.FabricModListTask;
import com.github.alexkist.server_eye.server.ModListCheck;
import com.github.alexkist.server_eye.server.ModListTimeoutHandler;
import com.github.alexkist.server_eye.server.PlayerModListStore;
import com.github.alexkist.server_eye.server.ServerEyeCommands;
import com.mojang.authlib.GameProfile;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerConfigurationConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerConfigurationNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.network.ServerConfigurationPacketListenerImpl;

public class ServerEyeFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        ServerEyeCommon.init();

        // Both payloads travel during the configuration phase; registered on both sides
        PayloadTypeRegistry.configurationS2C().register(ModListRequestPayload.TYPE, ModListRequestPayload.STREAM_CODEC);
        PayloadTypeRegistry.configurationC2S().register(ClientModListPayload.TYPE, ClientModListPayload.STREAM_CODEC);

        // A player is connecting: add the mod list check, or kick right away if their client lacks Server Eye
        ServerConfigurationConnectionEvents.CONFIGURE.register((handler, server) -> {
            if (ServerConfigurationNetworking.canSend(handler, ModListRequestPayload.TYPE)) {
                handler.addTask(new FabricModListTask(handler));
            } else {
                ModListCheck.onClientWithoutServerEye(handler.getOwner(), handler::disconnect);
            }
        });

        // The client's answer. Runs on a network thread, so hop to the server thread.
        ServerConfigurationNetworking.registerGlobalReceiver(ClientModListPayload.TYPE, (payload, context) -> {
            ServerConfigurationPacketListenerImpl handler = context.networkHandler();
            GameProfile profile = handler.getOwner();
            context.server().execute(() -> ModListCheck.onModListReceived(profile, payload,
                    handler::disconnect,
                    () -> handler.completeTask(ModListCheck.TASK_TYPE)));
        });

        // Clean up if the player disconnects while still on the loading screen
        ServerConfigurationConnectionEvents.DISCONNECT.register((handler, server) -> {
            ModListTimeoutHandler.cancel(handler.getOwner().getId());
            PlayerModListStore.remove(handler.getOwner().getId());
        });

        ServerPlayConnectionEvents.DISCONNECT.register(
                (handler, server) -> PlayerModListStore.remove(handler.getPlayer().getUUID()));

        ServerTickEvents.END_SERVER_TICK.register(server -> ModListTimeoutHandler.tick());

        CommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess, environment) -> ServerEyeCommands.register(dispatcher));
    }
}