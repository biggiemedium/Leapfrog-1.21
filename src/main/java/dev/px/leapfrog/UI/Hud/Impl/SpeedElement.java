package dev.px.leapfrog.UI.Hud.Impl;

import dev.px.leapfrog.Setting.Impl.*;
import dev.px.leapfrog.UI.Hud.API.DummyRenderer;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.RenderUtil;
import dev.px.leapfrog.Util.Render.NanoVG.NanoVGRenderer;
import net.minecraft.client.util.math.MatrixStack;

import java.awt.Color;
import java.text.DecimalFormat;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

@Element.ElementInterface(name = "Speed", description = "Shows player movement speed", x = 5, y = 65)
public class SpeedElement extends Element implements DummyRenderer {

    private static final Map<String, Double> CONVERSION_FACTORS = new HashMap<>();
    private static final Map<String, String> UNIT_LABELS = new HashMap<>();

    static {
        CONVERSION_FACTORS.put("KMH", 3.6);
        CONVERSION_FACTORS.put("BPS", 1.0);
        CONVERSION_FACTORS.put("MPH", 2.237);

        UNIT_LABELS.put("KMH", "km/h");
        UNIT_LABELS.put("BPS", "b/s");
        UNIT_LABELS.put("MPH", "mph");
    }

    // Background settings
    private final BooleanSetting noBackground = new BooleanSetting("No Background", this, false);

    // Display settings
    private final ModeSetting displayMode = new ModeSetting("Display Mode", this)
            .add(new SubMode("Minimal"))
            .add(new SubMode("Detailed"))
            .add(new SubMode("Graph"))
            .setDefault("Minimal");

    private final ModeSetting speedUnit = new ModeSetting("Speed Unit", this)
            .add(new SubMode("KMH"))
            .add(new SubMode("BPS"))
            .add(new SubMode("MPH"))
            .setDefault("KMH");

    private final NumberSetting decimalPlaces = new NumberSetting("Decimal Places", this, 1, 0, 3, 1);

    // Text settings
    private final BooleanSetting showLabel = new BooleanSetting("Show Label", this, true,
            () -> "Minimal".equals(displayMode.getValue().getName()));
    private final BooleanSetting showUnit = new BooleanSetting("Show Unit", this, true);

    // Graph settings (only for Graph mode)
    private final NumberSetting graphWidth = new NumberSetting("Graph Width", this, 80, 40, 150, 1,
            () -> !"Graph".equals(displayMode.getValue().getName()));
    private final NumberSetting graphHeight = new NumberSetting("Graph Height", this, 25, 15, 50, 1,
            () -> !"Graph".equals(displayMode.getValue().getName()));
    private final NumberSetting sampleCount = new NumberSetting("Sample Count", this, 30, 10, 100, 1,
            () -> !"Graph".equals(displayMode.getValue().getName()));
    private final NumberSetting lineWidth = new NumberSetting("Line Width", this, 2.0f, 1.0f, 4.0f, 0.5f,
            () -> !"Graph".equals(displayMode.getValue().getName()));

    // Color settings
    private final BooleanSetting useClientColors = new BooleanSetting("Client Colors", this, true);
    private final ColorSetting speedColor = new ColorSetting("Speed Color", this, new Color(64, 255, 64),
            () -> useClientColors.getValue());
    private final ColorSetting labelColor = new ColorSetting("Label Color", this, new Color(200, 200, 200),
            () -> useClientColors.getValue());
    private final ColorSetting graphColor = new ColorSetting("Graph Color", this, new Color(0, 200, 255),
            () -> useClientColors.getValue() || !"Graph".equals(displayMode.getValue().getName()));

    // Speed tracking
    private final Deque<SpeedSample> speedHistory = new ArrayDeque<>();
    private double lastX = 0, lastZ = 0;
    private long lastTime = 0;
    private double currentSpeed = 0;
    private double averageSpeed = 0;
    private double maxSpeed = 0;

    // Performance caching
    private String cachedSpeedText = "";
    private DecimalFormat formatter;
    private boolean sizeNeedsUpdate = true;
    private boolean isCurrentlyRenderingDummy = false;

    // Dummy data for preview
    private static final double[] DUMMY_SPEEDS = {
            12.5, 15.2, 18.7, 16.3, 14.8, 19.1, 22.4, 20.6, 17.9, 21.3,
            24.1, 26.8, 23.5, 20.2, 18.7, 16.4, 14.9, 17.2, 19.8, 22.1,
            25.3, 27.6, 24.9, 21.7, 19.4, 16.8, 18.5, 20.9, 23.2, 25.7
    };
    private int dummyIndex = 0;

    public SpeedElement() {
        super();
        updateFormatter();

        // Add listeners for settings that affect size using the correct method
        displayMode.setValueChangeConsumer(val -> markSizeForUpdate());
        showLabel.setValueChangeConsumer(val -> markSizeForUpdate());
        showUnit.setValueChangeConsumer(val -> markSizeForUpdate());
        graphWidth.setValueChangeConsumer(val -> markSizeForUpdate());
        graphHeight.setValueChangeConsumer(val -> markSizeForUpdate());
        decimalPlaces.setValueChangeConsumer(val -> {
            updateFormatter();
            markSizeForUpdate();
        });

        updateSize();
    }

    private void markSizeForUpdate() {
        sizeNeedsUpdate = true;
    }

    private void updateFormatter() {
        StringBuilder pattern = new StringBuilder("0");
        int decimals = decimalPlaces.getValue().intValue();
        if (decimals > 0) {
            pattern.append(".");
            pattern.append("0".repeat(decimals));
        }
        formatter = new DecimalFormat(pattern.toString());
    }

    private void updateSize() {
        if (!sizeNeedsUpdate) return;

        String mode = displayMode.getValue().getName();
        float width, height;

        switch (mode) {
            case "Graph" -> {
                width = graphWidth.getValue().floatValue();
                height = graphHeight.getValue().floatValue() + getTextHeight("0") + 4; // Text + padding
            }
            case "Detailed" -> {
                String speedText = getSpeedText(false);
                String avgText = "Avg: " + formatter.format(averageSpeed * getConversionFactor()) + " " + getUnitLabel();

                width = Math.max(getTextWidth(speedText), getTextWidth(avgText)) + 8;
                height = (getTextHeight(speedText) * 2) + 6; // Two lines + padding
            }
            default -> { // Minimal
                String speedText = getSpeedText(false);
                width = getTextWidth(speedText) + 4;
                height = getTextHeight(speedText) + 4;
            }
        }

        // Add background padding if enabled
        if (!noBackground.getValue()) {
            width += 4;
            height += 4;
        }

        setSize(new Vec2d(width, height));
        sizeNeedsUpdate = false;
        cachedSpeedText = getSpeedText(false);
    }

    @Override
    public void render(MatrixStack matrices, double mouseX, double mouseY, float delta) {
        // Only render if we're not currently rendering dummy content
        if (isCurrentlyRenderingDummy) return;

        if (mc.player == null) return;

        updateSpeed();
        updateSize();
        renderSpeed(matrices, false);
    }

    @Override
    public void renderDummy(MatrixStack matrices, double mouseX, double mouseY, float delta) {
        isCurrentlyRenderingDummy = true;
        try {
            updateDummySpeed();
            updateSize();
            renderSpeed(matrices, true);
        } finally {
            isCurrentlyRenderingDummy = false;
        }
    }

    @Override
    public boolean shouldRenderDummy() {
        return true;
    }

    private void renderSpeed(MatrixStack matrices, boolean isDummy) {
        float x = (float) getPosition().x;
        float y = (float) getPosition().y;
        float width = (float) getSize().x;
        float height = (float) getSize().y;

        // Render background if enabled
        if (!noBackground.getValue()) {
            renderBackground(matrices, x, y, width, height);
        }

        // Apply padding if background is enabled
        float contentX = x + (noBackground.getValue() ? 0 : 2);
        float contentY = y + (noBackground.getValue() ? 0 : 2);
        float contentWidth = width - (noBackground.getValue() ? 0 : 4);
        float contentHeight = height - (noBackground.getValue() ? 0 : 4);

        String mode = displayMode.getValue().getName();
        switch (mode) {
            case "Graph" -> renderGraphMode(matrices, contentX, contentY, contentWidth, contentHeight, isDummy);
            case "Detailed" -> renderDetailedMode(matrices, contentX, contentY, contentWidth, contentHeight, isDummy);
            default -> renderMinimalMode(matrices, contentX, contentY, contentWidth, contentHeight, isDummy);
        }
    }

    private void renderMinimalMode(MatrixStack matrices, float x, float y, float width, float height, boolean isDummy) {
        String speedText = getSpeedText(isDummy);
        Color textColor = getSpeedColor();

        float textX = x + (width - getTextWidth(speedText)) / 2;
        float textY = y + (height - getTextHeight(speedText)) / 2;

        renderText(matrices, speedText, textX, textY, textColor.getRGB());
    }

    private void renderDetailedMode(MatrixStack matrices, float x, float y, float width, float height, boolean isDummy) {
        String speedText = getSpeedText(isDummy);
        String avgText = "Avg: " + formatter.format(averageSpeed * getConversionFactor()) +
                (showUnit.getValue() ? " " + getUnitLabel() : "");

        Color speedTextColor = getSpeedColor();
        Color labelTextColor = getLabelColor();

        float textHeight = getTextHeight(speedText);
        float speedY = y + 2;
        float avgY = speedY + textHeight + 2;

        // Center align text
        float speedX = x + (width - getTextWidth(speedText)) / 2;
        float avgX = x + (width - getTextWidth(avgText)) / 2;

        renderText(matrices, speedText, speedX, speedY, speedTextColor.getRGB());
        renderText(matrices, avgText, avgX, avgY, labelTextColor.getRGB());
    }

    private void renderGraphMode(MatrixStack matrices, float x, float y, float width, float height, boolean isDummy) {
        String speedText = getSpeedText(isDummy);
        float textHeight = getTextHeight(speedText);

        // Render speed text at top
        Color textColor = getSpeedColor();
        float textX = x + (width - getTextWidth(speedText)) / 2;
        renderText(matrices, speedText, textX, y, textColor.getRGB());

        // Render graph below text
        float graphY = y + textHeight + 2;
        float graphHeight = height - textHeight - 2;
        renderSpeedGraph(matrices, x, graphY, width, graphHeight, isDummy);
    }

    private void renderSpeedGraph(MatrixStack matrices, float x, float y, float width, float height, boolean isDummy) {
        if (speedHistory.isEmpty()) return;

        // Get graph color
        Color lineColor = useClientColors.getValue() ?
                Leapfrog.COLOR.getClientColor().getMainColor() : graphColor.getValue();

        // Convert history to array for easier processing
        SpeedSample[] samples = speedHistory.toArray(new SpeedSample[0]);
        int sampleCount = Math.min(samples.length, this.sampleCount.getValue().intValue());

        if (sampleCount < 2) return;

        // Find max speed for scaling
        double maxSpeedInHistory = 0.1; // Minimum to avoid division by zero
        for (int i = Math.max(0, samples.length - sampleCount); i < samples.length; i++) {
            maxSpeedInHistory = Math.max(maxSpeedInHistory, samples[i].speed * getConversionFactor());
        }

        // Draw graph using NanoVG for smoother curves if available
        if (Leapfrog.NANOVG != null && Leapfrog.NANOVG.isInitialized()) {
            renderGraphWithNanoVG(x, y, width, height, samples, sampleCount, maxSpeedInHistory, lineColor);
        } else {
            renderGraphWithLines(matrices, x, y, width, height, samples, sampleCount, maxSpeedInHistory, lineColor);
        }
    }

    private void renderGraphWithNanoVG(float x, float y, float width, float height,
                                       SpeedSample[] samples, int sampleCount, double maxSpeed, Color lineColor) {
        Leapfrog.NANOVG.saveState();
        try {
            long vg = Leapfrog.NANOVG.getContext();

            // Create path for speed curve
            NanoVGRenderer.beginPath(vg);

            boolean firstPoint = true;
            int startIndex = Math.max(0, samples.length - sampleCount);

            for (int i = 0; i < sampleCount; i++) {
                if (startIndex + i >= samples.length) break;

                double speed = samples[startIndex + i].speed * getConversionFactor();
                float pointX = x + (i / (float)(sampleCount - 1)) * width;
                float pointY = y + height - ((float)(speed / maxSpeed) * height);

                if (firstPoint) {
                    NanoVGRenderer.moveTo(vg, pointX, pointY);
                    firstPoint = false;
                } else {
                    NanoVGRenderer.lineTo(vg, pointX, pointY);
                }
            }

            // Style and stroke the path
            NanoVGRenderer.setStrokeColor(vg, lineColor);
            NanoVGRenderer.setStrokeWidth(vg, lineWidth.getValue().floatValue());
            NanoVGRenderer.stroke(vg);

            // Add gradient.json fill under the curve
            NanoVGRenderer.beginPath(vg);

            // Recreate path and close to bottom
            firstPoint = true;
            for (int i = 0; i < sampleCount; i++) {
                if (startIndex + i >= samples.length) break;

                double speed = samples[startIndex + i].speed * getConversionFactor();
                float pointX = x + (i / (float)(sampleCount - 1)) * width;
                float pointY = y + height - ((float)(speed / maxSpeed) * height);

                if (firstPoint) {
                    NanoVGRenderer.moveTo(vg, pointX, pointY);
                    firstPoint = false;
                } else {
                    NanoVGRenderer.lineTo(vg, pointX, pointY);
                }
            }

            // Close path to create fill area
            NanoVGRenderer.lineTo(vg, x + width, y + height);
            NanoVGRenderer.lineTo(vg, x, y + height);
            NanoVGRenderer.closePath(vg);

            // Create gradient.json fill
            Color fillTop = new Color(lineColor.getRed(), lineColor.getGreen(), lineColor.getBlue(), 100);
            Color fillBottom = new Color(lineColor.getRed(), lineColor.getGreen(), lineColor.getBlue(), 20);

            NanoVGRenderer.linearGradient(vg, x, y, x, y + height, fillTop, fillBottom);
            NanoVGRenderer.fill(vg);

        } finally {
            Leapfrog.NANOVG.restoreState();
        }
    }

    private void renderGraphWithLines(MatrixStack matrices, float x, float y, float width, float height,
                                      SpeedSample[] samples, int sampleCount, double maxSpeed, Color lineColor) {
        int startIndex = Math.max(0, samples.length - sampleCount);
        float prevX = 0, prevY = 0;

        for (int i = 0; i < sampleCount; i++) {
            if (startIndex + i >= samples.length) break;

            double speed = samples[startIndex + i].speed * getConversionFactor();
            float pointX = x + (i / (float)(sampleCount - 1)) * width;
            float pointY = y + height - ((float)(speed / maxSpeed) * height);

            if (i > 0) {
                RenderUtil.drawLine(matrices, prevX, prevY, pointX, pointY,
                        lineWidth.getValue().floatValue(), lineColor.getRGB());
            }

            prevX = pointX;
            prevY = pointY;
        }
    }

    private String getSpeedText(boolean isDummy) {
        double displaySpeed = currentSpeed * getConversionFactor();
        String speedStr = formatter.format(displaySpeed);

        StringBuilder text = new StringBuilder();

        if (showLabel.getValue()) {
            text.append("Speed: ");
        }

        text.append(speedStr);

        if (showUnit.getValue()) {
            text.append(" ").append(getUnitLabel());
        }

        return text.toString();
    }

    private void updateSpeed() {
        if (mc.player == null) return;

        double currentX = mc.player.getX();
        double currentZ = mc.player.getZ();
        long currentTime = System.currentTimeMillis();

        if (lastTime == 0) {
            lastX = currentX;
            lastZ = currentZ;
            lastTime = currentTime;
            return;
        }

        double timeElapsed = (currentTime - lastTime) / 1000.0;
        if (timeElapsed >= 0.05) { // Update every 50ms
            double distance = Math.sqrt(Math.pow(currentX - lastX, 2) + Math.pow(currentZ - lastZ, 2));
            double newSpeed = distance / timeElapsed;

            // Smooth the speed
            currentSpeed = currentSpeed * 0.7 + newSpeed * 0.3;

            // Update history
            speedHistory.add(new SpeedSample(currentTime, currentSpeed));
            while (speedHistory.size() > sampleCount.getValue().intValue()) {
                speedHistory.removeFirst();
            }

            // Update statistics
            updateSpeedStats();

            lastX = currentX;
            lastZ = currentZ;
            lastTime = currentTime;
        }
    }

    private void updateDummySpeed() {
        // Cycle through dummy data for realistic preview
        currentSpeed = DUMMY_SPEEDS[dummyIndex % DUMMY_SPEEDS.length] / getConversionFactor();
        dummyIndex++;

        // Add to history for graph
        speedHistory.add(new SpeedSample(System.currentTimeMillis(), currentSpeed));
        while (speedHistory.size() > sampleCount.getValue().intValue()) {
            speedHistory.removeFirst();
        }

        updateSpeedStats();
    }

    private void updateSpeedStats() {
        if (speedHistory.isEmpty()) return;

        double sum = 0;
        double max = 0;

        for (SpeedSample sample : speedHistory) {
            sum += sample.speed;
            max = Math.max(max, sample.speed);
        }

        averageSpeed = sum / speedHistory.size();
        maxSpeed = max;
    }

    private double getConversionFactor() {
        return CONVERSION_FACTORS.getOrDefault(speedUnit.getValue().getName(), 1.0);
    }

    private String getUnitLabel() {
        return UNIT_LABELS.getOrDefault(speedUnit.getValue().getName(), "b/s");
    }

    private Color getSpeedColor() {
        if (useClientColors.getValue()) {
            return Leapfrog.COLOR.getClientColor().getMainColor();
        }
        return speedColor.getValue();
    }

    private Color getLabelColor() {
        if (useClientColors.getValue()) {
            return Leapfrog.COLOR.getClientColor().getAlternativeColor();
        }
        return labelColor.getValue();
    }

    private static class SpeedSample {
        final long timestamp;
        final double speed;

        SpeedSample(long timestamp, double speed) {
            this.timestamp = timestamp;
            this.speed = speed;
        }
    }
}