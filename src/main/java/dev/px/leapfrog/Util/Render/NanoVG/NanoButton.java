package dev.px.leapfrog.Util.Render.NanoVG;

import java.awt.*;
import java.util.function.Consumer;

/**
 * Button component for NanoVG rendering
 */
public class NanoButton implements NanoComponent {
    private float x;
    private float y;
    private float width;
    private float height;
    private String text;
    private Color normalColor = new Color(50, 50, 50, 200);
    private Color hoverColor = new Color(70, 70, 70, 200);
    private Color textColor = Color.WHITE;
    private float cornerRadius = 5f;
    private float fontSize = 16f;
    private boolean hovered = false;
    private Consumer<NanoButton> clickAction;

    /**
     * Create a new button
     * @param x X position
     * @param y Y position
     * @param width Button width
     * @param height Button height
     * @param text Button text
     */
    public NanoButton(float x, float y, float width, float height, String text) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.text = text;
    }

    /**
     * Set button colors
     * @param normal Normal button color
     * @param hover Hover button color
     * @return This button for method chaining
     */
    public NanoButton colors(Color normal, Color hover) {
        this.normalColor = normal;
        this.hoverColor = hover;
        return this;
    }

    /**
     * Set text color
     * @param color Text color
     * @return This button for method chaining
     */
    public NanoButton textColor(Color color) {
        this.textColor = color;
        return this;
    }

    /**
     * Set text size
     * @param size Font size
     * @return This button for method chaining
     */
    public NanoButton fontSize(float size) {
        this.fontSize = size;
        return this;
    }

    /**
     * Set corner radius
     * @param radius Corner radius
     * @return This button for method chaining
     */
    public NanoButton cornerRadius(float radius) {
        this.cornerRadius = radius;
        return this;
    }

    /**
     * Set click action
     * @param action Action to perform when clicked
     * @return This button for method chaining
     */
    public NanoButton onClick(Consumer<NanoButton> action) {
        this.clickAction = action;
        return this;
    }

    /**
     * Update button hover state
     * @param mouseX Mouse X position
     * @param mouseY Mouse Y position
     * @return True if hovered
     */
    public boolean update(int mouseX, int mouseY) {
        hovered = mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
        return hovered;
    }

    /**
     * Handle mouse click
     * @param mouseX Mouse X position
     * @param mouseY Mouse Y position
     * @param button Mouse button
     * @return True if clicked
     */
    public boolean mouseClicked(int mouseX, int mouseY, int button) {
        if (mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height) {
            if (clickAction != null) {
                clickAction.accept(this);
            }
            return true;
        }
        return false;
    }

    @Override
    public void render() {
        // Draw button background
        NanoShape buttonShape = new NanoShape()
                .roundedRect(x, y, width, height, cornerRadius)
                .fill(hovered ? hoverColor : normalColor);

        buttonShape.render();

        // Draw button text
        NanoText buttonText = new NanoText(text)
                .pos(x + width / 2, y + height / 2)
                .size(fontSize)
                .color(textColor)
                .centered();

        buttonText.render();
    }
}
