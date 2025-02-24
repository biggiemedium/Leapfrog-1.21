package dev.px.leapfrog.UI.Hud.API;

import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Color.ColorUtil;
import dev.px.leapfrog.Util.Render.Font.FontUtil;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.util.math.MatrixStack;

import java.awt.Color;

public abstract class TextElement extends Element {

    private static final float BACKGROUND_PADDING = 4.0f;
    private static final float CORNER_RADIUS = 4.0f;
    private static final Color TEXT_COLOR = Color.WHITE;  // Add this constant

    protected final BooleanSetting background;
    protected String displayText;

    public TextElement() {
        super();
        this.background = new BooleanSetting("Background", this, false);
        this.displayText = "";
        updateSize();
    }

    protected abstract String getText();

    @Override
    public void render(MatrixStack matrices, double mouseX, double mouseY, float delta) {
        if (!isToggled()) return;

        // Update the display text and size if text has changed
        String newText = getText();
        if (!newText.equals(displayText)) {
            displayText = newText;
            updateSize();
        }

        // Draw background if enabled
        if (background.getValue()) {
            RenderUtil.drawRectShader(
                    matrices,
                    (float) getPosition().x,
                    (float) getPosition().y,
                    (float) getSize().x,
                    (float) getSize().y,
                    CORNER_RADIUS,
                    255,
                    ColorUtil.getClientColorInterpolation()[0],
                    ColorUtil.getClientColorInterpolation()[1],
                    ColorUtil.getClientColorInterpolation()[2],
                    ColorUtil.getClientColorInterpolation()[3]
            );
        }

        // Draw text with client colors
        float textX = (float) getPosition().x + (background.getValue() ? BACKGROUND_PADDING : 0);
        float textY = (float) getPosition().y + (background.getValue() ? BACKGROUND_PADDING : 0);

        renderFormattedText(matrices, textX, textY);
    }

    private void renderFormattedText(MatrixStack matrices, float x, float y) {
        String text = displayText;
        float currentX = x;

        while (!text.isEmpty()) {
            int startBracket = text.indexOf('[');
            if (startBracket == -1) {
                // No more brackets, render the rest in default color
                HUDFont.drawString(matrices, text, currentX, y, TEXT_COLOR.getRGB());
                break;
            }

            // Render text before bracket in default color
            if (startBracket > 0) {
                String beforeBracket = text.substring(0, startBracket);
                HUDFont.drawString(matrices, beforeBracket, currentX, y, TEXT_COLOR.getRGB());
                currentX += HUDFont.getStringWidth(beforeBracket);
            }

            int endBracket = text.indexOf(']', startBracket);
            if (endBracket == -1) {
                // No closing bracket, render the rest in default color
                HUDFont.drawString(matrices, text.substring(startBracket), currentX, y, TEXT_COLOR.getRGB());
                break;
            }

            // Get the text inside brackets and render in client color
            String bracketContent = text.substring(startBracket + 1, endBracket);
            HUDFont.drawStringWithClientColor(matrices, bracketContent, currentX, y, 255, true);
            currentX += HUDFont.getStringWidth(bracketContent);

            // Move to the rest of the text
            text = text.substring(endBracket + 1);
        }
    }

    private void updateSize() {
        // Remove brackets when calculating size
        String sizeText = displayText.replaceAll("\\[|\\]", "");
        float textWidth = HUDFont.getStringWidth(sizeText);
        float textHeight = HUDFont.getFontHeight(sizeText);

        // Add padding if background is enabled
        float totalWidth = textWidth + (background.getValue() ? BACKGROUND_PADDING * 2 : 0);
        float totalHeight = textHeight + (background.getValue() ? BACKGROUND_PADDING * 2 : 0);

        // Ensure minimum size
        totalWidth = Math.max(totalWidth, 10);
        totalHeight = Math.max(totalHeight, 10);

        setSize(new Vec2d(totalWidth, totalHeight));
    }

    @Override
    public boolean isHovered(double mouseX, double mouseY) {
        Vec2d pos = getPosition();
        Vec2d size = getSize();

        return mouseX >= pos.x && mouseX <= pos.x + size.x &&
                mouseY >= pos.y && mouseY <= pos.y + size.y;
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (!isHovered(mouseX, mouseY)) return;

        super.mouseClicked(mouseX, mouseY, button);
    }
}