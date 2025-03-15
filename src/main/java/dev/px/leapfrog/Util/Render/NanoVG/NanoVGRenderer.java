package dev.px.leapfrog.Util.Render.NanoVG;

import dev.px.leapfrog.Leapfrog;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.nanovg.NanoVGGL3;
import org.lwjgl.opengl.GL;

import java.awt.Color;

public class NanoVGRenderer {

    private static long nvgContext;
    private static float ratio;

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

    /**
     * Begins a new NanoVG drawing frame
     */
    public static void beginFrame() {
        if (nvgContext == 0) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        int windowWidth = mc.getWindow().getFramebufferWidth();
        int windowHeight = mc.getWindow().getFramebufferHeight();
        ratio = (float) windowWidth / (float) mc.getWindow().getScaledWidth();

        NanoVG.nvgBeginFrame(nvgContext, windowWidth, windowHeight, ratio);
    }

    /**
     * Ends the current NanoVG drawing frame
     */
    public static void endFrame() {
        if (nvgContext == 0) return;
        NanoVG.nvgEndFrame(nvgContext);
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
     */
    public static int createFont(String name, String path) {
        if (nvgContext == 0) return -1;
        return NanoVG.nvgCreateFont(nvgContext, name, path);
    }

    /**
     * Draws a rectangle with the specified parameters
     */
    public static void drawRect(float x, float y, float width, float height, Color color) {
        if (nvgContext == 0) return;

        NanoVG.nvgBeginPath(nvgContext);
        NanoVG.nvgRect(nvgContext, x, y, width, height);
        NanoVG.nvgFillColor(nvgContext, rgba(color));
        NanoVG.nvgFill(nvgContext);
    }

    /**
     * Draws a rectangle outline with the specified parameters
     */
    public static void drawRectOutline(float x, float y, float width, float height, Color color, float strokeWidth) {
        if (nvgContext == 0) return;

        NanoVG.nvgBeginPath(nvgContext);
        NanoVG.nvgRect(nvgContext, x, y, width, height);
        NanoVG.nvgStrokeColor(nvgContext, rgba(color));
        NanoVG.nvgStrokeWidth(nvgContext, strokeWidth);
        NanoVG.nvgStroke(nvgContext);
    }

    /**
     * Draws a rounded rectangle with the specified parameters
     */
    public static void drawRoundedRect(float x, float y, float width, float height, float radius, Color color) {
        if (nvgContext == 0) return;

        NanoVG.nvgBeginPath(nvgContext);
        NanoVG.nvgRoundedRect(nvgContext, x, y, width, height, radius);
        NanoVG.nvgFillColor(nvgContext, rgba(color));
        NanoVG.nvgFill(nvgContext);
    }

    /**
     * Draws a rounded rectangle outline with the specified parameters
     */
    public static void drawRoundedRectOutline(float x, float y, float width, float height, float radius, Color color, float strokeWidth) {
        if (nvgContext == 0) return;

        NanoVG.nvgBeginPath(nvgContext);
        NanoVG.nvgRoundedRect(nvgContext, x, y, width, height, radius);
        NanoVG.nvgStrokeColor(nvgContext, rgba(color));
        NanoVG.nvgStrokeWidth(nvgContext, strokeWidth);
        NanoVG.nvgStroke(nvgContext);
    }

    /**
     * Draws a circle with the specified parameters
     */
    public static void drawCircle(float centerX, float centerY, float radius, Color color) {
        if (nvgContext == 0) return;

        NanoVG.nvgBeginPath(nvgContext);
        NanoVG.nvgCircle(nvgContext, centerX, centerY, radius);
        NanoVG.nvgFillColor(nvgContext, rgba(color));
        NanoVG.nvgFill(nvgContext);
    }

    /**
     * Draws a circle outline with the specified parameters
     */
    public static void drawCircleOutline(float centerX, float centerY, float radius, Color color, float strokeWidth) {
        if (nvgContext == 0) return;

        NanoVG.nvgBeginPath(nvgContext);
        NanoVG.nvgCircle(nvgContext, centerX, centerY, radius);
        NanoVG.nvgStrokeColor(nvgContext, rgba(color));
        NanoVG.nvgStrokeWidth(nvgContext, strokeWidth);
        NanoVG.nvgStroke(nvgContext);
    }

    /**
     * Draws text with the specified parameters
     */
    public static void drawText(String text, float x, float y, String fontName, float fontSize, Color color) {
        if (nvgContext == 0) return;

        NanoVG.nvgFontSize(nvgContext, fontSize);
        NanoVG.nvgFontFace(nvgContext, fontName);
        NanoVG.nvgFillColor(nvgContext, rgba(color));
        NanoVG.nvgText(nvgContext, x, y, text);
    }

    /**
     * Draws centered text with the specified parameters
     */
    public static void drawCenteredText(String text, float x, float y, String fontName, float fontSize, Color color) {
        if (nvgContext == 0) return;

        NanoVG.nvgFontSize(nvgContext, fontSize);
        NanoVG.nvgFontFace(nvgContext, fontName);
        NanoVG.nvgTextAlign(nvgContext, NanoVG.NVG_ALIGN_CENTER | NanoVG.NVG_ALIGN_MIDDLE);
        NanoVG.nvgFillColor(nvgContext, rgba(color));
        NanoVG.nvgText(nvgContext, x, y, text);
        NanoVG.nvgTextAlign(nvgContext, NanoVG.NVG_ALIGN_LEFT | NanoVG.NVG_ALIGN_TOP);
    }

    /**
     * Draws a line with the specified parameters
     */
    public static void drawLine(float x1, float y1, float x2, float y2, Color color, float strokeWidth) {
        if (nvgContext == 0) return;

        NanoVG.nvgBeginPath(nvgContext);
        NanoVG.nvgMoveTo(nvgContext, x1, y1);
        NanoVG.nvgLineTo(nvgContext, x2, y2);
        NanoVG.nvgStrokeColor(nvgContext, rgba(color));
        NanoVG.nvgStrokeWidth(nvgContext, strokeWidth);
        NanoVG.nvgStroke(nvgContext);
    }


    /**
     * Converts a Java AWT Color to NanoVG color format
     */
    private static org.lwjgl.nanovg.NVGColor rgba(Color color) {
        org.lwjgl.nanovg.NVGColor nvgColor = org.lwjgl.nanovg.NVGColor.create();
        nvgColor.r(color.getRed() / 255f);
        nvgColor.g(color.getGreen() / 255f);
        nvgColor.b(color.getBlue() / 255f);
        nvgColor.a(color.getAlpha() / 255f);
        return nvgColor;
    }

    /**
     * Gets the current NanoVG context
     */
    public static long getContext() {
        return nvgContext;
    }
}