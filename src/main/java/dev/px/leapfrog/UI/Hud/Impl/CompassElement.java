package dev.px.leapfrog.UI.Hud.Impl;

import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ColorSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.util.math.MatrixStack;

import java.awt.Color;

@Element.ElementInterface(name = "Compass", description = "Direction Compass", x = 400, y = 10)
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

        // Use the global background system
        renderBackground(matrices, x, y, elemWidth, height);

        float yaw = mc.player.getYaw() % 360;
        if (yaw < 0) yaw += 360;
        yaw = 360 - yaw;

        float center = x + elemWidth / 2;

        // Draw center marker line
        RenderUtil.drawLine(matrices, center, y + 3, center, y + height - 3, 1.0f, markerColor.getValue().getRGB());

        // Draw direction markers
        for (int i = 0; i < 360; i += 15) {
            float markerPos = center + ((i - yaw) * elemWidth / 90f);

            while (markerPos < x - elemWidth) markerPos += (elemWidth * 4);
            while (markerPos > x + elemWidth * 2) markerPos -= (elemWidth * 4);

            if (markerPos >= x && markerPos <= x + elemWidth) {
                if (i % 90 == 0 && showCardinalDirections.getValue()) {
                    // Main cardinal directions (N, E, S, W)
                    int dirIndex = (i / 45) % 8;
                    String dir = directions[dirIndex];
                    float textWidth = getTextWidth(dir);

                    renderText(matrices, dir, markerPos - textWidth / 2, y + 3, directionColor.getValue().getRGB());

                    RenderUtil.drawLine(matrices, markerPos, y + 10, markerPos, y + height - 4, 1.0f, directionColor.getValue().getRGB());
                }
                else if (i % 45 == 0 && i % 90 != 0 && showCardinalDirections.getValue()) {
                    // Intermediate directions (NE, SE, SW, NW)
                    int dirIndex = (i / 45) % 8;
                    String dir = directions[dirIndex];
                    float textWidth = getTextWidth(dir);

                    int alpha = 180;
                    Color fadedColor = new Color(
                            directionColor.getValue().getRed(),
                            directionColor.getValue().getGreen(),
                            directionColor.getValue().getBlue(),
                            alpha);

                    renderText(matrices, dir, markerPos - textWidth / 2, y + 3, fadedColor.getRGB());

                    RenderUtil.drawLine(matrices, markerPos, y + 10, markerPos, y + height - 4, 1.0f, fadedColor.getRGB());
                }
                else if (i % 15 == 0) {
                    // Small tick marks for 15-degree intervals
                    int alpha = 120;
                    Color fadedColor = new Color(
                            directionColor.getValue().getRed(),
                            directionColor.getValue().getGreen(),
                            directionColor.getValue().getBlue(),
                            alpha);

                    RenderUtil.drawLine(matrices, markerPos, y + height - 6, markerPos, y + height - 3, 1.0f, fadedColor.getRGB());
                }
            }
        }

        // Draw degree display
        if (showDegrees.getValue()) {
            float displayYaw = mc.player.getYaw() % 360;
            if (displayYaw < 0) displayYaw += 360;

            String degreeText = String.format("%d°", Math.round(displayYaw));
            float degreeWidth = getTextWidth(degreeText);
            renderText(matrices, degreeText, x + elemWidth / 2 - degreeWidth / 2, y + height - 15,
                    directionColor.getValue().getRGB());
        }
    }
}