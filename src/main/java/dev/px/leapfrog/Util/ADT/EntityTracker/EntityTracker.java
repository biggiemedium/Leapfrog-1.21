package dev.px.leapfrog.Util.ADT.EntityTracker;

import net.minecraft.entity.Entity;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public abstract class EntityTracker<T extends Entity> {

    protected final List<T> trackedEntities = new ArrayList<>();
    protected Predicate<T> filter;
    protected double range;

    public EntityTracker(Predicate<T> filter, double range) {
        this.filter = filter;
        this.range = range;
    }

    public EntityTracker() {
        this(entity -> true, 10.0);
    }

    public abstract void update();

    public List<T> getTrackedEntities() {
        return trackedEntities;
    }

    public void setFilter(Predicate<T> filter) {
        this.filter = filter;
    }

    public Predicate<T> getFilter() {
        return filter;
    }

    public void setRange(double range) {
        this.range = range;
    }

    public double getRange() {
        return range;
    }

    public T getClosest(Entity reference) {
        if (trackedEntities.isEmpty()) return null;

        T closest = null;
        double closestDist = Double.MAX_VALUE;

        for (T entity : trackedEntities) {
            double dist = reference.distanceTo(entity);
            if (dist < closestDist) {
                closestDist = dist;
                closest = entity;
            }
        }

        return closest;
    }

}
