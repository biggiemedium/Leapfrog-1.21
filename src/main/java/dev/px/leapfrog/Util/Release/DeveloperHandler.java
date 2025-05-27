package dev.px.leapfrog.Util.Release;

import net.minecraft.entity.player.PlayerEntity;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Utility class for identifying developer players.
 * Uses a static approach to avoid additional initialization in the main class.
 */
public final class DeveloperHandler {

    private static final Set<UUID> DEVELOPER_UUIDS = new HashSet<>(Arrays.asList(
            UUID.fromString("4c60d627-586b-40e2-97d3-6afa8c581bc3"),
            UUID.fromString("436b876a-4a67-4343-880c-c22686845599")
    ));

    private DeveloperHandler() {

    }

    /**
     * Checks if a player is a developer by UUID
     *
     * @param uuid The player's UUID to check
     * @return true if the player is a developer, false otherwise
     */
    public static boolean isDeveloper(UUID uuid) {
        return uuid != null && DEVELOPER_UUIDS.contains(uuid);
    }

    /**
     * Checks if a player is a developer
     *
     * @param player The player to check
     * @return true if the player is a developer, false otherwise
     */
    public static boolean isDeveloper(PlayerEntity player) {
        return player != null && isDeveloper(player.getUuid());
    }
}