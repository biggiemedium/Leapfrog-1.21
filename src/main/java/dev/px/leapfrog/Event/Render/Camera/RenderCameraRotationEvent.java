package dev.px.leapfrog.Event.Render.Camera;

import dev.px.leapfrog.Event.Event;

public class RenderCameraRotationEvent extends Event {

    private float yaw;
    private float pitch;

    public RenderCameraRotationEvent(float yaw, float pitch) {
        this.yaw = yaw;
        this.pitch = pitch;
    }

    public float getPitch() {
        return pitch;
    }

    public void setPitch(float pitch) {
        this.pitch = pitch;
    }

    public float getYaw() {
        return yaw;
    }

    public void setYaw(float yaw) {
        this.yaw = yaw;
    }
}
