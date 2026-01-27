package dev.px.leapfrog.UI.Hud.Impl;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Manager.Game.TPSManager;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Setting.Impl.SubMode;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.UI.Hud.API.TextElement;
import net.minecraft.client.util.math.MatrixStack;

@Element.ElementInterface(
        name = "TPS",
        description = "Displays server ticks per second",
        x = 10,
        y = 70
)
public class TPSElement extends TextElement {

    // Settings
    private final ModeSetting displayMode = new ModeSetting("Display Mode", this)
            .add(new SubMode("TPS"), new SubMode("Ticks"), new SubMode("Server"))
            .setDefault("TPS");

    private final ModeSetting tpsMode = new ModeSetting("TPS Mode", this)
            .add(new SubMode("Current"), new SubMode("Average"), new SubMode("Minimum"))
            .setDefault("Average");

    private final BooleanSetting showLabel = new BooleanSetting("Show Label", this, true);

    private final BooleanSetting waitForFill = new BooleanSetting("Wait For Data", this, true);

    // TPS tracking
    private float currentTPS = 20.0f;

    // Display states
    private static final String NO_DATA_TEXT = "N/A";
    private static final String LOADING_TEXT = "Loading...";

    public TPSElement() {
        super();
    }

    @Override
    protected String getText() {
        updateTPS();
        return formatTPSText();
    }

    @Override
    public void render(MatrixStack matrices, double mouseX, double mouseY, float delta) {
        super.render(matrices, mouseX, mouseY, delta);
    }

    private void updateTPS() {
        if (mc.player == null || mc.world == null) {
            currentTPS = -1; // Indicate no connection
            return;
        }

        TPSManager tpsManager = Leapfrog.TICK;

        // Check if we should wait for the ticks queue to fill
        if (waitForFill.getValue() && !tpsManager.isTicksFilled()) {
            currentTPS = -2; // Indicate loading state
            return;
        }

        // Get TPS based on selected mode
        String mode = tpsMode.getValue().getName();
        switch (mode) {
            case "Current":
                currentTPS = tpsManager.getTpsCurrent();
                break;
            case "Average":
                currentTPS = tpsManager.getTpsAverage();
                break;
            case "Minimum":
                currentTPS = tpsManager.getTpsMin();
                break;
            default:
                currentTPS = tpsManager.getTpsAverage();
                break;
        }
    }

    private String formatTPSText() {
        // Handle no connection state
        if (currentTPS == -1) {
            return showLabel.getValue() ? "TPS: " + NO_DATA_TEXT : NO_DATA_TEXT;
        }

        // Handle loading state
        if (currentTPS == -2) {
            return showLabel.getValue() ? "TPS: " + LOADING_TEXT : LOADING_TEXT;
        }

        // Format TPS value
        String tpsValue = String.valueOf((int) currentTPS);


        // Get display mode
        String mode = displayMode.getValue().getName();

        switch (mode) {
            case "TPS":
                return showLabel.getValue() ? "TPS: " + tpsValue : tpsValue;
            case "Ticks":
                return showLabel.getValue() ? "Ticks: " + tpsValue : tpsValue;
            case "Server":
                return showLabel.getValue() ? "Server: " + tpsValue + " TPS" : tpsValue + " TPS";
            default:
                return tpsValue;
        }
    }
}
