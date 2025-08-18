package dev.px.leapfrog.UI.GUI.GlowGUI;

import dev.px.leapfrog.Util.Render.Color.ColorUtil;
import org.lwjgl.nanovg.NVGColor;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.system.MemoryStack;
/**
 * @author PX
 */
public class GlowContentCard {
    private final String title;
    private final String description;
    private final int colorIndex;
    private boolean hovered = false;

    public GlowContentCard(String title, String description, int colorIndex) {
        this.title = title;
        this.description = description;
        this.colorIndex = colorIndex;
    }

    public void render(long vg, float x, float y, float width, float height) {
        // Card background
        NanoVG.nvgBeginPath(vg);
        NanoVG.nvgRoundedRect(vg, x, y, width, height, 6f);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor cardColor = NVGColor.calloc(stack);
            if (hovered) {
                cardColor.r(0.15f);
                cardColor.g(0.15f);
                cardColor.b(0.15f);
                cardColor.a(0.95f);
            } else {
                cardColor.r(0.12f);
                cardColor.g(0.12f);
                cardColor.b(0.12f);
                cardColor.a(0.9f);
            }
            NanoVG.nvgFillColor(vg, cardColor);
        }

        NanoVG.nvgFill(vg);

        // Card border
        NanoVG.nvgBeginPath(vg);
        NanoVG.nvgRoundedRect(vg, x, y, width, height, 6f);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor borderColor = ColorUtil.getNVGColor(
                    ColorUtil.applyOpacity(ColorUtil.getClientColor(colorIndex * 60, 255), hovered ? 150 : 100), stack);
            NanoVG.nvgStrokeWidth(vg, hovered ? 1.5f : 1f);
            NanoVG.nvgStrokeColor(vg, borderColor);
        }

        NanoVG.nvgStroke(vg);

        // Card accent
        NanoVG.nvgBeginPath(vg);
        NanoVG.nvgRoundedRectVarying(vg, x, y, width, 3, 6f, 6f, 0, 0);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor accentColor = ColorUtil.getNVGColor(ColorUtil.getClientColor(colorIndex * 60, 255), stack);
            NanoVG.nvgFillColor(vg, accentColor);
        }

        NanoVG.nvgFill(vg);

        // Card title
        NanoVG.nvgFontFace(vg, "regular_bold");
        NanoVG.nvgFontSize(vg, 13);
        NanoVG.nvgTextAlign(vg, NanoVG.NVG_ALIGN_LEFT | NanoVG.NVG_ALIGN_TOP);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor titleColor = NVGColor.calloc(stack);
            titleColor.r(1.0f);
            titleColor.g(1.0f);
            titleColor.b(1.0f);
            titleColor.a(1.0f);
            NanoVG.nvgFillColor(vg, titleColor);
        }

        NanoVG.nvgText(vg, x + 10, y + 15, title);

        // Card description
        NanoVG.nvgFontFace(vg, "default");
        NanoVG.nvgFontSize(vg, 11);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor descColor = NVGColor.calloc(stack);
            descColor.r(0.7f);
            descColor.g(0.7f);
            descColor.b(0.7f);
            descColor.a(0.8f);
            NanoVG.nvgFillColor(vg, descColor);
        }

        NanoVG.nvgText(vg, x + 10, y + 35, description);
    }

    public void mouseClicked(double mouseX, double mouseY, int button) {
        // Handle card interactions
    }

    public void mouseReleased(double mouseX, double mouseY, int button) {
        // Handle card interactions
    }

    public void setHovered(boolean hovered) {
        this.hovered = hovered;
    }
}
