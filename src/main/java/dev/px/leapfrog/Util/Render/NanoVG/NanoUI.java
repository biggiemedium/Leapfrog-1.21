package dev.px.leapfrog.Util.Render.NanoVG;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.Global;

/**
 * Main entry point for the NanoVG rendering system.
 * Provides a fluent API for drawing and managing UI elements.
 */
public class NanoUI implements Global {

    /**
     * Begins a rendering session, automatically handles cleanup
     * @return Canvas object for rendering operations
     */
    public static NanoCanvas begin() {
        if (Leapfrog.NANOVG != null && Leapfrog.NANOVG.isInitialized()) {
            Leapfrog.NANOVG.beginRender();
            return new NanoCanvas();
        }
        return null;
    }

    /**
     * Creates a new style configuration
     * @return Style builder
     */
    public static NanoStyle style() {
        return new NanoStyle();
    }

    /**
     * Creates a new text element
     * @param text The text to render
     * @return Text component builder
     */
    public static NanoText text(String text) {
        return new NanoText(text);
    }

    /**
     * Creates a new shape builder
     * @return Shape builder
     */
    public static NanoShape shape() {
        return new NanoShape();
    }

    /**
     * Creates a new panel component
     * @param x X position
     * @param y Y position
     * @param width Panel width
     * @param height Panel height
     * @return Panel builder
     */
    public static NanoPanel panel(float x, float y, float width, float height) {
        return new NanoPanel(x, y, width, height);
    }

    /**
     * Creates a new button component
     * @param x X position
     * @param y Y position
     * @param width Button width
     * @param height Button height
     * @param text Button text
     * @return Button builder
     */
    public static NanoButton button(float x, float y, float width, float height, String text) {
        return new NanoButton(x, y, width, height, text);
    }

    /**
     * Get screen width
     * @return Current screen width
     */
    public static int getWidth() {
        return mc.getWindow().getScaledWidth();
    }

    /**
     * Get screen height
     * @return Current screen height
     */
    public static int getHeight() {
        return mc.getWindow().getScaledHeight();
    }
}
