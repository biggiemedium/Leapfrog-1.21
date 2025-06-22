package dev.px.leapfrog.Event.Player.Movement;

import dev.px.leapfrog.Event.Event;

/**
 * Fired when the client is about to send or has just sent a movement packet.
 *
 * This lets you intercept and modify position, rotation, and onGround values
 * during the player's movement update. You can use this to spoof movement,
 * handle custom rotation, or fully replace movement packets.
 *
 * Typically posted in sendMovementPackets (see MixinClientPlayerEntity).
 *
 * - Stage.Pre: Fired before movement is sent. Modifying values here affects outgoing packets.
 * - Stage.Post: Fired after movement logic runs. Mainly for cleanup or tracking.
 *
 * Cancelling this event will block the vanilla movement logic — this is where you’d send your own packet.
 */
public class PlayerMotionEvent extends Event {

    public double x, y, z;
    private float yaw, pitch;
    private boolean onGround;

    public PlayerMotionEvent(double x, double y, double z, float yaw, float pitch, boolean onGround, Stage stage) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        this.pitch = pitch;
        this.onGround = onGround;
        this.setStage(stage);
    }

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    public double getZ() {
        return z;
    }

    public void setZ(double z) {
        this.z = z;
    }

    public float getYaw() {
        return yaw;
    }

    public void setYaw(float yaw) {
        this.yaw = yaw;
    }

    public float getPitch() {
        return pitch;
    }

    public void setPitch(float pitch) {
        this.pitch = pitch;
    }

    public boolean isOnGround() {
        return onGround;
    }

    public void setOnGround(boolean onGround) {
        this.onGround = onGround;
    }
}
