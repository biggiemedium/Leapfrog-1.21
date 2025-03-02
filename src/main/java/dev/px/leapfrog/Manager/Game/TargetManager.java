package dev.px.leapfrog.Manager.Game;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.Global;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;

import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * @author Alan
 * @since 3/03/2022
 */
public class TargetManager extends ConcurrentLinkedQueue<LivingEntity> implements Global {

    private boolean players = true;
    private boolean invisibles = false;
    private boolean animals = false;
    private boolean mobs = false;
    private boolean teams = false;
    private int loadedEntitySize;

    private LivingEntity currentTarget;
    private double targetRange = 20.0; // Default target range in blocks

    public TargetManager() {
        Leapfrog.EVENT_BUS.register(this);
    }

    @Subscribe
    public void onTick(PlayerTickEvent event) {
        if(mc.player == null || mc.world == null) return;
        if(mc.player.age % 150 == 0 || loadedEntitySize != mc.world.getEntities().spliterator().getExactSizeIfKnown()) {
            this.updateTargets();
            loadedEntitySize = (int) mc.world.getEntities().spliterator().getExactSizeIfKnown();
        }

        // Update current target every tick
        updateCurrentTarget();
    }

    public void updateTargets() {
        try {
            ArrayList<LivingEntity> targets = new ArrayList<>();

            Iterator<Entity> entityIterator = mc.world.getEntities().iterator();
            while (entityIterator.hasNext()) {
                Entity entity = entityIterator.next();
                if (entity instanceof LivingEntity livingEntity) {
                    // Filter entities based on settings
                    if (shouldTargetEntity(livingEntity)) {
                        targets.add(livingEntity);
                    }
                }
            }

            this.clear();
            this.addAll(targets);

        } catch (Exception e) {
            LOGGER.error(e.getMessage());
        }
    }

    /**
     * Update the current target based on proximity
     */
    private void updateCurrentTarget() {
        if (isNullCheck()) {
            this.currentTarget = null;
            return;
        }

        // If current target is valid, keep it
        if (currentTarget != null &&
                !currentTarget.isRemoved() &&
                currentTarget.isAlive() &&
                mc.player.distanceTo(currentTarget) <= targetRange) {
            return;
        }

        // Find the closest valid target
        LivingEntity closestTarget = null;
        double closestDistance = targetRange;

        for (LivingEntity entity : this) {
            double distance = mc.player.distanceTo(entity);
            if (distance < closestDistance && entity != mc.player && entity.isAlive()) {
                closestTarget = entity;
                closestDistance = distance;
            }
        }

        this.currentTarget = closestTarget;
    }

    /**
     * Check if an entity should be targeted based on settings
     */
    private boolean shouldTargetEntity(LivingEntity entity) {
        // Don't target self
        if (entity == mc.player) return false;

        // Target based on entity type
        boolean shouldTarget = false;

        if (entity instanceof PlayerEntity && players) {
            shouldTarget = true;
        } else if (entity.isInvisible() && invisibles) {
            shouldTarget = true;
        } else if (isAnimal(entity) && animals) {
            shouldTarget = true;
        } else if (isMob(entity) && mobs) {
            shouldTarget = true;
        }

        // Add additional checks here if needed

        return shouldTarget;
    }

    /**
     * Simple check if entity is likely an animal
     */
    private boolean isAnimal(LivingEntity entity) {
        String entityName = entity.getClass().getSimpleName().toLowerCase();
        return entityName.contains("animal") ||
                entityName.contains("cow") ||
                entityName.contains("pig") ||
                entityName.contains("sheep") ||
                entityName.contains("chicken");
    }

    /**
     * Simple check if entity is likely a hostile mob
     */
    private boolean isMob(LivingEntity entity) {
        String entityName = entity.getClass().getSimpleName().toLowerCase();
        return entityName.contains("monster") ||
                entityName.contains("zombie") ||
                entityName.contains("creeper") ||
                entityName.contains("skeleton");
    }

    public LivingEntity getCurrentTarget() {
        if (isNullCheck()) {
            this.currentTarget = null;
        }

        return currentTarget;
    }

    /**
     * Manually set current target
     */
    public void setCurrentTarget(LivingEntity entity) {
        this.currentTarget = entity;
    }

    /**
     * Set target range
     */
    public void setTargetRange(double range) {
        this.targetRange = range;
    }

    public double getTargetRange() {
        return targetRange;
    }

    // Getter and setter methods for targeting options
    public boolean isPlayers() {
        return players;
    }

    public void setPlayers(boolean players) {
        this.players = players;
    }

    public boolean isInvisibles() {
        return invisibles;
    }

    public void setInvisibles(boolean invisibles) {
        this.invisibles = invisibles;
    }

    public boolean isAnimals() {
        return animals;
    }

    public void setAnimals(boolean animals) {
        this.animals = animals;
    }

    public boolean isMobs() {
        return mobs;
    }

    public void setMobs(boolean mobs) {
        this.mobs = mobs;
    }

    public boolean isTeams() {
        return teams;
    }

    public void setTeams(boolean teams) {
        this.teams = teams;
    }
}