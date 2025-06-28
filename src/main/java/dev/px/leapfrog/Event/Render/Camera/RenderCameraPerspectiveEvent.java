package dev.px.leapfrog.Event.Render.Camera;

import dev.px.leapfrog.Event.Event;
import net.minecraft.client.render.Camera;

public class RenderCameraPerspectiveEvent extends Event {

    private Camera camera;

    public RenderCameraPerspectiveEvent(Camera camera) {
        this.camera = camera;
    }

    public Camera getCamera() {
        return camera;
    }

    public void setCamera(Camera camera) {
        this.camera = camera;
    }
}
