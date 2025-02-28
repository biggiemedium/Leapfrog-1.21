package dev.px.leapfrog.UI.Hud.Impl;

import dev.px.leapfrog.Setting.Impl.*;
import dev.px.leapfrog.UI.Hud.API.Anchor;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.util.math.MatrixStack;

import java.awt.Color;
import java.text.DecimalFormat;
import java.util.LinkedList;
import java.util.HashMap;
import java.util.Map;

@Element.ElementInterface(name = "Speed", x = 5, y = 65, anchor = Anchor.TOP_LEFT)
public class SpeedElement extends Element {

    private static final Map<String, Double> CONVERSION_FACTORS = new HashMap<>();
    private static final Map<String, String> UNIT_LABELS = new HashMap<>();

    static {
        CONVERSION_FACTORS.put("KMH", 3.6);
        CONVERSION_FACTORS.put("BPS", 1.0);

        UNIT_LABELS.put("KMH", "km/h");
        UNIT_LABELS.put("BPS", "b/s");
    }

    // Settings
    private final BooleanSetting showUnit = new BooleanSetting("Show Unit", this, true);
    private final BooleanSetting showPrefix = new BooleanSetting("Show Prefix", this, true);
    private final ModeSetting speedMode = new ModeSetting("Speed Mode", this)
            .add(new SubMode("KMH"))
            .add(new SubMode("BPS"))
            .setDefault("KMH");
    private final NumberSetting decimalPlaces = new NumberSetting("Decimal Places", this, 2, 0, 4, 1);

    // Graph settings
    private final BooleanSetting showGraph = new BooleanSetting("Show Graph", this, true);
    private final BooleanSetting useClientColors = new BooleanSetting("Use Client Colors", this, true,
            () -> !showGraph.getValue());
    private final NumberSetting graphWidth = new NumberSetting("Graph Width", this, 60, 30, 120, 1,
            () -> !showGraph.getValue());
    private final NumberSetting graphHeight = new NumberSetting("Graph Height", this, 20, 10, 40, 1,
            () -> !showGraph.getValue());
    private final NumberSetting sampleSize = new NumberSetting("Sample Size", this, 20, 5, 50, 1,
            () -> !showGraph.getValue());
    private final NumberSetting lineThickness = new NumberSetting("Line Thickness", this, 1.5f, 0.5f, 3.0f, 0.5f,
            () -> !showGraph.getValue());
    private final ColorSetting graphLineColor = new ColorSetting("Graph Line Color", this, new Color(0, 200, 255),
            () -> !showGraph.getValue() || useClientColors.getValue());
    private final ColorSetting graphBgColor = new ColorSetting("Graph Background", this, new Color(20, 20, 20, 180),
            () -> !showGraph.getValue());

    private final LinkedList<Double> speedHistory = new LinkedList<>();
    private double lastX;
    private double lastZ;
    private long lastTime;
    private double currentSpeed;
    private DecimalFormat df;
    private String cachedSpeedText;

    public SpeedElement() {
        super();
        this.lastX = 0;
        this.lastZ = 0;
        this.lastTime = 0;
        this.currentSpeed = 0;
        updateSize();
    }

    private void updateSize() {
        if (showGraph.getValue()) {
            String speedText = getSpeedText();
            cachedSpeedText = speedText;

            float textWidth = HUDFont.getStringWidth(speedText) + 10;

            float actualWidth = Math.max(graphWidth.getValue().floatValue(), textWidth);

            setSize(new Vec2d(actualWidth, graphHeight.getValue().doubleValue() + HUDFont.getFontHeight(speedText) + 2));
        } else {
            String speedText = getSpeedText();
            cachedSpeedText = speedText;

            setSize(new Vec2d(HUDFont.getStringWidth(speedText), HUDFont.getFontHeight(speedText)));
        }
    }

    @Override
    public void render(MatrixStack matrices, double mouseX, double mouseY, float delta) {
        updateSpeed();
        updateSize();

        float x = (float) getPosition().x;
        float y = (float) getPosition().y;

        if (showGraph.getValue()) {
            float width = (float) getSize().x; // Use the actual calculated width
            float height = graphHeight.getValue().floatValue();
            float textHeight = HUDFont.getFontHeight(cachedSpeedText);
            float totalHeight = height + textHeight + 2; // 2 pixels padding between text and graph

            // Draw background for graph + text
            drawBackground(matrices, x, y, width, totalHeight, 4, 200,
                    graphBgColor.getValue(), graphBgColor.getValue(),
                    graphBgColor.getValue(), graphBgColor.getValue());

            // Draw the text at the top of the element - centered if there's room
            float textWidth = HUDFont.getStringWidth(cachedSpeedText);
            float textX = x + 5;

            // If the text is shorter than the graph, center it
            if (textWidth < width - 10) {
                textX = x + (width - textWidth) / 2;
            }

            float textY = y + 2; // Small padding at the top
            HUDFont.drawString(matrices, cachedSpeedText, textX, textY, Color.WHITE.getRGB());

            // Draw the speed graph below the text
            float graphY = y + textHeight + 2; // Position graph below text with padding
            renderSpeedGraph(matrices, x, graphY, width, height);
        } else {
            // Just draw the text
            HUDFont.drawString(matrices, cachedSpeedText, x, y, Color.WHITE.getRGB());
        }
    }

    private void renderSpeedGraph(MatrixStack matrices, float x, float y, float width, float height) {
        if (speedHistory.isEmpty()) return;

        int samples = Math.min(speedHistory.size(), sampleSize.getValue().intValue());
        float pointSpacing = width / (samples - 1);

        // Find max speed in history for scaling
        double maxSpeed = 0.1; // Minimum to avoid division by zero
        for (Double speed : speedHistory) {
            double adjustedSpeed = speed * getConversionFactor();
            maxSpeed = Math.max(maxSpeed, adjustedSpeed);
        }

        // Get line color - either from client colors or custom setting
        Color lineColor;
        if (useClientColors.getValue()) {
            lineColor = Leapfrog.COLOR.getClientColor().getMainColor();
        } else {
            lineColor = graphLineColor.getValue();
        }

        // Draw baseline (zero line)
        RenderUtil.drawLine(matrices,
                x + 2, y + height - 2,
                x + width - 2, y + height - 2,
                0.5f, new Color(255, 255, 255, 40).getRGB());

        // Draw connecting lines between points
        float prevX = 0;
        float prevY = 0;

        // We'll use the last 'samples' entries for a smoother graph
        int startIndex = Math.max(0, speedHistory.size() - samples);

        for (int i = 0; i < samples; i++) {
            if (startIndex + i >= speedHistory.size()) break;

            double speed = speedHistory.get(startIndex + i);
            speed *= getConversionFactor();

            float pointX = x + 2 + (i * pointSpacing);
            // Invert Y calculation to make higher speeds go up
            float pointY = y + height - 2 - (float)((speed / maxSpeed) * (height - 4));

            // Draw line connecting to previous point (if not first point)
            if (i > 0) {
                // If using client colors, create a gradient effect along the line
                Color currentColor = lineColor;
                if (useClientColors.getValue()) {
                    float progress = (float)i / (float)(samples - 1);
                    currentColor = interpolateColor(
                            Leapfrog.COLOR.getClientColor().getMainColor(),
                            Leapfrog.COLOR.getClientColor().getAlternativeColor(),
                            progress
                    );
                }

                RenderUtil.drawLine(matrices, prevX, prevY, pointX, pointY,
                        lineThickness.getValue().floatValue(), currentColor.getRGB());
            }

            // Store for next iteration
            prevX = pointX;
            prevY = pointY;
        }
    }

    private Color interpolateColor(Color color1, Color color2, float progress) {
        float inverseProgress = 1 - progress;
        int r = (int)(color1.getRed() * inverseProgress + color2.getRed() * progress);
        int g = (int)(color1.getGreen() * inverseProgress + color2.getGreen() * progress);
        int b = (int)(color1.getBlue() * inverseProgress + color2.getBlue() * progress);
        return new Color(r, g, b);
    }

    private double getConversionFactor() {
        String currentMode = speedMode.getValue().getName();
        return CONVERSION_FACTORS.getOrDefault(currentMode, 1.0);
    }

    private String getUnitLabel() {
        String currentMode = speedMode.getValue().getName();
        return UNIT_LABELS.getOrDefault(currentMode, "b/s");
    }

    private String getSpeedText() {
        if (df == null || df.getMaximumFractionDigits() != decimalPlaces.getValue().intValue()) {
            StringBuilder pattern = new StringBuilder("0");
            if (decimalPlaces.getValue().intValue() > 0) {
                pattern.append(".");
                pattern.append("0".repeat(decimalPlaces.getValue().intValue()));
            }
            df = new DecimalFormat(pattern.toString());
        }

        // Convert to selected unit
        double displaySpeed = currentSpeed * getConversionFactor();

        String speedText = df.format(displaySpeed);
        String prefix = showPrefix.getValue() ? "[Speed] " : "";
        String unit = showUnit.getValue() ? " " + getUnitLabel() : "";

        return prefix + speedText + unit;
    }

    private void updateSpeed() {
        if (mc.player == null) {
            // Don't reset values here, just return
            return;
        }

        // Get current position and time
        double currentX = mc.player.getX();
        double currentZ = mc.player.getZ();
        long currentTime = System.currentTimeMillis();

        // On first update, initialize values but don't calculate speed
        if (lastTime == 0) {
            lastX = currentX;
            lastZ = currentZ;
            lastTime = currentTime;
            return;
        }

        // Calculate time elapsed in seconds
        double timeElapsed = (currentTime - lastTime) / 1000.0;

        // Only update if enough time has passed (avoid too frequent updates)
        if (timeElapsed >= 0.05) { // Update every 50ms
            // Calculate distance moved on horizontal plane (x, z)
            double distanceX = currentX - lastX;
            double distanceZ = currentZ - lastZ;
            double distance = Math.sqrt(distanceX * distanceX + distanceZ * distanceZ);

            // Calculate speed in blocks per second
            double newSpeed = distance / timeElapsed;

            // Apply smoothing to avoid jitter
            currentSpeed = currentSpeed * 0.5 + newSpeed * 0.5;

            // Update history
            speedHistory.add(currentSpeed);
            while (speedHistory.size() > sampleSize.getValue().intValue()) {
                speedHistory.removeFirst();
            }

            // Update last values
            lastX = currentX;
            lastZ = currentZ;
            lastTime = currentTime;
        }
    }
}