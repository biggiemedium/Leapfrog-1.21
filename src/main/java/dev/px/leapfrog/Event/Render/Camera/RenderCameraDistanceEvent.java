package dev.px.leapfrog.Event.Render.Camera;

import dev.px.leapfrog.Event.Event;

public class RenderCameraDistanceEvent extends Event {

    private float distance;

    public RenderCameraDistanceEvent(float distance) {
        this.distance = distance;
    }

    public float getDistance() {
        return distance;
    }

    public void setDistance(float distance) {
        this.distance = distance;
    }

}
