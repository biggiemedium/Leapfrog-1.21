package dev.px.leapfrog.Util.Render.NanoVG.Components;

import dev.px.leapfrog.Util.Render.NanoVG.NanoComponent;
import dev.px.leapfrog.Util.Render.NanoVG.NanoUI;

import java.awt.*;

/**
 * A specialized panel with glass/blur effect
 */
public class GlassPanel implements NanoComponent {
    private float x;
    private float y;
    private float width;
    private float height;
    private float cornerRadius = 10f;
    private float blurAmount = 8f;
    private float borderWidth = 1.0f;
    private Color backgroundColor = new Color(255, 255, 255, 40);
    private Color borderColor = new Color(255, 255, 255, 100);
    private Color shadowColor = new Color(0, 0, 0, 50);
    private boolean dropShadow = true;

    /**
     * Create a new glass panel
     * @param x X position
     * @param y Y position
     * @param width Panel width
     * @param height Panel height
     */
    public GlassPanel(float x, float y, float width, float height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    /**
     * Set background transparency
     * @param transparency Transparency value (0-100)
     * @return This panel for method chaining
     */
    public GlassPanel transparency(int transparency) {
        float alpha = Math.max(0, Math.min(100, transparency)) * 0.01f * 255f;
        this.backgroundColor = new Color(
                backgroundColor.getRed(),
                backgroundColor.getGreen(),
                backgroundColor.getBlue(),
                (int)alpha
        );
        return this;
    }

    /**
     * Set corner radius
     * @param radius Corner radius
     * @return This panel for method chaining
     */
    public GlassPanel cornerRadius(float radius) {
        this.cornerRadius = radius;
        return this;
    }

    /**
     * Set blur amount
     * @param amount Blur amount
     * @return This panel for method chaining
     */
    public GlassPanel blur(float amount) {
        this.blurAmount = amount;
        return this;
    }

    /**
     * Set border width and color
     * @param color Border color
     * @param width Border width
     * @return This panel for method chaining
     */
    public GlassPanel border(Color color, float width) {
        this.borderColor = color;
        this.borderWidth = width;
        return this;
    }

    /**
     * Set shadow color and enable/disable shadow
     * @param color Shadow color
     * @param enabled Whether shadow is enabled
     * @return This panel for method chaining
     */
    public GlassPanel shadow(Color color, boolean enabled) {
        this.shadowColor = color;
        this.dropShadow = enabled;
        return this;
    }

    @Override
    public void render() {
        // Create a blur/glass effect
        if (dropShadow) {
            NanoUI.shape()
                    .roundedRect(x, y, width, height, cornerRadius)
                    .shadow(shadowColor, 2, 2, 10)
                    .render();
        }

        // Draw the blurred panel
        NanoUI.shape()
                .roundedRect(x, y, width, height, cornerRadius)
                .blur(blurAmount)
                .fill(backgroundColor)
                .stroke(borderColor, borderWidth)
                .render();
    }
}
