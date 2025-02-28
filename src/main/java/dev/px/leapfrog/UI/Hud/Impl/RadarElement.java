package dev.px.leapfrog.UI.Hud.Impl;

import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ColorSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.UI.Hud.API.Anchor;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;

import java.awt.Color;
import java.util.List;
import java.util.stream.Collectors;

@Element.ElementInterface(name = "Radar", description = "Entity Radar", x = 700, y = 10, anchor = Anchor.TOP_RIGHT)
public class RadarElement extends Element {

    // Base settings
    private final NumberSetting size = new NumberSetting("Size", this, 80, 40, 200, 0);
    private final NumberSetting range = new NumberSetting("Range", this, 50, 10, 200, 0);
    private final BooleanSetting forceUpdate = new BooleanSetting("Force Update", this, false);

    private final BooleanSetting showPlayers = new BooleanSetting("Show Players", this, true);
    private final ColorSetting playerColor = new ColorSetting("Player Color", this, new Color(255, 0, 0),
            () -> !showPlayers.getValue());

    private final BooleanSetting showHostiles = new BooleanSetting("Show Hostiles", this, true);
    private final ColorSetting hostileColor = new ColorSetting("Hostile Color", this, new Color(255, 100, 0),
            () -> !showHostiles.getValue());

    private final BooleanSetting showPassives = new BooleanSetting("Show Passives", this, false);
    private final ColorSetting passiveColor = new ColorSetting("Passive Color", this, new Color(0, 255, 0),
            () -> !showPassives.getValue());

    private final ColorSetting centerColor = new ColorSetting("Center Color", this, new Color(255, 255, 255));

    public RadarElement() {
        super();
        setSize(new Vec2d(size.getValue().doubleValue(), size.getValue().doubleValue()));
    }

    @Override
    public void render(MatrixStack matrices, double mouseX, double mouseY, float delta) {
        if (mc.player == null || mc.world == null) return;

        float x = (float) getPosition().x;
        float y = (float) getPosition().y;
        float radarSize = size.getValue().floatValue();

        if (radarSize != getSize().x) {
            setSize(new Vec2d(radarSize, radarSize));
        }

        if (forceUpdate.getValue()) {
            Leapfrog.TARGET.updateTargets();
        }

        drawBackground(matrices, x, y, radarSize, radarSize, 4, 200);

        // Draw radar grid lines
        float center = radarSize / 2;
        Color gridColor = new Color(255, 255, 255, 30);

        // Draw crosshairs
        RenderUtil.drawLine(matrices, x + center, y, x + center, y + radarSize, 1.0f, gridColor.getRGB());
        RenderUtil.drawLine(matrices, x, y + center, x + radarSize, y + center, 1.0f, gridColor.getRGB());

        // Draw concentric circles
        for (int i = 1; i <= 2; i++) {
            float radius = (radarSize / 2) * (i / 3.0f);
            RenderUtil.drawCircleOutline(matrices, x + center, y + center, radius, 1.0f, gridColor);
        }

        // Draw player in center
        RenderUtil.drawCircle(matrices, x + center, y + center, 2.0f, centerColor.getValue());

        // Get player position
        ClientPlayerEntity player = mc.player;
        double playerX = player.getX();
        double playerZ = player.getZ();
        float rangeValue = range.getValue().floatValue();

        // Fix: Directly use TargetManager's collection and simplify the filtering logic
        if (Leapfrog.TARGET != null && !Leapfrog.TARGET.isEmpty()) {
            for (LivingEntity entity : Leapfrog.TARGET) {
                // Skip self
                if (entity == player) continue;

                // Skip entities outside range
                double distance = Math.sqrt(Math.pow(entity.getX() - playerX, 2) + Math.pow(entity.getZ() - playerZ, 2));
                if (distance > rangeValue) continue;

                // Check entity type against settings
                boolean shouldRender = false;
                Color dotColor = Color.GRAY;

                if (entity instanceof PlayerEntity && showPlayers.getValue()) {
                    shouldRender = true;
                    dotColor = playerColor.getValue();
                } else if (entity instanceof HostileEntity && showHostiles.getValue()) {
                    shouldRender = true;
                    dotColor = hostileColor.getValue();
                } else if (entity instanceof PassiveEntity && showPassives.getValue()) {
                    shouldRender = true;
                    dotColor = passiveColor.getValue();
                }

                if (!shouldRender) continue;

                // Calculate entity position on radar
                float yaw = player.getYaw();
                double relX = entity.getX() - playerX;
                double relZ = entity.getZ() - playerZ;

                // Scale by range and radar size
                double scaledX = relX * (radarSize / (2 * rangeValue));
                double scaledZ = relZ * (radarSize / (2 * rangeValue));

                // Rotate based on player's yaw (invert yaw for proper orientation)
                double rad = Math.toRadians(-yaw);
                double rotatedX = scaledX * Math.cos(rad) - scaledZ * Math.sin(rad);
                double rotatedZ = scaledX * Math.sin(rad) + scaledZ * Math.cos(rad);

                // Draw entity dot
                float dotX = x + center + (float)rotatedX;
                float dotZ = y + center + (float)rotatedZ;

                // Ensure the dot is within the radar bounds
                if (dotX >= x && dotX <= x + radarSize && dotZ >= y && dotZ <= y + radarSize) {
                    RenderUtil.drawCircle(matrices, dotX, dotZ, 2.0f, dotColor);
                }
            }
        }
    }
}