package dev.px.leapfrog.Event.Render;

import dev.px.leapfrog.Event.Event;
import net.minecraft.client.render.Camera;
import net.minecraft.client.util.math.MatrixStack;

public class Render3DEvent extends Event {

    private MatrixStack matrixStack;
    private Camera camera;
    private float tickDelta;

    public Render3DEvent(MatrixStack matrixStack, Camera camera, float tickDelta) {
        this.matrixStack = matrixStack;
        this.camera = camera;
        this.tickDelta = tickDelta;
    }

    public MatrixStack getMatrixStack() {
        return matrixStack;
    }

    public void setMatrixStack(MatrixStack matrixStack) {
        this.matrixStack = matrixStack;
    }

    public Camera getCamera() {
        return camera;
    }

    public void setCamera(Camera camera) {
        this.camera = camera;
    }

    public float getTickDelta() {
        return tickDelta;
    }

    public void setTickDelta(float tickDelta) {
        this.tickDelta = tickDelta;
    }
}
