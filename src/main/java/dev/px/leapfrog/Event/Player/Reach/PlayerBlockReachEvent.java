package dev.px.leapfrog.Event.Player.Reach;

import dev.px.leapfrog.Event.Cancel.Cancellable;
import dev.px.leapfrog.Event.Event;

public class PlayerBlockReachEvent extends Event {

    private float reach;

    public PlayerBlockReachEvent(float reach) {
        this.reach = reach;
    }

    public float getReach() {
        return reach;
    }

    public void setReach(float reach) {
        this.reach = reach;
    }

}
