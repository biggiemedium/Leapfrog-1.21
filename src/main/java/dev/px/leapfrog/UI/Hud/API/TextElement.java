package dev.px.leapfrog.UI.Hud.API;

import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Color.ColorUtil;
import dev.px.leapfrog.Util.Render.Font.FontUtil;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.util.math.MatrixStack;

import java.awt.Color;

public abstract class TextElement extends Element {

    private static final float BACKGROUND_PADDING = 1.5f;
    private static final float CORNER_RADIUS = 2.0f;
    private static final Color TEXT_COLOR = Color.WHITE;
    private static final float TEXT_Y_OFFSET = 2.0f;

    protected String displayText;

    public TextElement() {
        super();
        this.displayText = "";
        updateSize();
    }

    protected abstract String getText();

    @Override
    public void render(MatrixStack matrices, double mouseX, double mouseY, float delta) {
        if (!isToggled()) return;

        String newText = getText();
        if (!newText.equals(displayText)) {
            displayText = newText;
            updateSize();
        }

        float x = (float) getPosition().x;
        float y = (float) getPosition().y;
        float width = (float) getSize().x;
        float height = (float) getSize().y;


        RenderUtil.drawHUDElement(
                matrices,
                x,
                y,
                width,
                height,
                CORNER_RADIUS,
                backgroundAlpha.isVisible() ? backgroundAlpha.getValue().intValue() : 200
        );

        float textX = x + BACKGROUND_PADDING;

        float textHeight = HUDFont.getFontHeight(displayText);
        float elementCenterY = y + (height / 2.0f);

        float textY = elementCenterY - (textHeight / 2.0f) + TEXT_Y_OFFSET;

        HUDFont.drawString(
                matrices,
                displayText,
                textX + 0.5f,
                textY + 0.5f,
                new Color(0, 0, 0, 180).getRGB()
        );

        HUDFont.drawString(
                matrices,
                displayText,
                textX,
                textY,
                TEXT_COLOR.getRGB()
        );
    }

    private void updateSize() {
        float textWidth = HUDFont.getStringWidth(displayText);
        float textHeight = HUDFont.getFontHeight(displayText);

        float totalWidth = textWidth + (BACKGROUND_PADDING * 2);
        float totalHeight = textHeight + (BACKGROUND_PADDING);

        totalWidth = Math.max(totalWidth, 8);
        totalHeight = Math.max(totalHeight, 6);

        setSize(new Vec2d(totalWidth, totalHeight));
    }

    @Override
    public boolean isHovered(double mouseX, double mouseY) {
        Vec2d pos = getPosition();
        Vec2d size = getSize();

        return mouseX >= pos.x &&
                mouseX <= pos.x + size.x &&
                mouseY >= pos.y &&
                mouseY <= pos.y + size.y;
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (!isHovered(mouseX, mouseY)) return;
        super.mouseClicked(mouseX, mouseY, button);
    }
}