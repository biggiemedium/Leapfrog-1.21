package dev.px.leapfrog.UI.GUI.GlowGUI;

import dev.px.leapfrog.Util.Render.Color.ColorUtil;
import org.lwjgl.nanovg.NVGColor;
import org.lwjgl.nanovg.NVGPaint;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.system.MemoryStack;

public class GlowEffectRenderer {

    private static final float CORNER_RADIUS = 3.0f; // Reduced from 4.0f
    private static final float SHADOW_SIZE = 6.0f; // Reduced from 8.0f

    public void renderDropShadow(long vg, float x, float y, float width, float height) {
        // More subtle drop shadow
        NanoVG.nvgBeginPath(vg);
        NanoVG.nvgRoundedRect(vg, x - SHADOW_SIZE, y - SHADOW_SIZE,
                width + SHADOW_SIZE * 2, height + SHADOW_SIZE * 2, CORNER_RADIUS + SHADOW_SIZE);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor shadowInner = NVGColor.calloc(stack);
            shadowInner.r(0.0f);
            shadowInner.g(0.0f);
            shadowInner.b(0.0f);
            shadowInner.a(0.2f); // Reduced from 0.3f

            NVGColor shadowOuter = NVGColor.calloc(stack);
            shadowOuter.r(0.0f);
            shadowOuter.g(0.0f);
            shadowOuter.b(0.0f);
            shadowOuter.a(0.0f);

            NVGPaint shadowPaint = NVGPaint.calloc(stack);
            NanoVG.nvgBoxGradient(vg, x, y, width, height, CORNER_RADIUS, SHADOW_SIZE,
                    shadowInner, shadowOuter, shadowPaint);
            NanoVG.nvgFillPaint(vg, shadowPaint);
        }

        NanoVG.nvgFill(vg);
    }

    public void renderMainBackground(long vg, float x, float y, float width, float height) {
        // Clean, minimal background
        NanoVG.nvgBeginPath(vg);
        NanoVG.nvgRoundedRect(vg, x, y, width, height, CORNER_RADIUS);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor bgColor = NVGColor.calloc(stack);
            bgColor.r(0.04f); // Slightly darker
            bgColor.g(0.04f);
            bgColor.b(0.04f);
            bgColor.a(0.99f);
            NanoVG.nvgFillColor(vg, bgColor);
        }

        NanoVG.nvgFill(vg);
    }

    public void renderBorder(long vg, float x, float y, float width, float height, boolean hovered) {
        NanoVG.nvgBeginPath(vg);
        NanoVG.nvgRoundedRect(vg, x, y, width, height, CORNER_RADIUS);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor borderColor;
            if (hovered) {
                borderColor = ColorUtil.getNVGColor(
                        ColorUtil.applyOpacity(ColorUtil.getClientColor(0, 255), 40), stack);
            } else {
                borderColor = NVGColor.calloc(stack);
                borderColor.r(0.12f);
                borderColor.g(0.12f);
                borderColor.b(0.12f);
                borderColor.a(0.3f);
            }
            NanoVG.nvgStrokeWidth(vg, 0.5f); // Thinner border
            NanoVG.nvgStrokeColor(vg, borderColor);
        }

        NanoVG.nvgStroke(vg);
    }
}