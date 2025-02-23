package dev.px.leapfrog.UI.GUI.CSGOGUI.Components.Setting.Impl;

import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.UI.GUI.CSGOGUI.Components.Setting.SettingButton;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Font.FontUtil;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import dev.px.leapfrog.Setting.Mode;

import java.awt.Color;

public class ModeButton extends SettingButton<Mode<?>> {

    private static final float CORNER_RADIUS = 4f;
    private static final float TEXT_PADDING = 5f;
    private static final float MODE_BOX_WIDTH = 60f;
    private static final float MODE_BOX_HEIGHT = 12f;
    private static final float MODE_BOX_PADDING = 5f;
    private static final float DROPDOWN_SPACING = 2f;

    private final ModeSetting setting;
    private boolean open = false;
    private float baseHeight;
    private float expandedHeight;
    private HeightChangeListener heightChangeListener;

    public interface HeightChangeListener {
        void onHeightChanged();
    }
    public void setHeightChangeListener(HeightChangeListener listener) {
        this.heightChangeListener = listener;
    }

    public ModeButton(Vec2d position, Vec2d size, ModeSetting setting) {
        super(position, size, setting);
        this.setting = setting;
        this.baseHeight = (float) size.y;
        updateExpandedHeight();
    }

    private void updateExpandedHeight() {
        // Calculate height for dropdown: base height + (height of each mode + spacing) * (number of modes - 1)
        int visibleModes = (int) setting.getModes().stream().filter(mode -> mode != setting.getValue()).count();
        this.expandedHeight = baseHeight + (MODE_BOX_HEIGHT + DROPDOWN_SPACING) * visibleModes;
    }

    @Override
    public void draw(DrawContext context, double mouseX, double mouseY, float delta) {
        float currentHeight = open ? expandedHeight : baseHeight;
        boolean isHovered = isHovered2(mouseX, mouseY);

        // Draw hover effect
        if (isHovered) {
            RenderUtil.drawRectShader(
                    context.getMatrices(),
                    (float) getPosition().x - 1f,
                    (float) getPosition().y - 1f,
                    (float) getSize().x + 2f,
                    currentHeight + 2f,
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
                currentHeight,
                CORNER_RADIUS,
                255,
                new Color(30, 30, 30)
        );

        // Draw mode box
        float modeBoxX = (float) (getPosition().x + getSize().x - MODE_BOX_WIDTH - MODE_BOX_PADDING);
        float modeBoxY = (float) (getPosition().y + (baseHeight - MODE_BOX_HEIGHT) / 2);

        // Draw mode box background
        RenderUtil.drawRectShader(
                context.getMatrices(),
                modeBoxX,
                modeBoxY,
                MODE_BOX_WIDTH,
                MODE_BOX_HEIGHT,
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
                (float) getPosition().y + (baseHeight / 2) - (FontUtil.regular_bold16.getFontHeight(settingName) / 2),
                Color.WHITE.getRGB()
        );

        // Draw current mode
        String currentMode = setting.getValue().getName();
        float modeTextWidth = FontUtil.regular12.getStringWidth(currentMode);
        float modeTextX = modeBoxX + (MODE_BOX_WIDTH - modeTextWidth) / 2;
        float modeTextY = modeBoxY + (MODE_BOX_HEIGHT - FontUtil.regular12.getFontHeight(currentMode)) / 2;

        FontUtil.regular12.drawString(
                context.getMatrices(),
                currentMode,
                modeTextX,
                modeTextY,
                new Color(200, 200, 200).getRGB()
        );

        // Draw dropdown if open
        if (open) {
            float dropdownY = modeBoxY + MODE_BOX_HEIGHT + DROPDOWN_SPACING;
            for (Mode<?> mode : setting.getModes()) {
                if (mode == setting.getValue()) continue;

                boolean modeHovered = mouseX >= modeBoxX &&
                        mouseX <= modeBoxX + MODE_BOX_WIDTH &&
                        mouseY >= dropdownY &&
                        mouseY <= dropdownY + MODE_BOX_HEIGHT;

                // Draw mode option background
                RenderUtil.drawRectShader(
                        context.getMatrices(),
                        modeBoxX,
                        dropdownY,
                        MODE_BOX_WIDTH,
                        MODE_BOX_HEIGHT,
                        CORNER_RADIUS,
                        255,
                        modeHovered ? new Color(35, 35, 35) : new Color(25, 25, 25)
                );

                // Draw mode name
                String modeName = mode.getName();
                float modeNameWidth = FontUtil.regular12.getStringWidth(modeName);
                FontUtil.regular12.drawString(
                        context.getMatrices(),
                        modeName,
                        modeBoxX + (MODE_BOX_WIDTH - modeNameWidth) / 2,
                        dropdownY + (MODE_BOX_HEIGHT - FontUtil.regular12.getFontHeight(modeName)) / 2,
                        new Color(200, 200, 200).getRGB()
                );

                dropdownY += MODE_BOX_HEIGHT + DROPDOWN_SPACING;
            }
        }
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            float modeBoxX = (float) (getPosition().x + getSize().x - MODE_BOX_WIDTH - MODE_BOX_PADDING);
            float modeBoxY = (float) (getPosition().y + (baseHeight - MODE_BOX_HEIGHT) / 2);

            // Check if clicked on the mode box
            if (mouseX >= modeBoxX &&
                    mouseX <= modeBoxX + MODE_BOX_WIDTH &&
                    mouseY >= modeBoxY &&
                    mouseY <= modeBoxY + MODE_BOX_HEIGHT) {
                open = !open;
                if (heightChangeListener != null) {
                    heightChangeListener.onHeightChanged();
                }
                return;
            }


            // Check if clicked on a dropdown option
            if (open) {
                float dropdownY = modeBoxY + MODE_BOX_HEIGHT + DROPDOWN_SPACING;
                for (Mode<?> mode : setting.getModes()) {
                    if (mode == setting.getValue()) continue;

                    if (mouseX >= modeBoxX &&
                            mouseX <= modeBoxX + MODE_BOX_WIDTH &&
                            mouseY >= dropdownY &&
                            mouseY <= dropdownY + MODE_BOX_HEIGHT) {
                        setting.update(mode);
                        open = false;
                        return;
                    }

                    dropdownY += MODE_BOX_HEIGHT + DROPDOWN_SPACING;
                }
            }
        }
    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {
        // No specific release handling needed
    }

    private boolean isHovered2(double mouseX, double mouseY) {
        float currentHeight = open ? expandedHeight : baseHeight;
        return mouseX >= getPosition().x &&
                mouseX <= getPosition().x + getSize().x &&
                mouseY >= getPosition().y &&
                mouseY <= getPosition().y + currentHeight;
    }

    public float getCurrentHeight() {
        return open ? expandedHeight : baseHeight;
    }
}