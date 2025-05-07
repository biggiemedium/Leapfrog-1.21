package dev.px.leapfrog.Util.Render.NanoVG;

import dev.px.leapfrog.Leapfrog;

import java.awt.*;

/**
 * Text component for NanoVG rendering
 */
public class NanoText implements NanoComponent {
    private final String text;
    private float x;
    private float y;
    private String fontName = "default";
    private float fontSize = 16.0f;
    private Color color = Color.WHITE;
    private boolean centered = false;

    /**
     * Create a new text component
     * @param text Text content
     */
    public NanoText(String text) {
        this.text = text;
    }

    /**
     * Set position
     * @param x X position
     * @param y Y position
     * @return This text component for method chaining
     */
    public NanoText pos(float x, float y) {
        this.x = x;
        this.y = y;
        return this;
    }

    /**
     * Set font and size
     * @param name Font name
     * @param size Font size
     * @return This text component for method chaining
     */
    public NanoText font(String name, float size) {
        this.fontName = name;
        this.fontSize = size;
        return this;
    }

    /**
     * Set font size only
     * @param size Font size
     * @return This text component for method chaining
     */
    public NanoText size(float size) {
        this.fontSize = size;
        return this;
    }

    /**
     * Set text color
     * @param color Text color
     * @return This text component for method chaining
     */
    public NanoText color(Color color) {
        this.color = color;
        return this;
    }

    /**
     * Set text to be centered at position
     * @return This text component for method chaining
     */
    public NanoText centered() {
        this.centered = true;
        return this;
    }

    /**
     * Apply style settings from a NanoStyle object
     * @param style Style to apply
     * @return This text component for method chaining
     */
    public NanoText style(NanoStyle style) {
        this.color = style.getFillColor();
        this.fontName = style.getFontName();
        this.fontSize = style.getFontSize();
        return this;
    }

    @Override
    public void render() {
        if (Leapfrog.NANOVG != null && Leapfrog.NANOVG.isInitialized()) {
            if (centered) {
                Leapfrog.NANOVG.drawCenteredText(text, x, y, fontName, fontSize, color);
            } else {
                Leapfrog.NANOVG.drawText(text, x, y, fontName, fontSize, color);
            }
        }
    }
}
