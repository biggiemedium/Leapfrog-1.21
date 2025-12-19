package dev.px.leapfrog.Module.Impl. Visual.esp;

import com. google.common.eventbus.Subscribe;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.px.leapfrog.Event.Render.Render3DEvent;
import dev.px.leapfrog.Module.Impl.Visual.ESP;
import dev.px.leapfrog.Setting. Impl.NumberSetting;
import dev.px.leapfrog.Setting.Mode;
import it.unimi.dsi. fastutil.objects.Object2ObjectOpenHashMap;
import net. minecraft.client.render.*;
import net.minecraft.client.render. entity.EntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.awt.*;

public class WireFrameESP extends Mode<ESP> {

    private final NumberSetting scale = new NumberSetting("Scale", this, 1.0, 0.5, 2.0, 1);

    // Renderer state
    private static Render3DEvent currentEvent;
    private static Color currentColor;
    private static double offsetX;
    private static double offsetY;
    private static double offsetZ;
    private static Camera camera;

    public WireFrameESP(String name, ESP parent) {
        super(name, parent);
    }

    @Subscribe
    public void onRender3D(Render3DEvent event) {
        if (isNullCheck()) return;

        currentEvent = event;
        camera = mc.gameRenderer. getCamera();

        for (Entity e : mc.world. getEntities()) {
            if (getParent().shouldRender(e)) {
                renderWireframe(e, event);
            }
        }
    }

    @SuppressWarnings("unchecked")
    private void renderWireframe(Entity entity, Render3DEvent event) {
        currentColor = getParent().getColorFor(entity);

        float tickDelta = event.getTickDelta();

        // Calculate interpolated position
        offsetX = MathHelper.lerp(tickDelta, entity.prevX, entity.getX());
        offsetY = MathHelper. lerp(tickDelta, entity.prevY, entity.getY());
        offsetZ = MathHelper.lerp(tickDelta, entity.prevZ, entity. getZ());

        try {
            EntityRenderer<?  super Entity> renderer = mc.getEntityRenderDispatcher().getRenderer(entity);

            MatrixStack matrices = new MatrixStack();
            matrices.push();

            // Apply scale
            float scaleValue = scale.getValue().floatValue();
            matrices.scale(scaleValue, scaleValue, scaleValue);

            // Create custom vertex consumer provider
            WireframeVertexConsumerProvider vertexConsumers = new WireframeVertexConsumerProvider();

            // Get light at entity position
            int light = mc.getEntityRenderDispatcher().getLight(entity, tickDelta);

            // Render entity with custom vertex consumer
            renderer.render(entity, entity.getYaw(tickDelta), tickDelta, matrices, vertexConsumers, light);

            matrices.pop();
        } catch (Exception e) {
            // Silently fail if entity rendering fails
        }
    }

    // Custom vertex consumer provider
    private static class WireframeVertexConsumerProvider implements VertexConsumerProvider {
        private final Object2ObjectOpenHashMap<RenderLayer, WireframeVertexConsumer> buffers = new Object2ObjectOpenHashMap<>();

        @Override
        public VertexConsumer getBuffer(RenderLayer layer) {
            // Skip certain render layers that shouldn't be wireframed
            if (layer. toString().contains("eyes") || layer.toString().contains("item")) {
                return NoopVertexConsumer.INSTANCE;
            }

            if (isTextLayer(layer)) {
                return NoopVertexConsumer.INSTANCE;
            }

            WireframeVertexConsumer vertexConsumer = buffers.get(layer);

            if (vertexConsumer == null) {
                vertexConsumer = new WireframeVertexConsumer();
                buffers.put(layer, vertexConsumer);
            }

            return vertexConsumer;
        }

        private boolean isTextLayer(RenderLayer layer) {
            // Check against all text-related render layers
            return layer == RenderLayer.getTextBackground() ||
                    layer == RenderLayer.getTextBackgroundSeeThrough();
        }
    }

    // Noop vertex consumer for layers we want to skip
    private static class NoopVertexConsumer implements VertexConsumer {
        public static final NoopVertexConsumer INSTANCE = new NoopVertexConsumer();

        @Override
        public VertexConsumer vertex(float x, float y, float z) {
            return this;
        }

        @Override
        public VertexConsumer color(int red, int green, int blue, int alpha) {
            return this;
        }

        @Override
        public VertexConsumer texture(float u, float v) {
            return this;
        }

        @Override
        public VertexConsumer overlay(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer light(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer normal(float x, float y, float z) {
            return this;
        }
    }

    // Custom vertex consumer that renders quads as wireframes
    private static class WireframeVertexConsumer implements VertexConsumer {
        private final double[] xs = new double[4];
        private final double[] ys = new double[4];
        private final double[] zs = new double[4];
        private int vertexIndex = 0;

        @Override
        public VertexConsumer vertex(float x, float y, float z) {
            xs[vertexIndex] = x;
            ys[vertexIndex] = y;
            zs[vertexIndex] = z;

            vertexIndex++;

            if (vertexIndex == 4) {
                // We have a complete quad, render it as wireframe
                renderQuadAsWireframe();
                vertexIndex = 0;
            }

            return this;
        }

        private void renderQuadAsWireframe() {
            if (currentEvent == null || camera == null) return;

            MatrixStack matrixStack = currentEvent.getMatrixStack();
            Vec3d cameraPos = camera. getPos();

            RenderSystem.setShader(GameRenderer:: getPositionColorProgram);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableDepthTest();
            RenderSystem.disableCull();
            RenderSystem.lineWidth(1.5f);

            matrixStack.push();

            Tessellator tessellator = Tessellator.getInstance();
            BufferBuilder buffer = tessellator.begin(
                    VertexFormat. DrawMode.DEBUG_LINES,
                    VertexFormats. POSITION_COLOR
            );

            var positionMatrix = matrixStack.peek().getPositionMatrix();

            float red = currentColor.getRed() / 255.0f;
            float green = currentColor.getGreen() / 255.0f;
            float blue = currentColor.getBlue() / 255.0f;
            float alpha = currentColor.getAlpha() / 255.0f;

            // Draw lines between vertices to create wireframe
            // Line 0 -> 1
            buffer.vertex(positionMatrix,
                            (float)(offsetX + xs[0] - cameraPos.x),
                            (float)(offsetY + ys[0] - cameraPos.y),
                            (float)(offsetZ + zs[0] - cameraPos.z))
                    .color(red, green, blue, alpha);
            buffer.vertex(positionMatrix,
                            (float)(offsetX + xs[1] - cameraPos.x),
                            (float)(offsetY + ys[1] - cameraPos.y),
                            (float)(offsetZ + zs[1] - cameraPos.z))
                    .color(red, green, blue, alpha);

            // Line 1 -> 2
            buffer. vertex(positionMatrix,
                            (float)(offsetX + xs[1] - cameraPos. x),
                            (float)(offsetY + ys[1] - cameraPos.y),
                            (float)(offsetZ + zs[1] - cameraPos.z))
                    .color(red, green, blue, alpha);
            buffer.vertex(positionMatrix,
                            (float)(offsetX + xs[2] - cameraPos.x),
                            (float)(offsetY + ys[2] - cameraPos.y),
                            (float)(offsetZ + zs[2] - cameraPos.z))
                    .color(red, green, blue, alpha);

            // Line 2 -> 3
            buffer.vertex(positionMatrix,
                            (float)(offsetX + xs[2] - cameraPos.x),
                            (float)(offsetY + ys[2] - cameraPos.y),
                            (float)(offsetZ + zs[2] - cameraPos.z))
                    .color(red, green, blue, alpha);
            buffer.vertex(positionMatrix,
                            (float)(offsetX + xs[3] - cameraPos.x),
                            (float)(offsetY + ys[3] - cameraPos.y),
                            (float)(offsetZ + zs[3] - cameraPos.z))
                    .color(red, green, blue, alpha);

            // Line 3 -> 0
            buffer. vertex(positionMatrix,
                            (float)(offsetX + xs[3] - cameraPos. x),
                            (float)(offsetY + ys[3] - cameraPos.y),
                            (float)(offsetZ + zs[3] - cameraPos.z))
                    .color(red, green, blue, alpha);
            buffer.vertex(positionMatrix,
                            (float)(offsetX + xs[0] - cameraPos.x),
                            (float)(offsetY + ys[0] - cameraPos.y),
                            (float)(offsetZ + zs[0] - cameraPos.z))
                    .color(red, green, blue, alpha);

            BufferRenderer.drawWithGlobalProgram(buffer.end());

            matrixStack.pop();

            RenderSystem.enableDepthTest();
            RenderSystem. enableCull();
            RenderSystem.disableBlend();
            RenderSystem.lineWidth(1.0f);
        }

        @Override
        public VertexConsumer color(int red, int green, int blue, int alpha) {
            return this;
        }

        @Override
        public VertexConsumer texture(float u, float v) {
            return this;
        }

        @Override
        public VertexConsumer overlay(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer light(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer normal(float x, float y, float z) {
            return this;
        }
    }
}