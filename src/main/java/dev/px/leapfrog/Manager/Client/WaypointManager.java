package dev.px.leapfrog.Manager.Client;

import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Math.Waypoints.Waypoint;
import net.minecraft.util.math.Vec3d;
import dev.px.leapfrog.Leapfrog;

import java.util.ArrayList;
import java.util.Collection;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * Manager responsible for registering and accessing waypoints
 */
public class WaypointManager extends ArrayList<Waypoint> implements Global {

    public WaypointManager() {

    }

    /**
     * Registers a waypoint to the manager
     * @param waypoint The waypoint to register
     */
    public void register(Waypoint waypoint) {
        if (waypoint == null) {
            throw new IllegalArgumentException("Waypoint cannot be null.");
        }

        if (this.stream().anyMatch(w -> w.getName().equalsIgnoreCase(waypoint.getName()))) {
            throw new IllegalArgumentException("Waypoint already registered: " + waypoint.getName());
        }

        this.add(waypoint);
        Leapfrog.LOGGER.info("Registered waypoint: " + waypoint.getName() + " at " + waypoint.getPosition());
    }

    /**
     * Creates and registers a waypoint with name and position
     * @param name The name of the waypoint
     * @param position The position of the waypoint
     */
    public void register(String name, Vec3d position) {
        register(new Waypoint(name, position));
    }

    /**
     * Creates and registers a waypoint with name, position, and dimension
     * @param name The name of the waypoint
     * @param position The position of the waypoint
     * @param dimension The dimension of the waypoint
     */
    public void register(String name, Vec3d position, int dimension) {
        register(new Waypoint(name, position, dimension));
    }

    /**
     * Creates and registers a waypoint with coordinates
     * @param name The name of the waypoint
     * @param x The x coordinate
     * @param y The y coordinate
     * @param z The z coordinate
     */
    public void register(String name, double x, double y, double z) {
        register(new Waypoint(name, new Vec3d(x, y, z)));
    }

    /**
     * Creates and registers a waypoint with coordinates and dimension
     * @param name The name of the waypoint
     * @param x The x coordinate
     * @param y The y coordinate
     * @param z The z coordinate
     * @param dimension The dimension
     */
    public void register(String name, double x, double y, double z, int dimension) {
        register(new Waypoint(name, new Vec3d(x, y, z), dimension));
    }

    /**
     * Gets a waypoint by name using supplier pattern
     * @param name The supplier for the waypoint name
     * @return Waypoint or null if not found
     */
    public Waypoint getWaypointByName(Supplier<String> name) {
        return this.stream()
                .filter(waypoint -> waypoint.getName().equalsIgnoreCase(name.get()))
                .findFirst()
                .orElse(null);
    }

    /**
     * Gets a waypoint by name
     * @param name The waypoint name
     * @return Waypoint or null if not found
     */
    public Waypoint getWaypointByName(String name) {
        return this.stream()
                .filter(waypoint -> waypoint.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    /**
     * Gets all waypoints in a specific dimension
     * @param dimension The dimension to filter by
     * @return A list of waypoints in the specified dimension
     */
    public ArrayList<Waypoint> getWaypointsByDimension(int dimension) {
        return this.stream()
                .filter(waypoint -> waypoint.getDimension() == dimension)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    /**
     * Gets all waypoints in a specific dimension using supplier pattern
     * @param dimension The supplier for the dimension to filter by
     * @return A list of waypoints in the specified dimension
     */
    public ArrayList<Waypoint> getWaypointsByDimension(Supplier<Integer> dimension) {
        return this.stream()
                .filter(waypoint -> waypoint.getDimension() == dimension.get())
                .collect(Collectors.toCollection(ArrayList::new));
    }

    /**
     * Gets waypoints within a certain distance from a position
     * @param position The center position
     * @param maxDistance The maximum distance
     * @return A list of waypoints within the specified distance
     */
    public ArrayList<Waypoint> getWaypointsWithinDistance(Vec3d position, double maxDistance) {
        return this.stream()
                .filter(waypoint -> waypoint.getPosition().distanceTo(position) <= maxDistance)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    /**
     * Gets waypoints within a certain distance from a position using supplier pattern
     * @param position The supplier for the center position
     * @param maxDistance The supplier for the maximum distance
     * @return A list of waypoints within the specified distance
     */
    public ArrayList<Waypoint> getWaypointsWithinDistance(Supplier<Vec3d> position, Supplier<Double> maxDistance) {
        return this.stream()
                .filter(waypoint -> waypoint.getPosition().distanceTo(position.get()) <= maxDistance.get())
                .collect(Collectors.toCollection(ArrayList::new));
    }

    /**
     * Gets the closest waypoint to a position
     * @param position The position to find the closest waypoint to
     * @return The closest waypoint or null if none exist
     */
    public Waypoint getClosestWaypoint(Vec3d position) {
        return this.stream()
                .min((w1, w2) -> Double.compare(
                        w1.getPosition().distanceTo(position),
                        w2.getPosition().distanceTo(position)
                ))
                .orElse(null);
    }

    /**
     * Gets the closest waypoint to a position using supplier pattern
     * @param position The supplier for the position to find the closest waypoint to
     * @return The closest waypoint or null if none exist
     */
    public Waypoint getClosestWaypoint(Supplier<Vec3d> position) {
        Vec3d pos = position.get();
        return this.stream()
                .min((w1, w2) -> Double.compare(
                        w1.getPosition().distanceTo(pos),
                        w2.getPosition().distanceTo(pos)
                ))
                .orElse(null);
    }

    /**
     * Removes a waypoint by name
     * @param name The name of the waypoint to remove
     * @return True if the waypoint was removed, false if not found
     */
    public boolean removeWaypoint(String name) {
        Waypoint waypoint = getWaypointByName(name);
        if (waypoint != null) {
            this.remove(waypoint);
            Leapfrog.LOGGER.info("Removed waypoint: " + name);
            return true;
        }
        return false;
    }

    /**
     * Removes a waypoint by name using supplier pattern
     * @param name The supplier for the name of the waypoint to remove
     * @return True if the waypoint was removed, false if not found
     */
    public boolean removeWaypoint(Supplier<String> name) {
        return removeWaypoint(name.get());
    }

    /**
     * Checks if a waypoint exists by name
     * @param name The name to check
     * @return True if the waypoint exists, false otherwise
     */
    public boolean hasWaypoint(String name) {
        return getWaypointByName(name) != null;
    }

    /**
     * Checks if a waypoint exists by name using supplier pattern
     * @param name The supplier for the name to check
     * @return True if the waypoint exists, false otherwise
     */
    public boolean hasWaypoint(Supplier<String> name) {
        return hasWaypoint(name.get());
    }

    /**
     * Gets all registered waypoints
     * @return Collection of all waypoints
     */
    public Collection<Waypoint> getAllWaypoints() {
        return this;
    }

    /**
     * Clears all waypoints
     */
    public void clearWaypoints() {
        this.clear();
        Leapfrog.LOGGER.info("Cleared all waypoints");
    }

    /**
     * Gets waypoints sorted by distance from a position
     * @param position The position to sort from
     * @return A list of waypoints sorted by distance (closest first)
     */
    public ArrayList<Waypoint> getWaypointsSortedByDistance(Vec3d position) {
        return this.stream()
                .sorted((w1, w2) -> Double.compare(
                        w1.getPosition().distanceTo(position),
                        w2.getPosition().distanceTo(position)
                ))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    /**
     * Gets waypoints sorted by distance from a position using supplier pattern
     * @param position The supplier for the position to sort from
     * @return A list of waypoints sorted by distance (closest first)
     */
    public ArrayList<Waypoint> getWaypointsSortedByDistance(Supplier<Vec3d> position) {
        return getWaypointsSortedByDistance(position.get());
    }

}