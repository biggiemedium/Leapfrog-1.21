package dev.px.leapfrog.UI.Hud.Impl;

import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog. Setting.Impl.ColorSetting;
import dev.px.leapfrog.Setting. Impl.ModeSetting;
import dev.px.leapfrog.Setting. Impl.NumberSetting;
import dev.px.leapfrog.Setting.Impl.SubMode;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog. Util.Math. Vector. Immutable. Vec2d;
import dev.px.leapfrog.Util. Render.RenderUtil;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net. minecraft.util.math.MathHelper;
import net.minecraft.util.math. RotationAxis;
import org.joml. Quaternionf;

import java.awt.Color;

@Element. ElementInterface(
        name = "Player Model",
        description = "Displays a 3D model of your player",
        x = 50,
        y = 50
)
public class PlayerModelElement extends Element {

    // General settings
    private final BooleanSetting copyYaw = new BooleanSetting("Copy Yaw", this, true);
    private final NumberSetting customYaw = new NumberSetting("Custom Yaw", this, 0, -180, 180, 0,
            () -> !copyYaw.getValue());

    private final BooleanSetting copyPitch = new BooleanSetting("Copy Pitch", this, true);
    private final NumberSetting customPitch = new NumberSetting("Custom Pitch", this, 0, -90, 90, 0,
            () -> !copyPitch.getValue());

    private final ModeSetting centerOrientation = new ModeSetting("Center Orientation", this)
            .add(new SubMode("North"))
            .add(new SubMode("South"))
            .setDefault("South");

    // Scale settings
    private final BooleanSetting customScale = new BooleanSetting("Custom Scale", this, false);
    private final NumberSetting scale = new NumberSetting("Scale", this, 1.0, 0.5, 3.0, 1,
            () -> !customScale.getValue());

    // Background settings
    private final BooleanSetting showBackground = new BooleanSetting("Show Background", this, false);

    public PlayerModelElement() {
        super();
        updateSize();
    }

    /**
     * Update the element size based on scale settings
     */
    private void updateSize() {
        double currentScale = customScale.getValue() ? scale.getValue().doubleValue() : 2.0;
        double width = 50 * currentScale;
        double height = 75 * currentScale;
        setSize(new Vec2d(width, height));
    }

    @Override
    public void render(MatrixStack matrices, double mouseX, double mouseY, float delta) {
        updateSize();

        float x = (float) getPosition().x;
        float y = (float) getPosition().y;
        float width = (float) getSize().x;
        float height = (float) getSize().y;

        // Render background if enabled OR if player is null (fallback state)
        if (showBackground. getValue() || mc.player == null) {
            // Use custom background color if specified, otherwise use global system
            if (showBackground.getValue()) {
                renderCustomBackground(matrices, x, y, width, height);
            } else {
                renderBackground(matrices, x, y, width, height);
            }
        }

        // If player is null, show empty state
        if (mc.player == null) {
            renderEmptyState(matrices, x, y, width, height);
            return;
        }

        // Calculate rotation angles
        float offsetYaw = "North".equals(centerOrientation.getValue().getName()) ? 180 : 0;
        float yaw = copyYaw.getValue()
                ? MathHelper.wrapDegrees(mc.player.prevYaw + (mc.player.getYaw() - mc.player.prevYaw) * delta + offsetYaw)
                : customYaw.getValue().floatValue();
        float pitch = copyPitch.getValue()
                ? mc.player.getPitch()
                : customPitch.getValue().floatValue();

        // Render the player entity
        renderPlayerEntity(matrices, mc.player, x, y, width, height, yaw, pitch, delta);
    }

    /**
     * Render custom background with user-specified color
     */
    private void renderCustomBackground(MatrixStack matrices, float x, float y, float width, float height) {
        // Use the global background system but you could also draw a simple rect here
        renderBackground(matrices, x, y, width, height);
    }

    /**
     * Render the player entity in 3D
     */
    private void renderPlayerEntity(MatrixStack matrices, PlayerEntity player, float x, float y,
                                    float width, float height, float yaw, float pitch, float delta) {
        matrices.push();

        // Position the model in the center of the element
        matrices.translate(x + width / 2, y + height - 10, 1050);

        // Apply scaling based on height
        float modelScale = height / 2.5f;
        matrices.scale(modelScale, modelScale, -modelScale);

        // Apply rotations
        Quaternionf quaternion = RotationAxis.POSITIVE_Z.rotationDegrees(180.0f);
        Quaternionf quaternion2 = RotationAxis. POSITIVE_X.rotationDegrees(pitch * 0.5f);
        quaternion. mul(quaternion2);
        matrices.multiply(quaternion);

        // Setup lighting for the entity
        DiffuseLighting. method_34742();

        EntityRenderDispatcher entityRenderDispatcher = mc.getEntityRenderDispatcher();
        quaternion2. conjugate();
        entityRenderDispatcher.setRotation(quaternion2);

        // Disable shadows for cleaner rendering
        entityRenderDispatcher.setRenderShadows(false);

        try {
            matrices.push();
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-yaw));

            // Render the player entity
            entityRenderDispatcher. render(
                    player,
                    0, 0, 0,
                    0,
                    delta,
                    matrices,
                    mc.getBufferBuilders().getEntityVertexConsumers(),
                    15728880 // Max light level
            );

            matrices.pop();
        } catch (Exception e) {
            // Handle rendering errors silently
        }

        // Re-enable shadows
        entityRenderDispatcher.setRenderShadows(true);

        matrices. pop();

        // Restore GUI depth lighting
        DiffuseLighting.enableGuiDepthLighting();
    }

    /**
     * Render empty state when player is null (X pattern)
     */
    private void renderEmptyState(MatrixStack matrices, float x, float y, float width, float height) {
        // Draw X pattern to indicate empty/error state
        int grayColor = new Color(128, 128, 128, 128).getRGB();

        // Top-left to bottom-right
        RenderUtil.drawLine(
                matrices,
                x + 10, y + 10,
                x + width - 10, y + height - 10,
                2.0f,
                grayColor
        );

        // Top-right to bottom-left
        RenderUtil.drawLine(
                matrices,
                x + width - 10, y + 10,
                x + 10, y + height - 10,
                2.0f,
                grayColor
        );
    }
}