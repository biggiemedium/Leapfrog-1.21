package dev.px.leapfrog.Manager.Game.Entity;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Network.DisconnectEvent;
import dev.px.leapfrog.Event.Network.Packet.PacketSendEvent;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Event.World.WorldChangeEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Util.ADT.EntityTracker.EntityTracker;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Interfaces.TargetProvider;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.c2s.handshake.HandshakeC2SPacket;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * @author PX
 * @since 2025-04-08
 *
 * @see TargetProvider
 */
public class TargetManager implements Global {

    private List<PlayerEntity> players = new ArrayList<>();
    private List<HostileEntity> hostiles = new ArrayList<>();
    private List<PassiveEntity> passives = new ArrayList<>();

    private PlayerEntity currentTarget;
    private float searchRange = 32.0F;

    /**
     * Sort methods for target selection
     */
    public enum SortingMethod {
        DISTANCE,  // Sort by closest distance
        HEALTH,    // Sort by lowest health
        ARMOR,     // Sort by lowest armor
        ANGLE      // Sort by smallest angle from player view
    }

    /**
     * Clear all entity lists and current target on disconnect
     */
    @Subscribe
    public void onDisconnect(DisconnectEvent event) {
        clearTargets();
    }

    /**
     * Clear all entity lists and current target on World Change (teleport event)
     */
    @Subscribe
    public void onWorldChange(WorldChangeEvent event) {
        clearTargets();
    }

    /**
     * Refresh target lists periodically and validate current target
     */
    @Subscribe
    public void onUpdate(PlayerTickEvent event) {
        if (isNullCheck()) return;

        // Refresh targets every second (20 ticks)
        if (mc.player.age % 20 == 0) {
            updateEntityLists();
        }

        // Clear current target if invalid
        if (currentTarget != null && (currentTarget.isDead() || currentTarget.distanceTo(mc.player) > searchRange)) {
            currentTarget = null;
        }
    }

    /**
     * Updates all entity lists from the world
     */
    private void updateEntityLists() {
        clearTargets();

        if (isNullCheck() || mc.world == null) return;

        mc.world.getEntities().forEach(entity -> {
            if (entity == null || !(entity instanceof LivingEntity) ||
                    ((LivingEntity)entity).isDead() || entity.distanceTo(mc.player) > searchRange) {
                return;
            }

            if (entity instanceof PlayerEntity player) {
                // Skip friends
                if (!Leapfrog.SOCIAL.isFriend(player.getName().getLiteralString())) {
                    players.add(player);
                }
            } else if (entity instanceof HostileEntity hostile) {
                hostiles.add(hostile);
            } else if (entity instanceof PassiveEntity passive) {
                passives.add(passive);
            }
        });
    }

    /**
     * Clears all entity lists and current target
     */
    private void clearTargets() {
        players.clear();
        hostiles.clear();
        passives.clear();
        currentTarget = null;
    }

    /**
     * Returns a target for the TargetHUD from ANY TargetProvider module
     * ONLY returns PlayerEntity targets (null if no player target is found)
     * @return The PlayerEntity to display in the target HUD, or null if none
     */
    public PlayerEntity getTargetHUD() {
        // First check all modules that implement TargetProvider for player targets
        for (Module module : Leapfrog.MODULE) {
            if (module instanceof TargetProvider && module.isToggled()) {
                LivingEntity target = ((TargetProvider) module).getTarget();
                if (target instanceof PlayerEntity playerTarget) {
                    return playerTarget;
                }
            }
        }

        // Fall back to current target if it's a player
        return currentTarget;
    }

    /**
     * Gets the current target or finds a new one using the specified sorting method
     * @param method Sorting method to use for finding a new target
     * @return The current or new target entity
     */
    public PlayerEntity getCurrentTarget(SortingMethod method) {
        if (currentTarget != null && !currentTarget.isDead() && currentTarget.distanceTo(mc.player) <= searchRange) {
            return currentTarget;
        }

        currentTarget = findBestTarget(method);
        return currentTarget;
    }

    /**
     * Manually sets the current target entity
     * @param target The entity to set as current target
     */
    public void setCurrentTarget(PlayerEntity target) {
        this.currentTarget = target;
    }

    /**
     * Finds the best player target using the specified sorting method
     * @param method The method to sort targets by
     * @return The best target or null if none available
     */
    public PlayerEntity findBestTarget(SortingMethod method) {
        if (players.isEmpty()) return null;

        List<PlayerEntity> sortedPlayers = new ArrayList<>(players);

        switch (method) {
            case DISTANCE:
                sortedPlayers.sort(Comparator.comparingDouble(player -> player.distanceTo(mc.player)));
                break;
            case HEALTH:
                sortedPlayers.sort(Comparator.comparingDouble(LivingEntity::getHealth));
                break;
            case ARMOR:
                sortedPlayers.sort(Comparator.comparingDouble(player ->
                        player.getAttributeValue(EntityAttributes.GENERIC_ARMOR)));
                break;
            case ANGLE:
                sortedPlayers.sort(Comparator.comparingDouble(this::getAngleToEntity));
                break;
        }

        return sortedPlayers.isEmpty() ? null : sortedPlayers.get(0);
    }

    /**
     * Gets a combined list of entities based on specified types
     * @param includePlayers Include player entities
     * @param includeHostiles Include hostile entities
     * @param includePassives Include passive entities
     * @return Combined list of requested entity types
     */
    public List<LivingEntity> getTargets(boolean includePlayers, boolean includeHostiles, boolean includePassives) {
        List<LivingEntity> targets = new ArrayList<>();

        if (includePlayers) {
            targets.addAll(players);
        }

        if (includeHostiles) {
            targets.addAll(hostiles);
        }

        if (includePassives) {
            targets.addAll(passives);
        }

        return targets;
    }

    /**
     * Gets sorted targets based on specified criteria and entity types
     * @param includePlayers Include player entities
     * @param includeHostiles Include hostile entities
     * @param includePassives Include passive entities
     * @param method Sorting method to apply
     * @return Sorted list of entities
     */
    public List<LivingEntity> getSortedTargets(boolean includePlayers, boolean includeHostiles,
                                               boolean includePassives, SortingMethod method) {
        List<LivingEntity> targets = getTargets(includePlayers, includeHostiles, includePassives);

        switch (method) {
            case DISTANCE:
                targets.sort(Comparator.comparingDouble(entity -> entity.distanceTo(mc.player)));
                break;
            case HEALTH:
                targets.sort(Comparator.comparingDouble(LivingEntity::getHealth));
                break;
            case ARMOR:
                targets.sort(Comparator.comparingDouble(entity ->
                        entity.getAttributeValue(EntityAttributes.GENERIC_ARMOR)));
                break;
            case ANGLE:
                targets.sort(Comparator.comparingDouble(this::getAngleToEntity));
                break;
        }

        return targets;
    }

    /**
     * Calculates the angle to an entity from the player's perspective
     * @param entity The target entity
     * @return The angle in degrees
     */
    private double getAngleToEntity(Entity entity) {
        double deltaX = entity.getX() - mc.player.getX();
        double deltaZ = entity.getZ() - mc.player.getZ();
        double yaw = Math.toDegrees(Math.atan2(deltaZ, deltaX)) - 90.0;
        double difference = Math.abs((yaw - mc.player.getYaw()) % 360.0);
        return difference > 180.0 ? 360.0 - difference : difference;
    }

    /**
     * Gets filtered targets matching a custom predicate
     * @param includePlayers Include player entities
     * @param includeHostiles Include hostile entities
     * @param includePassives Include passive entities
     * @param filter Custom filter predicate
     * @return Filtered list of entities
     */
    public List<LivingEntity> getFilteredTargets(boolean includePlayers, boolean includeHostiles,
                                                 boolean includePassives, Predicate<LivingEntity> filter) {
        return getTargets(includePlayers, includeHostiles, includePassives).stream()
                .filter(filter)
                .collect(Collectors.toList());
    }

    // Getters
    public List<PlayerEntity> getPlayers() {
        return players;
    }

    public List<HostileEntity> getHostiles() {
        return hostiles;
    }

    public List<PassiveEntity> getPassives() {
        return passives;
    }

    public float getSearchRange() {
        return searchRange;
    }

    public void setSearchRange(float searchRange) {
        this.searchRange = searchRange;
    }

    public PlayerEntity getCurrentTarget() {
        return currentTarget;
    }
}