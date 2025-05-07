package dev.px.leapfrog.Util.Render.NanoVG;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Panel component that can contain other components
 */
public class NanoPanel implements NanoComponent {
    private float x;
    private float y;
    private float width;
    private float height;
    private float cornerRadius = 0f;
    private Color backgroundColor = new Color(0, 0, 0, 150);
    private Color borderColor = null;
    private float borderWidth = 0f;
    private List<NanoComponent> children = new ArrayList<>();

    /**
     * Create a new panel
     * @param x X position
     * @param y Y position
     * @param width Panel width
     * @param height Panel height
     */
    public NanoPanel(float x, float y, float width, float height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    /**
     * Set background color
     * @param color Background color
     * @return This panel for method chaining
     */
    public NanoPanel background(Color color) {
        this.backgroundColor = color;
        return this;
    }

    /**
     * Set border properties
     * @param color Border color
     * @param width Border width
     * @return This panel for method chaining
     */
    public NanoPanel border(Color color, float width) {
        this.borderColor = color;
        this.borderWidth = width;
        return this;
    }

    /**
     * Set corner radius
     * @param radius Corner radius
     * @return This panel for method chaining
     */
    public NanoPanel cornerRadius(float radius) {
        this.cornerRadius = radius;
        return this;
    }

    /**
     * Add a component to this panel
     * @param component Component to add
     * @return This panel for method chaining
     */
    public NanoPanel add(NanoComponent component) {
        children.add(component);
        return this;
    }

    /**
     * Apply style settings from a NanoStyle object
     * @param style Style to apply
     * @return This panel for method chaining
     */
    public NanoPanel style(NanoStyle style) {
        this.backgroundColor = style.getFillColor();
        this.borderColor = style.getStrokeColor();
        this.borderWidth = style.getStrokeWidth();
        this.cornerRadius = style.getCornerRadius();
        return this;
    }

    @Override
    public void render() {
        NanoShape panelShape = new NanoShape();

        if (cornerRadius > 0) {
            panelShape.roundedRect(x, y, width, height, cornerRadius);
        } else {
            panelShape.rect(x, y, width, height);
        }

        panelShape.fill(backgroundColor);

        if (borderColor != null && borderWidth > 0) {
            panelShape.stroke(borderColor, borderWidth);
        }

        panelShape.render();

        for (NanoComponent child : children) {
            child.render();
        }
    }
}
