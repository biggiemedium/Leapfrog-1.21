package dev.px.leapfrog.Event.Player.Movement;

import dev.px.leapfrog.Event.Event;
import net.minecraft.util.math.Vec3d;

/**
 * Fired when {@link net.minecraft.entity.Entity#updateVelocity(float, Vec3d)} is called.
 *
 * This is used to modify the strafing velocity applied to the player.
 * You can override the calculated velocity or cancel the update entirely.
 *
 * Posted from {@link dev.px.leapfrog.mixin.Entity.MixinEntity#hookUpdateVelocity}.
 *
 * If cancelled, the default velocity update is skipped and your custom
 * {@link #getVelocity()} is applied manually.
 *
 * @see net.minecraft.entity.Entity#updateVelocity(float, Vec3d)
 */
public class PlayerStrafeEvent extends Event {

    private final Vec3d movementInput;
    private final float speed;
    private final float yaw;
    private Vec3d velocity;

    public PlayerStrafeEvent(Vec3d movementInput, float speed, float yaw, Vec3d velocity) {
        this.movementInput = movementInput;
        this.speed = speed;
        this.yaw = yaw;
        this.velocity = velocity;
    }

    public Vec3d getMovementInput() {
        return this.movementInput;
    }

    public float getSpeed() {
        return this.speed;
    }

    public Vec3d getVelocity() {
        return this.velocity;
    }

    public void setVelocity(Vec3d velocity) {
        this.velocity = velocity;
    }

}
