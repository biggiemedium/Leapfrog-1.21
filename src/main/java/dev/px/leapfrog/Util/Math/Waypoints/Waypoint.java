package dev.px.leapfrog.Util.Math.Waypoints;

import net.minecraft.util.math.Vec3d;

/**
 * class representing a waypoint
 */
public class Waypoint {

    private String name;
    private Vec3d position;
    private int dimension;
    private String description;
    private boolean enabled;

    public Waypoint(String name, Vec3d position) {
        this(name, position, 0);
    }

    public Waypoint(String name, Vec3d position, int dimension) {
        this(name, position, dimension, "");
    }

    public Waypoint(String name, Vec3d position, int dimension, String description) {
        this.name = name;
        this.position = position;
        this.dimension = dimension;
        this.description = description;
        this.enabled = true;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Vec3d getPosition() {
        return position;
    }

    public void setPosition(Vec3d position) {
        this.position = position;
    }

    public int getDimension() {
        return dimension;
    }

    public void setDimension(int dimension) {
        this.dimension = dimension;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public double getDistanceTo(Vec3d position) {
        return this.position.distanceTo(position);
    }

    @Override
    public String toString() {
        return String.format("Waypoint{name='%s', position=%s, dimension=%d}",
                name, position, dimension);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Waypoint waypoint = (Waypoint) obj;
        return name.equals(waypoint.name);
    }

    @Override
    public int hashCode() {
        return name.hashCode();
    }
}
