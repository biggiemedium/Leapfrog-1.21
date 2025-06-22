package dev.px.leapfrog.UI.Hud.API;

import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import net.minecraft.client.util.math.MatrixStack;

import java.awt.Color;

/**
 * Simplified TextElement that focuses on text-specific logic
 * Position and rendering concerns are handled by parent components
 */
public abstract class TextElement extends Element {

    private static final float BACKGROUND_PADDING = 1.5f;
    private static final Color TEXT_COLOR = Color.WHITE;
    private static final float TEXT_Y_OFFSET = 2.0f;

    protected String displayText;

    public TextElement() {
        super();
        this.displayText = "";
        updateSizeFromText();
    }

    /**
     * Subclasses implement this to provide the text content
     */
    protected abstract String getText();

    @Override
    public void render(MatrixStack matrices, double mouseX, double mouseY, float delta) {
        if (!isToggled()) return;

        // Update text and size if needed
        String newText = getText();
        if (!newText.equals(displayText)) {
            displayText = newText;
            updateSizeFromText();
        }

        Vec2d pos = getPosition();
        Vec2d size = getSize();

        float x = (float) pos.x;
        float y = (float) pos.y;
        float width = (float) size.x;
        float height = (float) size.y;

        // Render background using parent's method
        renderTextBackground(matrices, x, y, width, height);

        // Calculate text positioning
        float textX = x + BACKGROUND_PADDING;
        float textHeight = getTextHeight(displayText);
        float elementCenterY = y + (height / 2.0f);
        float textY = elementCenterY - (textHeight / 2.0f) + TEXT_Y_OFFSET;

        // Render text with shadow
        renderText(matrices, displayText, textX + 0.5f, textY + 0.5f, new Color(0, 0, 0, 180).getRGB());
        renderText(matrices, displayText, textX, textY, TEXT_COLOR.getRGB());
    }

    /**
     * Updates the size based on current text content
     */
    private void updateSizeFromText() {
        float textWidth = getTextWidth(displayText);
        float textHeight = getTextHeight(displayText);

        float totalWidth = textWidth + (BACKGROUND_PADDING * 2);
        float totalHeight = textHeight + BACKGROUND_PADDING;

        // Ensure minimum size
        totalWidth = Math.max(totalWidth, 8);
        totalHeight = Math.max(totalHeight, 6);

        setSize(new Vec2d(totalWidth, totalHeight));
    }

    /**
     * Gets the current display text
     */
    public String getDisplayText() {
        return displayText;
    }
}