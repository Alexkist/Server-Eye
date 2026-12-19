package com.github.alexkist.server_eye.server;

import com.github.alexkist.server_eye.Constants;
import com.github.alexkist.server_eye.network.ClientModListPayload;
import com.mojang.authlib.GameProfile;

import net.minecraft.network.chat.Component;
import net.minecraft.server.network.ConfigurationTask;

import java.util.function.Consumer;

public final class ModListCheck {

    public static final ConfigurationTask.Type TASK_TYPE = new ConfigurationTask.Type(Constants.MOD_ID + ":mod_list_check");

    public static final Component NOT_INSTALLED_MESSAGE = Component.literal("""
            Server Eye
            This Server requires Server Eye to be installed.
            Please install Server Eye to join.""");

    public static void onTaskStarted(GameProfile profile, Consumer<Component> disconnect) {
        ModListTimeoutHandler.start(profile, disconnect);
    }

    /** Called when the client lacks Server Eye entirely (it can't receive the request). */
    public static void onClientWithoutServerEye(GameProfile profile, Consumer<Component> disconnect) {
        Constants.LOG.info("{} was kicked because Server Eye is not installed.", profile.getName());
        disconnect.accept(NOT_INSTALLED_MESSAGE);
    }

    public static void onModListReceived(GameProfile profile, ClientModListPayload payload,
                                         Consumer<Component> disconnect, Runnable finishTask) {
        ModListTimeoutHandler.markReceived(profile.getId());

        Component kickMessage = ModListVerifier.check(profile, payload.mods());
        if (kickMessage != null) {
            disconnect.accept(kickMessage);
        } else {
            finishTask.run();
        }
    }

    private ModListCheck() {}
}