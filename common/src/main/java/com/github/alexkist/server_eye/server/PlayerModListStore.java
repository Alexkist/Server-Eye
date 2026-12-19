package com.github.alexkist.server_eye.server;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.server.level.ServerPlayer;

public final class PlayerModListStore {

    private static final Map<UUID, List<String>> MOD_LISTS = new ConcurrentHashMap<>();

    public static void store(UUID id, List<String> mods) {
        MOD_LISTS.put(id, List.copyOf(mods));
    }

    public static List<String> get(ServerPlayer player) {
        return MOD_LISTS.get(player.getUUID());
    }

    public static void remove(UUID id) {
        MOD_LISTS.remove(id);
    }

    private PlayerModListStore() {}
}