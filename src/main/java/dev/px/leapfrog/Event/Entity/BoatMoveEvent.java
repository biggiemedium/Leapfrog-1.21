package dev.px.leapfrog.Event.Entity;

import dev.px.leapfrog.Event.Event;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.util.math.Vec3d;

/**
 * Fired when a boat's movement is being updated.
 *
 * This event allows you to control boat velocity including gravity effects.
 * When cancelled, vanilla boat physics are skipped entirely.
 *
 * Posted from {@link dev.px.leapfrog.mixin.Entity.MixinBoatEntity}
 */
public class BoatMoveEvent extends Event {

    private final BoatEntity boat;
    private Vec3d velocity;
    private double gravity;
    private float velocityDecay;

    public BoatMoveEvent(BoatEntity boat) {
        this.boat = boat;
        this.velocity = boat.getVelocity();
        this.gravity = 0.04; // Default boat gravity
        this.velocityDecay = 0.95f; // Default velocity decay
    }

    public BoatEntity getBoat() {
        return boat;
    }

    public Vec3d getVelocity() {
        return velocity;
    }

    public void setVelocity(Vec3d velocity) {
        this.velocity = velocity;
    }

    public void setVelocity(double x, double y, double z) {
        this.velocity = new Vec3d(x, y, z);
    }

    public double getGravity() {
        return gravity;
    }

    public void setGravity(double gravity) {
        this.gravity = gravity;
    }

    public float getVelocityDecay() {
        return velocityDecay;
    }

    public void setVelocityDecay(float velocityDecay) {
        this.velocityDecay = velocityDecay;
    }
}
