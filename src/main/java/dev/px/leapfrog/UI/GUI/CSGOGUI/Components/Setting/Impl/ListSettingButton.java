package dev.px.leapfrog.UI.GUI.CSGOGUI.Components.Setting.Impl;

import dev.px.leapfrog.Setting.Impl.ListSetting;
import dev.px.leapfrog.UI.GUI.CSGOGUI.Components.Setting.SettingButton;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import dev.px.leapfrog.Util.Render.Font.FontUtil;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.gui.DrawContext;

import java.awt.Color;
import java.util.List;

public class ListSettingButton<T> extends SettingButton<T> {

    private static final float CORNER_RADIUS = 4f;
    private static final float TEXT_PADDING = 5f;
    private static final float LIST_BOX_WIDTH = 60f;
    private static final float LIST_BOX_HEIGHT = 12f; // Reduced height
    private static final float LIST_BOX_PADDING = 5f;

    private final ListSetting<T> setting;
    private final Animation hoverAnimation;
    private final Animation boxHoverAnimation;

    public ListSettingButton(Vec2d position, Vec2d size, ListSetting<T> setting) {
        super(position, size, setting);
        this.setting = setting;
        this.hoverAnimation = new Animation(200f, false, Easing.LINEAR);
        this.boxHoverAnimation = new Animation(200f, false, Easing.LINEAR);
    }

    private String getDisplayValue(T value) {
        if (value == null) return "None";

        // Handle different types of values
        try {
            // Try to access getName() method if it exists
            java.lang.reflect.Method getNameMethod = value.getClass().getMethod("getName");
            if (getNameMethod != null) {
                return (String) getNameMethod.invoke(value);
            }
        } catch (Exception ignored) {}

        // If getName() doesn't exist, use toString() but clean it up
        String str = value.toString();
        // If it contains a dot (package name), get the last part
        if (str.contains(".")) {
            str = str.substring(str.lastIndexOf('.') + 1);
        }
        return str;
    }

    @Override
    public void draw(DrawContext context, double mouseX, double mouseY, float delta) {
        if (setting.getHideIf() != null && setting.getHideIf().getAsBoolean()) {
            return;
        }

        boolean isHovered = isHovered2(mouseX, mouseY);
        hoverAnimation.setState(isHovered);

        float listBoxX = (float) (getPosition().x + getSize().x - LIST_BOX_WIDTH - LIST_BOX_PADDING);
        float listBoxY = (float) (getPosition().y + (getSize().y - LIST_BOX_HEIGHT) / 2);
        boolean isBoxHovered = mouseX >= listBoxX &&
                mouseX <= listBoxX + LIST_BOX_WIDTH &&
                mouseY >= listBoxY &&
                mouseY <= listBoxY + LIST_BOX_HEIGHT;
        boxHoverAnimation.setState(isBoxHovered);

        // Draw hover effect
        if (isHovered) {
            RenderUtil.drawRoundedRectShader(
                    context.getMatrices(),
                    (float) getPosition().x - 1f,
                    (float) getPosition().y - 1f,
                    (float) getSize().x + 2f,
                    (float) getSize().y + 2f,
                    CORNER_RADIUS,
                    255,
                    Color.WHITE
            );
        }

        // Draw base background
        RenderUtil.drawRoundedRectShader(
                context.getMatrices(),
                (float) getPosition().x,
                (float) getPosition().y,
                (float) getSize().x,
                (float) getSize().y,
                CORNER_RADIUS,
                255,
                new Color(30, 30, 30)
        );

        // Draw list box outline if hovered
        if (isBoxHovered) {
            RenderUtil.drawRoundedRectShaderClientColor(
                    context.getMatrices(),
                    listBoxX - 1f,
                    listBoxY - 1f,
                    LIST_BOX_WIDTH + 2f,
                    LIST_BOX_HEIGHT + 2f,
                    CORNER_RADIUS,
                    255
            );
        }

        // Draw list box background
        RenderUtil.drawRoundedRectShader(
                context.getMatrices(),
                listBoxX,
                listBoxY,
                LIST_BOX_WIDTH,
                LIST_BOX_HEIGHT,
                CORNER_RADIUS,
                255,
                new Color(25, 25, 25)
        );

        // Draw setting name
        String settingName = setting.getName();
        FontUtil.regular_bold16.drawString(
                context.getMatrices(),
                settingName,
                (float) getPosition().x + TEXT_PADDING,
                (float) getPosition().y + (getSize().y / 2) - (FontUtil.regular_bold16.getFontHeight(settingName) / 2),
                Color.WHITE.getRGB()
        );

        // Draw current value with < > indicators
        String currentValue = "< " + getDisplayValue(setting.getValue()) + " >";
        float valueWidth = FontUtil.regular12.getStringWidth(currentValue);
        float valueX = listBoxX + (LIST_BOX_WIDTH - valueWidth) / 2;
        float valueY = listBoxY + (LIST_BOX_HEIGHT - FontUtil.regular12.getFontHeight(currentValue)) / 2;

        FontUtil.regular12.drawString(
                context.getMatrices(),
                currentValue,
                valueX,
                valueY,
                new Color(230, 230, 230).getRGB()
        );
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (setting.getHideIf() != null && setting.getHideIf().getAsBoolean()) {
            return;
        }

        float listBoxX = (float) (getPosition().x + getSize().x - LIST_BOX_WIDTH - LIST_BOX_PADDING);
        float listBoxY = (float) (getPosition().y + (getSize().y - LIST_BOX_HEIGHT) / 2);

        // Check if clicked on the list box
        if (mouseX >= listBoxX &&
                mouseX <= listBoxX + LIST_BOX_WIDTH &&
                mouseY >= listBoxY &&
                mouseY <= listBoxY + LIST_BOX_HEIGHT) {

            List<T> modes = setting.getModes();
            int currentIndex = modes.indexOf(setting.getValue());

            if (button == 0) { // Left click - next mode
                int nextIndex = (currentIndex + 1) % modes.size();
                setting.setValue(modes.get(nextIndex));
            } else if (button == 1) { // Right click - previous mode
                int prevIndex = (currentIndex - 1 + modes.size()) % modes.size();
                setting.setValue(modes.get(prevIndex));
            }
        }
    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {
        // Not needed for list button
    }

    private boolean isHovered2(double mouseX, double mouseY) {
        return mouseX >= getPosition().x &&
                mouseX <= getPosition().x + getSize().x &&
                mouseY >= getPosition().y &&
                mouseY <= getPosition().y + getSize().y;
    }
}