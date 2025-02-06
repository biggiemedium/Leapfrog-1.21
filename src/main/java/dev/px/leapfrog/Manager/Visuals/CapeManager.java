package dev.px.leapfrog.Manager.Visuals;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.Entity.CapeUser;
import dev.px.leapfrog.Util.Release.Release;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class CapeManager extends ArrayList<CapeUser> {

    public CapeManager() {
        addCapeUser("PX__", CapeUser.CapeStatus.Developer);
        addCapeUser("Rhythem", CapeUser.CapeStatus.Developer);
    }

    /**
     * Adds a new CapeUser to the list.
     * If a user with the same name already exists, updates their status.
     *
     * @param name   The name of the user.
     * @param status The status of the user.
     */
    public void addCapeUser(String name, CapeUser.CapeStatus status) {
        CapeUser existingUser = findCapeUser(name);
        if (existingUser != null) {
            existingUser.setStatus(status); // Update status if user already exists
        } else {
            this.add(new CapeUser(name, status));
        }
    }

    /**
     * Removes a CapeUser by name.
     *
     * @param name The name of the user to remove.
     * @return True if the user was removed, false otherwise.
     */
    public boolean removeCapeUser(String name) {
        return this.removeIf(user -> user.getName().equalsIgnoreCase(name));
    }

    /**
     * Finds a CapeUser by name.
     *
     * @param name The name of the user to find.
     * @return The CapeUser if found, null otherwise.
     */
    public CapeUser findCapeUser(String name) {
        return this.stream()
                .filter(user -> user.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    /**
     * Retrieves all users with the specified CapeStatus.
     *
     * @param status The CapeStatus to filter by.
     * @return A list of users with the specified status.
     */
    public List<CapeUser> getUsersByStatus(CapeUser.CapeStatus status) {
        return this.stream()
                .filter(user -> user.getStatus() == status)
                .collect(Collectors.toList());
    }

    /**
     * Checks if a user exists in the manager by name.
     *
     * @param name The name of the user.
     * @return True if the user exists, false otherwise.
     */
    public boolean userExists(String name) {
        return this.stream().anyMatch(user -> user.getName().equalsIgnoreCase(name));
    }

    public ArrayList<CapeUser> getCapes() {
        return this;
    }
}
