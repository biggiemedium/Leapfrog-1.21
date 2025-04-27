package dev.px.leapfrog.Event.Render;

import dev.px.leapfrog.Event.Event;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Arm;

import java.awt.*;

/**
 * Event fired when rendering player arms
 */
public class RenderArmEvent extends Event {

    private final Arm arm;
    private final MatrixStack matrices;
    private final VertexConsumerProvider vertexConsumers;
    private final int light;
    private final float equipProgress;
    private final float swingProgress;
    private final PlayerEntityRenderer playerEntityRenderer;

    public RenderArmEvent(Arm arm, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, float equipProgress, float swingProgress, PlayerEntityRenderer playerEntityRenderer) {
        this.arm = arm;
        this.matrices = matrices;
        this.vertexConsumers = vertexConsumers;
        this.light = light;
        this.equipProgress = equipProgress;
        this.swingProgress = swingProgress;
        this.playerEntityRenderer = playerEntityRenderer;
    }

    public Arm getArm() {
        return arm;
    }

    public MatrixStack getMatrices() {
        return matrices;
    }

    public VertexConsumerProvider getVertexConsumers() {
        return vertexConsumers;
    }

    public int getLight() {
        return light;
    }

    public float getEquipProgress() {
        return equipProgress;
    }

    public float getSwingProgress() {
        return swingProgress;
    }

    public PlayerEntityRenderer getPlayerEntityRenderer() {
        return playerEntityRenderer;
    }
}
