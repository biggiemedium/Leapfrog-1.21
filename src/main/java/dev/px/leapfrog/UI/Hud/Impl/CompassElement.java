package dev.px.leapfrog.UI.Hud.Impl;

import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ColorSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.UI.Hud.API.Anchor;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.util.math.MatrixStack;

import java.awt.Color;

@Element.ElementInterface(name = "Compass", description = "Direction Compass", x = 400, y = 10, anchor = Anchor.TOP_CENTER)
public class CompassElement extends Element {

    private final ColorSetting markerColor = new ColorSetting("Marker Color", this, new Color(227, 219, 219));
    private final ColorSetting directionColor = new ColorSetting("Direction Color", this, new Color(255, 255, 255));
    private final BooleanSetting showCardinalDirections = new BooleanSetting("Show Cardinal Directions", this, true);
    private final BooleanSetting showDegrees = new BooleanSetting("Show Degrees", this, true);
    private final NumberSetting width = new NumberSetting("Width", this, 100, 60, 200, 0);

    private final String[] directions = {"N", "NE", "E", "SE", "S", "SW", "W", "NW"};

    public CompassElement() {
        super();
        setSize(new Vec2d(width.getValue().doubleValue(), 20));
    }

    @Override
    public void render(MatrixStack matrices, double mouseX, double mouseY, float delta) {
        if (mc.player == null) return;

        float x = (float) getPosition().x;
        float y = (float) getPosition().y;
        float elemWidth = width.getValue().floatValue();
        float height = 20;

        // Update size if width setting changed
        if (elemWidth != getSize().x) {
            setSize(new Vec2d(elemWidth, height));
        }

        // Draw background
        drawBackground(matrices, x, y, elemWidth, height, 4, 200);

        // Get player's yaw (adjusted to 0-360 degrees)
        float yaw = mc.player.getYaw() % 360;
        if (yaw < 0) yaw += 360;
        yaw = 360 - yaw; // Invert for compass direction

        // Draw the compass markers
        float center = x + elemWidth / 2;

        // Draw the center marker (current direction)
        RenderUtil.drawLine(matrices, center, y + 3, center, y + height - 3, 1.0f, markerColor.getValue().getRGB());

        // Draw cardinal directions and degree markers
        for (int i = 0; i < 360; i += 15) {
            // Calculate the position of each marker relative to the center
            float markerPos = center + ((i - yaw) * elemWidth / 90f);

            // Handle wrapping for markers that would be off-screen
            while (markerPos < x - elemWidth) markerPos += (elemWidth * 4);
            while (markerPos > x + elemWidth * 2) markerPos -= (elemWidth * 4);

            // Only draw markers that are visible within the compass width
            if (markerPos >= x && markerPos <= x + elemWidth) {
                // Cardinal directions (N, E, S, W)
                if (i % 90 == 0 && showCardinalDirections.getValue()) {
                    int dirIndex = (i / 45) % 8;
                    String dir = directions[dirIndex];
                    float textWidth = HUDFont.getStringWidth(dir);

                    // Draw text first
                    HUDFont.drawString(matrices, dir, markerPos - textWidth / 2, y + 3, directionColor.getValue().getRGB());

                    // Draw line below text
                    RenderUtil.drawLine(matrices, markerPos, y + 10, markerPos, y + height - 4, 1.0f, directionColor.getValue().getRGB());
                }
                // Ordinal directions (NE, SE, SW, NW)
                else if (i % 45 == 0 && i % 90 != 0 && showCardinalDirections.getValue()) {
                    int dirIndex = (i / 45) % 8;
                    String dir = directions[dirIndex];
                    float textWidth = HUDFont.getStringWidth(dir);

                    int alpha = 180;
                    Color fadedColor = new Color(
                            directionColor.getValue().getRed(),
                            directionColor.getValue().getGreen(),
                            directionColor.getValue().getBlue(),
                            alpha);

                    // Draw text first
                    HUDFont.drawString(matrices, dir, markerPos - textWidth / 2, y + 3, fadedColor.getRGB());

                    // Draw line below text
                    RenderUtil.drawLine(matrices, markerPos, y + 10, markerPos, y + height - 4, 1.0f, fadedColor.getRGB());
                }
                // Small tick marks for every 15 degrees
                else if (i % 15 == 0) {
                    int alpha = 120;
                    Color fadedColor = new Color(
                            directionColor.getValue().getRed(),
                            directionColor.getValue().getGreen(),
                            directionColor.getValue().getBlue(),
                            alpha);

                    // Small tick marks at the bottom only
                    RenderUtil.drawLine(matrices, markerPos, y + height - 6, markerPos, y + height - 3, 1.0f, fadedColor.getRGB());
                }
            }
        }

        if (showDegrees.getValue()) {
            // Calculate actual yaw for display (0-360)
            float displayYaw = mc.player.getYaw() % 360;
            if (displayYaw < 0) displayYaw += 360;

            String degreeText = String.format("%d°", Math.round(displayYaw));
            float degreeWidth = HUDFont.getStringWidth(degreeText);

            // Draw at bottom for better visibility
            HUDFont.drawString(matrices, degreeText, x + elemWidth / 2 - degreeWidth / 2, y + height - 15,
                    directionColor.getValue().getRGB());
        }
    }
}