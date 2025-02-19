package dev.px.leapfrog.Manager.Visuals;

import dev.px.leapfrog.Util.Render.NanoVG.NanoVGWrapper;
import org.lwjgl.nanovg.NVGColor;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.system.MemoryStack;

import java.awt.*;

public class NanoVGManager {

    private NanoVGWrapper wrapper;

    public NanoVGManager() {
        wrapper = new NanoVGWrapper();
       // wrapper.init();

        if (!wrapper.init()) {
            throw new RuntimeException("Failed to initialize NanoVG");
        }
    }

    public void beginFrame(int windowWidth, int windowHeight, float devicePixelRatio) {
        wrapper.beginFrame(windowWidth, windowHeight, devicePixelRatio);
    }

    public void endFrame() {
        wrapper.endFrame();
    }

    public void drawCircle(float x, float y, float radius, Color awtColor) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor color = convertColor(awtColor, stack);
            wrapper.drawCircle(x, y, radius, color);
        }
    }

    private NVGColor convertColor(Color awtColor, MemoryStack stack) {
        return NVGColor.malloc(stack)
                .r(awtColor.getRed() / 255.0f)
                .g(awtColor.getGreen() / 255.0f)
                .b(awtColor.getBlue() / 255.0f)
                .a(awtColor.getAlpha() / 255.0f);
    }

    public void cleanup() {
        wrapper.cleanup();
    }
}
