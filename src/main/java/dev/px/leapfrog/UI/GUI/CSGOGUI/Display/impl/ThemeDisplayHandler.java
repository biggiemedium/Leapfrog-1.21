package dev.px.leapfrog.UI.GUI.CSGOGUI.Display.impl;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.UI.GUI.CSGOGUI.Components.Theme.ThemeHBox;
import dev.px.leapfrog.UI.GUI.CSGOGUI.Components.Theme.ThemeButton;
import dev.px.leapfrog.UI.GUI.CSGOGUI.Display.DisplayHandler;
import dev.px.leapfrog.Util.Interfaces.IScroll;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Color.AccentColor;
import dev.px.leapfrog.Util.Render.Font.FontUtil;
import net.minecraft.client.gui.DrawContext;

import java.awt.*;

public class ThemeDisplayHandler extends DisplayHandler implements IScroll {

    private static final float ACCENT_TEXT_X_OFFSET = 8f;
    private static final float ACCENT_TEXT_Y_OFFSET = 5f;
    private static final float HBOX_X_OFFSET = 8f;
    private static final float BUTTON_SPACING = 10f;
    private static final float SCROLL_SPEED = 15.0f;

    private ThemeHBox hbox;

    public ThemeDisplayHandler(Vec2d position, Vec2d size) {
        super(position, size);
        initThemeButtons();
    }

    private void initThemeButtons() {
        hbox = new ThemeHBox(new Vec2d(getPosition().x + HBOX_X_OFFSET + 5, getPosition().y + 30), (float) getSize().x - 10, 50, BUTTON_SPACING);
        for (AccentColor accentColor : Leapfrog.COLOR.getColors()) {
            ThemeButton themeButton = new ThemeButton(new Vec2d(0, 0), new Vec2d(60, 45), accentColor, new Color(38, 38, 38));
            hbox.addComponent(themeButton);
        }
    }

    @Override
    public void render(DrawContext context, float mouseX, float mouseY, float delta) {
        FontUtil.regular_bold26.drawString(context.getMatrices(), "Accent Color", handleXOffset(ACCENT_TEXT_X_OFFSET), getPosition().y + ACCENT_TEXT_Y_OFFSET, -1);
        hbox.draw(context, mouseX, mouseY, delta);
    }

    private double handleXOffset(float offset) {
        return (getPosition().x + offset);
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        hbox.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {
        hbox.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public void onScroll(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        // Convert vertical scroll to horizontal movement
        float newOffset = hbox.getOffsetX() + (float) verticalAmount * SCROLL_SPEED;
        hbox.setOffsetX(newOffset);
    }

    @Override
    public void onPress(int keyCode, int scanCode, int modifiers) {

    }

    @Override
    public void setPosition(Vec2d position) {
        super.setPosition(position);
        if (hbox != null) {
            hbox.setPosition(new Vec2d(position.x + 5, position.y + 30));
        }
    }
}
