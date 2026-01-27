package dev.px.leapfrog.Event.Render;

import dev.px.leapfrog.Event.Event;
import net.minecraft.client.util.math.MatrixStack;

public class RenderChatBackgroundEvent extends Event {

    private final MatrixStack matrices;
    private final int x;
    private final int y;
    private final int width;
    private final int height;
    private final int originalColor;

    public RenderChatBackgroundEvent(MatrixStack matrices, int x, int y, int width, int height, int originalColor) {
        this.matrices = matrices;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.originalColor = originalColor;
    }

    public MatrixStack getMatrices() {
        return matrices;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public int getOriginalColor() {
        return originalColor;
    }

}
