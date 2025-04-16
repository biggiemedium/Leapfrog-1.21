package dev.px.leapfrog.Event.Player.Reach;

import dev.px.leapfrog.Event.Event;

public class PlayerReachEvent extends Event {

    private float reach;

    public PlayerReachEvent(float reach) {
        this.reach = reach;
    }

    public float getReach() {
        return reach;
    }

    public void setReach(float reach) {
        this.reach = reach;
    }
}
