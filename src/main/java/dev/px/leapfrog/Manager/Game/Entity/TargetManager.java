package dev.px.leapfrog.Manager.Game.Entity;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Network.DisconnectEvent;
import dev.px.leapfrog.Event.Network.Packet.PacketSendEvent;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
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

/**
 * @author PX
 * @since 2025-04-08
 */
public class TargetManager implements Global {

    private List<PlayerEntity> players;
    private List<HostileEntity> hostiles;
    private List<PassiveEntity> passives;

    private float SEARCH_RANGE = 32;
    private PlayerEntity currentTarget;

    /**
     * Defines different sorting methods for target selection
     */
    public enum SortingMethod {
        DISTANCE,
        HEALTH,
        ARMOR,
        ANGLE
    }

    public TargetManager() {
        this.players = new LinkedList<>();
        this.hostiles = new LinkedList<>();
        this.passives = new LinkedList<>();
    }

    @Subscribe
    public void onDisconnect(DisconnectEvent event) {
        this.players.clear();
        this.hostiles.clear();
        this.passives.clear();
        this.currentTarget = null;
    }

    @Subscribe
    public void onUpdate(PlayerTickEvent event) {
        if(isNullCheck()) return;
        if(mc.player.age % 20 == 0) {
            this.updateTargets();
        }

        if(currentTarget != null && (currentTarget.isDead() || currentTarget.distanceTo(mc.player) > SEARCH_RANGE)) {
            currentTarget = null;
        }
    }

    private void updateTargets() {
        this.players.clear();
        this.hostiles.clear();
        this.passives.clear();

        for(Entity e : mc.world.getEntities()) {
            if(e == null) continue;
            if(!(e instanceof LivingEntity)) continue;
            if(((LivingEntity) e).isDead()) continue;

            if(e.distanceTo(mc.player) > SEARCH_RANGE) continue;

            if(e instanceof PlayerEntity) {
                if(Leapfrog.SOCIAL.isFriend(e.getName().getLiteralString())) {
                    continue;
                }
                this.players.add((PlayerEntity) e);
            } else if(e instanceof HostileEntity) {
                this.hostiles.add((HostileEntity) e);
            } else if(e instanceof PassiveEntity) {
                this.passives.add((PassiveEntity) e);
            }
        }
    }

    /**
     * Gets the current target or finds a new one if none is selected
     * @param method Sorting method to use when selecting a new target
     * @return The current target entity
     */
    public PlayerEntity getCurrentTarget(SortingMethod method) {
        if(currentTarget != null && !currentTarget.isDead() && currentTarget.distanceTo(mc.player) <= SEARCH_RANGE) {
            return currentTarget;
        }

        PlayerEntity newTarget = findBestTarget(method);
        setCurrentTarget(newTarget);
        return currentTarget;
    }

    /**
     * Sets the current target entity
     * @param target The entity to set as current target
     */
    public void setCurrentTarget(PlayerEntity target) {
        this.currentTarget = target;
    }

    /**
     * Gets the current target for display in the TargetHUD
     * Prioritizes targets from modules implementing TargetProvider
     * @return The player entity to display in the target HUD
     */
    public PlayerEntity getTargetHUD() {
        // First check if we have a current target
        if (currentTarget != null && !currentTarget.isDead() && currentTarget.distanceTo(mc.player) <= SEARCH_RANGE) {
            return currentTarget;
        }

        // Look for targets from modules implementing TargetProvider
        List<LivingEntity> moduleTargets = new ArrayList<>();

        for (Module module : Leapfrog.MODULE) {
            if (module instanceof TargetProvider && module.isToggled()) {
                LivingEntity moduleTarget = ((TargetProvider) module).getTarget();
                if (moduleTarget != null && moduleTarget instanceof PlayerEntity) {
                    moduleTargets.add(moduleTarget);
                }
            }
        }

        // Sort by distance if we have multiple targets
        if (!moduleTargets.isEmpty()) {
            moduleTargets.sort(Comparator.comparingDouble(entity -> entity.distanceTo(mc.player)));
            return (PlayerEntity) moduleTargets.get(0);
        }

        // Fall back to finding a target
        return findBestTarget(SortingMethod.DISTANCE);
    }

    /**
     * Finds the best target based on the sorting method
     * @param method The method to sort targets by
     * @return The best target or null if none available
     */
    public PlayerEntity findBestTarget(SortingMethod method) {
        if(players.isEmpty()) return null;

        List<PlayerEntity> sortedPlayers = new ArrayList<>(players);

        switch(method) {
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
                sortedPlayers.sort(Comparator.comparingDouble(player ->
                        getAngleToEntity(player)));
                break;
        }

        return sortedPlayers.isEmpty() ? null : sortedPlayers.get(0);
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
     * Gets a list of entities based on specified types
     * @param players Include player entities
     * @param hostiles Include hostile entities
     * @param passives Include passive entities
     * @return Combined list of requested entity types
     */
    public List<LivingEntity> getTargets(boolean players, boolean hostiles, boolean passives) {
        List<LivingEntity> targets = new ArrayList<>();

        if(players) {
            targets.addAll(this.players);
        }

        if(hostiles) {
            targets.addAll(this.hostiles);
        }

        if(passives) {
            targets.addAll(this.passives);
        }

        return targets;
    }

    /**
     * Gets sorted targets based on specified criteria
     * @param players Include player entities
     * @param hostiles Include hostile entities
     * @param passives Include passive entities
     * @param method Sorting method to apply
     * @return Sorted list of entities
     */
    public List<LivingEntity> getSortedTargets(boolean players, boolean hostiles, boolean passives, SortingMethod method) {
        List<LivingEntity> targets = getTargets(players, hostiles, passives);

        switch(method) {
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

    public List<PlayerEntity> getPlayers() {
        return players;
    }

    public List<HostileEntity> getHostiles() {
        return hostiles;
    }

    public List<PassiveEntity> getPassives() {
        return passives;
    }

    public float getSEARCH_RANGE() {
        return SEARCH_RANGE;
    }

    public PlayerEntity getCurrentTarget() {
        return currentTarget;
    }
}