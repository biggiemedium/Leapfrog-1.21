package dev.px.leapfrog.UI.GUI.CSGOGUI.Components.Setting.Impl;

import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.UI.GUI.CSGOGUI.Components.Setting.SettingButton;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Font.FontUtil;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import dev.px.leapfrog.Setting.Mode;

import java.awt.Color;
import java.util.List;

public class ModeButton extends SettingButton<Mode<?>> {

    private static final float CORNER_RADIUS = 4f;
    private static final float TEXT_PADDING = 5f;
    private static final float MODE_BOX_WIDTH = 60f;
    private static final float MODE_BOX_HEIGHT = 12f;
    private static final float MODE_BOX_PADDING = 5f;

    private final ModeSetting setting;

    public ModeButton(Vec2d position, Vec2d size, ModeSetting setting) {
        super(position, size, setting);
        this.setting = setting;
    }

    @Override
    public void draw(DrawContext context, double mouseX, double mouseY, float delta) {
        boolean isHovered = isHovered2(mouseX, mouseY);

        // Draw hover effect
        if (isHovered) {
            RenderUtil.drawRectShader(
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

        // Draw mode box
        float modeBoxX = (float) (getPosition().x + getSize().x - MODE_BOX_WIDTH - MODE_BOX_PADDING);
        float modeBoxY = (float) (getPosition().y + (getSize().y - MODE_BOX_HEIGHT) / 2);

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
                (float) getPosition().y + (getSize().y / 2) - (FontUtil.regular_bold16.getFontHeight(settingName) / 2),
                Color.WHITE.getRGB()
        );

        // Draw current mode with < > indicators
        String currentMode = "< " + setting.getValue().getName() + " >";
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
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        float modeBoxX = (float) (getPosition().x + getSize().x - MODE_BOX_WIDTH - MODE_BOX_PADDING);
        float modeBoxY = (float) (getPosition().y + (getSize().y - MODE_BOX_HEIGHT) / 2);

        // Check if clicked on the mode box
        if (mouseX >= modeBoxX &&
                mouseX <= modeBoxX + MODE_BOX_WIDTH &&
                mouseY >= modeBoxY &&
                mouseY <= modeBoxY + MODE_BOX_HEIGHT) {

            List<Mode<?>> modes = setting.getModes();
            int currentIndex = modes.indexOf(setting.getValue());

            if (button == 0) { // Left click - next mode
                int nextIndex = (currentIndex + 1) % modes.size();
                setting.update(modes.get(nextIndex));
            } else if (button == 1) { // Right click - previous mode
                int prevIndex = (currentIndex - 1 + modes.size()) % modes.size();
                setting.update(modes.get(prevIndex));
            }
        }
    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {
        // No specific release handling needed
    }

    private boolean isHovered2(double mouseX, double mouseY) {
        return mouseX >= getPosition().x &&
                mouseX <= getPosition().x + getSize().x &&
                mouseY >= getPosition().y &&
                mouseY <= getPosition().y + getSize().y;
    }
}