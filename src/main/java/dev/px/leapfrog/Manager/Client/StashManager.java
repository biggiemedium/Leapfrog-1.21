package dev.px.leapfrog.Manager.Client;

import dev.px.leapfrog.Util.Math.Waypoints.SecurityLevel;
import dev.px.leapfrog.Util.Math.Waypoints.Stash;
import dev.px.leapfrog.Util.Math.Waypoints.StashStatus;
import dev.px.leapfrog.Util.Math.Waypoints.StashType;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Vec3d;
import dev.px.leapfrog.Leapfrog;

import java.util.*;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * Manager responsible for registering and accessing stashes
 * Extends WaypointManager to provide stash-specific functionality
 */
public class StashManager extends WaypointManager {

    private final ArrayList<Stash> stashes = new ArrayList<>();

    public StashManager() {
        super();
    }

    /**
     * Registers a stash to the manager
     * @param stash The stash to register
     */
    public void register(Stash stash) {
        if (stash == null) {
            throw new IllegalArgumentException("Stash cannot be null.");
        }

        if (this.stashes.stream().anyMatch(s -> s.getName().equalsIgnoreCase(stash.getName()))) {
            throw new IllegalArgumentException("Stash already registered: " + stash.getName());
        }

        this.stashes.add(stash);
        super.register(stash); // Also register as waypoint
        Leapfrog.LOGGER.info("Registered stash: " + stash.getName() + " (" + stash.getType() + ") at " + stash.getPosition());
    }

    /**
     * Creates and registers a stash with name, position, and type
     * @param name The name of the stash
     * @param position The position of the stash
     * @param type The type of stash
     */
    public void register(String name, Vec3d position, StashType type) {
        register(new Stash(name, position, type));
    }

    /**
     * Creates and registers a stash with name, position, type, and dimension
     * @param name The name of the stash
     * @param position The position of the stash
     * @param type The type of stash
     * @param dimension The dimension of the stash
     */
    public void register(String name, Vec3d position, StashType type, int dimension) {
        register(new Stash(name, position, type, dimension));
    }

    /**
     * Creates and registers a stash with coordinates and type
     * @param name The name of the stash
     * @param x The x coordinate
     * @param y The y coordinate
     * @param z The z coordinate
     * @param type The type of stash
     */
    public void register(String name, double x, double y, double z, StashType type) {
        register(new Stash(name, new Vec3d(x, y, z), type));
    }

    /**
     * Gets a stash by name using supplier pattern
     * @param name The supplier for the stash name
     * @return Stash or null if not found
     */
    public Stash getStashByName(Supplier<String> name) {
        return this.stashes.stream()
                .filter(stash -> stash.getName().equalsIgnoreCase(name.get()))
                .findFirst()
                .orElse(null);
    }

    /**
     * Gets a stash by name
     * @param name The stash name
     * @return Stash or null if not found
     */
    public Stash getStashByName(String name) {
        return this.stashes.stream()
                .filter(stash -> stash.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    /**
     * Gets all stashes of a specific type
     * @param type The type of stash to filter by
     * @return A list of stashes matching the specified type
     */
    public ArrayList<Stash> getStashesByType(StashType type) {
        return this.stashes.stream()
                .filter(stash -> stash.getType() == type)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    /**
     * Gets all stashes of a specific type using supplier pattern
     * @param type The supplier for the stash type to filter by
     * @return A list of stashes matching the specified type
     */
    public ArrayList<Stash> getStashesByType(Supplier<StashType> type) {
        return this.stashes.stream()
                .filter(stash -> stash.getType() == type.get())
                .collect(Collectors.toCollection(ArrayList::new));
    }

    /**
     * Gets all stashes with a specific security level
     * @param securityLevel The security level to filter by
     * @return A list of stashes with the specified security level
     */
    public ArrayList<Stash> getStashesBySecurityLevel(SecurityLevel securityLevel) {
        return this.stashes.stream()
                .filter(stash -> stash.getSecurityLevel() == securityLevel)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    /**
     * Gets all stashes with a specific status
     * @param status The status to filter by
     * @return A list of stashes with the specified status
     */
    public ArrayList<Stash> getStashesByStatus(StashStatus status) {
        return this.stashes.stream()
                .filter(stash -> stash.getStatus() == status)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    /**
     * Gets stashes that contain a specific item
     * @param itemName The name of the item to search for
     * @return A list of stashes containing the item
     */
    public ArrayList<Stash> getStashesContainingItem(String itemName) {
        return this.stashes.stream()
                .filter(stash -> stash.hasItem(itemName))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    /**
     * Gets stashes that contain a specific item using supplier pattern
     * @param itemName The supplier for the item name to search for
     * @return A list of stashes containing the item
     */
    public ArrayList<Stash> getStashesContainingItem(Supplier<String> itemName) {
        return getStashesContainingItem(itemName.get());
    }

    /**
     * Gets all active stashes (not compromised or raided)
     * @return A list of active stashes
     */
    public ArrayList<Stash> getActiveStashes() {
        return this.stashes.stream()
                .filter(stash -> stash.getStatus() == StashStatus.ACTIVE)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    /**
     * Gets all compromised stashes
     * @return A list of compromised stashes
     */
    public ArrayList<Stash> getCompromisedStashes() {
        return this.stashes.stream()
                .filter(stash -> stash.getStatus() == StashStatus.COMPROMISED || stash.getStatus() == StashStatus.RAIDED)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    /**
     * Removes a stash by name
     * @param name The name of the stash to remove
     * @return True if the stash was removed, false if not found
     */
    public boolean removeStash(String name) {
        Stash stash = getStashByName(name);
        if (stash != null) {
            this.stashes.remove(stash);
            super.removeWaypoint(name); // Also remove from waypoints
            Leapfrog.LOGGER.info("Removed stash: " + name);
            return true;
        }
        return false;
    }

    /**
     * Removes a stash by name using supplier pattern
     * @param name The supplier for the name of the stash to remove
     * @return True if the stash was removed, false if not found
     */
    public boolean removeStash(Supplier<String> name) {
        return removeStash(name.get());
    }

    /**
     * Marks a stash as compromised
     * @param name The name of the stash
     * @return True if the stash was found and marked, false otherwise
     */
    public boolean markStashCompromised(String name) {
        Stash stash = getStashByName(name);
        if (stash != null) {
            stash.setStatus(StashStatus.COMPROMISED);
            Leapfrog.LOGGER.warn("Marked stash as compromised: " + name);
            return true;
        }
        return false;
    }

    /**
     * Marks a stash as raided
     * @param name The name of the stash
     * @return True if the stash was found and marked, false otherwise
     */
    public boolean markStashRaided(String name) {
        Stash stash = getStashByName(name);
        if (stash != null) {
            stash.setStatus(StashStatus.RAIDED);
            Leapfrog.LOGGER.warn("Marked stash as raided: " + name);
            return true;
        }
        return false;
    }

    /**
     * Gets all registered stashes
     * @return Collection of all stashes
     */
    public Collection<Stash> getAllStashes() {
        return this.stashes;
    }

    /**
     * Gets the number of stashes
     * @return The stash count
     */
    public int getStashCount() {
        return this.stashes.size();
    }

    /**
     * Clears all stashes
     */
    public void clearStashes() {
        this.stashes.clear();
        super.clearWaypoints(); // Also clear waypoints
        Leapfrog.LOGGER.info("Cleared all stashes");
    }
}