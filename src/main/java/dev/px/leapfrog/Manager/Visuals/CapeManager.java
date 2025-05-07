package dev.px.leapfrog.Manager.Visuals;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.Game.Entity.CapeUser;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Release.Development;
import dev.px.leapfrog.Util.Release.Release;

import java.util.ArrayList;
import java.util.Collection;
import java.util.UUID;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * Manager for handling cape assignments and lookups
 * Provides efficient methods to find and manage player capes
 */
public class CapeManager extends ArrayList<CapeUser> implements Global {

    /**
     * Initializes the cape manager with default developer capes
     */
    public CapeManager() {
        addCapeUser(UUID.fromString("4c60d627-586b-40e2-97d3-6afa8c581bc3"), "PX__", CapeUser.CapeStatus.Developer);
        addCapeUser(UUID.fromString("436b876a-4a67-4343-880c-c22686845599"), "Rhythem", CapeUser.CapeStatus.Developer);


    }

    /**
     * Adds a cape user with UUID and name
     *
     * @param uuid UUID of the player
     * @param name Name of the player
     * @param status Cape status to assign
     */
    public void addCapeUser(UUID uuid, String name, CapeUser.CapeStatus status) {
        if (uuid == null || name == null || status == null) {
            throw new IllegalArgumentException("Cape parameters cannot be null");
        }

        CapeUser existingUser = findCapeUserByUuid(uuid);
        if (existingUser != null) {
            existingUser.setStatus(status);
            existingUser.setName(name);
        } else {
            CapeUser capeUser = new CapeUser(uuid, name, status);

            if (Leapfrog.RELEASE.isRelease() && capeUser.getClass().isAnnotationPresent(Development.class)) {
                Leapfrog.LOGGER.info("Skipping development cape: " + name);
                return;
            }

            this.add(capeUser);
            Leapfrog.LOGGER.info("Registered cape for: " + name);
        }
    }

    /**
     * Legacy method to add a cape user by name only
     *
     * @param name Name of the player
     * @param status Cape status to assign
     */
    public void addCapeUser(String name, CapeUser.CapeStatus status) {
        CapeUser existingUser = findCapeUser(name);
        if (existingUser != null) {
            existingUser.setStatus(status);
        } else {
            this.add(new CapeUser(name, status));
            Leapfrog.LOGGER.info("Registered legacy cape for: " + name);
        }
    }

    /**
     * Finds a CapeUser by UUID
     *
     * @param uuid UUID to search for
     * @return CapeUser if found, null otherwise
     */
    public CapeUser findCapeUserByUuid(UUID uuid) {
        if (uuid == null) return null;
        return this.stream()
                .filter(user -> user.getUuid() != null && user.getUuid().equals(uuid))
                .findFirst()
                .orElse(null);
    }

    /**
     * Finds a CapeUser by UUID from a supplier
     *
     * @param uuid Supplier for the UUID to search
     * @return CapeUser if found, null otherwise
     */
    public CapeUser findCapeUserByUuid(Supplier<UUID> uuid) {
        if (uuid.get() == null) return null;
        return this.stream()
                .filter(user -> user.getUuid() != null && user.getUuid().equals(uuid.get()))
                .findFirst()
                .orElse(null);
    }

    /**
     * Finds a CapeUser by name
     *
     * @param name Name to search for
     * @return CapeUser if found, null otherwise
     */
    public CapeUser findCapeUser(String name) {
        if (name == null) return null;
        return this.stream()
                .filter(user -> user.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    /**
     * Finds a CapeUser by name from a supplier
     *
     * @param name Supplier for the name to search
     * @return CapeUser if found, null otherwise
     */
    public CapeUser findCapeUser(Supplier<String> name) {
        if (name.get() == null) return null;
        return this.stream()
                .filter(user -> user.getName().equalsIgnoreCase(name.get()))
                .findFirst()
                .orElse(null);
    }

    /**
     * Removes a CapeUser by UUID
     *
     * @param uuid UUID of the user to remove
     * @return True if user was removed, false otherwise
     */
    public boolean removeCapeUser(UUID uuid) {
        return this.removeIf(user -> user.getUuid() != null && user.getUuid().equals(uuid));
    }

    /**
     * Removes a CapeUser by name
     *
     * @param name Name of the user to remove
     * @return True if user was removed, false otherwise
     */
    public boolean removeCapeUser(String name) {
        return this.removeIf(user -> user.getName().equalsIgnoreCase(name));
    }

    /**
     * Gets all cape users with a specific status
     *
     * @param status Status to filter by
     * @return List of matching cape users
     */
    public ArrayList<CapeUser> getUsersByStatus(CapeUser.CapeStatus status) {
        return this.stream()
                .filter(user -> user.getStatus() == status)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    /**
     * Gets all cape users with a specific status from a supplier
     *
     * @param status Supplier for the status to filter by
     * @return List of matching cape users
     */
    public ArrayList<CapeUser> getUsersByStatus(Supplier<CapeUser.CapeStatus> status) {
        return this.stream()
                .filter(user -> user.getStatus() == status.get())
                .collect(Collectors.toCollection(ArrayList::new));
    }

    /**
     * Checks if a user has a cape by UUID
     *
     * @param uuid UUID to check
     * @return True if user has a cape, false otherwise
     */
    public boolean userExistsByUuid(UUID uuid) {
        return uuid != null && this.stream()
                .anyMatch(user -> user.getUuid() != null && user.getUuid().equals(uuid));
    }

    /**
     * Checks if a user has a cape by name
     *
     * @param name Name to check
     * @return True if user has a cape, false otherwise
     */
    public boolean userExists(String name) {
        return name != null && this.stream()
                .anyMatch(user -> user.getName().equalsIgnoreCase(name));
    }

    /**
     * Gets all cape users
     *
     * @return Collection of all cape users
     */
    public Collection<CapeUser> getCapes() {
        return this;
    }
}