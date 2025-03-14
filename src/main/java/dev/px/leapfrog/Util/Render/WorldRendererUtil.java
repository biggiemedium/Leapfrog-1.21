package dev.px.leapfrog.Util.Render;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Math.MathUtil;
import dev.px.leapfrog.Util.Render.Font.FontRenderer;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;

import java.awt.*;

public class WorldRendererUtil implements Global {

    /**
     * Used to create a "sliding" effect from one block to another
     * @param from The starting box
     * @param to The target box
     * @param delta Interpolation factor (0.0-1.0)
     * @return Interpolated box
     */
    public static @NotNull Box interpolateBox(@NotNull Box from, @NotNull Box to, float delta) {
        double X = MathUtil.interpolate(from.maxX, to.maxX, delta);
        double Y = MathUtil.interpolate(from.maxY, to.maxY, delta);
        double Z = MathUtil.interpolate(from.maxZ, to.maxZ, delta);
        double X1 = MathUtil.interpolate(from.minX, to.minX, delta);
        double Y1 = MathUtil.interpolate(from.minY, to.minY, delta);
        double Z1 = MathUtil.interpolate(from.minZ, to.minZ, delta);
        return new Box(X1, Y1, Z1, X, Y, Z);
    }

    /**
     * Draws text in 3D world space
     * @param text The text to render
     * @param pos Position in world space
     * @param offX X offset
     * @param offY Y offset
     * @param textOffset Text centering offset
     * @param color Text color
     * @param fontRenderer Font renderer to use
     */
    public static void drawTextIn3D(String text, @NotNull Vec3d pos, double offX, double offY, double textOffset, @NotNull Color color, FontRenderer fontRenderer) {
        MatrixStack matrices = new MatrixStack();
        Camera camera = mc.gameRenderer.getCamera();
        RenderSystem.disableDepthTest();
        RenderSystem.disableCull();
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(camera.getPitch()));
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(camera.getYaw() + 180.0F));
        matrices.translate(pos.getX() - camera.getPos().x, pos.getY() - camera.getPos().y, pos.getZ() - camera.getPos().z);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-camera.getYaw()));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(camera.getPitch()));
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        matrices.translate(offX, offY - 0.1, -0.01);
        matrices.scale(-0.025f, -0.025f, 0);
        fontRenderer.drawCenteredString(matrices, text, textOffset, 0f, color.getRGB());
        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
    }



    /**
     * Checks if a box is within the camera frustum
     * @param box Box to check
     * @param frustum Camera frustum
     * @return True if the box is visible
     */
    public static boolean isBoxVisible(Box box, Frustum frustum) {
        return frustum.isVisible(box);
    }
}