package dev.px.leapfrog.UI.GUI.CSGOGUI.Components.Setting.Impl;

import dev.px.leapfrog.Setting.Impl.ColorSetting;
import dev.px.leapfrog.UI.GUI.CSGOGUI.Components.Setting.SettingButton;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import dev.px.leapfrog.Util.Render.Font.FontUtil;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

import java.awt.Color;

public class ColorButton extends SettingButton<Color> {

    private static final float CORNER_RADIUS = 4f;
    private static final float TEXT_PADDING = 5f;
    private static final float COLOR_PREVIEW_SIZE = 15f;
    private static final float COLOR_PREVIEW_PADDING = 5f;

    private static final Identifier COLOR_PICKER_TEXTURE = Identifier.of("leapfrog", "textures/picker.png");
    private static final float PICKER_HEIGHT_RATIO = 1f;
    private static final float EXTRA_HEIGHT = 20f;

    private final ColorSetting setting;
    private final Animation expandAnimation;
    private boolean expanded;
    private boolean dragging;
    private boolean draggingHue;

    private float selectedHue = 0f;
    private float selectedSaturation = 1f;
    private float selectedBrightness = 1f;
    private float selectedAlpha = 1f;

    public ColorButton(Vec2d position, Vec2d size, ColorSetting setting) {
        super(position, size, setting);
        this.setting = setting;
        this.expandAnimation = new Animation(200, false, Easing.CUBIC_OUT);
        this.expanded = false;
        this.dragging = false;
        this.draggingHue = false;

        Color currentColor = setting.getValue();
        float[] hsb = Color.RGBtoHSB(currentColor.getRed(), currentColor.getGreen(), currentColor.getBlue(), null);
        this.selectedHue = hsb[0];
        this.selectedSaturation = hsb[1];
        this.selectedBrightness = hsb[2];
        this.selectedAlpha = currentColor.getAlpha() / 255f;
    }

    @Override
    public void draw(DrawContext context, double mouseX, double mouseY, float delta) {
        boolean isHovered = isHovered2(mouseX, mouseY);

        // Draw hover outline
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

        // Draw setting name
        FontUtil.regular_bold16.drawString(
                context.getMatrices(),
                setting.getName(),
                (float) getPosition().x + TEXT_PADDING,
                (float) getPosition().y + TEXT_PADDING,
                Color.WHITE.getRGB()
        );

        // Draw current color preview as a circle
        float previewX = (float) (getPosition().x + getSize().x - COLOR_PREVIEW_SIZE - COLOR_PREVIEW_PADDING);
        float previewY = (float) (getPosition().y + getSize().y/2f);

        // Draw the color circle
        RenderUtil.drawCircle(
                context.getMatrices(),
                previewX + COLOR_PREVIEW_SIZE/2,
                previewY,
                COLOR_PREVIEW_SIZE/2,
                setting.getValue()
        );

        // Draw expanded color picker if active
        if (expanded) {
            float pickerWidth = (float) getSize().x;
            float pickerHeight = pickerWidth * PICKER_HEIGHT_RATIO;
            float expandedHeight = pickerHeight + EXTRA_HEIGHT;
            float pickerX = (float) getPosition().x;
            float pickerY = (float) (getPosition().y + getSize().y + 5);

            // Draw color picker background
            RenderUtil.drawRectShader(
                    context.getMatrices(),
                    pickerX,
                    pickerY,
                    pickerWidth,
                    expandedHeight,
                    CORNER_RADIUS,
                    255,
                    new Color(20, 20, 20)
            );

            // Draw saturation/brightness gradient
            for (int x = 0; x < pickerWidth; x++) {
                for (int y = 0; y < pickerHeight; y++) {
                    float saturation = x / pickerWidth;
                    float brightness = 1f - (y / pickerHeight);
                    Color color = Color.getHSBColor(selectedHue, saturation, brightness);

                    RenderUtil.drawRectShader(
                            context.getMatrices(),
                            pickerX + x,
                            pickerY + y,
                            1,
                            1,
                            0,
                            255,
                            color
                    );
                }
            }

            // Draw hue slider
            float hueSliderY = pickerY + pickerHeight + 5;
            drawHueSlider(context, pickerX, hueSliderY, pickerWidth, 10);

            // Draw selected position indicator
            float selectedX = pickerX + (selectedSaturation * pickerWidth);
            float selectedY = pickerY + ((1 - selectedBrightness) * pickerHeight);
            RenderUtil.drawCircle(
                    context.getMatrices(),
                    selectedX,
                    selectedY,
                    4,
                    Color.WHITE
            );
        }

        if (dragging) {
            updateColorFromMouse(mouseX, mouseY);
        }
        if (draggingHue) {
            updateHueFromMouse(mouseX);
        }
    }

    private void drawHueSlider(DrawContext context, float x, float y, float width, float height) {
        // Draw hue gradient
        for (int i = 0; i < width; i++) {
            float hue = i / width;
            Color color = Color.getHSBColor(hue, 1f, 1f);
            RenderUtil.drawRectShader(
                    context.getMatrices(),
                    x + i,
                    y,
                    1,
                    height,
                    0,
                    255,
                    color
            );
        }

        // Draw hue selector
        float selectorX = x + (selectedHue * width);
        RenderUtil.drawRectShader(
                context.getMatrices(),
                selectorX - 2,
                y - 2,
                4,
                height + 4,
                2,
                255,
                Color.WHITE
        );
    }

    private void updateColorFromMouse(double mouseX, double mouseY) {
        float pickerX = (float) getPosition().x;
        float pickerWidth = (float) getSize().x;
        float pickerHeight = pickerWidth * PICKER_HEIGHT_RATIO;
        float pickerY = (float) (getPosition().y + getSize().y + 5);

        float saturation = (float) ((mouseX - pickerX) / pickerWidth);
        float brightness = 1f - (float) ((mouseY - pickerY) / pickerHeight);

        saturation = Math.max(0f, Math.min(1f, saturation));
        brightness = Math.max(0f, Math.min(1f, brightness));

        this.selectedSaturation = saturation;
        this.selectedBrightness = brightness;

        updateSettingColor();
    }

    private void updateHueFromMouse(double mouseX) {
        float pickerX = (float) getPosition().x;
        float pickerWidth = (float) getSize().x;
        float hue = (float) ((mouseX - pickerX) / pickerWidth);
        this.selectedHue = Math.max(0f, Math.min(1f, hue));
        updateSettingColor();
    }

    private void updateSettingColor() {
        Color newColor = new Color(Color.HSBtoRGB(selectedHue, selectedSaturation, selectedBrightness));
        setting.setValue(new Color(
                newColor.getRed(),
                newColor.getGreen(),
                newColor.getBlue(),
                (int) (selectedAlpha * 255)
        ));
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        // Right-click toggles the color picker
        if (button == 1 && isHovered2(mouseX, mouseY)) {
            expanded = !expanded;
            expandAnimation.setState(expanded);
            return;
        }

        if (!expanded) return;

        float pickerX = (float) getPosition().x;
        float pickerWidth = (float) getSize().x;
        float pickerHeight = pickerWidth * PICKER_HEIGHT_RATIO;
        float pickerY = (float) (getPosition().y + getSize().y + 5);

        // Check if clicking in the main color area
        if (mouseX >= pickerX && mouseX <= pickerX + pickerWidth &&
                mouseY >= pickerY && mouseY <= pickerY + pickerHeight) {
            dragging = true;
            updateColorFromMouse(mouseX, mouseY);
        }

        // Check if clicking in the hue slider area
        float hueSliderY = pickerY + pickerHeight + 5;
        if (mouseX >= pickerX && mouseX <= pickerX + pickerWidth &&
                mouseY >= hueSliderY && mouseY <= hueSliderY + 10) {
            draggingHue = true;
            updateHueFromMouse(mouseX);
        }
    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {
        dragging = false;
        draggingHue = false;
    }

    public boolean isHovered2(double mouseX, double mouseY) {
        return mouseX >= getPosition().x &&
                mouseX <= getPosition().x + getSize().x &&
                mouseY >= getPosition().y &&
                mouseY <= getPosition().y + getSize().y;
    }
}