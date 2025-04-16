package dev.px.leapfrog.Manager.Game.Entity;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Player.PlayerUpdateEvent;
import dev.px.leapfrog.Event.World.WorldChangeEvent;
import dev.px.leapfrog.Util.ADT.EntityTracker.EntityTargetMap;
import dev.px.leapfrog.Util.Global;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Manager for tracking end crystals and their relationships to players.
 * Used for crystal PvP mechanics and related functionality.
 *
 * @author PX
 * @since 2025-04-14
 */
public class CrystalManager extends EntityTargetMap<PlayerEntity, EndCrystalEntity> implements Global {

    /**
     * Maximum distance to scan for crystals
     */
    private double scanRange = 16.0;

    /**
     * Constructs a new CrystalManager instance
     */
    public CrystalManager() {
        super();
    }

    /**
     * Sets the scan range for finding crystals
     *
     * @param range The maximum distance to scan for crystals
     * @return This manager for method chaining
     */
    public CrystalManager setScanRange(double range) {
        this.scanRange = range;
        return this;
    }

    /**
     * Updates the crystal tracking by scanning for nearby crystals
     * and associating them with the closest player
     */
    //@Subscribe
    public void updateCrystalTracking(PlayerUpdateEvent event) {
        if (mc.world == null || mc.player == null) return;

        cleanup();

        double rangeSq = scanRange * scanRange;
        List<EndCrystalEntity> nearbyCrystals = mc.world.getEntitiesByClass(
                EndCrystalEntity.class,
                mc.player.getBoundingBox().expand(scanRange, scanRange, scanRange),
                crystal -> mc.player.squaredDistanceTo(crystal) <= rangeSq
        );

        List<PlayerEntity> nearbyPlayers = mc.world.getEntitiesByClass(
                PlayerEntity.class,
                mc.player.getBoundingBox().expand(scanRange, scanRange, scanRange),
                player -> player != mc.player && player.isAlive()
        );

        for (EndCrystalEntity crystal : nearbyCrystals) {
            PlayerEntity closestPlayer = getClosestPlayer(crystal, nearbyPlayers);
            if (closestPlayer != null) {
                put(closestPlayer, crystal);
            }
        }
    }

    /**
     * Gets the closest player to an entity
     *
     * @param entity The entity to measure distance from
     * @param players List of players to check
     * @return The closest player or null if none found
     */
    private PlayerEntity getClosestPlayer(Entity entity, List<PlayerEntity> players) {
        if (players.isEmpty()) return null;

        return players.stream()
                .min(Comparator.comparingDouble(player -> player.squaredDistanceTo(entity)))
                .orElse(null);
    }

    /**
     * Gets all crystals in the specified area
     *
     * @param pos The center position
     * @param radius The radius around the position
     * @return List of crystals in the area
     */
    public List<EndCrystalEntity> getCrystalsInArea(BlockPos pos, double radius) {
        if (mc.world == null) return new ArrayList<>();

        Box box = new Box(
                pos.getX() - radius, pos.getY() - radius, pos.getZ() - radius,
                pos.getX() + radius, pos.getY() + radius, pos.getZ() + radius
        );

        return mc.world.getEntitiesByClass(
                EndCrystalEntity.class,
                box,
                crystal -> true
        );
    }

    /**
     * Gets all crystals owned by a specific player
     *
     * @param player The player whose crystals to find
     * @return List of crystals associated with the player
     */
    public List<EndCrystalEntity> getPlayerCrystals(PlayerEntity player) {
        List<EndCrystalEntity> crystals = new ArrayList<>();
        EndCrystalEntity crystal = get(player);

        if (crystal != null && !crystal.isRemoved()) {
            crystals.add(crystal);
        }

        return crystals;
    }

    /**
     * Gets the best crystal to target based on distance to a target
     *
     * @param target The target entity
     * @param maxDistance Maximum distance to consider
     * @return The best crystal or null if none found
     */
    public EndCrystalEntity getBestCrystalForTarget(Entity target, double maxDistance) {
        if (mc.world == null || target == null) return null;

        double maxDistanceSq = maxDistance * maxDistance;
        List<EndCrystalEntity> nearbyCrystals = mc.world.getEntitiesByClass(
                EndCrystalEntity.class,
                target.getBoundingBox().expand(maxDistance, maxDistance, maxDistance),
                crystal -> crystal.squaredDistanceTo(target) <= maxDistanceSq
        );

        return nearbyCrystals.stream()
                .min(Comparator.comparingDouble(target::squaredDistanceTo))
                .orElse(null);
    }

    /**
     * Calculates the potential damage a crystal would cause at the specified position
     *
     * @param pos The position to check
     * @param target The target entity to calculate damage for
     * @return The estimated damage value
     */
    public float calculateCrystalDamage(BlockPos pos, Entity target) {
        if (mc.world == null || target == null) return 0.0f;

        double distance = Math.sqrt(target.squaredDistanceTo(
                pos.getX() + 0.5,
                pos.getY() + 1.0,
                pos.getZ() + 0.5
        ));

        float damage = (float)(12.0f * (1.0 - distance / 12.0));

        if (target instanceof PlayerEntity) {
            PlayerEntity player = (PlayerEntity)target;
            damage = damage * (1.0f - (player.getArmor() / 25.0f));
        }

        return Math.max(0.0f, damage);
    }

    /**
     * Finds the best position to place a crystal for maximum damage
     *
     * @param target The target entity
     * @param maxDistance Maximum distance from player to search
     * @return The best position or null if none found
     */
    public BlockPos findBestCrystalPlacement(Entity target, double maxDistance) {
        if (mc.world == null || mc.player == null || target == null) return null;

        BlockPos bestPos = null;
        float bestDamage = 0.0f;

        int range = (int)maxDistance;
        BlockPos playerPos = mc.player.getBlockPos();

        for (int x = -range; x <= range; x++) {
            for (int y = -range; y <= range; y++) {
                for (int z = -range; z <= range; z++) {
                    BlockPos pos = playerPos.add(x, y, z);

                    if (!canPlaceCrystalAt(pos)) continue;

                    float damage = calculateCrystalDamage(pos, target);
                    float selfDamage = calculateCrystalDamage(pos, mc.player);

                    if (selfDamage >= mc.player.getHealth() / 2) continue;

                    if (damage > bestDamage) {
                        bestDamage = damage;
                        bestPos = pos;
                    }
                }
            }
        }

        return bestPos;
    }

    /**
     * Checks if a crystal can be placed at the specified position
     *
     * @param pos The position to check
     * @return True if a crystal can be placed there
     */
    public boolean canPlaceCrystalAt(BlockPos pos) {
        if (mc.world == null) return false;

        return mc.world.getBlockState(pos).isAir() &&
                mc.world.getBlockState(pos.down()).getBlock().toString().contains("obsidian");
    }

    /**
     * Handle world change event
     *
     * @param event The world change event
     */
    @Subscribe
    public void onWorldChange(WorldChangeEvent event) {
        this.clear();
    }
}
