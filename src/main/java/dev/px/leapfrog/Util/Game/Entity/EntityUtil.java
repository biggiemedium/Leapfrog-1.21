package dev.px.leapfrog.Util.Game.Entity;

import dev.px.leapfrog.Util.Release.DeveloperHandler;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.entity.vehicle.ChestMinecartEntity;
import net.minecraft.entity.vehicle.FurnaceMinecartEntity;
import net.minecraft.entity.vehicle.MinecartEntity;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class EntityUtil {

    private static final Set<UUID> DEVELOPER_UUIDS = new HashSet<>(Arrays.asList(
            UUID.fromString("4c60d627-586b-40e2-97d3-6afa8c581bc3"),
            UUID.fromString("436b876a-4a67-4343-880c-c22686845599")
    ));

    public static boolean isVehicle(Entity e) {
        return e instanceof BoatEntity || e instanceof MinecartEntity
                || e instanceof FurnaceMinecartEntity
                || e instanceof ChestMinecartEntity;
    }

    /**
     * Checks if the player is a developer.
     *
     * @param player The player to check
     * @return true if player is a developer
     */
    public static boolean isDev(PlayerEntity player) {
        return DeveloperHandler.isDeveloper(player);
    }

    /**
     * @param entity
     * @return
     */
    public static float getHealth(Entity entity) {
        if (entity instanceof LivingEntity e) {
            return e.getHealth() + e.getAbsorptionAmount();
        }
        return 0.0f;
    }
}
