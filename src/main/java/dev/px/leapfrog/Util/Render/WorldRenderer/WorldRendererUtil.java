package dev.px.leapfrog.Util.Render.WorldRenderer;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Math.MathUtil;
import dev.px.leapfrog.Util.Render.Font.FontRenderer;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.*;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Vector3f;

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


    /**
     * Draws a filled box in 3D world space with optimized rendering
     * @param stack Matrix stack
     * @param box Bounding box
     * @param color Box color
     */
    public static void drawFilledBox(MatrixStack stack, Box box, Color color) {
        Camera camera = mc.gameRenderer.getCamera();
        double camX = camera.getPos().x;
        double camY = camera.getPos().y;
        double camZ = camera.getPos().z;

        float minX = (float) (box.minX - camX);
        float minY = (float) (box.minY - camY);
        float minZ = (float) (box.minZ - camZ);
        float maxX = (float) (box.maxX - camX);
        float maxY = (float) (box.maxY - camY);
        float maxZ = (float) (box.maxZ - camZ);

        Matrix4f model = stack.peek().getPositionMatrix();
        int r = color.getRed();
        int g = color.getGreen();
        int b = color.getBlue();
        int a = color.getAlpha();

        setupRender();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        RenderSystem.disableCull();
        RenderSystem.disableDepthTest();

        BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);

        buffer.vertex(model, minX, minY, minZ).color(r, g, b, a);
        buffer.vertex(model, maxX, minY, minZ).color(r, g, b, a);
        buffer.vertex(model, maxX, minY, maxZ).color(r, g, b, a);
        buffer.vertex(model, minX, minY, maxZ).color(r, g, b, a);

        buffer.vertex(model, minX, maxY, minZ).color(r, g, b, a);
        buffer.vertex(model, minX, maxY, maxZ).color(r, g, b, a);
        buffer.vertex(model, maxX, maxY, maxZ).color(r, g, b, a);
        buffer.vertex(model, maxX, maxY, minZ).color(r, g, b, a);

        buffer.vertex(model, minX, minY, minZ).color(r, g, b, a);
        buffer.vertex(model, minX, maxY, minZ).color(r, g, b, a);
        buffer.vertex(model, maxX, maxY, minZ).color(r, g, b, a);
        buffer.vertex(model, maxX, minY, minZ).color(r, g, b, a);

        buffer.vertex(model, minX, minY, maxZ).color(r, g, b, a);
        buffer.vertex(model, maxX, minY, maxZ).color(r, g, b, a);
        buffer.vertex(model, maxX, maxY, maxZ).color(r, g, b, a);
        buffer.vertex(model, minX, maxY, maxZ).color(r, g, b, a);

        buffer.vertex(model, minX, minY, minZ).color(r, g, b, a);
        buffer.vertex(model, minX, minY, maxZ).color(r, g, b, a);
        buffer.vertex(model, minX, maxY, maxZ).color(r, g, b, a);
        buffer.vertex(model, minX, maxY, minZ).color(r, g, b, a);

        buffer.vertex(model, maxX, minY, minZ).color(r, g, b, a);
        buffer.vertex(model, maxX, maxY, minZ).color(r, g, b, a);
        buffer.vertex(model, maxX, maxY, maxZ).color(r, g, b, a);
        buffer.vertex(model, maxX, minY, maxZ).color(r, g, b, a);

        BufferRenderer.drawWithGlobalProgram(buffer.end());

        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
        endRender();
    }

    /**
     * Draws a line between two points in 3D space with improved performance
     * @param stack Matrix stack
     * @param start Start position
     * @param end End position
     * @param color Line color
     * @param lineWidth Line width
     */
    public static void drawLine(MatrixStack stack, Vec3d start, Vec3d end, Color color, float lineWidth) {
        Camera camera = mc.gameRenderer.getCamera();
        double camX = camera.getPos().x;
        double camY = camera.getPos().y;
        double camZ = camera.getPos().z;

        Matrix4f matrix = stack.peek().getPositionMatrix();

        setupRender();
        RenderSystem.disableDepthTest();
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getRenderTypeLinesProgram);
        RenderSystem.lineWidth(lineWidth);

        BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.LINES, VertexFormats.LINES);

        float startX = (float) (start.x - camX);
        float startY = (float) (start.y - camY);
        float startZ = (float) (start.z - camZ);
        float endX = (float) (end.x - camX);
        float endY = (float) (end.y - camY);
        float endZ = (float) (end.z - camZ);

        Vector3f normal = getNormal(startX, startY, startZ, endX, endY, endZ);

        buffer.vertex(matrix, startX, startY, startZ)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha())
                .normal(normal.x(), normal.y(), normal.z());

        buffer.vertex(matrix, endX, endY, endZ)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha())
                .normal(normal.x(), normal.y(), normal.z());

        BufferRenderer.drawWithGlobalProgram(buffer.end());

        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
        endRender();
    }

    /**
     * Draws the outline of a box in 3D world space
     * @param stack Matrix stack
     * @param box Bounding box
     * @param color Outline color
     * @param lineWidth Line width
     */
    public static void drawBoxOutline(MatrixStack stack, Box box, Color color, float lineWidth) {
        Camera camera = mc.gameRenderer.getCamera();
        double camX = camera.getPos().x;
        double camY = camera.getPos().y;
        double camZ = camera.getPos().z;

        float minX = (float) (box.minX - camX);
        float minY = (float) (box.minY - camY);
        float minZ = (float) (box.minZ - camZ);
        float maxX = (float) (box.maxX - camX);
        float maxY = (float) (box.maxY - camY);
        float maxZ = (float) (box.maxZ - camZ);

        Matrix4f matrix = stack.peek().getPositionMatrix();

        setupRender();
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getRenderTypeLinesProgram);
        RenderSystem.lineWidth(lineWidth);

        BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.LINES, VertexFormats.LINES);

        // Bottom face
        drawLine(buffer, matrix, minX, minY, minZ, maxX, minY, minZ, color);
        drawLine(buffer, matrix, maxX, minY, minZ, maxX, minY, maxZ, color);
        drawLine(buffer, matrix, maxX, minY, maxZ, minX, minY, maxZ, color);
        drawLine(buffer, matrix, minX, minY, maxZ, minX, minY, minZ, color);

        // Top face
        drawLine(buffer, matrix, minX, maxY, minZ, maxX, maxY, minZ, color);
        drawLine(buffer, matrix, maxX, maxY, minZ, maxX, maxY, maxZ, color);
        drawLine(buffer, matrix, maxX, maxY, maxZ, minX, maxY, maxZ, color);
        drawLine(buffer, matrix, minX, maxY, maxZ, minX, maxY, minZ, color);

        // Connecting lines
        drawLine(buffer, matrix, minX, minY, minZ, minX, maxY, minZ, color);
        drawLine(buffer, matrix, maxX, minY, minZ, maxX, maxY, minZ, color);
        drawLine(buffer, matrix, maxX, minY, maxZ, maxX, maxY, maxZ, color);
        drawLine(buffer, matrix, minX, minY, maxZ, minX, maxY, maxZ, color);

        BufferRenderer.drawWithGlobalProgram(buffer.end());

        RenderSystem.enableCull();
        endRender();
    }

    /**
     * Draws the outline of a specific side of a box
     * @param stack Matrix stack
     * @param box Bounding box
     * @param color Outline color
     * @param lineWidth Line width
     * @param dir Direction for the side to outline
     */
    public static void drawSideOutline(MatrixStack stack, Box box, Color color, float lineWidth, Direction dir) {
        Camera camera = mc.gameRenderer.getCamera();
        double camX = camera.getPos().x;
        double camY = camera.getPos().y;
        double camZ = camera.getPos().z;

        float minX = (float) (box.minX - camX);
        float minY = (float) (box.minY - camY);
        float minZ = (float) (box.minZ - camZ);
        float maxX = (float) (box.maxX - camX);
        float maxY = (float) (box.maxY - camY);
        float maxZ = (float) (box.maxZ - camZ);

        Matrix4f matrix = stack.peek().getPositionMatrix();

        setupRender();
        RenderSystem.setShader(GameRenderer::getRenderTypeLinesProgram);
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.lineWidth(lineWidth);

        BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.LINES, VertexFormats.LINES);

        switch (dir) {
            case UP -> {
                drawLine(buffer, matrix, minX, maxY, minZ, maxX, maxY, minZ, color);
                drawLine(buffer, matrix, maxX, maxY, minZ, maxX, maxY, maxZ, color);
                drawLine(buffer, matrix, maxX, maxY, maxZ, minX, maxY, maxZ, color);
                drawLine(buffer, matrix, minX, maxY, maxZ, minX, maxY, minZ, color);
            }
            case DOWN -> {
                drawLine(buffer, matrix, minX, minY, minZ, maxX, minY, minZ, color);
                drawLine(buffer, matrix, maxX, minY, minZ, maxX, minY, maxZ, color);
                drawLine(buffer, matrix, maxX, minY, maxZ, minX, minY, maxZ, color);
                drawLine(buffer, matrix, minX, minY, maxZ, minX, minY, minZ, color);
            }
            case EAST -> {
                drawLine(buffer, matrix, maxX, minY, minZ, maxX, maxY, minZ, color);
                drawLine(buffer, matrix, maxX, maxY, minZ, maxX, maxY, maxZ, color);
                drawLine(buffer, matrix, maxX, maxY, maxZ, maxX, minY, maxZ, color);
                drawLine(buffer, matrix, maxX, minY, maxZ, maxX, minY, minZ, color);
            }
            case WEST -> {
                drawLine(buffer, matrix, minX, minY, minZ, minX, maxY, minZ, color);
                drawLine(buffer, matrix, minX, maxY, minZ, minX, maxY, maxZ, color);
                drawLine(buffer, matrix, minX, maxY, maxZ, minX, minY, maxZ, color);
                drawLine(buffer, matrix, minX, minY, maxZ, minX, minY, minZ, color);
            }
            case NORTH -> {
                drawLine(buffer, matrix, minX, minY, minZ, maxX, minY, minZ, color);
                drawLine(buffer, matrix, maxX, minY, minZ, maxX, maxY, minZ, color);
                drawLine(buffer, matrix, maxX, maxY, minZ, minX, maxY, minZ, color);
                drawLine(buffer, matrix, minX, maxY, minZ, minX, minY, minZ, color);
            }
            case SOUTH -> {
                drawLine(buffer, matrix, minX, minY, maxZ, maxX, minY, maxZ, color);
                drawLine(buffer, matrix, maxX, minY, maxZ, maxX, maxY, maxZ, color);
                drawLine(buffer, matrix, maxX, maxY, maxZ, minX, maxY, maxZ, color);
                drawLine(buffer, matrix, minX, maxY, maxZ, minX, minY, maxZ, color);
            }
        }

        BufferRenderer.drawWithGlobalProgram(buffer.end());

        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        endRender();
    }

    /**
     * Draws a filled side of a box
     * @param stack Matrix stack
     * @param box Bounding box
     * @param color Fill color
     * @param dir Direction of the side
     */
    public static void drawFilledSide(MatrixStack stack, Box box, Color color, Direction dir) {
        Camera camera = mc.gameRenderer.getCamera();
        double camX = camera.getPos().x;
        double camY = camera.getPos().y;
        double camZ = camera.getPos().z;

        float minX = (float) (box.minX - camX);
        float minY = (float) (box.minY - camY);
        float minZ = (float) (box.minZ - camZ);
        float maxX = (float) (box.maxX - camX);
        float maxY = (float) (box.maxY - camY);
        float maxZ = (float) (box.maxZ - camZ);

        Matrix4f matrix = stack.peek().getPositionMatrix();
        int r = color.getRed();
        int g = color.getGreen();
        int b = color.getBlue();
        int a = color.getAlpha();

        setupRender();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        RenderSystem.disableCull();
        RenderSystem.disableDepthTest();

        BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);

        switch (dir) {
            case DOWN -> {
                buffer.vertex(matrix, minX, minY, minZ).color(r, g, b, a);
                buffer.vertex(matrix, maxX, minY, minZ).color(r, g, b, a);
                buffer.vertex(matrix, maxX, minY, maxZ).color(r, g, b, a);
                buffer.vertex(matrix, minX, minY, maxZ).color(r, g, b, a);
            }
            case UP -> {
                buffer.vertex(matrix, minX, maxY, minZ).color(r, g, b, a);
                buffer.vertex(matrix, minX, maxY, maxZ).color(r, g, b, a);
                buffer.vertex(matrix, maxX, maxY, maxZ).color(r, g, b, a);
                buffer.vertex(matrix, maxX, maxY, minZ).color(r, g, b, a);
            }
            case NORTH -> {
                buffer.vertex(matrix, minX, minY, minZ).color(r, g, b, a);
                buffer.vertex(matrix, minX, maxY, minZ).color(r, g, b, a);
                buffer.vertex(matrix, maxX, maxY, minZ).color(r, g, b, a);
                buffer.vertex(matrix, maxX, minY, minZ).color(r, g, b, a);
            }
            case SOUTH -> {
                buffer.vertex(matrix, minX, minY, maxZ).color(r, g, b, a);
                buffer.vertex(matrix, maxX, minY, maxZ).color(r, g, b, a);
                buffer.vertex(matrix, maxX, maxY, maxZ).color(r, g, b, a);
                buffer.vertex(matrix, minX, maxY, maxZ).color(r, g, b, a);
            }
            case WEST -> {
                buffer.vertex(matrix, minX, minY, minZ).color(r, g, b, a);
                buffer.vertex(matrix, minX, minY, maxZ).color(r, g, b, a);
                buffer.vertex(matrix, minX, maxY, maxZ).color(r, g, b, a);
                buffer.vertex(matrix, minX, maxY, minZ).color(r, g, b, a);
            }
            case EAST -> {
                buffer.vertex(matrix, maxX, minY, minZ).color(r, g, b, a);
                buffer.vertex(matrix, maxX, maxY, minZ).color(r, g, b, a);
                buffer.vertex(matrix, maxX, maxY, maxZ).color(r, g, b, a);
                buffer.vertex(matrix, maxX, minY, maxZ).color(r, g, b, a);
            }
        }

        BufferRenderer.drawWithGlobalProgram(buffer.end());

        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
        endRender();
    }



    /**
     * Helper method to draw a line segment in a buffer
     * @param buffer Buffer to draw into
     * @param matrix Transformation matrix
     * @param x1 Start X
     * @param y1 Start Y
     * @param z1 Start Z
     * @param x2 End X
     * @param y2 End Y
     * @param z2 End Z
     * @param color Line color
     */
    private static void drawLine(BufferBuilder buffer, Matrix4f matrix, float x1, float y1, float z1,
                                 float x2, float y2, float z2, Color color) {
        Vector3f normal = getNormal(x1, y1, z1, x2, y2, z2);

        buffer.vertex(matrix, x1, y1, z1)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha())
                .normal(normal.x(), normal.y(), normal.z());

        buffer.vertex(matrix, x2, y2, z2)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha())
                .normal(normal.x(), normal.y(), normal.z());
    }

    /**
     * Adds outlined box vertices to the buffer builder with a glowing effect
     * @param minX The min x of the box
     * @param minY The min y of the box
     * @param minZ The min z of the box
     * @param maxX The max x of the box
     * @param maxY The max y of the box
     * @param maxZ The max z of the box
     * @param startColor The color at the bottom of the box
     * @param endColor The color at the top of the box (for gradient effect)
     * @param buffer The buffer builder to add vertices to
     * @param matrix The matrix stack position matrix
     */
    public static void addChainedGlowBoxVertices(float minX, float minY, float minZ, float maxX, float maxY, float maxZ,
                                                 Color startColor, Color endColor, BufferBuilder buffer, Matrix4f matrix) {
        // Bottom face (start color)
        buffer.vertex(matrix, minX, minY, minZ).color(startColor.getRed(), startColor.getGreen(), startColor.getBlue(), 0);
        buffer.vertex(matrix, minX, minY, maxZ).color(startColor.getRed(), startColor.getGreen(), startColor.getBlue(), 0);
        buffer.vertex(matrix, maxX, minY, maxZ).color(startColor.getRed(), startColor.getGreen(), startColor.getBlue(), 0);
        buffer.vertex(matrix, maxX, minY, minZ).color(startColor.getRed(), startColor.getGreen(), startColor.getBlue(), 0);

        // North face (gradient)
        buffer.vertex(matrix, minX, minY, minZ).color(startColor.getRed(), startColor.getGreen(), startColor.getBlue(), startColor.getAlpha());
        buffer.vertex(matrix, minX, maxY, minZ).color(endColor.getRed(), endColor.getGreen(), endColor.getBlue(), endColor.getAlpha());
        buffer.vertex(matrix, maxX, maxY, minZ).color(endColor.getRed(), endColor.getGreen(), endColor.getBlue(), endColor.getAlpha());
        buffer.vertex(matrix, maxX, minY, minZ).color(startColor.getRed(), startColor.getGreen(), startColor.getBlue(), startColor.getAlpha());

        // South face (gradient)
        buffer.vertex(matrix, minX, minY, maxZ).color(startColor.getRed(), startColor.getGreen(), startColor.getBlue(), startColor.getAlpha());
        buffer.vertex(matrix, maxX, minY, maxZ).color(startColor.getRed(), startColor.getGreen(), startColor.getBlue(), startColor.getAlpha());
        buffer.vertex(matrix, maxX, maxY, maxZ).color(endColor.getRed(), endColor.getGreen(), endColor.getBlue(), endColor.getAlpha());
        buffer.vertex(matrix, minX, maxY, maxZ).color(endColor.getRed(), endColor.getGreen(), endColor.getBlue(), endColor.getAlpha());

        // East face (gradient)
        buffer.vertex(matrix, maxX, minY, minZ).color(startColor.getRed(), startColor.getGreen(), startColor.getBlue(), startColor.getAlpha());
        buffer.vertex(matrix, maxX, maxY, minZ).color(endColor.getRed(), endColor.getGreen(), endColor.getBlue(), endColor.getAlpha());
        buffer.vertex(matrix, maxX, maxY, maxZ).color(endColor.getRed(), endColor.getGreen(), endColor.getBlue(), endColor.getAlpha());
        buffer.vertex(matrix, maxX, minY, maxZ).color(startColor.getRed(), startColor.getGreen(), startColor.getBlue(), startColor.getAlpha());

        // West face (gradient)
        buffer.vertex(matrix, minX, minY, minZ).color(startColor.getRed(), startColor.getGreen(), startColor.getBlue(), startColor.getAlpha());
        buffer.vertex(matrix, minX, minY, maxZ).color(startColor.getRed(), startColor.getGreen(), startColor.getBlue(), startColor.getAlpha());
        buffer.vertex(matrix, minX, maxY, maxZ).color(endColor.getRed(), endColor.getGreen(), endColor.getBlue(), endColor.getAlpha());
        buffer.vertex(matrix, minX, maxY, minZ).color(endColor.getRed(), endColor.getGreen(), endColor.getBlue(), endColor.getAlpha());

        // Top face (end color)
        buffer.vertex(matrix, minX, maxY, minZ).color(endColor.getRed(), endColor.getGreen(), endColor.getBlue(), endColor.getAlpha());
        buffer.vertex(matrix, minX, maxY, maxZ).color(endColor.getRed(), endColor.getGreen(), endColor.getBlue(), endColor.getAlpha());
        buffer.vertex(matrix, maxX, maxY, maxZ).color(endColor.getRed(), endColor.getGreen(), endColor.getBlue(), endColor.getAlpha());
        buffer.vertex(matrix, maxX, maxY, minZ).color(endColor.getRed(), endColor.getGreen(), endColor.getBlue(), endColor.getAlpha());
    }

    /**
     * Draws a glowing (gradient) box with specified dimensions at a specified position
     * @param stack The matrix stack
     * @param box The bounding box
     * @param height Additional height above the box
     * @param startColor The color at the bottom of the box
     * @param endColor The color at the top of the box (for gradient effect)
     */
    public static void drawGlowingBox(MatrixStack stack, Box box, float height, Color startColor, Color endColor) {
        Camera camera = mc.gameRenderer.getCamera();
        double camX = camera.getPos().x;
        double camY = camera.getPos().y;
        double camZ = camera.getPos().z;

        float minX = (float) (box.minX - camX);
        float minY = (float) (box.minY - camY);
        float minZ = (float) (box.minZ - camZ);
        float maxX = (float) (box.maxX - camX);
        float maxY = (float) (box.maxY - camY + height); // Add height to create glow above
        float maxZ = (float) (box.maxZ - camZ);

        Matrix4f matrix = stack.peek().getPositionMatrix();

        setupRender();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();

        BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        addChainedGlowBoxVertices(minX, minY, minZ, maxX, maxY, maxZ, startColor, endColor, buffer, matrix);
        BufferRenderer.drawWithGlobalProgram(buffer.end());

        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
        endRender();
    }

    /**
     * Draws a circle around an entity in 3D space
     *
     * @param entity The entity to draw a circle around
     * @param radius The radius of the circle
     * @param color The color of the circle
     * @param shade Whether to apply a shading effect to the circle
     */
    public static void drawCircle(MatrixStack matrices, Entity entity, final double radius, final int color, final boolean shade) {
        Camera camera = mc.gameRenderer.getCamera();
        float tickDelta = mc.getRenderTickCounter().getLastFrameDuration();

        double x = MathHelper.lerp(tickDelta, entity.prevX, entity.getX()) - camera.getPos().x;
        double y = MathHelper.lerp(tickDelta, entity.prevY, entity.getY()) - camera.getPos().y + 1.0 + Math.sin(System.currentTimeMillis() / 2E+2);
        double z = MathHelper.lerp(tickDelta, entity.prevZ, entity.getZ()) - camera.getPos().z;

        matrices.push();
        matrices.translate(x, y, z);

        float alpha = (float) ColorHelper.Argb.getAlpha(color) / 255.0f;
        float red = (float) ColorHelper.Argb.getRed(color) / 255.0f;
        float green = (float) ColorHelper.Argb.getGreen(color) / 255.0f;
        float blue = (float) ColorHelper.Argb.getBlue(color) / 255.0f;

        RenderSystem.enableBlend();
        RenderSystem.disableCull();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);

        Matrix4f matrix = matrices.peek().getPositionMatrix();
        BufferBuilder BUFFER = Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLE_STRIP, VertexFormats.POSITION_COLOR);
        

        for (float i = 0; i < Math.PI * 2; i += Math.PI * 2 / 64.0F) {
            float vecX = (float) (radius * Math.cos(i));
            float vecZ = (float) (radius * Math.sin(i));

            if (shade) {
                float offset = (float) -Math.cos(System.currentTimeMillis() / 2E+2) / 2.0F;
                BUFFER.vertex(matrix, vecX, offset, vecZ)
                        .color(red, green, blue, 0.0F);

                BUFFER.vertex(matrix, vecX, 0, vecZ)
                        .color(red, green, blue, 0.85F);
            } else {
                BUFFER.vertex(matrix, vecX, 0, vecZ)
                        .color(red, green, blue, alpha);
            }
        }

        BufferRenderer.drawWithGlobalProgram(BUFFER.end());

        RenderSystem.enableDepthTest();
        RenderSystem.enableCull();
        RenderSystem.disableBlend();

        matrices.pop();
    }

    /**
     * Draws a glowing highlight above a block
     * @param stack Matrix stack
     * @param box The base bounding box
     * @param glowHeight Height of the glowing effect above the box
     * @param baseColor Base color for the glow effect
     */
    public static void drawBlockGlow(MatrixStack stack, Box box, float glowHeight, Color baseColor) {
        // Create a transparent version of the color for the gradient
        Color topColor = new Color(baseColor.getRed(), baseColor.getGreen(), baseColor.getBlue(), 0);

        // Draw the glowing box that extends above the original box
        drawGlowingBox(stack, box, glowHeight, baseColor, topColor);

        // Draw a subtle outline around the original box
        drawBoxOutline(stack, box, new Color(baseColor.getRed(), baseColor.getGreen(), baseColor.getBlue(),
                baseColor.getAlpha() / 2), 1.5f);
    }

    /**
     * Creates a Vector3f normal for line rendering
     * @param x1 First point X
     * @param y1 First point Y
     * @param z1 First point Z
     * @param x2 Second point X
     * @param y2 Second point Y
     * @param z2 Second point Z
     * @return Normalized vector
     */
    public static Vector3f getNormal(float x1, float y1, float z1, float x2, float y2, float z2) {
        float xNormal = x2 - x1;
        float yNormal = y2 - y1;
        float zNormal = z2 - z1;
        float normalSqrt = MathHelper.sqrt(xNormal * xNormal + yNormal * yNormal + zNormal * zNormal);

        return new Vector3f(xNormal / normalSqrt, yNormal / normalSqrt, zNormal / normalSqrt);
    }

    /**
     * Setup rendering state
     */
    public static void setupRender() {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
    }

    /**
     * Reset rendering state
     */
    public static void endRender() {
        RenderSystem.disableBlend();
    }

}