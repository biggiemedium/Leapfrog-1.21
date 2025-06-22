package dev.px.leapfrog.UI.Hud.Impl;

import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Setting.Impl.SubMode;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.UI.Hud.API.TextElement;
import net.minecraft.client.util.math.MatrixStack;

import java.awt.Color;
import java.text.DecimalFormat;

@Element.ElementInterface(
        name = "FPS",
        description = "Displays current frames per second",
        x = 10,
        y = 10
)
public class FPSElement extends TextElement {

    // Settings
    private final ModeSetting displayMode = new ModeSetting("Display Mode", this)
            .add(new SubMode("FPS"), new SubMode("fps"), new SubMode("Frames"))
            .setDefault("FPS");

    private final BooleanSetting showLabel = new BooleanSetting("Show Label", this, true);
    private final BooleanSetting colorCoded = new BooleanSetting("Color Coded", this,  false);
    private final BooleanSetting smoothing = new BooleanSetting("Smoothing", this,  true);

    private final NumberSetting smoothingFactor = new NumberSetting("Smoothing Factor", this,  0.1f, 0.05f, 0.5f, 1,
            () -> !smoothing.getValue());
    private final NumberSetting updateRate = new NumberSetting("Update Rate", this, 0.5f, 0.1f, 2.0f, 1);

    // FPS tracking
    private int currentFPS = 0;
    private float smoothedFPS = 0.0f;
    private long lastUpdateTime = 0;
    private final DecimalFormat decimalFormat = new DecimalFormat("#");

    // Color thresholds
    private static final int HIGH_FPS_THRESHOLD = 60;
    private static final int MEDIUM_FPS_THRESHOLD = 30;
    private static final Color HIGH_FPS_COLOR = new Color(85, 255, 85);    // Light green
    private static final Color MEDIUM_FPS_COLOR = new Color(255, 255, 85); // Yellow
    private static final Color LOW_FPS_COLOR = new Color(255, 85, 85);     // Light red

    public FPSElement() {
        super();
    }

    @Override
    protected String getText() {
        // Update FPS based on update rate
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastUpdateTime >= (updateRate.getValue().floatValue() * 1000)) {
            updateFPS();
            lastUpdateTime = currentTime;
        }

        return formatFPSText();
    }

    @Override
    public void render(MatrixStack matrices, double mouseX, double mouseY, float delta) {
        // Update color if color coding is enabled
        if (colorCoded.getValue()) {
           // updateTextColor();
        }

        super.render(matrices, mouseX, mouseY, delta);
    }

    private void updateFPS() {
        // Get FPS from Minecraft client
        int rawFPS = mc.getCurrentFps();

        if (smoothing.getValue()) {
            // Apply smoothing
            if (smoothedFPS == 0.0f) {
                smoothedFPS = rawFPS; // Initialize
            } else {
                float factor = smoothingFactor.getValue().floatValue();
                smoothedFPS = (smoothedFPS * (1.0f - factor)) + (rawFPS * factor);
            }
            currentFPS = Math.round(smoothedFPS);
        } else {
            currentFPS = rawFPS;
            smoothedFPS = rawFPS;
        }
    }

    private String formatFPSText() {
        String fpsValue = decimalFormat.format(currentFPS);
        String mode = displayMode.getValue().getName();

        switch (mode) {
            case "FPS":
                return showLabel.getValue() ? "FPS: " + fpsValue : fpsValue;
            case "fps":
                return showLabel.getValue() ? "fps: " + fpsValue : fpsValue;
            case "Frames":
                return showLabel.getValue() ? fpsValue + " Frames" : fpsValue;
            default:
                return fpsValue;
        }
    }

}