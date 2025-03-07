package dev.px.leapfrog.UI.Hud.Impl;

import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.UI.Hud.API.Anchor;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.UI.Hud.API.TextElement;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.util.math.MatrixStack;

import java.awt.Color;
import java.text.DecimalFormat;

@Element.ElementInterface(name = "Coordinates", x = 5, y = 25, anchor = Anchor.TOP_LEFT)
public class CoordinateElement extends TextElement {

    private final BooleanSetting showX = new BooleanSetting("Show X", this, true);
    private final BooleanSetting showY = new BooleanSetting("Show Y", this, true);
    private final BooleanSetting showZ = new BooleanSetting("Show Z", this, true);
    private final BooleanSetting showDirection = new BooleanSetting("Show Direction", this, true);
    private final NumberSetting decimalPlaces = new NumberSetting("Decimal Places", this, 1, 0, 3, 0);
    private final BooleanSetting compactMode = new BooleanSetting("Compact Mode", this, false);

    private DecimalFormat df;
    private String direction = "";

    @Override
    protected String getText() {
        if (mc.player == null) return "[Pos] N/A";

        if (df == null || df.getMaximumFractionDigits() != decimalPlaces.getValue().intValue()) {
            StringBuilder pattern = new StringBuilder("0");
            if (decimalPlaces.getValue().intValue() > 0) {
                pattern.append(".");
                pattern.append("0".repeat(decimalPlaces.getValue().intValue()));
            }
            df = new DecimalFormat(pattern.toString());
        }

        double x = mc.player.getX();
        double y = mc.player.getY();
        double z = mc.player.getZ();

        if (showDirection.getValue()) {
            float yaw = mc.player.getYaw();
            yaw = yaw % 360;
            if (yaw < 0) yaw += 360;

            if (yaw >= 337.5 || yaw < 22.5) {
                direction = "S";
            } else if (yaw >= 22.5 && yaw < 67.5) {
                direction = "SW";
            } else if (yaw >= 67.5 && yaw < 112.5) {
                direction = "W";
            } else if (yaw >= 112.5 && yaw < 157.5) {
                direction = "NW";
            } else if (yaw >= 157.5 && yaw < 202.5) {
                direction = "N";
            } else if (yaw >= 202.5 && yaw < 247.5) {
                direction = "NE";
            } else if (yaw >= 247.5 && yaw < 292.5) {
                direction = "E";
            } else if (yaw >= 292.5 && yaw < 337.5) {
                direction = "SE";
            }
        }

        StringBuilder sb = new StringBuilder();

        if (!compactMode.getValue()) {
            sb.append("[Pos] ");
        }

        if (showX.getValue()) {
            sb.append("X: ").append(df.format(x));
        }

        if (showY.getValue()) {
            if (sb.length() > 0 && sb.charAt(sb.length() - 1) != ' ') {
                sb.append(compactMode.getValue() ? ", " : " ");
            }
            sb.append("Y: ").append(df.format(y));
        }

        if (showZ.getValue()) {
            if (sb.length() > 0 && sb.charAt(sb.length() - 1) != ' ') {
                sb.append(compactMode.getValue() ? ", " : " ");
            }
            sb.append("Z: ").append(df.format(z));
        }

        if (showDirection.getValue()) {
            sb.append(" [").append(direction).append("]");
        }

        return sb.toString();
    }

    @Override
    public void render(MatrixStack matrices, double mouseX, double mouseY, float delta) {
        super.render(matrices, mouseX, mouseY, delta);

        if (mc.currentScreen instanceof dev.px.leapfrog.UI.Hud.HUDScreen && isHovered(mouseX, mouseY)) {
            float x = (float) (getPosition().x + getSize().x - 10);
            float y = (float) (getPosition().y + getSize().y / 2 - 5);

          //  RenderUtil.drawCircle(matrices, x + 5, y + 5, 5, new Color(255, 255, 255, 120));

        }
    }
}