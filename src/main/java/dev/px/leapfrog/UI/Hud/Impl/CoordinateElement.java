package dev.px.leapfrog.UI.Hud.Impl;

import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Setting.Impl.SubMode;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.UI.Hud.API.TextElement;
import net.minecraft.client.util.math.MatrixStack;

import java.text.DecimalFormat;

@Element.ElementInterface(
        name = "Coordinates",
        description = "Displays current player coordinates",
        x = 10,
        y = 70
)
public class CoordinateElement extends TextElement {

    // Settings
    private final ModeSetting displayMode = new ModeSetting("Display Mode", this)
            .add(new SubMode("XYZ"), new SubMode("Coordinates"), new SubMode("Position"))
            .setDefault("XYZ");

    private final BooleanSetting showLabel = new BooleanSetting("Show Label", this, true);
    private final BooleanSetting compactMode = new BooleanSetting("Compact Mode", this, false);
    private final BooleanSetting showDirection = new BooleanSetting("Show Direction", this, true);

    private final NumberSetting decimalPlaces = new NumberSetting("Decimal Places", this, 1, 0, 3, 0);
    private final NumberSetting updateRate = new NumberSetting("Update Rate", this, 0.1f, 0.05f, 1.0f, 1);

    // Coordinate tracking
    private double currentX = 0;
    private double currentY = 0;
    private double currentZ = 0;
    private String currentDirection = "";
    private long lastUpdateTime = 0;
    private DecimalFormat decimalFormat;

    // Display states
    private static final String NO_PLAYER_TEXT = "N/A";

    public CoordinateElement() {
        super();
        updateDecimalFormat();
    }

    @Override
    protected String getText() {
        // Update coordinates based on update rate
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastUpdateTime >= (updateRate.getValue().floatValue() * 1000)) {
            updateCoordinates();
            lastUpdateTime = currentTime;
        }

        return formatCoordinateText();
    }

    @Override
    public void render(MatrixStack matrices, double mouseX, double mouseY, float delta) {
        // Update decimal format if setting changed
        if (decimalFormat.getMaximumFractionDigits() != decimalPlaces.getValue().intValue()) {
            updateDecimalFormat();
        }

        super.render(matrices, mouseX, mouseY, delta);
    }

    private void updateCoordinates() {
        if (mc.player == null) {
            return;
        }

        currentX = mc.player.getX();
        currentY = mc.player.getY();
        currentZ = mc.player.getZ();

        // Update direction if enabled
        if (showDirection.getValue()) {
            updateDirection();
        }
    }

    private void updateDirection() {
        if (mc.player == null) return;

        float yaw = mc.player.getYaw();
        yaw = yaw % 360;
        if (yaw < 0) yaw += 360;

        if (yaw >= 337.5 || yaw < 22.5) {
            currentDirection = "S";
        } else if (yaw >= 22.5 && yaw < 67.5) {
            currentDirection = "SW";
        } else if (yaw >= 67.5 && yaw < 112.5) {
            currentDirection = "W";
        } else if (yaw >= 112.5 && yaw < 157.5) {
            currentDirection = "NW";
        } else if (yaw >= 157.5 && yaw < 202.5) {
            currentDirection = "N";
        } else if (yaw >= 202.5 && yaw < 247.5) {
            currentDirection = "NE";
        } else if (yaw >= 247.5 && yaw < 292.5) {
            currentDirection = "E";
        } else if (yaw >= 292.5 && yaw < 337.5) {
            currentDirection = "SE";
        }
    }

    private void updateDecimalFormat() {
        StringBuilder pattern = new StringBuilder("0");
        if (decimalPlaces.getValue().intValue() > 0) {
            pattern.append(".");
            pattern.append("0".repeat(decimalPlaces.getValue().intValue()));
        }
        decimalFormat = new DecimalFormat(pattern.toString());
    }

    private String formatCoordinateText() {
        if (mc.player == null) {
            return showLabel.getValue() ? "Pos: " + NO_PLAYER_TEXT : NO_PLAYER_TEXT;
        }

        String mode = displayMode.getValue().getName();
        String coordText = buildCoordinateString();

        switch (mode) {
            case "XYZ":
                return showLabel.getValue() ? "XYZ: " + coordText : coordText;
            case "Coordinates":
                return showLabel.getValue() ? "Coordinates: " + coordText : coordText;
            case "Position":
                return showLabel.getValue() ? "Position: " + coordText : coordText;
            default:
                return coordText;
        }
    }

    private String buildCoordinateString() {
        StringBuilder sb = new StringBuilder();

        if (compactMode.getValue()) {
            // Compact format: "123, 64, 456 [N]"
            sb.append(decimalFormat.format(currentX))
                    .append(", ")
                    .append(decimalFormat.format(currentY))
                    .append(", ")
                    .append(decimalFormat.format(currentZ));
        } else {
            // Full format: "X: 123 Y: 64 Z: 456 [N]"
            sb.append("X: ").append(decimalFormat.format(currentX))
                    .append(" Y: ").append(decimalFormat.format(currentY))
                    .append(" Z: ").append(decimalFormat.format(currentZ));
        }

        // Add direction if enabled
        if (showDirection.getValue() && !currentDirection.isEmpty()) {
            sb.append(" [").append(currentDirection).append("]");
        }

        return sb.toString();
    }
}