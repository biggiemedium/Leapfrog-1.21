package dev.px.leapfrog.Util.Render.WorldRenderer;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.px.leapfrog.Util.Global;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.awt.*;

public class CosmosWorldRenderer implements Global {

    /**
     * Draws a filled box with specified dimensions
     */
    public static void drawFilledBox(MatrixStack matrices, Box box, double height, double length, double width, Color color) {
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);

        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();

        Box expandedBox = new Box(
                box.minX, box.minY, box.minZ,
                box.maxX + length, box.maxY + height, box.maxZ + width
        );

        buffer.vertex(matrix, (float) expandedBox.minX, (float) expandedBox.minY, (float) expandedBox.minZ)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
        buffer.vertex(matrix, (float) expandedBox.maxX, (float) expandedBox.minY, (float) expandedBox.minZ)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
        buffer.vertex(matrix, (float) expandedBox.maxX, (float) expandedBox.minY, (float) expandedBox.maxZ)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
        buffer.vertex(matrix, (float) expandedBox.minX, (float) expandedBox.minY, (float) expandedBox.maxZ)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());

        buffer.vertex(matrix, (float) expandedBox.minX, (float) expandedBox.maxY, (float) expandedBox.minZ)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
        buffer.vertex(matrix, (float) expandedBox.minX, (float) expandedBox.maxY, (float) expandedBox.maxZ)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
        buffer.vertex(matrix, (float) expandedBox.maxX, (float) expandedBox.maxY, (float) expandedBox.maxZ)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
        buffer.vertex(matrix, (float) expandedBox.maxX, (float) expandedBox.maxY, (float) expandedBox.minZ)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());

        buffer.vertex(matrix, (float) expandedBox.minX, (float) expandedBox.minY, (float) expandedBox.minZ)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
        buffer.vertex(matrix, (float) expandedBox.minX, (float) expandedBox.maxY, (float) expandedBox.minZ)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
        buffer.vertex(matrix, (float) expandedBox.maxX, (float) expandedBox.maxY, (float) expandedBox.minZ)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
        buffer.vertex(matrix, (float) expandedBox.maxX, (float) expandedBox.minY, (float) expandedBox.minZ)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());

        buffer.vertex(matrix, (float) expandedBox.minX, (float) expandedBox.minY, (float) expandedBox.maxZ)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
        buffer.vertex(matrix, (float) expandedBox.maxX, (float) expandedBox.minY, (float) expandedBox.maxZ)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
        buffer.vertex(matrix, (float) expandedBox.maxX, (float) expandedBox.maxY, (float) expandedBox.maxZ)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
        buffer.vertex(matrix, (float) expandedBox.minX, (float) expandedBox.maxY, (float) expandedBox.maxZ)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());

        buffer.vertex(matrix, (float) expandedBox.minX, (float) expandedBox.minY, (float) expandedBox.minZ)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
        buffer.vertex(matrix, (float) expandedBox.minX, (float) expandedBox.minY, (float) expandedBox.maxZ)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
        buffer.vertex(matrix, (float) expandedBox.minX, (float) expandedBox.maxY, (float) expandedBox.maxZ)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
        buffer.vertex(matrix, (float) expandedBox.minX, (float) expandedBox.maxY, (float) expandedBox.minZ)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());

        buffer.vertex(matrix, (float) expandedBox.maxX, (float) expandedBox.minY, (float) expandedBox.minZ)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
        buffer.vertex(matrix, (float) expandedBox.maxX, (float) expandedBox.maxY, (float) expandedBox.minZ)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
        buffer.vertex(matrix, (float) expandedBox.maxX, (float) expandedBox.maxY, (float) expandedBox.maxZ)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
        buffer.vertex(matrix, (float) expandedBox.maxX, (float) expandedBox.minY, (float) expandedBox.maxZ)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());

        BufferRenderer.drawWithGlobalProgram(buffer.end());

        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    /**
     * Draws an outline box with specified dimensions
     */
    public static void drawOutlineBox(MatrixStack matrices, Box box, double height, double length, double width, Color color) {
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.LINES, VertexFormats.POSITION_COLOR);

        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.lineWidth(2.0f);

        Box expandedBox = new Box(
                box.minX, box.minY, box.minZ,
                box.maxX + length, box.maxY + height, box.maxZ + width
        );

        buffer.vertex(matrix, (float) expandedBox.minX, (float) expandedBox.minY, (float) expandedBox.minZ)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
        buffer.vertex(matrix, (float) expandedBox.maxX, (float) expandedBox.minY, (float) expandedBox.minZ)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());

        buffer.vertex(matrix, (float) expandedBox.maxX, (float) expandedBox.minY, (float) expandedBox.minZ)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
        buffer.vertex(matrix, (float) expandedBox.maxX, (float) expandedBox.minY, (float) expandedBox.maxZ)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());

        buffer.vertex(matrix, (float) expandedBox.maxX, (float) expandedBox.minY, (float) expandedBox.maxZ)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
        buffer.vertex(matrix, (float) expandedBox.minX, (float) expandedBox.minY, (float) expandedBox.maxZ)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());

        buffer.vertex(matrix, (float) expandedBox.minX, (float) expandedBox.minY, (float) expandedBox.maxZ)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
        buffer.vertex(matrix, (float) expandedBox.minX, (float) expandedBox.minY, (float) expandedBox.minZ)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());

        buffer.vertex(matrix, (float) expandedBox.minX, (float) expandedBox.maxY, (float) expandedBox.minZ)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
        buffer.vertex(matrix, (float) expandedBox.maxX, (float) expandedBox.maxY, (float) expandedBox.minZ)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());

        buffer.vertex(matrix, (float) expandedBox.maxX, (float) expandedBox.maxY, (float) expandedBox.minZ)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
        buffer.vertex(matrix, (float) expandedBox.maxX, (float) expandedBox.maxY, (float) expandedBox.maxZ)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());

        buffer.vertex(matrix, (float) expandedBox.maxX, (float) expandedBox.maxY, (float) expandedBox.maxZ)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
        buffer.vertex(matrix, (float) expandedBox.minX, (float) expandedBox.maxY, (float) expandedBox.maxZ)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());

        buffer.vertex(matrix, (float) expandedBox.minX, (float) expandedBox.maxY, (float) expandedBox.maxZ)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
        buffer.vertex(matrix, (float) expandedBox.minX, (float) expandedBox.maxY, (float) expandedBox.minZ)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());

        buffer.vertex(matrix, (float) expandedBox.minX, (float) expandedBox.minY, (float) expandedBox.minZ)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
        buffer.vertex(matrix, (float) expandedBox.minX, (float) expandedBox.maxY, (float) expandedBox.minZ)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());

        buffer.vertex(matrix, (float) expandedBox.maxX, (float) expandedBox.minY, (float) expandedBox.minZ)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
        buffer.vertex(matrix, (float) expandedBox.maxX, (float) expandedBox.maxY, (float) expandedBox.minZ)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());

        buffer.vertex(matrix, (float) expandedBox.maxX, (float) expandedBox.minY, (float) expandedBox.maxZ)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
        buffer.vertex(matrix, (float) expandedBox.maxX, (float) expandedBox.maxY, (float) expandedBox.maxZ)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());

        buffer.vertex(matrix, (float) expandedBox.minX, (float) expandedBox.minY, (float) expandedBox.maxZ)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
        buffer.vertex(matrix, (float) expandedBox.minX, (float) expandedBox.maxY, (float) expandedBox.maxZ)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());

        BufferRenderer.drawWithGlobalProgram(buffer.end());

        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        RenderSystem.lineWidth(1.0f);
    }

    /**
     * Draws a glow box with specified dimensions and colors
     */
    public static void drawGlowBox(MatrixStack matrices, Box box, double height, double length, double width, Color startColor, Color endColor) {
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);

        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();

        Box expandedBox = new Box(
                box.minX, box.minY, box.minZ,
                box.maxX + length, box.maxY + height, box.maxZ + width
        );

        buffer.vertex(matrix, (float) expandedBox.minX, (float) expandedBox.minY, (float) expandedBox.minZ)
                .color(startColor.getRed(), startColor.getGreen(), startColor.getBlue(), startColor.getAlpha());
        buffer.vertex(matrix, (float) expandedBox.maxX, (float) expandedBox.minY, (float) expandedBox.minZ)
                .color(startColor.getRed(), startColor.getGreen(), startColor.getBlue(), startColor.getAlpha());
        buffer.vertex(matrix, (float) expandedBox.maxX, (float) expandedBox.minY, (float) expandedBox.maxZ)
                .color(startColor.getRed(), startColor.getGreen(), startColor.getBlue(), startColor.getAlpha());
        buffer.vertex(matrix, (float) expandedBox.minX, (float) expandedBox.minY, (float) expandedBox.maxZ)
                .color(startColor.getRed(), startColor.getGreen(), startColor.getBlue(), startColor.getAlpha());

        buffer.vertex(matrix, (float) expandedBox.minX, (float) expandedBox.maxY, (float) expandedBox.minZ)
                .color(endColor.getRed(), endColor.getGreen(), endColor.getBlue(), endColor.getAlpha());
        buffer.vertex(matrix, (float) expandedBox.minX, (float) expandedBox.maxY, (float) expandedBox.maxZ)
                .color(endColor.getRed(), endColor.getGreen(), endColor.getBlue(), endColor.getAlpha());
        buffer.vertex(matrix, (float) expandedBox.maxX, (float) expandedBox.maxY, (float) expandedBox.maxZ)
                .color(endColor.getRed(), endColor.getGreen(), endColor.getBlue(), endColor.getAlpha());
        buffer.vertex(matrix, (float) expandedBox.maxX, (float) expandedBox.maxY, (float) expandedBox.minZ)
                .color(endColor.getRed(), endColor.getGreen(), endColor.getBlue(), endColor.getAlpha());

        buffer.vertex(matrix, (float) expandedBox.minX, (float) expandedBox.minY, (float) expandedBox.minZ)
                .color(startColor.getRed(), startColor.getGreen(), startColor.getBlue(), startColor.getAlpha());
        buffer.vertex(matrix, (float) expandedBox.minX, (float) expandedBox.maxY, (float) expandedBox.minZ)
                .color(endColor.getRed(), endColor.getGreen(), endColor.getBlue(), endColor.getAlpha());
        buffer.vertex(matrix, (float) expandedBox.maxX, (float) expandedBox.maxY, (float) expandedBox.minZ)
                .color(endColor.getRed(), endColor.getGreen(), endColor.getBlue(), endColor.getAlpha());
        buffer.vertex(matrix, (float) expandedBox.maxX, (float) expandedBox.minY, (float) expandedBox.minZ)
                .color(startColor.getRed(), startColor.getGreen(), startColor.getBlue(), startColor.getAlpha());

        buffer.vertex(matrix, (float) expandedBox.minX, (float) expandedBox.minY, (float) expandedBox.maxZ)
                .color(startColor.getRed(), startColor.getGreen(), startColor.getBlue(), startColor.getAlpha());
        buffer.vertex(matrix, (float) expandedBox.maxX, (float) expandedBox.minY, (float) expandedBox.maxZ)
                .color(startColor.getRed(), startColor.getGreen(), startColor.getBlue(), startColor.getAlpha());
        buffer.vertex(matrix, (float) expandedBox.maxX, (float) expandedBox.maxY, (float) expandedBox.maxZ)
                .color(endColor.getRed(), endColor.getGreen(), endColor.getBlue(), endColor.getAlpha());
        buffer.vertex(matrix, (float) expandedBox.minX, (float) expandedBox.maxY, (float) expandedBox.maxZ)
                .color(endColor.getRed(), endColor.getGreen(), endColor.getBlue(), endColor.getAlpha());

        buffer.vertex(matrix, (float) expandedBox.minX, (float) expandedBox.minY, (float) expandedBox.minZ)
                .color(startColor.getRed(), startColor.getGreen(), startColor.getBlue(), startColor.getAlpha());
        buffer.vertex(matrix, (float) expandedBox.minX, (float) expandedBox.minY, (float) expandedBox.maxZ)
                .color(startColor.getRed(), startColor.getGreen(), startColor.getBlue(), startColor.getAlpha());
        buffer.vertex(matrix, (float) expandedBox.minX, (float) expandedBox.maxY, (float) expandedBox.maxZ)
                .color(endColor.getRed(), endColor.getGreen(), endColor.getBlue(), endColor.getAlpha());
        buffer.vertex(matrix, (float) expandedBox.minX, (float) expandedBox.maxY, (float) expandedBox.minZ)
                .color(endColor.getRed(), endColor.getGreen(), endColor.getBlue(), endColor.getAlpha());

        buffer.vertex(matrix, (float) expandedBox.maxX, (float) expandedBox.minY, (float) expandedBox.minZ)
                .color(startColor.getRed(), startColor.getGreen(), startColor.getBlue(), startColor.getAlpha());
        buffer.vertex(matrix, (float) expandedBox.maxX, (float) expandedBox.maxY, (float) expandedBox.minZ)
                .color(endColor.getRed(), endColor.getGreen(), endColor.getBlue(), endColor.getAlpha());
        buffer.vertex(matrix, (float) expandedBox.maxX, (float) expandedBox.maxY, (float) expandedBox.maxZ)
                .color(endColor.getRed(), endColor.getGreen(), endColor.getBlue(), endColor.getAlpha());
        buffer.vertex(matrix, (float) expandedBox.maxX, (float) expandedBox.minY, (float) expandedBox.maxZ)
                .color(startColor.getRed(), startColor.getGreen(), startColor.getBlue(), startColor.getAlpha());

        BufferRenderer.drawWithGlobalProgram(buffer.end());

        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    /**
     * Draws a claw box with specified dimensions
     */
    public static void drawClawBox(MatrixStack matrices, Box box, double height, double length, double width, Color color) {
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);

        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.lineWidth(2.0f);

        Box expandedBox = new Box(
                box.minX, box.minY, box.minZ,
                box.maxX + length, box.maxY + height, box.maxZ + width
        );

        float minX = (float) expandedBox.minX;
        float minY = (float) expandedBox.minY;
        float minZ = (float) expandedBox.minZ;
        float maxX = (float) expandedBox.maxX;
        float maxY = (float) expandedBox.maxY;
        float maxZ = (float) expandedBox.maxZ;

        drawClawLine(buffer, matrix, minX, minY, minZ, minX + (maxX - minX) * 0.2f, minY, minZ, color);
        drawClawLine(buffer, matrix, maxX, minY, minZ, maxX - (maxX - minX) * 0.2f, minY, minZ, color);
        drawClawLine(buffer, matrix, minX, minY, maxZ, minX + (maxX - minX) * 0.2f, minY, maxZ, color);
        drawClawLine(buffer, matrix, maxX, minY, maxZ, maxX - (maxX - minX) * 0.2f, minY, maxZ, color);

        drawClawLine(buffer, matrix, minX, minY, minZ, minX, minY, minZ + (maxZ - minZ) * 0.2f, color);
        drawClawLine(buffer, matrix, maxX, minY, minZ, maxX, minY, minZ + (maxZ - minZ) * 0.2f, color);
        drawClawLine(buffer, matrix, minX, minY, maxZ, minX, minY, maxZ - (maxZ - minZ) * 0.2f, color);
        drawClawLine(buffer, matrix, maxX, minY, maxZ, maxX, minY, maxZ - (maxZ - minZ) * 0.2f, color);

        drawClawLine(buffer, matrix, minX, maxY, minZ, minX + (maxX - minX) * 0.2f, maxY, minZ, color);
        drawClawLine(buffer, matrix, maxX, maxY, minZ, maxX - (maxX - minX) * 0.2f, maxY, minZ, color);
        drawClawLine(buffer, matrix, minX, maxY, maxZ, minX + (maxX - minX) * 0.2f, maxY, maxZ, color);
        drawClawLine(buffer, matrix, maxX, maxY, maxZ, maxX - (maxX - minX) * 0.2f, maxY, maxZ, color);

        drawClawLine(buffer, matrix, minX, maxY, minZ, minX, maxY, minZ + (maxZ - minZ) * 0.2f, color);
        drawClawLine(buffer, matrix, maxX, maxY, minZ, maxX, maxY, minZ + (maxZ - minZ) * 0.2f, color);
        drawClawLine(buffer, matrix, minX, maxY, maxZ, minX, maxY, maxZ - (maxZ - minZ) * 0.2f, color);
        drawClawLine(buffer, matrix, maxX, maxY, maxZ, maxX, maxY, maxZ - (maxZ - minZ) * 0.2f, color);

        drawClawLine(buffer, matrix, minX, minY, minZ, minX, minY + (maxY - minY) * 0.2f, minZ, color);
        drawClawLine(buffer, matrix, minX, maxY, minZ, minX, maxY - (maxY - minY) * 0.2f, minZ, color);

        drawClawLine(buffer, matrix, maxX, minY, minZ, maxX, minY + (maxY - minY) * 0.2f, minZ, color);
        drawClawLine(buffer, matrix, maxX, maxY, minZ, maxX, maxY - (maxY - minY) * 0.2f, minZ, color);

        drawClawLine(buffer, matrix, minX, minY, maxZ, minX, minY + (maxY - minY) * 0.2f, maxZ, color);
        drawClawLine(buffer, matrix, minX, maxY, maxZ, minX, maxY - (maxY - minY) * 0.2f, maxZ, color);

        drawClawLine(buffer, matrix, maxX, minY, maxZ, maxX, minY + (maxY - minY) * 0.2f, maxZ, color);
        drawClawLine(buffer, matrix, maxX, maxY, maxZ, maxX, maxY - (maxY - minY) * 0.2f, maxZ, color);

        BufferRenderer.drawWithGlobalProgram(buffer.end());

        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        RenderSystem.lineWidth(1.0f);
    }

    /**
     * Helper method to draw a colored line segment for claw box
     */
    private static void drawClawLine(BufferBuilder buffer, Matrix4f matrix, float x1, float y1, float z1, float x2, float y2, float z2, Color color) {
        buffer.vertex(matrix, x1, y1, z1).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
        buffer.vertex(matrix, x2, y2, z2).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
    }

    /**
     * Renders a circle with specified parameters
     */
    public static void renderCircle(MatrixStack matrices, Vec3d vec3d, double radius, double height, Color color) {
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.DEBUG_LINE_STRIP, VertexFormats.POSITION_COLOR);

        Vec3d cameraPos = mc.gameRenderer.getCamera().getPos();
        double x = vec3d.x - cameraPos.x;
        double y = vec3d.y + height - cameraPos.y;
        double z = vec3d.z - cameraPos.z;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        RenderSystem.lineWidth(2.0f);

        for (int i = 0; i <= 360; i += 5) {
            double radian = Math.toRadians(i);
            float fx = (float) (x + Math.sin(radian) * radius);
            float fz = (float) (z + Math.cos(radian) * radius);
            buffer.vertex(matrix, fx, (float) y, fz)
                    .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
        }

        BufferRenderer.drawWithGlobalProgram(buffer.end());

        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        RenderSystem.lineWidth(1.0f);
    }

    /**
     * Helper method to set up billboard rotation for nametags
     */
    private static void setupBillboardRotation(MatrixStack matrices, double x, double y, double z) {
        matrices.translate(x, y, z);

        Camera camera = mc.gameRenderer.getCamera();
        matrices.multiply(camera.getRotation());
    }

    /**
     * Draws text in 3D world space aligned to the player's view
     */
    public static void drawText3D(MatrixStack matrices, String text, double x, double y, double z, float scale, Color color) {
        matrices.push();

        setupBillboardRotation(matrices, x, y, z);
        matrices.scale(-0.025F * scale, -0.025F * scale, 0.025F * scale);

        Matrix4f matrix = matrices.peek().getPositionMatrix();
        float textWidth = mc.textRenderer.getWidth(text);
        mc.textRenderer.draw(text, -textWidth / 2, 0, color.getRGB(), false, matrix, mc.getBufferBuilders().getEntityVertexConsumers(),
                TextRenderer.TextLayerType.NORMAL, 0, 15728880);

        matrices.pop();
    }

    /**
     * Draws a filled face of a box
     */
    public static void drawBoxFace(MatrixStack matrices, Box box, Direction face, Color color) {
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);

        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();

        float minX = (float)box.minX;
        float minY = (float)box.minY;
        float minZ = (float)box.minZ;
        float maxX = (float)box.maxX;
        float maxY = (float)box.maxY;
        float maxZ = (float)box.maxZ;

        switch (face) {
            case DOWN -> {
                buffer.vertex(matrix, minX, minY, minZ).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
                buffer.vertex(matrix, maxX, minY, minZ).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
                buffer.vertex(matrix, maxX, minY, maxZ).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
                buffer.vertex(matrix, minX, minY, maxZ).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
            }
            case UP -> {
                buffer.vertex(matrix, minX, maxY, minZ).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
                buffer.vertex(matrix, minX, maxY, maxZ).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
                buffer.vertex(matrix, maxX, maxY, maxZ).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
                buffer.vertex(matrix, maxX, maxY, minZ).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
            }
            case NORTH -> {
                buffer.vertex(matrix, minX, minY, minZ).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
                buffer.vertex(matrix, minX, maxY, minZ).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
                buffer.vertex(matrix, maxX, maxY, minZ).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
                buffer.vertex(matrix, maxX, minY, minZ).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
            }
            case SOUTH -> {
                buffer.vertex(matrix, minX, minY, maxZ).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
                buffer.vertex(matrix, maxX, minY, maxZ).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
                buffer.vertex(matrix, maxX, maxY, maxZ).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
                buffer.vertex(matrix, minX, maxY, maxZ).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
            }
            case WEST -> {
                buffer.vertex(matrix, minX, minY, minZ).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
                buffer.vertex(matrix, minX, minY, maxZ).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
                buffer.vertex(matrix, minX, maxY, maxZ).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
                buffer.vertex(matrix, minX, maxY, minZ).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
            }
            case EAST -> {
                buffer.vertex(matrix, maxX, minY, minZ).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
                buffer.vertex(matrix, maxX, maxY, minZ).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
                buffer.vertex(matrix, maxX, maxY, maxZ).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
                buffer.vertex(matrix, maxX, minY, maxZ).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
            }
        }

        BufferRenderer.drawWithGlobalProgram(buffer.end());

        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    /**
     * Draws a box with specified color on each face
     */
    public static void drawColoredBox(MatrixStack matrices, Box box, Color up, Color down, Color north, Color south, Color east, Color west) {
        drawBoxFace(matrices, box, Direction.UP, up);
        drawBoxFace(matrices, box, Direction.DOWN, down);
        drawBoxFace(matrices, box, Direction.NORTH, north);
        drawBoxFace(matrices, box, Direction.SOUTH, south);
        drawBoxFace(matrices, box, Direction.EAST, east);
        drawBoxFace(matrices, box, Direction.WEST, west);
    }

    /**
     * Draws a pulsing box that changes opacity over time
     */
    public static void drawPulsingBox(MatrixStack matrices, Box box, Color color, long animationDuration) {
        float pulse = (System.currentTimeMillis() % animationDuration) / (float) animationDuration;
        float opacity = 0.3f + 0.7f * (float) Math.sin(pulse * Math.PI);

        Color pulsingColor = new Color(
                color.getRed(),
                color.getGreen(),
                color.getBlue(),
                (int) (color.getAlpha() * opacity)
        );

        drawFilledBox(matrices, box, 0, 0, 0, pulsingColor);
    }
}