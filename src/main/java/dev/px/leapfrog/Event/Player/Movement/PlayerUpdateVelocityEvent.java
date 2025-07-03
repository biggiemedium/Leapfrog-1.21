package dev.px.leapfrog.Event.Player.Movement;

import dev.px.leapfrog.Event.Event;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Math.MovementUtil;
import net.minecraft.util.math.MathHelper;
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
public class PlayerUpdateVelocityEvent extends Event implements Global {

    private Vec3d movementInput;
    private float speed;
    private float yaw;
    private boolean customVelocity = false;

    public PlayerUpdateVelocityEvent(Vec3d movementInput, float speed, float yaw) {
        this.movementInput = movementInput;
        this.speed = speed;
        this.yaw = yaw;
    }

    public Vec3d getMovementInput() {
        return this.movementInput;
    }

    public float getSpeed() {
        return this.speed;
    }

    public float getYaw() {
        return yaw;
    }

    public void setMovementInput(Vec3d movementInput) {
        this.movementInput = movementInput;
    }

    public void setSpeed(float speed) {
        this.speed = speed;
        this.customVelocity = true;
    }

    public void setYaw(float yaw) {
        this.yaw = yaw;
    }

    public boolean hasCustomVelocity() {
        return customVelocity;
    }

    /**
     * Sets speed with motion multiplier (mimics Rise's StrafeEvent.setSpeed)
     */
    public void setSpeed(final double speed, final double motionMultiplier) {
        // Calculate diagonal movement penalty like Rise does
        float friction = (float) (getMovementInput().x != 0 && getMovementInput().z != 0 ? speed * 0.98F : speed);
        this.speed = friction;
        this.customVelocity = true;

        // Apply motion multiplier to current velocity
        Vec3d currentVel = mc.player.getVelocity();
        mc.player.setVelocity(new Vec3d(
                currentVel.x * motionMultiplier,
                currentVel.y,
                currentVel.z * motionMultiplier
        ));
    }

    /**
     * Sets speed and stops horizontal movement
     */
    public void setSpeed(final double speed) {
        float friction = (float) (getMovementInput().x != 0 && getMovementInput().z != 0 ? speed * 0.98F : speed);
        this.speed = friction;
        this.customVelocity = true;
        MovementUtil.stop();
    }

    /**
     * Calculate the velocity that would be applied
     */
    public Vec3d calculateVelocity() {
        return movementInputToVelocity(movementInput, speed, yaw);
    }

    /**
     * Movement input to velocity calculation (copied from Entity class)
     */
    private static Vec3d movementInputToVelocity(Vec3d movementInput, float speed, float yaw) {
        double d = movementInput.lengthSquared();
        if (d < 1.0E-7) {
            return Vec3d.ZERO;
        } else {
            Vec3d vec3d = (d > 1.0F ? movementInput.normalize() : movementInput).multiply(speed);
            float f = MathHelper.sin(yaw * ((float)Math.PI / 180F));
            float g = MathHelper.cos(yaw * ((float)Math.PI / 180F));
            return new Vec3d(vec3d.x * g - vec3d.z * f, vec3d.y, vec3d.z * g + vec3d.x * f);
        }
    }
}
