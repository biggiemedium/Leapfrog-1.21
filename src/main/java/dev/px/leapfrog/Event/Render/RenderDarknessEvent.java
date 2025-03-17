package dev.px.leapfrog.Event.Render;

import dev.px.leapfrog.Event.Event;

public class RenderDarknessEvent extends Event {

    private float darkness;

    public RenderDarknessEvent() {
        this.darkness = 1.0F;
    }

    public float getDarkness() {
        return darkness;
    }

    public void setDarkness(float darkness) {
        this.darkness = darkness;
    }
}
