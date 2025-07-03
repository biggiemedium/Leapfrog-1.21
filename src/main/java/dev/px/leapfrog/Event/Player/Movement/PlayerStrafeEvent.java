package dev.px.leapfrog.Event.Player.Movement;

import dev.px.leapfrog.Event.Event;
import dev.px.leapfrog.Util.Math.MovementUtil;
import net.minecraft.util.math.Vec3d;

public class PlayerStrafeEvent extends Event {

    private float strafe, forward, friction, yaw;

    public PlayerStrafeEvent(float forward, float strafe, float friction, float yaw) {
        super(Stage.Pre);
        this.forward = forward;
        this.strafe = strafe;
        this.friction = friction;
        this.yaw = yaw;
    }

    public float getStrafe() { return strafe; }
    public void setStrafe(float strafe) { this.strafe = strafe; }

    public float getForward() { return forward; }
    public void setForward(float forward) { this.forward = forward; }

    public float getFriction() { return friction; }
    public void setFriction(float friction) { this.friction = friction; }

    public float getYaw() { return yaw; }
    public void setYaw(float yaw) { this.yaw = yaw; }

    public void setSpeed(final double speed, final float yaw) {
        // This should *set* the forward/strafe, not friction!
        if (getForward() != 0 && getStrafe() != 0) {
            setForward((float) (getForward() * 0.98F * speed));
            setStrafe((float) (getStrafe() * 0.98F * speed));
        } else {
            setForward((float) (getForward() * speed));
            setStrafe((float) (getStrafe() * speed));
        }
        setYaw(yaw);
    }

    public void setSpeed(final double speed) {
        // if diagonal, slightly reduce speed for realism
        setFriction((float) ((forward != 0 && strafe != 0) ? speed * 0.98F : speed));
    }
}
