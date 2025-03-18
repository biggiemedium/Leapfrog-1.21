package dev.px.leapfrog.Event.Player.NoSlow;

import dev.px.leapfrog.Event.Event;

public class PlayerSlowDownEvent extends Event {

    private float strafeMultiplier, forwardMultiplier;

    public PlayerSlowDownEvent(float strafe, float forward) {
        this.strafeMultiplier = strafe;
        this.forwardMultiplier = forward;
    }

    public void setMultiplier(float strafe, float forward) {
        this.strafeMultiplier = strafe;
        this.forwardMultiplier = forward;
    }

    public float getStrafeMultiplier() {
        return strafeMultiplier;
    }

    public void setStrafeMultiplier(float strafeMultiplier) {
        this.strafeMultiplier = strafeMultiplier;
    }

    public float getForwardMultiplier() {
        return forwardMultiplier;
    }

    public void setForwardMultiplier(float forwardMultiplier) {
        this.forwardMultiplier = forwardMultiplier;
    }
}
