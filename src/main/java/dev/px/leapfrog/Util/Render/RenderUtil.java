package dev.px.leapfrog.Util.Render;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Render.Shaders.Impl.ArcShader;
import dev.px.leapfrog.Util.Render.Shaders.Impl.BlurShader;
import dev.px.leapfrog.Util.Render.Shaders.Impl.HUDShader;
import dev.px.leapfrog.Util.Render.Shaders.Impl.RoundedGradientShader;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.*;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class RenderUtil implements Global {

    public static RoundedGradientShader ROUNDED_GRADIENT_SHADER;
    public static HUDShader HUD_SHADER;
    public static BlurShader BLUR_SHADER;
    public static ArcShader ARC_SHADER;
    private static final Map<Integer, ImageTextureData> imageTextureCache = new HashMap<>();

    public static void initShaders() {
        ROUNDED_GRADIENT_SHADER = new RoundedGradientShader();
        HUD_SHADER = new HUDShader();
        BLUR_SHADER = new BlurShader();
        ARC_SHADER = new ArcShader();
    }

    public static void drawRoundedRectShaderClientColor(MatrixStack matrices, float x, float y, float width, float height, float radius, float alpha) {
        BufferBuilder bb = preShaderDraw(matrices, x - 10, y - 10, width + 20, height + 20);
        ROUNDED_GRADIENT_SHADER.setParameters(x, y, width, height, radius, alpha);
        ROUNDED_GRADIENT_SHADER.use();
        BufferRenderer.drawWithGlobalProgram(bb.end());
        endRender();
    }

    public static void drawRoundedRectShader(MatrixStack matrices, float x, float y, float width, float height, float radius, float alpha, Color c1, Color c2, Color c3, Color c4) {
        BufferBuilder bb = preShaderDraw(matrices, x - 10, y - 10, width + 20, height + 20);
        ROUNDED_GRADIENT_SHADER.setParameters(x, y, width, height, radius, alpha, c1, c2, c3, c4);
        ROUNDED_GRADIENT_SHADER.use();
        BufferRenderer.drawWithGlobalProgram(bb.end());
        endRender();
    }

    public static void drawRoundedRectShader(MatrixStack matrices, float x, float y, float width, float height, float radius, float alpha, Color color) {
        BufferBuilder bb = preShaderDraw(matrices, x - 10, y - 10, width + 20, height + 20);
        ROUNDED_GRADIENT_SHADER.setParameters(x, y, width, height, radius, alpha, color, color, color, color);
        ROUNDED_GRADIENT_SHADER.use();
        BufferRenderer.drawWithGlobalProgram(bb.end());
        endRender();
    }

    public static void drawRoundedBlur(MatrixStack matrices, float x, float y, float width, float height, float radius, Color c1, float blurStrenth, float blurOpacity) {
        BufferBuilder bb = preShaderDraw(matrices, x - 10, y - 10, width + 20, height + 20);
        BLUR_SHADER.setParameters(x, y, width, height, radius, c1, blurStrenth, blurOpacity);
        BLUR_SHADER.use();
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

    /**
     * Draws a BufferedImage to the screen
     *
     * @param matrices MatrixStack for rendering
     * @param x X position on screen
     * @param y Y position on screen
     * @param image The BufferedImage to render
     * @param width Target width of the image
     * @param height Target height of the image
     */
    public static void drawImage(MatrixStack matrices, float x, float y, BufferedImage image, float width, float height) {
        if (image == null) return;

        int imageHash = image.hashCode();
        ImageTextureData textureData = imageTextureCache.get(imageHash);

        // Create or update texture if needed
        if (textureData == null || textureData.hasExpired()) {
            // Clean up old texture if it exists
            if (textureData != null) {
                textureData.destroy();
            }

            try {
                // Convert BufferedImage to NativeImage
                NativeImage nativeImage = new NativeImage(
                        NativeImage.Format.RGBA,
                        image.getWidth(),
                        image.getHeight(),
                        false
                );

                // Copy pixel data
                for (int i = 0; i < image.getWidth(); i++) {
                    for (int j = 0; j < image.getHeight(); j++) {
                        int argb = image.getRGB(i, j);
                        int abgr = (argb & 0xFF000000) |         // Alpha
                                ((argb & 0x00FF0000) >> 16) | // Red -> Blue
                                (argb & 0x0000FF00) |         // Green stays
                                ((argb & 0x000000FF) << 16);  // Blue -> Red
                        nativeImage.setColor(i, j, abgr);
                    }
                }

                // Create texture
                NativeImageBackedTexture texture = new NativeImageBackedTexture(nativeImage);
                Identifier textureId =  Identifier.of("leapfrog", "dynamic_image_" + UUID.randomUUID());

                // Register texture with Minecraft
                mc.getTextureManager().registerTexture(textureId, texture);

                // Cache it
                textureData = new ImageTextureData(textureId, texture);
                imageTextureCache.put(imageHash, textureData);

            } catch (Exception e) {
                LOGGER.error("Failed to create dynamic texture", e);
                return;
            }
        }

        // Render the image
        RenderSystem.setShader(GameRenderer::getPositionTexProgram);
        RenderSystem.setShaderTexture(0, textureData.getTextureId());
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);

        DrawContext context = new DrawContext(mc, mc.getBufferBuilders().getEntityVertexConsumers());
        context.drawTexture(textureData.getTextureId(), (int)x, (int)y, 0, 0, (int)width, (int)height, (int)width, (int)height);

        RenderSystem.disableBlend();
    }

    /**
     * Clean up all cached textures. Should be called when the game is shutting down.
     */
    public static void cleanupImageCache() {
        for (ImageTextureData textureData : imageTextureCache.values()) {
            textureData.destroy();
        }
        imageTextureCache.clear();
    }

    /**
     * Tracks texture data and handles automatic cleanup
     */
    private static class ImageTextureData {
        private final Identifier textureId;
        private final NativeImageBackedTexture texture;
        private final long creationTime;
        private static final long MAX_AGE_MS = 300000; // 5 minutes

        public ImageTextureData(Identifier textureId, NativeImageBackedTexture texture) {
            this.textureId = textureId;
            this.texture = texture;
            this.creationTime = System.currentTimeMillis();
        }

        public Identifier getTextureId() {
            return textureId;
        }

        public boolean hasExpired() {
            return System.currentTimeMillis() - creationTime > MAX_AGE_MS;
        }

        public void destroy() {
            try {
                texture.close();
            } catch (Exception e) {
                // Ignore errors during cleanup
            }
        }
    }
}

