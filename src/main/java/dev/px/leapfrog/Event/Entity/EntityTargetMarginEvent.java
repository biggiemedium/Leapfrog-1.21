package dev.px.leapfrog.Event.Entity;

import dev.px.leapfrog.Event.Event;

public class EntityTargetMarginEvent extends Event {

    private float expansionAmount;

    public EntityTargetMarginEvent(float expansionAmount) {
        this.expansionAmount = expansionAmount;
    }

    public float getExpansionAmount() {
        return expansionAmount;
    }

    public void setExpansionAmount(float expansionAmount) {
        this.expansionAmount = expansionAmount;
    }
}
