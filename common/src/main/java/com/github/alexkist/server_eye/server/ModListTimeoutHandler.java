package com.github.alexkist.server_eye.server;

import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

import com.github.alexkist.server_eye.Constants;
import com.github.alexkist.server_eye.config.ServerEyeConfig;
import com.mojang.authlib.GameProfile;

import net.minecraft.network.chat.Component;

public final class ModListTimeoutHandler {

    private record Pending(String name, long deadlineNanos, Consumer<Component> disconnect) {}

    private static final Map<UUID, Pending> PENDING = new ConcurrentHashMap<>();

    private static final Component TIMEOUT_MESSAGE = Component.literal("""
            Server Eye
            Failed to receive mod list (Timed out)
            This can happen due to a slow connection.""");

    public static void start(GameProfile profile, Consumer<Component> disconnect) {
        int timeoutSeconds = ServerEyeConfig.get().timeoutSeconds;
        long deadline = timeoutSeconds <= 0
                ? Long.MAX_VALUE
                : System.nanoTime() + TimeUnit.SECONDS.toNanos(timeoutSeconds);
        PENDING.put(profile.getId(), new Pending(profile.getName(), deadline, disconnect));
    }

    public static void markReceived(UUID id) {
        PENDING.remove(id);
    }

    public static void cancel(UUID id) {
        PENDING.remove(id);
    }

    public static void tick() {
        if (PENDING.isEmpty()) {
            return;
        }

        long now = System.nanoTime();
        Iterator<Map.Entry<UUID, Pending>> it = PENDING.entrySet().iterator();
        while (it.hasNext()) {
            Pending pending = it.next().getValue();
            if (now - pending.deadlineNanos() < 0) {
                continue;
            }

            it.remove();
            Constants.LOG.info("{} was kicked for failing to send their mod list in time.", pending.name());
            pending.disconnect().accept(TIMEOUT_MESSAGE);
        }
    }

    private ModListTimeoutHandler() {}
}