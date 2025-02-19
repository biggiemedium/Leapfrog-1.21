package dev.px.leapfrog.Util.Render;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Render.Shaders.Impl.RoundedGradientShader;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;

import java.awt.*;

public class RenderUtil implements Global {

    public static RoundedGradientShader ROUNDED_GRADIENT;

    public static void initShaders() {
        ROUNDED_GRADIENT = new RoundedGradientShader();
    }

    public static void drawRectShaderClientColor(MatrixStack matrices, float x, float y, float width, float height, float radius, float alpha) {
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
