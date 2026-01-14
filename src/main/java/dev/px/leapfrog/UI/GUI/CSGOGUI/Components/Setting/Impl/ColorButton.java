package dev.px.leapfrog.UI.GUI.CSGOGUI.Components.Setting.Impl;

import dev.px.leapfrog.Setting.Impl.ColorSetting;
import dev.px.leapfrog.UI.GUI.CSGOGUI.Components.Setting.SettingButton;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Font.FontUtil;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.gui.DrawContext;

import java.awt.Color;

public class ColorButton extends SettingButton<Color> {

    private static final float CORNER_RADIUS = 4f;
    private static final float TEXT_PADDING = 5f;
    private static final float ALPHA_SLIDER_WIDTH = 6f;
    private static final float ALPHA_SLIDER_FILLED_WIDTH = 3f; // New constant for the filled portion
    private static final float COLOR_DISPLAY_SIZE = 20f;
    private static final float COLOR_SLIDER_WIDTH = 80f;
    private static final float COLOR_PREVIEW_HEIGHT = 20f;
    private static final float COMPONENT_SPACING = 5f;

    private final ColorSetting setting;
    private final float settingHeight;
    private boolean dragging = false;
    private boolean draggingAlpha = false;

    public ColorButton(Vec2d position, Vec2d size, ColorSetting setting) {
        super(position, size, setting);
        this.setting = setting;
        this.settingHeight = 40f;
    }

    @Override
    public void draw(DrawContext context, double mouseX, double mouseY, float delta) {

        boolean isHovered = isHovered2(mouseX, mouseY);
        if (isHovered) {
            RenderUtil.drawRoundedRectShader(
                    context.getMatrices(),
                    (float) getPosition().x - 1f,
                    (float) getPosition().y - 1f,
                    (float) getSize().x + 2f,
                    settingHeight + 2f,
                    CORNER_RADIUS,
                    255,
                    Color.WHITE
            );
        }

        // Background
        RenderUtil.drawRoundedRectShader(
                context.getMatrices(),
                (float) getPosition().x,
                (float) getPosition().y,
                (float) getSize().x,
                settingHeight,
                CORNER_RADIUS,
                255,
                new Color(30, 30, 30)
        );

        // Setting name
        FontUtil.regular_bold16.drawString(
                context.getMatrices(),
                setting.getName(),
                getPosition().x + TEXT_PADDING,
                getPosition().y + TEXT_PADDING,
                Color.WHITE.getRGB()
        );

        // Color picker area
        float previewX = (float) (getPosition().x + getSize().x - COLOR_SLIDER_WIDTH - 45);
        float previewY = (float) getPosition().y + 10;
        float previewHeight = COLOR_PREVIEW_HEIGHT;

        // Draw base background
        RenderUtil.drawRoundedRectShader(
                context.getMatrices(),
                previewX,
                previewY,
                COLOR_SLIDER_WIDTH,
                previewHeight,
                CORNER_RADIUS,
                255,
                new Color(20, 20, 20)
        );

        // Draw horizontal color gradient.json strips
        int strips = 50;
        float stripWidth = COLOR_SLIDER_WIDTH / strips;

        for (int i = 0; i < strips; i++) {
            float hue = (float) i / strips;

            for (int j = 0; j < previewHeight; j++) {
                float brightness = 1.0f - ((float) j / previewHeight);
                Color stripColor = Color.getHSBColor(hue, 1.0f, brightness);

                RenderUtil.drawRoundedRectShader(
                        context.getMatrices(),
                        previewX + (i * stripWidth),
                        previewY + j,
                        stripWidth,
                        1,
                        0,
                        255,
                        stripColor
                );
            }
        }

        // Alpha slider
        float alphaSliderX = previewX + COLOR_SLIDER_WIDTH + COMPONENT_SPACING;
        float alphaSliderY = previewY;
        float alphaSliderHeight = previewHeight;

        // Draw alpha slider background (checkerboard pattern simulation)
        RenderUtil.drawRoundedRectShader(
                context.getMatrices(),
                alphaSliderX,
                alphaSliderY,
                ALPHA_SLIDER_WIDTH,
                alphaSliderHeight,
                CORNER_RADIUS,
                255,
                new Color(20, 20, 20)
        );

        // Draw alpha gradient.json - Now using the thinner width and centered
        float alphaSliderCenterX = alphaSliderX + (ALPHA_SLIDER_WIDTH - ALPHA_SLIDER_FILLED_WIDTH) / 2;
        for (int i = 0; i < alphaSliderHeight; i++) {
            float alpha = 1.0f - ((float) i / alphaSliderHeight);
            RenderUtil.drawRoundedRectShader(
                    context.getMatrices(),
                    alphaSliderCenterX,
                    alphaSliderY + i,
                    ALPHA_SLIDER_FILLED_WIDTH,
                    1,
                    0,
                    255,
                    new Color(200, 200, 200, (int)(alpha * 255))
            );
        }

        // Draw alpha slider indicator
        float alphaIndicatorY = alphaSliderY + (1.0f - (setting.getValue().getAlpha() / 255f)) * alphaSliderHeight;
        RenderUtil.drawRoundedRectShader(
                context.getMatrices(),
                alphaSliderX - 2,
                alphaIndicatorY - 1,
                ALPHA_SLIDER_WIDTH + 4,
                2,
                6f,
                255,
                Color.WHITE
        );

        // Current color display
        float displayX = alphaSliderX + ALPHA_SLIDER_WIDTH + COMPONENT_SPACING;
        float displayY = previewY;

        // Draw checkerboard background (for alpha visualization)
        RenderUtil.drawRoundedRectShader(
                context.getMatrices(),
                displayX,
                displayY,
                COLOR_DISPLAY_SIZE,
                COLOR_DISPLAY_SIZE,
                CORNER_RADIUS,
                255,
                new Color(20, 20, 20)
        );

        // Draw current color
        RenderUtil.drawRoundedRectShader(
                context.getMatrices(),
                displayX,
                displayY,
                COLOR_DISPLAY_SIZE,
                COLOR_DISPLAY_SIZE,
                CORNER_RADIUS,
                setting.getValue().getAlpha(),
                setting.getValue()
        );

        // Draw color picker indicator
        float indicatorSize = 3;
        Color currentColor = setting.getValue();
        float[] hsb = Color.RGBtoHSB(currentColor.getRed(), currentColor.getGreen(), currentColor.getBlue(), null);
        float indicatorX = previewX + (hsb[0] * COLOR_SLIDER_WIDTH) - (indicatorSize / 2);
        float indicatorY = previewY + ((1 - hsb[2]) * previewHeight) - (indicatorSize / 2);

        // Draw indicator outline
        RenderUtil.drawRoundedRectShader(
                context.getMatrices(),
                indicatorX - 1,
                indicatorY - 1,
                indicatorSize + 2,
                indicatorSize + 2,
                1f,
                255,
                Color.WHITE
        );

        // Draw indicator
        RenderUtil.drawRoundedRectShader(
                context.getMatrices(),
                indicatorX,
                indicatorY,
                indicatorSize,
                indicatorSize,
                1f,
                255,
                currentColor
        );

        if (dragging && isMouseOverPreview(mouseX, mouseY, previewX, previewY, COLOR_SLIDER_WIDTH, previewHeight)) {
            float hue = (float) ((mouseX - previewX) / COLOR_SLIDER_WIDTH);
            float saturation = 1.0f;
            float brightness = 1.0f - (float) ((mouseY - previewY) / previewHeight);

            hue = Math.max(0, Math.min(1, hue));
            brightness = Math.max(0, Math.min(1, brightness));

            Color newColor = Color.getHSBColor(hue, saturation, brightness);
            // Preserve alpha when changing color
            setting.setValue(new Color(newColor.getRed(), newColor.getGreen(), newColor.getBlue(), setting.getValue().getAlpha()));
        }

        if (draggingAlpha && isMouseOverAlphaSlider(mouseX, mouseY, alphaSliderX, alphaSliderY, ALPHA_SLIDER_WIDTH, alphaSliderHeight)) {
            float alpha = 1.0f - (float) ((mouseY - alphaSliderY) / alphaSliderHeight);
            alpha = Math.max(0, Math.min(1, alpha));
            Color currentValue = setting.getValue();
            setting.setValue(new Color(currentValue.getRed(), currentValue.getGreen(), currentValue.getBlue(), (int)(alpha * 255)));
        }
    }

    private boolean isMouseOverPreview(double mouseX, double mouseY, float x, float y, float width, float height) {
        return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
    }

    private boolean isMouseOverAlphaSlider(double mouseX, double mouseY, float x, float y, float width, float height) {
        return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        float previewX = (float) (getPosition().x + getSize().x - COLOR_SLIDER_WIDTH - 45);
        float previewY = (float) getPosition().y + 10;
        float previewHeight = COLOR_PREVIEW_HEIGHT;

        float alphaSliderX = previewX + COLOR_SLIDER_WIDTH + COMPONENT_SPACING;
        float alphaSliderY = previewY;
        float alphaSliderHeight = previewHeight;

        if (isMouseOverPreview(mouseX, mouseY, previewX, previewY, COLOR_SLIDER_WIDTH, previewHeight)) {
            dragging = true;
        } else if (isMouseOverAlphaSlider(mouseX, mouseY, alphaSliderX, alphaSliderY, ALPHA_SLIDER_WIDTH, alphaSliderHeight)) {
            draggingAlpha = true;
        }
    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {
        dragging = false;
        draggingAlpha = false;
    }

    private boolean isHovered2(double mouseX, double mouseY) {
        return mouseX >= getPosition().x &&
                mouseX <= getPosition().x + getSize().x &&
                mouseY >= getPosition().y &&
                mouseY <= getPosition().y + settingHeight;
    }
}