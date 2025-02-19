package dev.px.leapfrog.Util.Render.NanoVG;

import dev.px.leapfrog.Util.Global;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.nanovg.NVGColor;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.GL;
import org.lwjgl.system.MemoryStack;

import static org.lwjgl.nanovg.NanoVG.*;
import static org.lwjgl.nanovg.NanoVGGL3.*;
import static org.lwjgl.system.MemoryStack.stackPush;

public class NanoVGWrapper implements Global {

    private long vg;
    private boolean init = false;

    public NanoVGWrapper() {
        this.vg = 0;
    }

    public boolean init() {
        vg = nvgCreate(NVG_ANTIALIAS | NVG_STENCIL_STROKES | NVG_DEBUG);
        this.init = true;
        return vg != 0;
    }

    public void beginFrame(int windowWidth, int windowHeight, float devicePixelRatio) {
        nvgBeginFrame(vg, windowWidth, windowHeight, devicePixelRatio);
    }

    public void endFrame() {
        nvgEndFrame(vg);
    }

    public void drawCircle(float x, float y, float radius, NVGColor color) {
        try (MemoryStack stack = stackPush()) {
            nvgBeginPath(vg);
            nvgCircle(vg, x, y, radius);
            nvgFillColor(vg, color);
            nvgFill(vg);
        }
    }

    public void cleanup() {
        if (vg != 0) {
            nvgDelete(vg);
            this.init = false;
        }
    }
}
