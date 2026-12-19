package com.github.alexkist.server_eye.server;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import com.github.alexkist.server_eye.Constants;
import com.github.alexkist.server_eye.config.ServerEyeConfig;
import com.mojang.authlib.GameProfile;

import net.minecraft.network.chat.Component;

public final class ModListVerifier {
    public static Component check(GameProfile profile, List<String> mods) {
        PlayerModListStore.store(profile.getId(), mods);

        ServerEyeConfig.Values config = ServerEyeConfig.get();
        String username = profile.getName();

        boolean isWhitelisted = config.whitelistedPlayers.stream()
                .anyMatch(entry -> entry.equalsIgnoreCase(username));
        if (isWhitelisted) {
            Constants.LOG.info("{} is whitelisted, and has skipped mod checks.", username);
            return null;
        }

        Set<String> blacklist = config.blacklistedMods.stream()
                .map(String::toLowerCase)
                .collect(Collectors.toSet());

        List<String> forbiddenMods = new ArrayList<>();
        for (String mod : mods) {
            if (blacklist.contains(mod.toLowerCase())) {
                forbiddenMods.add(mod);
            }
        }

        if (forbiddenMods.isEmpty()) {
            return null;
        }

        Constants.LOG.info("{} has blacklisted mod(s): {}", username, String.join(", ", forbiddenMods));

        if (config.logOnly) {
            return null;
        }

        PlayerModListStore.remove(profile.getId());
        return Component.literal("""
                Server Eye
                One or more of your installed mods are not allowed on the Server.
                Please remove all mods listed below to join:
                %s""".formatted(String.join("\n", forbiddenMods)));
    }

    private ModListVerifier() {}
}