package dev.px.leapfrog.Event.Game;

import dev.px.leapfrog.Event.Event;

public class GammaEvent extends Event {

    private float gamma;

    public GammaEvent(float gamma) {
        this.gamma = gamma;
    }

    public float getGamma() {
        return gamma;
    }

    public void setGamma(float gamma) {
        this.gamma = gamma;
    }
}
