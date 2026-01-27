package dev.px.leapfrog.Event.Game;

import dev.px.leapfrog.Event.Event;

public class TickCounterEvent extends Event {

    float ticks;

    public float getTicks() {
        return ticks;
    }

    public void setTicks(float ticks) {
        this.ticks = ticks;
    }
}
