package dev.px.leapfrog.Util.Render.NanoVG;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Render.Color.ColorUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferRenderer;
import org.lwjgl.nanovg.NVGColor;
import org.lwjgl.nanovg.NVGPaint;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.nanovg.NanoVGGL3;
import org.lwjgl.opengl.*;
import org.lwjgl.system.MemoryStack;

import java.awt.*;
import java.util.Random;

import static org.lwjgl.nanovg.NanoVG.nvgBeginPath;
import static org.lwjgl.nanovg.NanoVG.nvgCircle;

/**
 * Low-level NanoVG rendering utility class
 * Provides direct access to NanoVG rendering capabilities
 */
public class NanoVGRenderer implements Global {

    private static long nvgContext;
    private static float ratio;

    // Store GL state to restore after NanoVG rendering
    private static int previousFramebuffer;
    private static int previousTexture;
    private static int previousActiveTexture;
    private static int previousArrayBuffer;
    private static int previousElementArrayBuffer;
    private static int previousProgram;
    private static int previousVertexArray;
    private static int[] previousViewport = new int[4];
    private static boolean previousBlendEnabled;
    private static boolean previousCullFaceEnabled;
    private static boolean previousDepthTestEnabled;
    private static boolean previousScissorTestEnabled;



    /**
     * Initializes the NanoVG context
     */
    public static void init() {
        try {
            if (GL.getCapabilities() == null) {
                GL.createCapabilities();
            }

            nvgContext = NanoVGGL3.nnvgCreate(NanoVGGL3.NVG_ANTIALIAS | NanoVGGL3.NVG_STENCIL_STROKES);
            if (nvgContext == 0) {
                Leapfrog.LOGGER.error("Could not initialize NanoVG!");
            } else {
                Leapfrog.LOGGER.info("NanoVG initialized successfully!");
            }
        } catch (Exception e) {
            Leapfrog.LOGGER.error("Error initializing NanoVG: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void beginFrame() {
        if (nvgContext == 0) return;

        RenderSystem.assertOnRenderThread();

        // Save COMPLETE GL state
        previousFramebuffer = GlStateManager._getInteger(GL30.GL_FRAMEBUFFER_BINDING);
        previousTexture = GlStateManager._getInteger(GL11.GL_TEXTURE_BINDING_2D);
        previousActiveTexture = GlStateManager._getActiveTexture();
        previousArrayBuffer = GlStateManager._getInteger(GL15.GL_ARRAY_BUFFER_BINDING);
        previousElementArrayBuffer = GlStateManager._getInteger(GL15.GL_ELEMENT_ARRAY_BUFFER_BINDING);
        previousProgram = GlStateManager._getInteger(GL20.GL_CURRENT_PROGRAM);
        previousVertexArray = GlStateManager._getInteger(GL30.GL_VERTEX_ARRAY_BINDING);

        // Save viewport
        GL11.glGetIntegerv(GL11.GL_VIEWPORT, previousViewport);

        // Save blend/depth/cull state
        previousBlendEnabled = GL11.glIsEnabled(GL11.GL_BLEND);
        previousCullFaceEnabled = GL11.glIsEnabled(GL11.GL_CULL_FACE);
        previousDepthTestEnabled = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
        previousScissorTestEnabled = GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);

        // Setup GL state for NanoVG
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.disableCull();

        // Critical: Clear shader to prevent conflicts
        RenderSystem.setShader(() -> null);

        MinecraftClient mc = MinecraftClient.getInstance();
        int windowWidth = mc.getWindow().getFramebufferWidth();
        int windowHeight = mc.getWindow().getFramebufferHeight();

        ratio = (float) windowWidth / (float) mc.getWindow().getScaledWidth();

        NanoVG.nvgBeginFrame(nvgContext, windowWidth, windowHeight, ratio);

        float uiScale = (float) mc.getWindow().getScaleFactor();
        NanoVG.nvgScale(nvgContext, uiScale, uiScale);
    }

    public static void endFrame() {
        if (nvgContext == 0) return;

        // End NanoVG frame (this causes the texture corruption)
        NanoVG.nvgEndFrame(nvgContext);

        // CRITICAL: Unbind everything NanoVG touched
        // NanoVG binds its own VAO, VBOs, textures, and framebuffer

        // Unbind NanoVG's VAO first
        GlStateManager._glBindVertexArray(0);

        // Unbind all buffer objects
        GlStateManager._glBindBuffer(GL15.GL_ARRAY_BUFFER, 0);
        GlStateManager._glBindBuffer(GL15.GL_ELEMENT_ARRAY_BUFFER, 0);

        // Unbind shader program
        GlStateManager._glUseProgram(0);

        // Reset ALL texture units (NanoVG can use multiple)
        for (int i = 0; i < 8; i++) {
            GlStateManager._activeTexture(GL13.GL_TEXTURE0 + i);
            GlStateManager._bindTexture(0);
        }

        // CRITICAL: Restore the framebuffer binding
        // This is what causes the texture corruption - NanoVG might unbind the framebuffer
        GlStateManager._glBindFramebuffer(GL30.GL_FRAMEBUFFER, previousFramebuffer);

        // Restore previous texture state
        GlStateManager._activeTexture(previousActiveTexture);
        GlStateManager._bindTexture(previousTexture);

        // Restore buffer bindings
        GlStateManager._glBindBuffer(GL15.GL_ARRAY_BUFFER, previousArrayBuffer);
        GlStateManager._glBindBuffer(GL15.GL_ELEMENT_ARRAY_BUFFER, previousElementArrayBuffer);

        // Restore VAO
        GlStateManager._glBindVertexArray(previousVertexArray);

        // Restore shader
        GlStateManager._glUseProgram(previousProgram);

        // Restore viewport
        GlStateManager._viewport(
                previousViewport[0],
                previousViewport[1],
                previousViewport[2],
                previousViewport[3]
        );

        // Restore blend/depth/cull state
        if (previousBlendEnabled) {
            GlStateManager._enableBlend();
        } else {
            GlStateManager._disableBlend();
        }

        if (previousDepthTestEnabled) {
            GlStateManager._enableDepthTest();
        } else {
            GlStateManager._disableDepthTest();
        }

        if (previousCullFaceEnabled) {
            GlStateManager._enableCull();
        } else {
            GlStateManager._disableCull();
        }

        if (!previousScissorTestEnabled) {
            GL11.glDisable(GL11.GL_SCISSOR_TEST);
        }

        // Reset to Minecraft defaults (in case something is still wrong)
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
        RenderSystem.enableDepthTest();
        RenderSystem.enableCull();

        // Clear shader again
        RenderSystem.setShader(() -> null);

        // Force a texture rebind for safety
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.getFramebuffer() != null) {
            mc.getFramebuffer().beginRead();
            mc.getFramebuffer().endRead();
        }
    }



    /**
     * Cleans up NanoVG resources
     */
    public static void cleanup() {
        if (nvgContext != 0) {
            NanoVGGL3.nvgDelete(nvgContext);
            nvgContext = 0;
        }
    }

    /**
     * Creates and loads a font
     * @param name Font name to use in subsequent calls
     * @param path Font file path
     * @return Font handle or -1 if failed
     */
    public static int createFont(String name, String path) {
        if (nvgContext == 0) return -1;
        return NanoVG.nvgCreateFont(nvgContext, name, path);
    }

    /**
     * Begin a new path
     * @param vg NanoVG context
     */
    public static void beginPath(long vg) {
        nvgBeginPath(vg);
    }

    /**
     * Close the current path
     * @param vg NanoVG context
     */
    public static void closePath(long vg) {
        NanoVG.nvgClosePath(vg);
    }

    /**
     * Move to point
     * @param vg NanoVG context
     * @param x X coordinate
     * @param y Y coordinate
     */
    public static void moveTo(long vg, float x, float y) {
        NanoVG.nvgMoveTo(vg, x, y);
    }

    /**
     * Line to point
     * @param vg NanoVG context
     * @param x X coordinate
     * @param y Y coordinate
     */
    public static void lineTo(long vg, float x, float y) {
        NanoVG.nvgLineTo(vg, x, y);
    }

    /**
     * Create bezier curve path
     * @param vg NanoVG context
     * @param c1x Control point 1 X
     * @param c1y Control point 1 Y
     * @param c2x Control point 2 X
     * @param c2y Control point 2 Y
     * @param x End X coordinate
     * @param y End Y coordinate
     */
    public static void bezierTo(long vg, float c1x, float c1y, float c2x, float c2y, float x, float y) {
        NanoVG.nvgBezierTo(vg, c1x, c1y, c2x, c2y, x, y);
    }

    /**
     * Create quadratic bezier curve path
     * @param vg NanoVG context
     * @param cx Control point X
     * @param cy Control point Y
     * @param x End X coordinate
     * @param y End Y coordinate
     */
    public static void quadTo(long vg, float cx, float cy, float x, float y) {
        NanoVG.nvgQuadTo(vg, cx, cy, x, y);
    }

    /**
     * Create rectangle path
     * @param vg NanoVG context
     * @param x X position
     * @param y Y position
     * @param width Width
     * @param height Height
     */
    public static void rect(long vg, float x, float y, float width, float height) {
        NanoVG.nvgRect(vg, x, y, width, height);
    }

    /**
     * Create rounded rectangle path
     * @param vg NanoVG context
     * @param x X position
     * @param y Y position
     * @param width Width
     * @param height Height
     * @param radius Corner radius
     */
    public static void roundedRect(long vg, float x, float y, float width, float height, float radius) {
        NanoVG.nvgRoundedRect(vg, x, y, width, height, radius);
    }

    /**
     * Create rectangle with individually rounded corners
     * @param vg NanoVG context
     * @param x X position
     * @param y Y position
     * @param width Width
     * @param height Height
     * @param radiusTopLeft Top left radius
     * @param radiusTopRight Top right radius
     * @param radiusBottomRight Bottom right radius
     * @param radiusBottomLeft Bottom left radius
     */
    public static void roundedRectVarying(long vg, float x, float y, float width, float height,
                                          float radiusTopLeft, float radiusTopRight,
                                          float radiusBottomRight, float radiusBottomLeft) {
        NanoVG.nvgRoundedRectVarying(vg, x, y, width, height,
                radiusTopLeft, radiusTopRight,
                radiusBottomRight, radiusBottomLeft);
    }

    /**
     * Creates a gradient.json rounded rectangle with four corner colors
     * Implements functionality similar to the GLSL gradient.json shader
     *
     * @param vg NanoVG context
     * @param x X position
     * @param y Y position
     * @param width Width of the rectangle
     * @param height Height of the rectangle
     * @param radius Corner radius
     * @param alpha Overall opacity
     * @param color1 Top-left color
     * @param color2 Top-right color
     * @param color3 Bottom-left color
     * @param color4 Bottom-right color
     */
    public static void gradientRoundedRect(long vg, float x, float y, float width, float height, float radius,
                                           float alpha, Color color1, Color color2, Color color3, Color color4) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            NanoVG.nvgSave(vg);

            /* Create a scissor rectangle for clipping */
            NanoVG.nvgScissor(vg, x, y, width, height);

            /* Create the rounded rectangle path */
            nvgBeginPath(vg);
            NanoVG.nvgRoundedRect(vg, x, y, width, height, radius);
            NanoVG.nvgPathWinding(vg, NanoVG.NVG_SOLID);

            /* Adjust alpha for all colors */
            color1 = new Color(color1.getRed(), color1.getGreen(), color1.getBlue(),
                    Math.max(0, Math.min(255, (int)(color1.getAlpha() * alpha))));
            color2 = new Color(color2.getRed(), color2.getGreen(), color2.getBlue(),
                    Math.max(0, Math.min(255, (int)(color2.getAlpha() * alpha))));
            color3 = new Color(color3.getRed(), color3.getGreen(), color3.getBlue(),
                    Math.max(0, Math.min(255, (int)(color3.getAlpha() * alpha))));
            color4 = new Color(color4.getRed(), color4.getGreen(), color4.getBlue(),
                    Math.max(0, Math.min(255, (int)(color4.getAlpha() * alpha))));

            /* Draw first diagonal gradient.json (top-left to bottom-right) */
            nvgBeginPath(vg);
            NanoVG.nvgRoundedRect(vg, x, y, width, height, radius);

            NVGPaint diagonalPaint = NVGPaint.calloc(stack);
            NVGColor c1 = ColorUtil.getNVGColor(color1, stack);
            NVGColor c4 = ColorUtil.getNVGColor(color4, stack);

            NanoVG.nvgLinearGradient(vg, x, y, x + width, y + height, c1, c4, diagonalPaint);
            NanoVG.nvgFillPaint(vg, diagonalPaint);
            NanoVG.nvgFill(vg);

            /* Draw second diagonal gradient.json (top-right to bottom-left) */
            nvgBeginPath(vg);
            NanoVG.nvgRoundedRect(vg, x, y, width, height, radius);

            NVGPaint crossDiagonalPaint = NVGPaint.calloc(stack);
            NVGColor c2 = ColorUtil.getNVGColor(color2, stack);
            NVGColor c3 = ColorUtil.getNVGColor(color3, stack);

            NanoVG.nvgGlobalCompositeOperation(vg, NanoVG.NVG_LIGHTER);
            NanoVG.nvgGlobalAlpha(vg, 0.5f);

            NanoVG.nvgLinearGradient(vg, x + width, y, x, y + height, c2, c3, crossDiagonalPaint);
            NanoVG.nvgFillPaint(vg, crossDiagonalPaint);
            NanoVG.nvgFill(vg);

            /* Reset composite operations */
            NanoVG.nvgGlobalCompositeOperation(vg, NanoVG.NVG_SOURCE_OVER);
            NanoVG.nvgGlobalAlpha(vg, 1.0f);

            /* Apply noise dithering effect */
            applyNoiseDithering(vg, x, y, width, height, 0.002f);

            /* Draw border for anti-aliased edges */
            nvgBeginPath(vg);
            NanoVG.nvgRoundedRect(vg, x, y, width, height, radius);

            NVGColor borderColor = NVGColor.calloc(stack);
            borderColor.r(0.0f);
            borderColor.g(0.0f);
            borderColor.b(0.0f);
            borderColor.a(0.1f * alpha);

            NanoVG.nvgStrokeWidth(vg, 0.5f);
            NanoVG.nvgStrokeColor(vg, borderColor);
            NanoVG.nvgStroke(vg);

            /* Restore previous state */
            NanoVG.nvgRestore(vg);
        }
    }

    /**
     * Creates a gradient.json rounded rectangle using the client's color scheme
     *
     * @param vg NanoVG context
     * @param x X position
     * @param y Y position
     * @param width Width of the rectangle
     * @param height Height of the rectangle
     * @param radius Corner radius
     * @param alpha Overall opacity
     */
    public static void gradientRoundedRectClientColor(long vg, float x, float y, float width, float height,
                                                      float radius, float alpha) {
        Color c1 = ColorUtil.getClientColor(0, 255);
        Color c2 = ColorUtil.getClientColor(90, 255);
        Color c3 = ColorUtil.getClientColor(180, 255);
        Color c4 = ColorUtil.getClientColor(270, 255);

        gradientRoundedRect(vg, x, y, width, height, radius, alpha, c1, c2, c3, c4);
    }

    /**
     * Applies noise dithering effect to mimic the GLSL shader's noise
     *
     * @param vg NanoVG context
     * @param x X position
     * @param y Y position
     * @param width Width of area
     * @param height Height of area
     * @param intensity Noise intensity
     */
    private static void applyNoiseDithering(long vg, float x, float y, float width, float height, float intensity) {
        NanoVG.nvgGlobalCompositeOperation(vg, NanoVG.NVG_LIGHTER);

        int gridSize = 8;
        float cellWidth = width / gridSize;
        float cellHeight = height / gridSize;

        try (MemoryStack stack = MemoryStack.stackPush()) {
            for (int i = 0; i < gridSize; i++) {
                for (int j = 0; j < gridSize; j++) {
                    float cellX = x + i * cellWidth;
                    float cellY = y + j * cellHeight;

                    /* Generate pseudo-random value using coords as seed */
                    float noiseValue = (float) Math.sin(cellX * 12.9898f + cellY * 78.233f) * 43758.5453f;
                    noiseValue = noiseValue - (float)Math.floor(noiseValue);

                    /* Map to -intensity to +intensity range */
                    noiseValue = (noiseValue * 2 - 1) * intensity;

                    /* Skip very small noise values for performance */
                    if (Math.abs(noiseValue) < 0.0005f) continue;

                    nvgBeginPath(vg);
                    NanoVG.nvgRect(vg, cellX, cellY, cellWidth, cellHeight);

                    NVGColor noiseColor = NVGColor.calloc(stack);
                    if (noiseValue > 0) {
                        noiseColor.r(noiseValue);
                        noiseColor.g(noiseValue);
                        noiseColor.b(noiseValue);
                    } else {
                        noiseColor.r(0);
                        noiseColor.g(0);
                        noiseColor.b(0);
                    }
                    noiseColor.a(Math.abs(noiseValue));

                    NanoVG.nvgFillColor(vg, noiseColor);
                    NanoVG.nvgFill(vg);
                }
            }
        }

        /* Restore default blend mode */
        NanoVG.nvgGlobalCompositeOperation(vg, NanoVG.NVG_SOURCE_OVER);
    }

    /**
     * Create circle path
     * @param vg NanoVG context
     * @param x Center X
     * @param y Center Y
     * @param radius Radius
     */
    public static void circle(long vg, float x, float y, float radius) {
        nvgCircle(vg, x, y, radius);
    }

    /**
     * Create ellipse path
     * @param vg NanoVG context
     * @param cx Center X
     * @param cy Center Y
     * @param rx X radius
     * @param ry Y radius
     */
    public static void ellipse(long vg, float cx, float cy, float rx, float ry) {
        NanoVG.nvgEllipse(vg, cx, cy, rx, ry);
    }

    /**
     * Create arc path
     * @param vg NanoVG context
     * @param cx Center X
     * @param cy Center Y
     * @param radius Radius
     * @param startAngle Start angle (radians)
     * @param endAngle End angle (radians)
     * @param dir Direction (1 for CW, 0 for CCW)
     */
    public static void arc(long vg, float cx, float cy, float radius, float startAngle, float endAngle, int dir) {
        NanoVG.nvgArc(vg, cx, cy, radius, startAngle, endAngle, dir);
    }

    /**
     * Fill the current path
     * @param vg NanoVG context
     */
    public static void fill(long vg) {
        NanoVG.nvgFill(vg);
    }

    /**
     * Stroke the current path
     * @param vg NanoVG context
     */
    public static void stroke(long vg) {
        NanoVG.nvgStroke(vg);
    }

    /**
     * Set fill color
     * @param vg NanoVG context
     * @param color Fill color
     */
    public static void setFillColor(long vg, Color color) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor nvgColor = NVGColor.mallocStack(stack);
            nvgColor.r(color.getRed() / 255f);
            nvgColor.g(color.getGreen() / 255f);
            nvgColor.b(color.getBlue() / 255f);
            nvgColor.a(color.getAlpha() / 255f);
            NanoVG.nvgFillColor(vg, nvgColor);
        }
    }

    /**
     * Set stroke color
     * @param vg NanoVG context
     * @param color Stroke color
     */
    public static void setStrokeColor(long vg, Color color) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor nvgColor = NVGColor.mallocStack(stack);
            nvgColor.r(color.getRed() / 255f);
            nvgColor.g(color.getGreen() / 255f);
            nvgColor.b(color.getBlue() / 255f);
            nvgColor.a(color.getAlpha() / 255f);
            NanoVG.nvgStrokeColor(vg, nvgColor);
        }
    }

    /**
     * Set stroke width
     * @param vg NanoVG context
     * @param width Stroke width
     */
    public static void setStrokeWidth(long vg, float width) {
        NanoVG.nvgStrokeWidth(vg, width);
    }

    /**
     * Create a linear gradient.json
     * @param vg NanoVG context
     * @param sx Start X
     * @param sy Start Y
     * @param ex End X
     * @param ey End Y
     * @param startColor Start color
     * @param endColor End color
     */
    public static void linearGradient(long vg, float sx, float sy, float ex, float ey, Color startColor, Color endColor) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor sColor = NVGColor.mallocStack(stack);
            sColor.r(startColor.getRed() / 255f);
            sColor.g(startColor.getGreen() / 255f);
            sColor.b(startColor.getBlue() / 255f);
            sColor.a(startColor.getAlpha() / 255f);

            NVGColor eColor = NVGColor.mallocStack(stack);
            eColor.r(endColor.getRed() / 255f);
            eColor.g(endColor.getGreen() / 255f);
            eColor.b(endColor.getBlue() / 255f);
            eColor.a(endColor.getAlpha() / 255f);

            NVGPaint paint = NVGPaint.mallocStack(stack);
            NanoVG.nvgLinearGradient(vg, sx, sy, ex, ey, sColor, eColor, paint);
            NanoVG.nvgFillPaint(vg, paint);
        }
    }

    /**
     * Create a radial gradient.json
     * @param vg NanoVG context
     * @param cx Center X
     * @param cy Center Y
     * @param inr Inner radius
     * @param outr Outer radius
     * @param innerColor Inner color
     * @param outerColor Outer color
     */
    public static void radialGradient(long vg, float cx, float cy, float inr, float outr, Color innerColor, Color outerColor) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor iColor = NVGColor.mallocStack(stack);
            iColor.r(innerColor.getRed() / 255f);
            iColor.g(innerColor.getGreen() / 255f);
            iColor.b(innerColor.getBlue() / 255f);
            iColor.a(innerColor.getAlpha() / 255f);

            NVGColor oColor = NVGColor.mallocStack(stack);
            oColor.r(outerColor.getRed() / 255f);
            oColor.g(outerColor.getGreen() / 255f);
            oColor.b(outerColor.getBlue() / 255f);
            oColor.a(outerColor.getAlpha() / 255f);

            NVGPaint paint = NVGPaint.mallocStack(stack);
            NanoVG.nvgRadialGradient(vg, cx, cy, inr, outr, iColor, oColor, paint);
            NanoVG.nvgFillPaint(vg, paint);
        }
    }

    /**
     * Create a box gradient.json (for shadows, glows, etc.)
     * @param vg NanoVG context
     * @param x X position
     * @param y Y position
     * @param w Width
     * @param h Height
     * @param r Corner radius
     * @param f Feather (blur amount)
     * @param innerColor Inner color
     * @param outerColor Outer color
     */
    public static void boxGradient(long vg, float x, float y, float w, float h, float r, float f, Color innerColor, Color outerColor) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor iColor = NVGColor.mallocStack(stack);
            iColor.r(innerColor.getRed() / 255f);
            iColor.g(innerColor.getGreen() / 255f);
            iColor.b(innerColor.getBlue() / 255f);
            iColor.a(innerColor.getAlpha() / 255f);

            NVGColor oColor = NVGColor.mallocStack(stack);
            oColor.r(outerColor.getRed() / 255f);
            oColor.g(outerColor.getGreen() / 255f);
            oColor.b(outerColor.getBlue() / 255f);
            oColor.a(outerColor.getAlpha() / 255f);

            NVGPaint paint = NVGPaint.mallocStack(stack);
            NanoVG.nvgBoxGradient(vg, x, y, w, h, r, f, iColor, oColor, paint);
            NanoVG.nvgFillPaint(vg, paint);
        }
    }

    /**
     * Create a box shadow effect
     * @param vg NanoVG context
     * @param x X position
     * @param y Y position
     * @param width Width
     * @param height Height
     * @param blur Blur amount
     * @param feather Feather amount
     * @param alpha Shadow opacity
     */
    public static void boxShadow(long vg, float x, float y, float width, float height, float blur, float feather, float alpha) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor shadowColor = NVGColor.mallocStack(stack);
            shadowColor.r(0);
            shadowColor.g(0);
            shadowColor.b(0);
            shadowColor.a(alpha);

            NVGColor transparent = NVGColor.callocStack(stack);

            NVGPaint shadowPaint = NVGPaint.mallocStack(stack);
            NanoVG.nvgBoxGradient(vg, x - feather, y - feather, width + feather * 2, height + feather * 2, blur, feather, shadowColor, transparent, shadowPaint);
            NanoVG.nvgFillPaint(vg, shadowPaint);
            NanoVG.nvgFill(vg);
        }
    }

    /**
     * Create a box shadow effect with custom color
     * @param vg NanoVG context
     * @param x X position
     * @param y Y position
     * @param width Width
     * @param height Height
     * @param blur Blur amount
     * @param offsetX Shadow X offset
     * @param offsetY Shadow Y offset
     * @param color Shadow color
     */
    public static void boxShadow(long vg, float x, float y, float width, float height, float blur, float offsetX, float offsetY, Color color) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor shadowColor = NVGColor.mallocStack(stack);
            shadowColor.r(color.getRed() / 255f);
            shadowColor.g(color.getGreen() / 255f);
            shadowColor.b(color.getBlue() / 255f);
            shadowColor.a(color.getAlpha() / 255f);

            NVGColor transparent = NVGColor.mallocStack(stack);
            transparent.r(shadowColor.r());
            transparent.g(shadowColor.g());
            transparent.b(shadowColor.b());
            transparent.a(0);

            float feather = blur * 0.5f;

            NVGPaint shadowPaint = NVGPaint.mallocStack(stack);
            NanoVG.nvgBoxGradient(vg, x - feather + offsetX, y - feather + offsetY,
                    width + feather * 2, height + feather * 2,
                    blur, feather, shadowColor, transparent, shadowPaint);

            NanoVG.nvgFillPaint(vg, shadowPaint);
            NanoVG.nvgFill(vg);
        }
    }

    /**
     * Create a glow effect
     * @param vg NanoVG context
     * @param x X position
     * @param y Y position
     * @param width Width
     * @param height Height
     * @param size Glow size
     * @param color Glow color
     */
    public static void glow(long vg, float x, float y, float width, float height, float size, Color color) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor glowColor = NVGColor.mallocStack(stack);
            glowColor.r(color.getRed() / 255f);
            glowColor.g(color.getGreen() / 255f);
            glowColor.b(color.getBlue() / 255f);
            glowColor.a(color.getAlpha() / 255f);

            NVGColor transparent = NVGColor.mallocStack(stack);
            transparent.r(glowColor.r());
            transparent.g(glowColor.g());
            transparent.b(glowColor.b());
            transparent.a(0);

            float halfSize = size * 0.5f;

            NVGPaint glowPaint = NVGPaint.mallocStack(stack);
            NanoVG.nvgBoxGradient(vg, x - size, y - size,
                    width + size * 2, height + size * 2,
                    halfSize, size, glowColor, transparent, glowPaint);

            NanoVG.nvgFillPaint(vg, glowPaint);
            NanoVG.nvgFill(vg);
        }
    }

    /**
     * Set text alignment
     * @param vg NanoVG context
     * @param align Alignment flags (NanoVG.NVG_ALIGN_*)
     */
    public static void textAlign(long vg, int align) {
        NanoVG.nvgTextAlign(vg, align);
    }

    /**
     * Set font face
     * @param vg NanoVG context
     * @param font Font name
     */
    public static void fontFace(long vg, String font) {
        NanoVG.nvgFontFace(vg, font);
    }

    /**
     * Set font size
     * @param vg NanoVG context
     * @param size Font size
     */
    public static void fontSize(long vg, float size) {
        NanoVG.nvgFontSize(vg, size);
    }

    /**
     * Draw text
     * @param vg NanoVG context
     * @param x X position
     * @param y Y position
     * @param text Text to draw
     */
    public static void text(long vg, float x, float y, String text) {
        NanoVG.nvgText(vg, x, y, text);
    }

    /**
     * Measure text width
     * @param vg NanoVG context
     * @param text Text to measure
     * @return Text width
     */
    public static float textWidth(long vg, String text) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            return NanoVG.nvgTextBounds(vg, 0, 0, text, stack.mallocFloat(4));
        }
    }

    /**
     * Get text bounds
     * @param vg NanoVG context
     * @param x X position
     * @param y Y position
     * @param text Text to measure
     * @return Array of bounds [minX, minY, maxX, maxY]
     */
    public static float[] textBounds(long vg, float x, float y, String text) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            float[] bounds = new float[4];
            NanoVG.nvgTextBounds(vg, x, y, text, stack.mallocFloat(4).put(bounds).flip());
            return bounds;
        }
    }

    /**
     * Creates a scissor rectangle for clipping drawing operations
     *
     * @param vg NanoVG context
     * @param x X position of scissor area
     * @param y Y position of scissor area
     * @param width Width of scissor area
     * @param height Height of scissor area
     */
    public static void scissor(long vg, float x, float y, float width, float height) {
        NanoVG.nvgScissor(vg, x, y, width, height);
    }

    /**
     * Resets scissor to disable clipping
     *
     * @param vg NanoVG context
     */
    public static void resetScissor(long vg) {
        NanoVG.nvgResetScissor(vg);
    }

    /**
     * Draws a rectangle with the specified parameters
     * @param x X position
     * @param y Y position
     * @param width Width
     * @param height Height
     * @param color Fill color
     */
    public static void drawRect(float x, float y, float width, float height, Color color) {
        if (nvgContext == 0) return;

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor nvgColor = NVGColor.mallocStack(stack);
            nvgColor.r(color.getRed() / 255f);
            nvgColor.g(color.getGreen() / 255f);
            nvgColor.b(color.getBlue() / 255f);
            nvgColor.a(color.getAlpha() / 255f);

            nvgBeginPath(nvgContext);
            NanoVG.nvgRect(nvgContext, x, y, width, height);
            NanoVG.nvgFillColor(nvgContext, nvgColor);
            NanoVG.nvgFill(nvgContext);
        }
    }

    /**
     * Draws a rectangle outline with the specified parameters
     * @param x X position
     * @param y Y position
     * @param width Width
     * @param height Height
     * @param color Stroke color
     * @param strokeWidth Stroke width
     */
    public static void drawRectOutline(float x, float y, float width, float height, Color color, float strokeWidth) {
        if (nvgContext == 0) return;

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor nvgColor = NVGColor.mallocStack(stack);
            nvgColor.r(color.getRed() / 255f);
            nvgColor.g(color.getGreen() / 255f);
            nvgColor.b(color.getBlue() / 255f);
            nvgColor.a(color.getAlpha() / 255f);

            nvgBeginPath(nvgContext);
            NanoVG.nvgRect(nvgContext, x, y, width, height);
            NanoVG.nvgStrokeColor(nvgContext, nvgColor);
            NanoVG.nvgStrokeWidth(nvgContext, strokeWidth);
            NanoVG.nvgStroke(nvgContext);
        }
    }

    /**
     * Draws a glowing rectangle outline that can pulsate based on animationFactor.
     *
     * @param x X position
     * @param y Y position
     * @param width Width
     * @param height Height
     * @param baseColor Base color of the glow (alpha will be modulated)
     * @param baseStrokeWidth Stroke width of the innermost glow
     * @param maxGlowSpread How far the glow expands outward (multiplier for outer strokes)
     * @param animationFactor Float between 0 and 1 controlling glow brightness (0 for no glow, 1 full glow)
     */
    public static void drawGlowingRectOutline(float x, float y, float width, float height, Color baseColor, float baseStrokeWidth, float maxGlowSpread, float animationFactor) {
        if (nvgContext == 0) return;

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor nvgColor = NVGColor.mallocStack(stack);

            // Calculate stroke widths based on baseStrokeWidth and maxGlowSpread
            float[] glowStrokeWidths = {
                    baseStrokeWidth * maxGlowSpread,
                    baseStrokeWidth * (maxGlowSpread * 0.68f),
                    baseStrokeWidth
            };

            // Alpha multipliers for layers (outer to inner)
            float[] baseAlphas = {0.1f, 0.3f, 0.6f};

            for (int i = 0; i < glowStrokeWidths.length; i++) {
                NanoVG.nvgBeginPath(nvgContext);
                NanoVG.nvgRect(nvgContext, x, y, width, height);

                // Alpha modulated by animationFactor for pulsating glow
                float alpha = baseColor.getAlpha() / 255f * baseAlphas[i] * (0.5f + 0.5f * animationFactor);
                alpha = Math.min(1.0f, Math.max(0f, alpha)); // clamp 0-1

                nvgColor.r(baseColor.getRed() / 255f);
                nvgColor.g(baseColor.getGreen() / 255f);
                nvgColor.b(baseColor.getBlue() / 255f);
                nvgColor.a(alpha);

                NanoVG.nvgStrokeColor(nvgContext, nvgColor);
                NanoVG.nvgStrokeWidth(nvgContext, glowStrokeWidths[i]);
                NanoVG.nvgStroke(nvgContext);
            }
        }
    }

    /**
     * Draws a static glowing rectangle outline without animation.
     * Uses default maxGlowSpread = 2.5 and animationFactor = 0 (full glow).
     */
    public static void drawGlowingRectOutline(float x, float y, float width, float height, Color baseColor, float baseStrokeWidth, float glowSpread) {
        drawGlowingRectOutline(x, y, width, height, baseColor, baseStrokeWidth, glowSpread, 0f);
    }

    /**
     * Draws a rounded rectangle with the specified parameters
     * @param x X position
     * @param y Y position
     * @param width Width
     * @param height Height
     * @param radius Corner radius
     * @param color Fill color
     */
    public static void drawRoundedRect(float x, float y, float width, float height, float radius, Color color) {
        if (nvgContext == 0) return;

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor nvgColor = NVGColor.mallocStack(stack);
            nvgColor.r(color.getRed() / 255f);
            nvgColor.g(color.getGreen() / 255f);
            nvgColor.b(color.getBlue() / 255f);
            nvgColor.a(color.getAlpha() / 255f);

            nvgBeginPath(nvgContext);
            NanoVG.nvgRoundedRect(nvgContext, x, y, width, height, radius);
            NanoVG.nvgFillColor(nvgContext, nvgColor);
            NanoVG.nvgFill(nvgContext);
        }
    }

    /**
     * Draws a rounded rectangle outline with the specified parameters
     * @param x X position
     * @param y Y position
     * @param width Width
     * @param height Height
     * @param radius Corner radius
     * @param color Stroke color
     * @param strokeWidth Stroke width
     */
    public static void drawRoundedRectOutline(float x, float y, float width, float height, float radius, Color color, float strokeWidth) {
        if (nvgContext == 0) return;

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor nvgColor = NVGColor.mallocStack(stack);
            nvgColor.r(color.getRed() / 255f);
            nvgColor.g(color.getGreen() / 255f);
            nvgColor.b(color.getBlue() / 255f);
            nvgColor.a(color.getAlpha() / 255f);

            nvgBeginPath(nvgContext);
            NanoVG.nvgRoundedRect(nvgContext, x, y, width, height, radius);
            NanoVG.nvgStrokeColor(nvgContext, nvgColor);
            NanoVG.nvgStrokeWidth(nvgContext, strokeWidth);
            NanoVG.nvgStroke(nvgContext);
        }
    }

    /**
     * Draws a circle with the specified parameters
     * @param centerX Center X position
     * @param centerY Center Y position
     * @param radius Circle radius
     * @param color Fill color
     */
    public static void drawCircle(float centerX, float centerY, float radius, Color color) {
        if (nvgContext == 0) return;

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor nvgColor = NVGColor.mallocStack(stack);
            nvgColor.r(color.getRed() / 255f);
            nvgColor.g(color.getGreen() / 255f);
            nvgColor.b(color.getBlue() / 255f);
            nvgColor.a(color.getAlpha() / 255f);

            nvgBeginPath(nvgContext);
            nvgCircle(nvgContext, centerX, centerY, radius);
            NanoVG.nvgFillColor(nvgContext, nvgColor);
            NanoVG.nvgFill(nvgContext);
        }
    }

    /**
     * Draws a circle outline with the specified parameters
     * @param centerX Center X position
     * @param centerY Center Y position
     * @param radius Circle radius
     * @param color Stroke color
     * @param strokeWidth Stroke width
     */
    public static void drawCircleOutline(float centerX, float centerY, float radius, Color color, float strokeWidth) {
        if (nvgContext == 0) return;

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor nvgColor = NVGColor.mallocStack(stack);
            nvgColor.r(color.getRed() / 255f);
            nvgColor.g(color.getGreen() / 255f);
            nvgColor.b(color.getBlue() / 255f);
            nvgColor.a(color.getAlpha() / 255f);

            nvgBeginPath(nvgContext);
            nvgCircle(nvgContext, centerX, centerY, radius);
            NanoVG.nvgStrokeColor(nvgContext, nvgColor);
            NanoVG.nvgStrokeWidth(nvgContext, strokeWidth);
            NanoVG.nvgStroke(nvgContext);
        }
    }

    /**
     * Draws text with the specified parameters
     * @param text Text content
     * @param x X position
     * @param y Y position
     * @param fontName Font name
     * @param fontSize Font size
     * @param color Text color
     */
    public static void drawText(String text, float x, float y, String fontName, float fontSize, Color color) {
        if (nvgContext == 0) return;

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor nvgColor = NVGColor.mallocStack(stack);
            nvgColor.r(color.getRed() / 255f);
            nvgColor.g(color.getGreen() / 255f);
            nvgColor.b(color.getBlue() / 255f);
            nvgColor.a(color.getAlpha() / 255f);

            NanoVG.nvgFontSize(nvgContext, fontSize);
            NanoVG.nvgFontFace(nvgContext, fontName);
            NanoVG.nvgFillColor(nvgContext, nvgColor);
            NanoVG.nvgText(nvgContext, x, y, text);
        }
    }

    /**
     * Draws centered text with the specified parameters
     * @param text Text content
     * @param x X position (center)
     * @param y Y position (center)
     * @param fontName Font name
     * @param fontSize Font size
     * @param color Text color
     */
    public static void drawCenteredText(String text, float x, float y, String fontName, float fontSize, Color color) {
        if (nvgContext == 0) return;

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor nvgColor = NVGColor.mallocStack(stack);
            nvgColor.r(color.getRed() / 255f);
            nvgColor.g(color.getGreen() / 255f);
            nvgColor.b(color.getBlue() / 255f);
            nvgColor.a(color.getAlpha() / 255f);

            NanoVG.nvgFontSize(nvgContext, fontSize);
            NanoVG.nvgFontFace(nvgContext, fontName);
            NanoVG.nvgTextAlign(nvgContext, NanoVG.NVG_ALIGN_CENTER | NanoVG.NVG_ALIGN_MIDDLE);
            NanoVG.nvgFillColor(nvgContext, nvgColor);
            NanoVG.nvgText(nvgContext, x, y, text);
            NanoVG.nvgTextAlign(nvgContext, NanoVG.NVG_ALIGN_LEFT | NanoVG.NVG_ALIGN_TOP);
        }
    }

    /**
     * Draws a line with the specified parameters
     * @param x1 Start X position
     * @param y1 Start Y position
     * @param x2 End X position
     * @param y2 End Y position
     * @param color Line color
     * @param strokeWidth Line width
     */
    public static void drawLine(float x1, float y1, float x2, float y2, Color color, float strokeWidth) {
        if (nvgContext == 0) return;

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor nvgColor = NVGColor.mallocStack(stack);
            nvgColor.r(color.getRed() / 255f);
            nvgColor.g(color.getGreen() / 255f);
            nvgColor.b(color.getBlue() / 255f);
            nvgColor.a(color.getAlpha() / 255f);

            nvgBeginPath(nvgContext);
            NanoVG.nvgMoveTo(nvgContext, x1, y1);
            NanoVG.nvgLineTo(nvgContext, x2, y2);
            NanoVG.nvgStrokeColor(nvgContext, nvgColor);
            NanoVG.nvgStrokeWidth(nvgContext, strokeWidth);
            NanoVG.nvgStroke(nvgContext);
        }
    }


    /**
     * Save current state
     * @param vg NanoVG context
     */
    public static void save(long vg) {
        NanoVG.nvgSave(vg);
    }

    /**
     * Restore saved state
     * @param vg NanoVG context
     */
    public static void restore(long vg) {
        NanoVG.nvgRestore(vg);
    }

    /**
     * Reset transformation
     * @param vg NanoVG context
     */
    public static void resetTransform(long vg) {
        NanoVG.nvgResetTransform(vg);
    }

    /**
     * Apply translation transformation
     * @param vg NanoVG context
     * @param x X translation
     * @param y Y translation
     */
    public static void translate(long vg, float x, float y) {
        NanoVG.nvgTranslate(vg, x, y);
    }

    /**
     * Apply rotation transformation
     * @param vg NanoVG context
     * @param angle Rotation angle in radians
     */
    public static void rotate(long vg, float angle) {
        NanoVG.nvgRotate(vg, angle);
    }

    /**
     * Apply scale transformation
     * @param vg NanoVG context
     * @param x X scale factor
     * @param y Y scale factor
     */
    public static void scale(long vg, float x, float y) {
        NanoVG.nvgScale(vg, x, y);
    }

    /**
     * Gets the current NanoVG context
     * @return NanoVG context pointer
     */
    public static long getContext() {
        return nvgContext;
    }
}
