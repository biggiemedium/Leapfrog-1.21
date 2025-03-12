package dev.px.leapfrog.UI.GUI.CSGOGUI.Components.Theme;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.UI.Containers.AbstractComponent;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Color.AccentColor;
import dev.px.leapfrog.Util.Render.Color.ColorUtil;
import dev.px.leapfrog.Util.Render.Font.FontUtil;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.gui.DrawContext;

import java.awt.*;

public class ThemeButton extends AbstractComponent {

    private AccentColor accentColor;
    private Color buttonColor;
    private static final int PADDING = -2;
    private static final float OUTLINE_PADDING = 1f; // Made thinner
    private static final float OUTLINE_ALPHA = 200;

    public ThemeButton(Vec2d position, Vec2d size, AccentColor accentColor, Color buttonColor) {
        super(position, size);
        this.accentColor = accentColor;
        this.buttonColor = buttonColor;
    }

    @Override
    public void draw(DrawContext context, double mouseX, double mouseY, float delta) {
        float quarterHeight = (float) getSize().y / 4;

        // Draw white outline if this is the current theme
        if (isCurrentTheme()) {
            RenderUtil.drawRoundedRectShader(context.getMatrices(),
                    (float) getPosition().x - OUTLINE_PADDING,
                    (float) getPosition().y - OUTLINE_PADDING,
                    (float) getSize().x + (OUTLINE_PADDING * 2),
                    (float) getSize().y + (OUTLINE_PADDING * 2),
                    4f, // Same radius as the button
                    OUTLINE_ALPHA,
                    Color.WHITE);

        }

        RenderUtil.drawRoundedRectShader(context.getMatrices(),
                (float) getPosition().x,
                (float) getPosition().y,
                (float) getSize().x,
                (float) getSize().y,
                4f,
                255,
                buttonColor);

        // Draw the accent color (excluding bottom quarter)
        RenderUtil.drawRoundedRectShader(context.getMatrices(),
                (float) getPosition().x,
                (float) getPosition().y,
                (float) getSize().x,
                (float) (getSize().y - quarterHeight),
                4f,
                255,
                ColorUtil.interpolateColorsBackAndForth(15, 0, accentColor.getMainColor(), accentColor.getAlternativeColor(), false),
                ColorUtil.interpolateColorsBackAndForth(15, 90, accentColor.getMainColor(), accentColor.getAlternativeColor(), false),
                ColorUtil.interpolateColorsBackAndForth(15, 180, accentColor.getMainColor(), accentColor.getAlternativeColor(), false),
                ColorUtil.interpolateColorsBackAndForth(15, 270, accentColor.getMainColor(), accentColor.getAlternativeColor(), false));

        // Draw the accent color name (at bottom with padding)
        FontUtil.regular_bold16.drawString(context.getMatrices(),
                accentColor.getName(),
                (float) getPosition().x + (getSize().x / 2) - (FontUtil.regular_bold16.getStringWidth(accentColor.getName()) / 2),
                (float) (getPosition().y + getSize().y - (PADDING) - FontUtil.regular_bold16.getFontHeight(accentColor.getName())),
                -1);
    }

    private boolean isCurrentTheme() {
        return Leapfrog.COLOR.getClientColor() == accentColor;
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (isHovered2(mouseX, mouseY) && button == 0) {
            Leapfrog.COLOR.setClientColor(accentColor);
        }
    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {
        // Not needed for this implementation
    }

    private boolean isHovered2(double mouseX, double mouseY) {
        return mouseX >= getPosition().x && mouseX <= getPosition().x + getSize().x &&
                mouseY >= getPosition().y && mouseY <= getPosition().y + getSize().y;
    }
}
