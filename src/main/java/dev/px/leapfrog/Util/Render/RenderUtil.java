package dev.px.leapfrog.Util.Render;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Render.Shaders.Impl.RoundedGradientShader;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL20;

import java.awt.*;
import java.nio.FloatBuffer;

public class RenderUtil implements Global {

    public static RoundedGradientShader ROUNDED_GRADIENT;

    public static void initShaders() {
        ROUNDED_GRADIENT = new RoundedGradientShader();
    }

    public static void drawRectShader(MatrixStack matrices, float x, float y, float width, float height, float radius, float alpha) {
        BufferBuilder bb = preShaderDraw(matrices, x - 10, y - 10, width + 20, height + 20);
        ROUNDED_GRADIENT.setParameters(x, y, width, height, radius, alpha);
        ROUNDED_GRADIENT.use();
        BufferRenderer.drawWithGlobalProgram(bb.end());
        endRender();
    }

    public static void drawRectShader(MatrixStack matrices, float x, float y, float width, float height, float radius, float alpha, Color c1, Color c2, Color c3, Color c4) {
        BufferBuilder bb = preShaderDraw(matrices, x - 10, y - 10, width + 20, height + 20);
        ROUNDED_GRADIENT.setParameters(x, y, width, height, radius, alpha, c1, c2, c3, c4);
        ROUNDED_GRADIENT.use();
        BufferRenderer.drawWithGlobalProgram(bb.end());
        endRender();
    }

    public static void drawRectShader(MatrixStack matrices, float x, float y, float width, float height, float radius, float alpha, Color color) {
        BufferBuilder bb = preShaderDraw(matrices, x - 10, y - 10, width + 20, height + 20);
        ROUNDED_GRADIENT.setParameters(x, y, width, height, radius, alpha, color, color, color, color);
        ROUNDED_GRADIENT.use();
        BufferRenderer.drawWithGlobalProgram(bb.end());
        endRender();
    }

    public static void setupRender() {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
    }

    public static void endRender() {
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
    }

    public static BufferBuilder preShaderDraw(MatrixStack matrices, float x, float y, float width, float height) {
        setupRender();
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION);
        setRectanglePoints(buffer, matrix, x, y, x + width, y + height);
        return buffer;
    }

    public static void setRectanglePoints(BufferBuilder buffer, Matrix4f matrix, float x, float y, float x1, float y1) {
        buffer.vertex(matrix, x, y, 0);
        buffer.vertex(matrix, x, y1, 0);
        buffer.vertex(matrix, x1, y1, 0);
        buffer.vertex(matrix, x1, y, 0);
    }

    public static void drawRect(MatrixStack matrix, float startX, float startY, float endX, float endY, int color) {
        drawRect(matrix, startX, startY, endX, endY, color, 0);
    }

    public static void drawRect(MatrixStack matrix, float startX, float startY, float endX, float endY, int color, int zLevel) {
        Matrix4f posMatrix = matrix.peek().getPositionMatrix();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        BufferBuilder bufferBuilder = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        bufferBuilder.vertex(posMatrix, startX, endY, zLevel).color(color);
        bufferBuilder.vertex(posMatrix, endX, endY, zLevel).color(color);
        bufferBuilder.vertex(posMatrix, endX, startY, zLevel).color(color);
        bufferBuilder.vertex(posMatrix, startX, startY, zLevel).color(color);
        BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
        RenderSystem.disableBlend();
    }

    public static void drawQuarterCircle(MatrixStack matrix, float x, float y, float radius, int color, int position) {
        Tessellator tessellator = Tessellator.getInstance();
        Matrix4f posMatrix = matrix.peek().getPositionMatrix();

        double angle = 90;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        BufferBuilder bufferBuilder = Tessellator.getInstance().begin(VertexFormat.DrawMode.DEBUG_LINE_STRIP, VertexFormats.POSITION_COLOR);
        for (double i = angle * (position - 1); i < angle * (position - 1) + 90; i += 0.5f) {
            bufferBuilder.vertex(posMatrix, (float) (x + Math.sin(i * 3.141593 / 180.0) * radius), (float) (y + Math.cos(i * 3.141593 / 180.0) * radius), 0.0F).color(color);
        }
        BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());

        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        bufferBuilder = Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLES, VertexFormats.POSITION_COLOR);

        //TODO: fix this triangle drawing
        if (position == 1) {
            bufferBuilder.vertex(posMatrix, x, y + radius, 0.0F).color(color);
            bufferBuilder.vertex(posMatrix, x + radius, y, 0.0F).color(color);
            bufferBuilder.vertex(posMatrix, x, y, 0.0F).color(color);
        }
        else if (position == 2) {
            bufferBuilder.vertex(posMatrix, x, y - radius, 0.0F).color(color);
            bufferBuilder.vertex(posMatrix, x, y, 0.0F).color(color);
            bufferBuilder.vertex(posMatrix, x + radius, y, 0.0F).color(color);
        }
        else if (position == 3) {
            bufferBuilder.vertex(posMatrix, x, y - radius - 0.1f, 0.0F).color(color);
            bufferBuilder.vertex(posMatrix, x - radius, y, 0.0F).color(color);
            bufferBuilder.vertex(posMatrix, x, y, 0.0F).color(color);
        }
        else if (position == 4) {
            bufferBuilder.vertex(posMatrix, x, y + radius, 0.0F).color(color);
            bufferBuilder.vertex(posMatrix, x, y, 0.0F).color(color);
            bufferBuilder.vertex(posMatrix, x - radius, y, 0.0F).color(color);
        }

        BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
        RenderSystem.disableBlend();
    }

    public static void roundedRect(MatrixStack matrix, float startX, float startY, float endX, float endY, float radius, int color) {
        drawRect(matrix, startX, startY - radius, endX, endY + radius, color);
        drawRect(matrix, startX - radius, startY, startX, endY, color);
        drawRect(matrix, endX, startY, endX + radius, endY, color);

        drawQuarterCircle(matrix, endX, endY, radius - 0.2f, color, 1);
        drawQuarterCircle(matrix, endX, startY, radius - 0.2f, color, 2);
        drawQuarterCircle(matrix, startX, startY, radius - 0.2f, color, 3);
        drawQuarterCircle(matrix, startX, endY, radius - 0.2f, color, 4);
    }

    public static void drawBorderedRect(MatrixStack matrix, float x, float y, float x2, float y2, float lineSize, int color, int borderColor) {
        drawRect(matrix, x, y, x2, y2, color);
        drawRect(matrix, x, y, x + lineSize, y2, borderColor);
        drawRect(matrix, x2 - lineSize, y, x2, y2, borderColor);
        drawRect(matrix, x, y2 - lineSize, x2, y2, borderColor);
        drawRect(matrix, x, y, x2, y + lineSize, borderColor);
    }

    public static boolean isMouseOver(double x, double y, double width, double height, double mouseX, double mouseY) {
        return mouseX >= x && mouseY >= y && mouseX <= (x + width) && mouseY <= (y + height);
    }

    public static void playClickSound() {
        if (mc.player != null) { // Ensure the player exists
            mc.player.playSound(
                    Registries.SOUND_EVENT.get(Identifier.of("minecraft:ui.button.click")),
                    1.0f,
                    1.0f
            );
        }
    }

    public static void beginScissor(double x, double y, double endX, double endY) {
        double width = endX - x;
        double height = endY - y;
        width = Math.max(0, width);
        height = Math.max(0, height);
        float mulScale = (float) mc.getWindow().getScaleFactor();
        int invertedY = (int) ((mc.getWindow().getScaledHeight() - (y + height)) * mulScale);
        RenderSystem.enableScissor((int) (x * mulScale), invertedY, (int) (width * mulScale), (int) (height * mulScale));
    }

    public static void endScissor() {
        RenderSystem.disableScissor();
    }
}
