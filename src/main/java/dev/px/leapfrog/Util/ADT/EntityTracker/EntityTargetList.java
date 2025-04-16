package dev.px.leapfrog.Util.ADT.EntityTracker;

import net.minecraft.entity.Entity;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * A thread-safe list implementation for tracking and filtering Minecraft entities.
 * Designed for use with the targeting systems in Leapfrog mod.
 *
 * @param <T> The type of entity to track, must extend Entity
 * @author biggiemedium
 * @since 2025-04-08
 */
public class EntityTargetList<T extends Entity> implements Iterable<T> {

    private final List<T> entities;
    private final List<Predicate<T>> filters;

    /**
     * Constructs a new EntityTargetList with thread-safe implementation
     */
    public EntityTargetList() {
        this.entities = new CopyOnWriteArrayList<>();
        this.filters = new CopyOnWriteArrayList<>();
    }

    /**
     * Constructs a new EntityTargetList with initial entities
     *
     * @param initialEntities Initial collection of entities to track
     */
    public EntityTargetList(List<T> initialEntities) {
        this.entities = new CopyOnWriteArrayList<>(initialEntities);
        this.filters = new CopyOnWriteArrayList<>();
    }

    /**
     * Adds an entity to the tracking list
     *
     * @param entity The entity to track
     * @return True if the entity was added successfully
     */
    public boolean add(T entity) {
        if (entity == null || entity.isRemoved()) {
            return false;
        }

        if (entities.contains(entity)) {
            return false;
        }

        return entities.add(entity);
    }

    /**
     * Removes an entity from the tracking list
     *
     * @param entity The entity to remove
     * @return True if the entity was removed successfully
     */
    public boolean remove(T entity) {
        return entities.remove(entity);
    }

    /**
     * Removes all entities matching the predicate
     *
     * @param filter Predicate to test entities for removal
     * @return Number of entities removed
     */
    public int removeIf(Predicate<T> filter) {
        int sizeBefore = entities.size();
        entities.removeIf(filter);
        return sizeBefore - entities.size();
    }

    /**
     * Adds a filter to apply when getting filtered entities
     *
     * @param filter The filter predicate to add
     */
    public void addFilter(Predicate<T> filter) {
        filters.add(filter);
    }

    /**
     * Clears all filters
     */
    public void clearFilters() {
        filters.clear();
    }

    /**
     * Gets a list of entities that pass all filters
     *
     * @return Filtered list of entities
     */
    public List<T> getFiltered() {
        List<T> result = new ArrayList<>(entities);

        for (Predicate<T> filter : filters) {
            result = result.stream()
                    .filter(filter)
                    .collect(Collectors.toList());
        }

        return result;
    }

    /**
     * Gets a list of entities sorted by the provided comparator
     *
     * @param comparator The comparator to sort entities by
     * @return Sorted list of entities
     */
    public List<T> getSorted(Comparator<T> comparator) {
        return entities.stream()
                .sorted(comparator)
                .collect(Collectors.toList());
    }

    /**
     * Gets a list of entities that pass all filters and are sorted
     *
     * @param comparator The comparator to sort entities by
     * @return Filtered and sorted list of entities
     */
    public List<T> getFilteredAndSorted(Comparator<T> comparator) {
        return getFiltered().stream()
                .sorted(comparator)
                .collect(Collectors.toList());
    }

    /**
     * Gets the closest entity to the specified entity
     *
     * @param reference Entity to compare distances against
     * @return Closest entity or null if none found
     */
    public T getClosest(Entity reference) {
        if (entities.isEmpty() || reference == null) {
            return null;
        }

        T closest = null;
        double closestDistance = Double.MAX_VALUE;

        for (T entity : entities) {
            if (entity.equals(reference)) {
                continue;
            }

            double distance = entity.squaredDistanceTo(reference);
            if (distance < closestDistance) {
                closestDistance = distance;
                closest = entity;
            }
        }

        return closest;
    }

    /**
     * Gets the closest entity that passes all filters
     *
     * @param reference Entity to compare distances against
     * @return Closest filtered entity or null if none found
     */
    public T getClosestFiltered(Entity reference) {
        List<T> filtered = getFiltered();
        if (filtered.isEmpty() || reference == null) {
            return null;
        }

        T closest = null;
        double closestDistance = Double.MAX_VALUE;

        for (T entity : filtered) {
            if (entity.equals(reference)) {
                continue;
            }

            double distance = entity.squaredDistanceTo(reference);
            if (distance < closestDistance) {
                closestDistance = distance;
                closest = entity;
            }
        }

        return closest;
    }

    /**
     * Checks if the list contains the entity
     *
     * @param entity Entity to check for
     * @return True if the entity is in the list
     */
    public boolean contains(T entity) {
        return entities.contains(entity);
    }

    /**
     * Gets the size of the entity list
     *
     * @return Number of tracked entities
     */
    public int size() {
        return entities.size();
    }

    /**
     * Checks if the list is empty
     *
     * @return True if no entities are being tracked
     */
    public boolean isEmpty() {
        return entities.isEmpty();
    }

    /**
     * Clears all tracked entities
     */
    public void clear() {
        entities.clear();
    }

    /**
     * Updates the list by removing dead or invalid entities
     *
     * @return Number of entities removed during cleanup
     */
    public int cleanup() {
        return removeIf(entity -> entity == null || entity.isRemoved());
    }

    /**
     * Returns an iterator over the entities in this list
     *
     * @return Iterator of entities
     */
    @Override
    public Iterator<T> iterator() {
        return entities.iterator();
    }
}
