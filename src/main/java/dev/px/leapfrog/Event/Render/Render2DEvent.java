package dev.px.leapfrog.Event.Render;

import dev.px.leapfrog.Event.Event;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import net.minecraft.client.util.math.MatrixStack;

public class Render2DEvent extends Event {

    private final MatrixStack matrixStack;
    private final float partialTicks;
    private final int screenWidth;
    private final int screenHeight;
    private final Vec2d mousePosition;

    public Render2DEvent(MatrixStack matrixStack, float partialTicks, int width, int height, Vec2d mousePosition) {
        this.matrixStack = matrixStack;
        this.partialTicks = partialTicks;
        this.screenWidth = width;
        this.screenHeight = height;
        this.mousePosition = mousePosition;
    }

    public MatrixStack getMatrixStack() {
        return matrixStack;
    }

    public float getPartialTicks() {
        return partialTicks;
    }

    public int getScreenWidth() {
        return screenWidth;
    }

    public int getScreenHeight() {
        return screenHeight;
    }

    public Vec2d getMousePosition() {
        return mousePosition;
    }
}