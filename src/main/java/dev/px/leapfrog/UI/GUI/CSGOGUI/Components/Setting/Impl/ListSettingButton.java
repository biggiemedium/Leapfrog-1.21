package dev.px.leapfrog.UI.GUI.CSGOGUI.Components.Setting.Impl;

import dev.px.leapfrog.Setting.Impl.ListSetting;
import dev.px.leapfrog.UI.GUI.CSGOGUI.Components.Setting.SettingButton;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import dev.px.leapfrog.Util.Render.Color.ColorUtil;
import dev.px.leapfrog.Util.Render.Font.FontUtil;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.gui.DrawContext;

import java.awt.Color;
import java.util.List;

public class ListSettingButton<T> extends SettingButton<T> {

    private static final float CORNER_RADIUS = 4f;
    private static final float TEXT_PADDING = 5f;
    private static final float LIST_BOX_WIDTH = 120f;
    private static final float LIST_BOX_HEIGHT = 12f;
    private static final float LIST_BOX_PADDING = 5f;
    private static final float DROPDOWN_ITEM_HEIGHT = 14f;
    private static final float DROPDOWN_PADDING = 1f;

    private final ListSetting<T> setting;
    private final Animation hoverAnimation;
    private final Animation expandAnimation;
    private boolean expanded;

    public ListSettingButton(Vec2d position, Vec2d size, ListSetting<T> setting) {
        super(position, size, setting);
        this.setting = setting;
        this.hoverAnimation = new Animation(200f, false, Easing.LINEAR);
        this.expandAnimation = new Animation(200f, false, Easing.CUBIC_OUT);
        this.expanded = false;
    }

    @Override
    public void draw(DrawContext context, double mouseX, double mouseY, float delta) {
        if (setting.getHideIf() != null && setting.getHideIf().getAsBoolean()) {
            return;
        }

        boolean isHovered = isHovered2(mouseX, mouseY);
        hoverAnimation.setState(isHovered || expanded);
        expandAnimation.setState(expanded);

        // Draw hover effect
        if (isHovered || expanded) {
            RenderUtil.drawRectShader(
                    context.getMatrices(),
                    (float) getPosition().x - 1f,
                    (float) getPosition().y - 1f,
                    (float) getSize().x + 2f,
                    (float) (getSize().y + (getTotalDropdownHeight() * expandAnimation.getAnimationFactor())) + 2f,
                    CORNER_RADIUS,
                    255,
                    Color.WHITE
            );
        }

        // Draw base background
        RenderUtil.drawRectShader(
                context.getMatrices(),
                (float) getPosition().x,
                (float) getPosition().y,
                (float) getSize().x,
                (float) getSize().y,
                CORNER_RADIUS,
                255,
                new Color(30, 30, 30)
        );

        // Draw list box
        float listBoxX = (float) (getPosition().x + getSize().x - LIST_BOX_WIDTH - LIST_BOX_PADDING);
        float listBoxY = (float) (getPosition().y + (getSize().y - LIST_BOX_HEIGHT) / 2);

        // Draw list box background
        RenderUtil.drawRectShader(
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
                new Color(255, 255, 255).getRGB()
        );

        // Draw current value
        String currentValue = setting.getValue() != null ? setting.getValue().toString() : "None";
        float valueX = listBoxX + TEXT_PADDING;
        float valueY = listBoxY + (LIST_BOX_HEIGHT - FontUtil.regular12.getFontHeight(currentValue)) / 2;

        FontUtil.regular12.drawString(
                context.getMatrices(),
                currentValue,
                valueX,
                valueY,
                new Color(200, 200, 200).getRGB()
        );

        // Draw dropdown if expanded
        if (expandAnimation.getAnimationFactor() > 0) {
            float dropdownStartY = (float) (getPosition().y + getSize().y);
            float currentDropdownY = dropdownStartY;

            List<T> modes = setting.getModes();
            for (int i = 0; i < modes.size(); i++) {
                T mode = modes.get(i);
                float dropdownHeight = DROPDOWN_ITEM_HEIGHT * (float) expandAnimation.getAnimationFactor();

                boolean itemHovered = isDropdownItemHovered(mouseX, mouseY, currentDropdownY, dropdownHeight);

                // Draw dropdown item background
                RenderUtil.drawRectShader(
                        context.getMatrices(),
                        (float) getPosition().x,
                        currentDropdownY,
                        (float) getSize().x,
                        dropdownHeight,
                        i == modes.size() - 1 ? CORNER_RADIUS : 0,
                        255,
                        itemHovered ? new Color(40, 40, 40) : new Color(30, 30, 30)
                );

                // Draw mode name
                if (expandAnimation.getAnimationFactor() > 0.5f) {
                    String modeName = mode.toString();
                    FontUtil.regular12.drawString(
                            context.getMatrices(),
                            modeName,
                            (float) getPosition().x + TEXT_PADDING,
                            currentDropdownY + (dropdownHeight - FontUtil.regular12.getFontHeight(modeName)) / 2,
                            mode.equals(setting.getValue()) ?
                                    ColorUtil.getClientColorInterpolation()[0].getRGB() :
                                    new Color(200, 200, 200).getRGB()
                    );
                }

                currentDropdownY += dropdownHeight + DROPDOWN_PADDING;
            }
        }
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (setting.getHideIf() != null && setting.getHideIf().getAsBoolean()) {
            return;
        }

        if (button == 0) {
            if (isMainButtonHovered(mouseX, mouseY)) {
                expanded = !expanded;
                expandAnimation.setState(expanded);
            } else if (expanded) {
                float dropdownStartY = (float) (getPosition().y + getSize().y);
                float currentDropdownY = dropdownStartY;

                List<T> modes = setting.getModes();
                for (T mode : modes) {
                    float dropdownHeight = DROPDOWN_ITEM_HEIGHT * (float) expandAnimation.getAnimationFactor();

                    if (isDropdownItemHovered(mouseX, mouseY, currentDropdownY, dropdownHeight)) {
                        setting.setValue(mode);
                        expanded = false;
                        expandAnimation.setState(false);
                        break;
                    }

                    currentDropdownY += dropdownHeight + DROPDOWN_PADDING;
                }
            }
        }
    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {
        // Not needed for list button
    }

    private boolean isMainButtonHovered(double mouseX, double mouseY) {
        return mouseX >= getPosition().x &&
                mouseX <= getPosition().x + getSize().x &&
                mouseY >= getPosition().y &&
                mouseY <= getPosition().y + getSize().y;
    }

    private boolean isDropdownItemHovered(double mouseX, double mouseY, double itemY, double itemHeight) {
        return mouseX >= getPosition().x &&
                mouseX <= getPosition().x + getSize().x &&
                mouseY >= itemY &&
                mouseY <= itemY + itemHeight;
    }

    private boolean isHovered2(double mouseX, double mouseY) {
        return mouseX >= getPosition().x &&
                mouseX <= getPosition().x + getSize().x &&
                mouseY >= getPosition().y &&
                mouseY <= getPosition().y + getSize().y + (getTotalDropdownHeight() * expandAnimation.getAnimationFactor());
    }

    private float getTotalDropdownHeight() {
        return (DROPDOWN_ITEM_HEIGHT * setting.getModes().size()) +
                (DROPDOWN_PADDING * (setting.getModes().size() - 1));
    }

    public boolean isExpanded() {
        return expanded;
    }

    public void setExpanded(boolean expanded) {
        this.expanded = expanded;
        this.expandAnimation.setState(expanded);
    }
}