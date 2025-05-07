package dev.px.leapfrog.Util.Render.NanoVG;

import dev.px.leapfrog.Leapfrog;

import java.util.ArrayList;
import java.util.List;

/**
 * Canvas for managing a rendering session
 */
public class NanoCanvas implements AutoCloseable {
    private final List<NanoComponent> components = new ArrayList<>();

    /**
     * Add a component to this canvas
     * @param component Component to add
     * @return This canvas for method chaining
     */
    public NanoCanvas add(NanoComponent component) {
        components.add(component);
        return this;
    }

    /**
     * Draw a text element directly
     * @param text Text component to draw
     * @return This canvas for method chaining
     */
    public NanoCanvas text(NanoText text) {
        text.render();
        return this;
    }

    /**
     * Draw a shape directly
     * @param shape Shape to draw
     * @return This canvas for method chaining
     */
    public NanoCanvas shape(NanoShape shape) {
        shape.render();
        return this;
    }

    /**
     * Render all components on this canvas
     * @return This canvas for method chaining
     */
    public NanoCanvas render() {
        for (NanoComponent component : components) {
            component.render();
        }
        return this;
    }

    /**
     * End the rendering session and cleanup resources
     */
    @Override
    public void close() {
        if (Leapfrog.NANOVG != null && Leapfrog.NANOVG.isInitialized()) {
            Leapfrog.NANOVG.endRender();
        }
    }
}
