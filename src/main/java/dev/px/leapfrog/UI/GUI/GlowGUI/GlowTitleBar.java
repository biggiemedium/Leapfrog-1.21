package dev.px.leapfrog.UI.GUI.GlowGUI;

import dev.px.leapfrog.UI.Containers.Draggable;
import dev.px.leapfrog.Util.Interfaces.IComponent;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Color.ColorUtil;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.nanovg.NVGColor;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.system.MemoryStack;

public class GlowTitleBar implements IComponent {

    private Vec2d position;
    private Vec2d size;
    private Draggable drag;

    public GlowTitleBar(Vec2d position, Vec2d size, Draggable drag) {
        this.position = position;
        this.size = size;
        this.drag = drag;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // This will be called by the master frame with the VG context
    }

    public void render(DrawContext context, int mouseX, int mouseY, float delta, long vg, Vec2d masterPos) {
        float x = (float) position.x;
        float y = (float) position.y;
        float width = (float) size.x;
        float height = (float) size.y;

        // Title bar background (very subtle gradient.json)
        NanoVG.nvgBeginPath(vg);
        NanoVG.nvgRect(vg, x, y, width, height);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor titleBgColor = NVGColor.calloc(stack);
            titleBgColor.r(0.07f);
            titleBgColor.g(0.07f);
            titleBgColor.b(0.07f);
            titleBgColor.a(1.0f);
            NanoVG.nvgFillColor(vg, titleBgColor);
        }

        NanoVG.nvgFill(vg);

        // Minimal accent line at bottom
        NanoVG.nvgBeginPath(vg);
        NanoVG.nvgRect(vg, x, y + height - 0.5f, width, 0.5f);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor accentColor = ColorUtil.getNVGColor(
                    ColorUtil.applyOpacity(ColorUtil.getClientColor(0, 255), 25), stack);
            NanoVG.nvgFillColor(vg, accentColor);
        }

        NanoVG.nvgFill(vg);

        // Title text - smaller and more refined
        NanoVG.nvgFontFace(vg, "regular_bold");
        NanoVG.nvgFontSize(vg, 11);
        NanoVG.nvgTextAlign(vg, NanoVG.NVG_ALIGN_LEFT | NanoVG.NVG_ALIGN_MIDDLE);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor textColor = NVGColor.calloc(stack);
            textColor.r(0.85f);
            textColor.g(0.85f);
            textColor.b(0.85f);
            textColor.a(1.0f);
            NanoVG.nvgFillColor(vg, textColor);
        }

        NanoVG.nvgText(vg, x + 10, y + height * 0.5f, "Leapfrog Client");

        // Version text - even smaller
        NanoVG.nvgFontFace(vg, "default");
        NanoVG.nvgFontSize(vg, 8);
        NanoVG.nvgTextAlign(vg, NanoVG.NVG_ALIGN_RIGHT | NanoVG.NVG_ALIGN_MIDDLE);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor versionColor = NVGColor.calloc(stack);
            versionColor.r(0.5f);
            versionColor.g(0.5f);
            versionColor.b(0.5f);
            versionColor.a(0.8f);
            NanoVG.nvgFillColor(vg, versionColor);
        }

        NanoVG.nvgText(vg, x + width - 10, y + height * 0.5f, "v1.0");
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (RenderUtil.isMouseOver(position.x, position.y, size.x, size.y, mouseX, mouseY)) {
            if (button == 0) {
                this.drag.dragging = true;
                this.drag.dragPositions.x = (mouseX - position.x);
                this.drag.dragPositions.y = (mouseY - position.y);
            }
        }
    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {
        // Handled by master frame
    }
}