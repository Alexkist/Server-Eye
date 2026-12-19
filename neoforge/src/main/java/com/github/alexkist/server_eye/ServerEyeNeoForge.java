package com.github.alexkist.server_eye;

import com.github.alexkist.server_eye.client.ClientModListCollector;
import com.github.alexkist.server_eye.network.ClientModListPayload;
import com.github.alexkist.server_eye.network.ModListRequestPayload;
import com.github.alexkist.server_eye.platform.NeoForgePlatformHelper;
import com.github.alexkist.server_eye.server.ModListCheck;
import com.github.alexkist.server_eye.server.ModListTimeoutHandler;
import com.github.alexkist.server_eye.server.NeoForgeModListTask;
import com.github.alexkist.server_eye.server.PlayerModListStore;
import com.github.alexkist.server_eye.server.ServerEyeCommands;
import com.mojang.authlib.GameProfile;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.event.RegisterConfigurationTasksEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.server.permission.events.PermissionGatherEvent;

@Mod(Constants.MOD_ID)
public class ServerEyeNeoForge {

    public ServerEyeNeoForge(IEventBus modEventBus) {
        ServerEyeCommon.init();

        // Mod bus
        modEventBus.addListener(ServerEyeNeoForge::registerPayloads);
        modEventBus.addListener(ServerEyeNeoForge::registerConfigurationTasks);

        // Game bus
        NeoForge.EVENT_BUS.addListener((PermissionGatherEvent.Nodes e) -> e.addNodes(NeoForgePlatformHelper.MODS, NeoForgePlatformHelper.RELOAD));
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent e) -> ServerEyeCommands.register(e.getDispatcher()));
        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post e) -> ModListTimeoutHandler.tick());
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer player) {
                PlayerModListStore.remove(player.getUUID());
            }
        });
    }

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar(Constants.NETWORK_VERSION)
                .optional() // lets Server-Eye-less clients reach the check, so they get Server Eye's own kick message
                // Server -> Client: "send me your mod list". This handler only ever runs on the client.
                .configurationToClient(ModListRequestPayload.TYPE, ModListRequestPayload.STREAM_CODEC,
                        (payload, context) -> context.reply(ClientModListCollector.createPayload()))
                // Client -> Server: the answer
                .configurationToServer(ClientModListPayload.TYPE, ClientModListPayload.STREAM_CODEC,
                        ServerEyeNeoForge::onModListReceived);
    }

    private static void registerConfigurationTasks(RegisterConfigurationTasksEvent event) {
        event.register(new NeoForgeModListTask(event.getListener()));
    }

    private static void onModListReceived(ClientModListPayload payload, IPayloadContext context) {
        GameProfile profile = ((ServerCommonPacketListenerImpl) context.listener()).getOwner();
        ModListCheck.onModListReceived(profile, payload,
                context::disconnect,
                () -> context.finishCurrentTask(ModListCheck.TASK_TYPE));
    }
}