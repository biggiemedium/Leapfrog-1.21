package dev.px.leapfrog.Module.Impl.Visual.esp;

import com.google.common.eventbus.Subscribe;
import com. mojang.blaze3d. systems.RenderSystem;
import dev.px.leapfrog.Event.Render.Render3DEvent;
import dev.px. leapfrog. Leapfrog;
import dev.px.leapfrog. Module.Impl.Visual.ESP;
import dev.px.leapfrog.Setting. Impl.NumberSetting;
import dev.px.leapfrog.Setting.Mode;
import dev.px.leapfrog. Util.Render.WorldRenderer. WorldRendererUtil;
import net.minecraft.client.render.*;
import net.minecraft.client. util.math.MatrixStack;
import net.minecraft.entity. Entity;
import net.minecraft. entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net. minecraft.util.math.Box;
import net.minecraft.util.math. RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.awt.*;

public class R6ESP extends Mode<ESP> {
    /**
     * Constructs a new Mode with the given name and parent.
     *
     * @param name   The name of the mode.
     * @param parent The parent object or module associated with this mode.
     */
    public R6ESP(String name, ESP parent) {
        super(name, parent);
    }

    private final NumberSetting espScale = new NumberSetting("ESPScale", this, 1.15f, 1.0f, 2.0f, 1);


    @Subscribe
    public void onRender3D(Render3DEvent event) {
        if(isNullCheck()) return;

        for(Entity e : mc.world.getEntities()) {
            if(getParent().shouldRender(e)) {
                this.renderR6ESP(event.getMatrixStack(), event.getTickDelta(), e);
            }
        }
    }

    private void renderR6ESP(MatrixStack matrixStack, float tickDelta, Entity entity) {

        // Get camera position for relative rendering
        Camera camera = mc.gameRenderer.getCamera();
        Vec3d cameraPos = camera. getPos();

        // Calculate interpolated position
        double lerpX = entity.prevX + (entity.getX() - entity.prevX) * tickDelta;
        double lerpY = entity. prevY + (entity.getY() - entity.prevY) * tickDelta;
        double lerpZ = entity.prevZ + (entity.getZ() - entity.prevZ) * tickDelta;

        Vec3d entityPos = new Vec3d(lerpX - cameraPos.x, lerpY - cameraPos. y, lerpZ - cameraPos.z);

        // Setup rendering state
        RenderSystem. setShader(GameRenderer::getPositionColorProgram);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.disableCull();
        RenderSystem.lineWidth(2.0f);

        matrixStack.push();
        matrixStack.translate(entityPos. x, entityPos.y, entityPos.z);

        // Only rotate on Y axis (yaw) to face player, keep vertical
        matrixStack. multiply(RotationAxis. POSITIVE_Y.rotationDegrees(-mc.player.getYaw()));

        Matrix4f positionMatrix = matrixStack.peek().getPositionMatrix();

        // Determine color based on entity type
        Color entityColor = getParent().getColorFor(entity);
        float red = entityColor.getRed() / 255.0f;
        float green = entityColor. getGreen() / 255.0f;
        float blue = entityColor.getBlue() / 255.0f;

        // Draw ESP box outline
        BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats. POSITION_COLOR);

        float width = entity.getWidth() * espScale.getValue().floatValue();
        float height = entity. getHeight() * espScale.getValue().floatValue();

        // Draw rectangular ESP outline
        // Bottom rectangle
        buffer.vertex(positionMatrix, -width / 2.0f, 0.0f, 0.0f).color(red, green, blue, 1.0f);
        buffer.vertex(positionMatrix, width / 2.0f, 0.0f, 0.0f).color(red, green, blue, 1.0f);

        buffer.vertex(positionMatrix, width / 2.0f, 0.0f, 0.0f).color(red, green, blue, 1.0f);
        buffer.vertex(positionMatrix, width / 2.0f, height, 0.0f).color(red, green, blue, 1.0f);

        buffer.vertex(positionMatrix, width / 2.0f, height, 0.0f).color(red, green, blue, 1.0f);
        buffer.vertex(positionMatrix, -width / 2.0f, height, 0.0f).color(red, green, blue, 1.0f);

        buffer.vertex(positionMatrix, -width / 2.0f, height, 0.0f).color(red, green, blue, 1.0f);
        buffer.vertex(positionMatrix, -width / 2.0f, 0.0f, 0.0f).color(red, green, blue, 1.0f);

        BufferRenderer.drawWithGlobalProgram(buffer.end());
        matrixStack.pop();

        // Draw tracers if enabled
        if (getParent().tracers.getValue()) {
            // Calculate forward vector from player's view
            Vec3d forward = new Vec3d(0, 0, 1)
                    .rotateX(-(float) Math.toRadians(mc.player.getPitch()))
                    .rotateY(-(float) Math.toRadians(mc.player.getYaw()));

            RenderSystem.lineWidth(1.0f);

            buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
            Matrix4f worldMatrix = matrixStack.peek().getPositionMatrix();

            // Draw line from player to entity
            buffer.vertex(worldMatrix, (float) forward.x, (float) (forward.y + mc.player.getEyeHeight(mc.player. getPose())), (float) forward.z)
                    .color(red, green, blue, 1.0f);
            buffer.vertex(worldMatrix, (float) entityPos.x, (float) entityPos.y, (float) entityPos.z)
                    .color(red, green, blue, 1.0f);

            BufferRenderer.drawWithGlobalProgram(buffer.end());
        }

        // Draw health bar (in world space, not billboard)
        matrixStack. push();
        matrixStack. translate(entityPos.x, entityPos. y, entityPos.z);

        // Only rotate to face the player on Y axis (yaw), keep vertical
        matrixStack.multiply(RotationAxis. POSITIVE_Y.rotationDegrees(-mc.player.getYaw()));

        positionMatrix = matrixStack.peek().getPositionMatrix();

        float healthPercent = getHealthPercent(entity);
        float actualHeight = entity.getHeight() * espScale.getValue().floatValue();
        float healthOffset = healthPercent * actualHeight;
        float healthBarX = (width / 2.0f) + 0.15f; // Position to the right of the box
        float healthBarWidth = 0.04f; // Thinner health bar

        // Draw background bar (dark gray with some transparency)
        buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode. QUADS, VertexFormats.POSITION_COLOR);

        buffer.vertex(positionMatrix, healthBarX, 0.0f, 0.0f).color(0.2f, 0.2f, 0.2f, 0.7f);
        buffer.vertex(positionMatrix, healthBarX + healthBarWidth, 0.0f, 0.0f).color(0.2f, 0.2f, 0.2f, 0.7f);
        buffer.vertex(positionMatrix, healthBarX + healthBarWidth, actualHeight, 0.0f).color(0.2f, 0.2f, 0.2f, 0.7f);
        buffer.vertex(positionMatrix, healthBarX, actualHeight, 0.0f).color(0.2f, 0.2f, 0.2f, 0.7f);

        BufferRenderer.drawWithGlobalProgram(buffer. end());

        // Draw health bar with smooth color gradient.json
        buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);

        // Smooth color transition:  Green (100%) -> Yellow (50%) -> Orange (25%) -> Red (0%)
        float healthRed, healthGreen, healthBlue;

        if (healthPercent > 0.5f) {
            // Green to Yellow (100% to 50%)
            healthRed = 2.0f * (1.0f - healthPercent);
            healthGreen = 1.0f;
            healthBlue = 0.0f;
        } else if (healthPercent > 0.25f) {
            // Yellow to Orange (50% to 25%)
            healthRed = 1.0f;
            healthGreen = 0.5f + 2.0f * (healthPercent - 0.25f);
            healthBlue = 0.0f;
        } else {
            // Orange to Red (25% to 0%)
            healthRed = 1.0f;
            healthGreen = 2.0f * healthPercent;
            healthBlue = 0.0f;
        }

        buffer.vertex(positionMatrix, healthBarX, 0.0f, 0.0f).color(healthRed, healthGreen, healthBlue, 1.0f);
        buffer.vertex(positionMatrix, healthBarX + healthBarWidth, 0.0f, 0.0f).color(healthRed, healthGreen, healthBlue, 1.0f);
        buffer.vertex(positionMatrix, healthBarX + healthBarWidth, healthOffset, 0.0f).color(healthRed, healthGreen, healthBlue, 1.0f);
        buffer.vertex(positionMatrix, healthBarX, healthOffset, 0.0f).color(healthRed, healthGreen, healthBlue, 1.0f);

        BufferRenderer. drawWithGlobalProgram(buffer.end());

        // Draw thin outline around health bar for better visibility
        RenderSystem.lineWidth(1.0f);
        buffer = Tessellator. getInstance().begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats. POSITION_COLOR);

        // Outline
        buffer.vertex(positionMatrix, healthBarX, 0.0f, 0.0f).color(0.0f, 0.0f, 0.0f, 0.9f);
        buffer.vertex(positionMatrix, healthBarX + healthBarWidth, 0.0f, 0.0f).color(0.0f, 0.0f, 0.0f, 0.9f);

        buffer.vertex(positionMatrix, healthBarX + healthBarWidth, 0.0f, 0.0f).color(0.0f, 0.0f, 0.0f, 0.9f);
        buffer.vertex(positionMatrix, healthBarX + healthBarWidth, actualHeight, 0.0f).color(0.0f, 0.0f, 0.0f, 0.9f);

        buffer. vertex(positionMatrix, healthBarX + healthBarWidth, actualHeight, 0.0f).color(0.0f, 0.0f, 0.0f, 0.9f);
        buffer.vertex(positionMatrix, healthBarX, actualHeight, 0.0f).color(0.0f, 0.0f, 0.0f, 0.9f);

        buffer.vertex(positionMatrix, healthBarX, actualHeight, 0.0f).color(0.0f, 0.0f, 0.0f, 0.9f);
        buffer.vertex(positionMatrix, healthBarX, 0.0f, 0.0f).color(0.0f, 0.0f, 0.0f, 0.9f);

        BufferRenderer.drawWithGlobalProgram(buffer.end());

        matrixStack. pop();

        // Restore rendering state
        RenderSystem.enableDepthTest();
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        RenderSystem.lineWidth(1.0f);
    }

    private float getHealthPercent(Entity entity) {
        if (entity instanceof LivingEntity livingEntity) {
            return Math.max(0.0f, Math.min(1.0f, livingEntity.getHealth() / livingEntity.getMaxHealth()));
        }
        // For non-living entities, return full health
        return 1.0f;
    }
}