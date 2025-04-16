package dev.px.leapfrog.Manager.Game.Entity;

import dev.px.leapfrog.Util.ADT.EntityTracker.EntityTargetList;
import dev.px.leapfrog.Util.Global;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;

import javax.swing.text.html.parser.Entity;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Stack;
import java.util.function.Predicate;

/**
 *
 *  Manages targeting of entities with advanced filtering capabilities and strategies.
 *  Provides a context-based filtering system to allow different modules to use the same
 *  instance without filter interference.
 *
 * @author PX
 * @since 2025-04-08
 */
public class TargetManager extends EntityTargetList<LivingEntity> implements Global {

    /**
     * Private constructor for singleton pattern
     */
    public TargetManager() {
    }

    /**
     * Get a target based on specified parameters
     *
     * @param range The range to search for entities
     * @param includePlayers Whether to include player entities
     * @param includeHostiles Whether to include hostile entities
     * @param includePassive Whether to include passive entities
     * @return The closest valid target entity or null if none found
     */
    public LivingEntity getTarget(double range, boolean includePlayers, boolean includeHostiles, boolean includePassive) {
        return new TargetBuilder()
                .withRange(range)
                .includePlayers(includePlayers)
                .includeHostiles(includeHostiles)
                .includePassive(includePassive)
                .getClosestTarget();
    }

    /**
     * Get a list of targets based on specified parameters
     *
     * @param range The range to search for entities
     * @param includePlayers Whether to include player entities
     * @param includeHostiles Whether to include hostile entities
     * @param includePassive Whether to include passive entities
     * @return List of valid target entities
     */
    public List<LivingEntity> getTargets(double range, boolean includePlayers, boolean includeHostiles, boolean includePassive) {
        return new TargetBuilder()
                .withRange(range)
                .includePlayers(includePlayers)
                .includeHostiles(includeHostiles)
                .includePassive(includePassive)
                .getAllTargets();
    }

    /**
     * Create a new target builder for more advanced targeting options
     *
     * @return A new TargetBuilder instance
     */
    public TargetBuilder builder() {
        return new TargetBuilder();
    }

    /**
     * Builder class implementing the Builder pattern for fluent targeting configuration
     */
    public class TargetBuilder {
        private double range = 64.0;
        private boolean includePlayers = false;
        private boolean includeHostiles = false;
        private boolean includePassive = false;
        private boolean requireLineOfSight = false;
        private boolean onlyAlive = true;
        private boolean ignoreInvisible = true;
        private final List<Predicate<LivingEntity>> customFilters = new ArrayList<>();

        /**
         * Set the range for entity targeting
         *
         * @param range The range in blocks
         * @return This builder for chaining
         */
        public TargetBuilder withRange(double range) {
            this.range = range;
            return this;
        }

        /**
         * Set whether to include player entities
         *
         * @param include True to include players
         * @return This builder for chaining
         */
        public TargetBuilder includePlayers(boolean include) {
            this.includePlayers = include;
            return this;
        }

        /**
         * Set whether to include hostile entities
         *
         * @param include True to include hostiles
         * @return This builder for chaining
         */
        public TargetBuilder includeHostiles(boolean include) {
            this.includeHostiles = include;
            return this;
        }

        /**
         * Set whether to include passive entities
         *
         * @param include True to include passives
         * @return This builder for chaining
         */
        public TargetBuilder includePassive(boolean include) {
            this.includePassive = include;
            return this;
        }

        /**
         * Set whether to require line of sight to targets
         *
         * @param require True to require line of sight
         * @return This builder for chaining
         */
        public TargetBuilder requireLineOfSight(boolean require) {
            this.requireLineOfSight = require;
            return this;
        }

        /**
         * Set whether to only include living entities
         *
         * @param onlyAlive True to only include living entities
         * @return This builder for chaining
         */
        public TargetBuilder onlyAlive(boolean onlyAlive) {
            this.onlyAlive = onlyAlive;
            return this;
        }

        /**
         * Set whether to ignore invisible entities
         *
         * @param ignore True to ignore invisible entities
         * @return This builder for chaining
         */
        public TargetBuilder ignoreInvisible(boolean ignore) {
            this.ignoreInvisible = ignore;
            return this;
        }

        /**
         * Add a custom filter for entity targeting
         *
         * @param filter The predicate to filter entities
         * @return This builder for chaining
         */
        public TargetBuilder withFilter(Predicate<LivingEntity> filter) {
            this.customFilters.add(filter);
            return this;
        }

        /**
         * Get all entities that match the configured filters
         *
         * @return List of all matching entities
         */
        public List<LivingEntity> getAllTargets() {
            if (mc.world == null || mc.player == null) {
                return new ArrayList<>();
            }

            // Get all entities within range
            final double rangeSquared = range * range;
            List<LivingEntity> entities = mc.world.getEntitiesByClass(
                    LivingEntity.class,
                    mc.player.getBoundingBox().expand(range, range, range),
                    entity -> entity != mc.player && mc.player.squaredDistanceTo(entity) <= rangeSquared
            );

            // Apply filters
            return filterEntities(entities);
        }

        /**
         * Get the closest entity that matches the configured filters
         *
         * @return The closest matching entity or null if none found
         */
        public LivingEntity getClosestTarget() {
            List<LivingEntity> validTargets = getAllTargets();

            if (validTargets.isEmpty()) {
                return null;
            }

            // Sort by distance and return closest
            return validTargets.stream()
                    .min(Comparator.comparingDouble(entity -> entity.squaredDistanceTo(mc.player)))
                    .orElse(null);
        }

        /**
         * Filter entities based on the configured options
         *
         * @param entities The entities to filter
         * @return Filtered list of entities
         */
        private List<LivingEntity> filterEntities(List<LivingEntity> entities) {
            List<LivingEntity> result = new ArrayList<>();

            for (LivingEntity entity : entities) {
                // Skip if entity doesn't match entity type filters
                if (!isValidEntityType(entity)) {
                    continue;
                }

                // Skip if entity is dead and we only want alive entities
                if (onlyAlive && !entity.isAlive()) {
                    continue;
                }

                // Skip if entity is invisible and we're ignoring invisible entities
                if (ignoreInvisible && entity.isInvisible()) {
                    continue;
                }

                // Skip if we require line of sight and don't have it
                if (requireLineOfSight && !mc.player.canSee(entity)) {
                    continue;
                }

                // Apply custom filters
                boolean passesAllFilters = true;
                for (Predicate<LivingEntity> filter : customFilters) {
                    if (!filter.test(entity)) {
                        passesAllFilters = false;
                        break;
                    }
                }

                if (passesAllFilters) {
                    result.add(entity);
                }
            }

            return result;
        }

        /**
         * Check if an entity matches the configured entity type filters
         *
         * @param entity The entity to check
         * @return True if the entity is of a valid type
         */
        private boolean isValidEntityType(LivingEntity entity) {
            if (!includePlayers && !includeHostiles && !includePassive) {
                return false; // No entity types selected, so reject all
            }

            if (includePlayers && entity instanceof PlayerEntity) {
                return true;
            }

            if (includeHostiles && entity instanceof HostileEntity) {
                return true;
            }

            return includePassive && entity instanceof PassiveEntity;
        }
    }
}