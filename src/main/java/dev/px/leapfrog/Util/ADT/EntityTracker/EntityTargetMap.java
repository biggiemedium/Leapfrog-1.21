package dev.px.leapfrog.Util.ADT.EntityTracker;

import net.minecraft.entity.Entity;

import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiPredicate;
import java.util.function.Function;

/**
 * A thread-safe map implementation for tracking entities with associated values.
 * Useful for storing entity-related data such as damage values, timing information,
 * or any other entity-specific metrics.
 *
 * @param <K> The type of entity key, must extend Entity
 * @param <V> The type of value to associate with each entity
 * @author biggiemedium
 * @since 2025-04-08
 */
public class EntityTargetMap<K extends Entity, V> {

    private final Map<K, V> entityMap;

    /**
     * Constructs a new EntityTargetMap with thread-safe implementation
     */
    public EntityTargetMap() {
        this.entityMap = new ConcurrentHashMap<>();
    }

    /**
     * Associates a value with an entity in the map
     *
     * @param entity The entity to use as a key
     * @param value The value to associate with the entity
     * @return The previous value associated with the entity, or null if none
     */
    public V put(K entity, V value) {
        if (entity == null || entity.isRemoved()) {
            return null;
        }
        return entityMap.put(entity, value);
    }

    /**
     * Gets the value associated with an entity
     *
     * @param entity The entity key
     * @return The value associated with the entity, or null if not found
     */
    public V get(K entity) {
        return entityMap.get(entity);
    }

    /**
     * Gets the value associated with an entity or a default value if not found
     *
     * @param entity The entity key
     * @param defaultValue Value to return if entity not found
     * @return The value associated with the entity, or defaultValue if not found
     */
    public V getOrDefault(K entity, V defaultValue) {
        return entityMap.getOrDefault(entity, defaultValue);
    }

    /**
     * Removes an entity and its associated value from the map
     *
     * @param entity The entity to remove
     * @return The value that was associated with the entity, or null if none
     */
    public V remove(K entity) {
        return entityMap.remove(entity);
    }

    /**
     * Checks if the map contains an entity
     *
     * @param entity The entity to check for
     * @return True if the entity is in the map
     */
    public boolean containsEntity(K entity) {
        return entityMap.containsKey(entity);
    }

    /**
     * Checks if the map contains a specific value
     *
     * @param value The value to check for
     * @return True if the value is associated with any entity in the map
     */
    public boolean containsValue(V value) {
        return entityMap.containsValue(value);
    }

    /**
     * Gets a set of all entities in the map
     *
     * @return Set of entity keys
     */
    public Set<K> getEntities() {
        return entityMap.keySet();
    }

    /**
     * Gets a collection of all values in the map
     *
     * @return Collection of values
     */
    public Collection<V> getValues() {
        return entityMap.values();
    }

    /**
     * Gets the number of entity-value mappings in the map
     *
     * @return Size of the map
     */
    public int size() {
        return entityMap.size();
    }

    /**
     * Checks if the map is empty
     *
     * @return True if the map contains no entity-value mappings
     */
    public boolean isEmpty() {
        return entityMap.isEmpty();
    }

    /**
     * Clears all entity-value mappings from the map
     */
    public void clear() {
        entityMap.clear();
    }

    /**
     * Updates a value if the entity already exists in the map
     *
     * @param entity The entity key to update
     * @param updater Function to transform the current value
     * @return The updated value, or null if the entity wasn't in the map
     */
    public V updateIfPresent(K entity, Function<V, V> updater) {
        if (!containsEntity(entity)) {
            return null;
        }
        V currentValue = get(entity);
        V newValue = updater.apply(currentValue);
        put(entity, newValue);
        return newValue;
    }

    /**
     * Computes a value for an entity if it's not already present
     *
     * @param entity The entity key
     * @param mappingFunction Function to compute a value
     * @return The existing or computed value
     */
    public V computeIfAbsent(K entity, Function<K, V> mappingFunction) {
        return entityMap.computeIfAbsent(entity, mappingFunction);
    }

    /**
     * Removes all dead or invalid entities from the map
     *
     * @return Number of entities removed
     */
    public int cleanup() {
        int sizeBefore = size();
        entityMap.keySet().removeIf(entity -> entity == null || entity.isRemoved());
        return sizeBefore - size();
    }

    /**
     * Removes all entity-value mappings that satisfy the given predicate
     *
     * @param filter Predicate to test entity-value pairs for removal
     * @return Number of mappings removed
     */
    public int removeIf(BiPredicate<K, V> filter) {
        int sizeBefore = size();
        entityMap.entrySet().removeIf(entry -> filter.test(entry.getKey(), entry.getValue()));
        return sizeBefore - size();
    }

    /**
     * Filters the map based on a predicate and returns a new map
     *
     * @param filter Predicate to test entity-value pairs
     * @return A new EntityTargetMap containing only the filtered elements
     */
    public EntityTargetMap<K, V> filtered(BiPredicate<K, V> filter) {
        EntityTargetMap<K, V> result = new EntityTargetMap<>();

        entityMap.entrySet().stream()
                .filter(entry -> filter.test(entry.getKey(), entry.getValue()))
                .forEach(entry -> result.put(entry.getKey(), entry.getValue()));

        return result;
    }

    /**
     * Creates a new map with transformed values
     *
     * @param <R> The new value type
     * @param transformer Function to transform values
     * @return A new EntityTargetMap with transformed values
     */
    public <R> EntityTargetMap<K, R> mapValues(Function<V, R> transformer) {
        EntityTargetMap<K, R> result = new EntityTargetMap<>();

        entityMap.forEach((entity, value) ->
                result.put(entity, transformer.apply(value))
        );

        return result;
    }
}
