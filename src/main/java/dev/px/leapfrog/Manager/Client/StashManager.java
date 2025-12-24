package dev.px.leapfrog.Manager. Client;

import dev.px.leapfrog.Util. Constructors.Stash;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.Collection;
import java.util. Comparator;
import java.util.function.Supplier;
import java.util.stream. Collectors;

/**
 * Manager responsible for registering and accessing stash locations
 * Provides lookup and filtering utilities for stash metadata
 */
public class StashManager extends ArrayList<Stash> {

    public StashManager() {
        // intentionally empty
        // stashes are typically loaded from disk or discovered at runtime
    }

    /**
     * Registers a stash
     *
     * @param stash The stash to register
     */
    public void register(Stash stash) {
        if (stash == null) {
            throw new IllegalArgumentException("Stash cannot be null.");
        }

        if (this.stream().anyMatch(s -> s.getPos().equals(stash.getPos())
                && s.getDimension().equals(stash.getDimension()))) {
            throw new IllegalArgumentException("Stash already registered at this location.");
        }

        this.add(stash);
    }

    /**
     * Gets all stashes
     *
     * @return Collection of stashes
     */
    public Collection<Stash> getAllStashes() {
        return this;
    }

    /**
     * Gets all stashes with a specific tag
     *
     * @param tag The stash tag
     * @return List of matching stashes
     */
    public ArrayList<Stash> getStashesByTag(String tag) {
        return this.stream()
                .filter(stash -> stash.getTag().equalsIgnoreCase(tag))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    /**
     * Gets all stashes with a tag from a supplier
     *
     * @param tag Supplier of tag
     * @return List of matching stashes
     */
    public ArrayList<Stash> getStashesByTag(Supplier<String> tag) {
        return getStashesByTag(tag. get());
    }

    /**
     * Gets all stashes on a specific server
     *
     * @param serverIp The server IP
     * @return List of matching stashes
     */
    public ArrayList<Stash> getStashesByServer(String serverIp) {
        return this.stream()
                .filter(stash -> stash.getServerIp().equalsIgnoreCase(serverIp))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    /**
     * Gets all burned (compromised) stashes
     *
     * @return List of burned stashes
     */
    public ArrayList<Stash> getBurnedStashes() {
        return this.stream()
                .filter(Stash::isBurned)
                .collect(Collectors. toCollection(ArrayList::new));
    }

    /**
     * Gets all safe (non-burned) stashes
     *
     * @return List of safe stashes
     */
    public ArrayList<Stash> getSafeStashes() {
        return this. stream()
                .filter(stash -> !stash.isBurned())
                .collect(Collectors.toCollection(ArrayList:: new));
    }

    /**
     * Gets the nearest stash to a given position
     *
     * @param position The position to compare from
     * @return Nearest stash or null
     */
    public Stash getNearestStash(BlockPos position) {
        return this.stream()
                .min(Comparator.comparingDouble(
                        stash -> distanceSq(position, stash)))
                .orElse(null);
    }

    /**
     * Gets all stashes sorted by distance from a position
     *
     * @param position The reference position
     * @return Sorted stash list
     */
    public ArrayList<Stash> getStashesSortedByDistance(BlockPos position) {
        return this.stream()
                .sorted(Comparator.comparingDouble(
                        stash -> distanceSq(position, stash)))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    /**
     * Removes a stash
     *
     * @param stash The stash to remove
     */
    public void unregister(Stash stash) {
        this.remove(stash);
    }

    /**
     * Clears all registered stashes
     */
    public void clearAll() {
        this.clear();
    }

    /**
     * Internal distance helper
     */
    private double distanceSq(BlockPos from, Stash stash) {
        return stash. getPos().getSquaredDistance(
                from.getX(),
                from.getY(),
                from.getZ()
        );
    }

    /**
     * Gets the number of registered stashes
     *
     * @return stash count
     */
    @Override
    public int size() {
        return super.size();
    }

}