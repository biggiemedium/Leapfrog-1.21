package dev.px.leapfrog.Util.Render;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Render.Shaders.Impl.ArcShader;
import dev.px.leapfrog.Util.Render.Shaders.Impl.HUDShader;
import dev.px.leapfrog.Util.Render.Shaders.Impl.RoundedGradientShader;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;

import java.awt.*;

public class RenderUtil implements Global {

    public static RoundedGradientShader ROUNDED_GRADIENT_SHADER;
    public static HUDShader HUD_SHADER;
    public static ArcShader ARC_SHADER;

    public static void initShaders() {
        ROUNDED_GRADIENT_SHADER = new RoundedGradientShader();
        HUD_SHADER = new HUDShader();
        ARC_SHADER = new ArcShader();
    }

    public static void drawRectShaderClientColor(MatrixStack matrices, float x, float y, float width, float height, float radius, float alpha) {
        BufferBuilder bb = preShaderDraw(matrices, x - 10, y - 10, width + 20, height + 20);
        ROUNDED_GRADIENT_SHADER.setParameters(x, y, width, height, radius, alpha);
        ROUNDED_GRADIENT_SHADER.use();
        BufferRenderer.drawWithGlobalProgram(bb.end());
        endRender();
    }

    public static void drawRectShader(MatrixStack matrices, float x, float y, float width, float height, float radius, float alpha, Color c1, Color c2, Color c3, Color c4) {
        BufferBuilder bb = preShaderDraw(matrices, x - 10, y - 10, width + 20, height + 20);
        ROUNDED_GRADIENT_SHADER.setParameters(x, y, width, height, radius, alpha, c1, c2, c3, c4);
        ROUNDED_GRADIENT_SHADER.use();
        BufferRenderer.drawWithGlobalProgram(bb.end());
        endRender();
    }

    public static void drawRectShader(MatrixStack matrices, float x, float y, float width, float height, float radius, float alpha, Color color) {
        BufferBuilder bb = preShaderDraw(matrices, x - 10, y - 10, width + 20, height + 20);
        ROUNDED_GRADIENT_SHADER.setParameters(x, y, width, height, radius, alpha, color, color, color, color);
        ROUNDED_GRADIENT_SHADER.use();
        BufferRenderer.drawWithGlobalProgram(bb.end());
        endRender();
    }

    public static void drawHUDElement(MatrixStack matrices, float x, float y, float width, float height,
                                      float width2, float height2, float radius, float blend, float alpha,
                                      float outline, float glow, Color c1, Color c2, Color c3, Color c4) {
        BufferBuilder bb = preShaderDraw(matrices, x - 10, y - 10, width + 20, height + 20);
        HUD_SHADER.setParameters(x, y, width, height, width2, height2, radius, blend, alpha, outline, glow, c1, c2, c3, c4);
        HUD_SHADER.use();
        BufferRenderer.drawWithGlobalProgram(bb.end());
        endRender();
    }

    public static void drawHUDElement(MatrixStack matrices, float x, float y, float width, float height, float radius, float alpha) {
        BufferBuilder bb = preShaderDraw(matrices, x - 10, y - 10, width + 20, height + 20);
        HUD_SHADER.setParameters(x, y, width, height, radius, alpha);
        HUD_SHADER.use();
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

    public static void drawLine(MatrixStack matrix, float x, float y, float x1, float y1, float lineWidth, int color) {
            Matrix4f posMatrix = matrix.peek().getPositionMatrix();

            float directionX = x1 - x;
            float directionY = y1 - y;

            float lineLength = (float) Math.sqrt(directionX * directionX + directionY * directionY);
            float normalizedX = directionX / lineLength;
            float normalizedY = -(directionY / lineLength);

            float width = lineWidth / 2.0f;

            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShader(GameRenderer::getPositionColorProgram);
            BufferBuilder bufferBuilder = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
            bufferBuilder.vertex(posMatrix, x + normalizedY * width, y + normalizedX * width, 0.0F).color(color);
            bufferBuilder.vertex(posMatrix, x1 + normalizedY * width, y1 + normalizedX * width, 0.0F).color(color);
            bufferBuilder.vertex(posMatrix, x1 - normalizedY * width, y1 - normalizedX * width, 0.0F).color(color);
            bufferBuilder.vertex(posMatrix, x - normalizedY * width, y - normalizedX * width, 0.0F).color(color);
            BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
            RenderSystem.disableBlend();
    }

    public static void drawArc(MatrixStack matrices, float x, float y, float width, float height, float radius, float thickness, float start, float end, Color c1, Color c2) {
        BufferBuilder bb = preShaderDraw(matrices, x - width / 2f, y - height / 2f, x + width / 2f, y + height / 2f);
        ARC_SHADER.setParameters(x, y, width, height, radius, thickness, start, end, c1, c2);
        ARC_SHADER.use();
        BufferRenderer.drawWithGlobalProgram(bb.end());
        endRender();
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




    public static void drawCircleOutline(MatrixStack matrices, float x, float y, float radius, float thickness, Color color) {
        Matrix4f matrix = matrices.peek().getPositionMatrix();

        RenderSystem.enableBlend();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        RenderSystem.defaultBlendFunc();

        BufferBuilder buffer = Tessellator.getInstance().begin(
                VertexFormat.DrawMode.TRIANGLE_STRIP,
                VertexFormats.POSITION_COLOR
        );

        float innerRadius = radius - thickness;
        int segments = 40;

        for (int i = 0; i <= segments; i++) {
            double angle = Math.PI * 2 * i / segments;
            float cos = (float) Math.cos(angle);
            float sin = (float) Math.sin(angle);

            // Outer vertex
            buffer.vertex(matrix, x + (cos * radius), y + (sin * radius), 0f)
                    .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());

            // Inner vertex
            buffer.vertex(matrix, x + (cos * innerRadius), y + (sin * innerRadius), 0f)
                    .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
        }

        // Connect back to start
        buffer.vertex(matrix, x + radius, y, 0f)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
        buffer.vertex(matrix, x + innerRadius, y, 0f)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());

        BuiltBuffer built = buffer.end();
        if (built != null) {
            try {
                built.close(); // Use close() instead of release()
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        RenderSystem.disableBlend();
    }


    public static void drawTexturedRect(MatrixStack matrices, Identifier texture, float x, float y, float width, float height) {
        RenderSystem.setShader(GameRenderer::getPositionTexProgram);
        RenderSystem.setShaderTexture(0, texture);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        DrawContext context = new DrawContext(mc, mc.getBufferBuilders().getEntityVertexConsumers());
        context.drawTexture(texture, (int)x, (int)y, 0, 0, (int)width, (int)height, (int)width, (int)height);

        RenderSystem.disableBlend();
    }
}
