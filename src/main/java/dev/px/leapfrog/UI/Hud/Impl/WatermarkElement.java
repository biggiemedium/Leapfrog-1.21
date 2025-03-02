package dev.px.leapfrog.UI.Hud.Impl;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Setting.Impl.*;
import dev.px.leapfrog.UI.Hud.API.Anchor;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.util.math.MatrixStack;

import java.awt.*;

@Element.ElementInterface(name = "Watermark", description = "Leapfrog Client", x = 5, y = 5, anchor = Anchor.TOP_LEFT)
public class WatermarkElement extends Element {

    // Settings for display options
    private final BooleanSetting showVersion = new BooleanSetting("Show Version", this, true);
    private final BooleanSetting showMinimalist = new BooleanSetting("Minimalist", this, false);
    private final BooleanSetting showBackground = new BooleanSetting("Show Background", this, true);
    private final BooleanSetting useClientColors = new BooleanSetting("Use Client Colors", this, true);

    // Colors for the watermark
    private final ColorSetting textColor = new ColorSetting("Text Color", this, Color.WHITE);
    private final ColorSetting accentColor = new ColorSetting("Accent Color", this, new Color(0, 200, 255),
            () -> !useClientColors.getValue());

    // Appearance settings
    private final NumberSetting backgroundRadius = new NumberSetting("Corner Radius", this, 4, 0, 10, 0.5f,
            () -> showBackground.getValue());
    private final NumberSetting backgroundOpacity = new NumberSetting("Background Opacity", this, 160, 0, 255, 0,
            () -> showBackground.getValue());

    // Cache for performance
    private String cachedVersionString = "";
    private long lastUpdate = 0;

    public WatermarkElement() {
        super();
        updateSize();
    }

    private void updateCachedValues() {
        long currentTime = System.currentTimeMillis();
        // Update cached values every 1000ms
        if (currentTime - lastUpdate > 1000) {
            cachedVersionString = Leapfrog.VERSION;
            lastUpdate = currentTime;
        }
    }

    private void updateSize() {
        String displayText = getDisplayText();
        // Add padding to width and height
        float padding = showBackground.getValue() ? 10 : 0;
        setSize(new Vec2d(
                HUDFont.getStringWidth(displayText) + padding,
                HUDFont.getFontHeight(displayText) + (padding * 0.6f)
        ));
    }

    @Override
    public void render(MatrixStack matrices, double mouseX, double mouseY, float delta) {
        updateCachedValues();
        updateSize();

        float x = (float) getPosition().x;
        float y = (float) getPosition().y;
        float width = (float) getSize().x;
        float height = (float) getSize().y;

        // Draw background if enabled
        if (showBackground.getValue()) {
            float radius = backgroundRadius.getValue().floatValue();
            float alpha = backgroundOpacity.getValue().floatValue();

            if (useClientColors.getValue()) {
                Color mainColor = Leapfrog.COLOR.getClientColor().getMainColor();
                Color darkColor = new Color(
                        mainColor.getRed() / 5,
                        mainColor.getGreen() / 5,
                        mainColor.getBlue() / 5,
                        Math.min(180, mainColor.getAlpha())
                );

                // Draw a clean, minimal background
                drawBackground(matrices, x, y, width, height, radius, alpha,
                        darkColor, darkColor, darkColor, darkColor);
            } else {
                // Draw simple dark background
                Color darkColor = new Color(20, 20, 20, Math.min(180, backgroundOpacity.getValue().intValue()));
                drawBackground(matrices, x, y, width, height, radius, alpha,
                        darkColor, darkColor, darkColor, darkColor);
            }
        }

        // Draw text centered vertically and with padding if background is enabled
        String displayText = getDisplayText();
        float textX = x + (showBackground.getValue() ? 5 : 0);
        float textY = y + (height - HUDFont.getFontHeight(displayText)) / 2;

        // Use accent color for the client name part
        if (showMinimalist.getValue()) {
            // Just draw everything in one color if minimalist
            int color = useClientColors.getValue()
                    ? Leapfrog.COLOR.getClientColor().getMainColor().getRGB()
                    : textColor.getValue().getRGB();

            HUDFont.drawString(matrices, displayText, textX, textY, color);
        } else {
            // Split the text to color "Leapfrog" with accent color
            String clientName = "Leapfrog";
            String remainder = displayText.substring(clientName.length());

            // Draw client name with accent color
            int accentRGB = useClientColors.getValue()
                    ? Leapfrog.COLOR.getClientColor().getMainColor().getRGB()
                    : accentColor.getValue().getRGB();

            HUDFont.drawString(matrices, clientName, textX, textY, accentRGB);

            // Draw the rest of the text with regular color
            float remainderX = textX + HUDFont.getStringWidth(clientName);
            HUDFont.drawString(matrices, remainder, remainderX, textY, textColor.getValue().getRGB());
        }
    }

    private String getDisplayText() {
        if (showMinimalist.getValue()) {
            return "LF"; // Just show LF for minimalist mode
        }

        StringBuilder sb = new StringBuilder("Leapfrog");

        // Add version if enabled
        if (showVersion.getValue()) {
            sb.append(" v").append(cachedVersionString);
        }

        return sb.toString();
    }
}