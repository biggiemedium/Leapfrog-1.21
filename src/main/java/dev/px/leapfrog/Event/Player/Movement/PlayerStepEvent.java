package dev.px.leapfrog.Event.Player.Movement;

import dev.px.leapfrog.Event.Event;

public class PlayerStepEvent extends Event {

    private float step;

    public PlayerStepEvent(float step) {
        this.step = step;
    }

    public float getStep() {
        return step;
    }

    public void setStep(float step) {
        this.step = step;
    }
}

