package dev.px.leapfrog.UI.GUI.GlowGUI.Components;

import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Util.Render.Color.ColorUtil;
import org.lwjgl.nanovg.NVGColor;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.system.MemoryStack;

public class GlowCategoryTab {

    private final Type type;
    private final int moduleCount;

    public GlowCategoryTab(Type type, int moduleCount) {
        this.type = type;
        this.moduleCount = moduleCount;
    }

    public void render(long vg, float x, float y, float width, float height, boolean isSelected, boolean isHovered) {
        // Tab background - more subtle
        NanoVG.nvgBeginPath(vg);
        NanoVG.nvgRoundedRect(vg, x, y, width, height, 2f);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor tabColor = NVGColor.calloc(stack);

            if (isSelected) {
                tabColor.r(0.09f);
                tabColor.g(0.09f);
                tabColor.b(0.09f);
                tabColor.a(1.0f);
            } else if (isHovered) {
                tabColor.r(0.07f);
                tabColor.g(0.07f);
                tabColor.b(0.07f);
                tabColor.a(0.8f);
            } else {
                tabColor.r(0.06f);
                tabColor.g(0.06f);
                tabColor.b(0.06f);
                tabColor.a(0.4f);
            }

            NanoVG.nvgFillColor(vg, tabColor);
        }

        NanoVG.nvgFill(vg);

        // Left accent bar - thinner
        if (isSelected) {
            NanoVG.nvgBeginPath(vg);
            NanoVG.nvgRoundedRectVarying(vg, x, y + 3, 2, height - 6, 1f, 0, 0, 1f);

            try (MemoryStack stack = MemoryStack.stackPush()) {
                NVGColor accentColor = ColorUtil.getNVGColor(ColorUtil.getClientColor(90, 200), stack);
                NanoVG.nvgFillColor(vg, accentColor);
            }

            NanoVG.nvgFill(vg);
        }

        // Category name - smaller font
        String categoryName = formatCategoryName(type.name());
        NanoVG.nvgFontFace(vg, isSelected ? "regular_bold" : "default");
        NanoVG.nvgFontSize(vg, 10); // Reduced from 12
        NanoVG.nvgTextAlign(vg, NanoVG.NVG_ALIGN_LEFT | NanoVG.NVG_ALIGN_MIDDLE);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor textColor = NVGColor.calloc(stack);
            if (isSelected) {
                textColor.r(0.95f);
                textColor.g(0.95f);
                textColor.b(0.95f);
                textColor.a(1.0f);
            } else {
                textColor.r(0.75f);
                textColor.g(0.75f);
                textColor.b(0.75f);
                textColor.a(0.9f);
            }
            NanoVG.nvgFillColor(vg, textColor);
        }

        NanoVG.nvgText(vg, x + 8, y + height * 0.5f - 1, categoryName);

        // Module count - smaller
        NanoVG.nvgFontFace(vg, "default");
        NanoVG.nvgFontSize(vg, 8); // Reduced from 9
        NanoVG.nvgTextAlign(vg, NanoVG.NVG_ALIGN_RIGHT | NanoVG.NVG_ALIGN_MIDDLE);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor countColor;
            if (isSelected) {
                countColor = ColorUtil.getNVGColor(
                        ColorUtil.applyOpacity(ColorUtil.getClientColor(90, 255), 160), stack);
            } else {
                countColor = NVGColor.calloc(stack);
                countColor.r(0.45f);
                countColor.g(0.45f);
                countColor.b(0.45f);
                countColor.a(0.7f);
            }
            NanoVG.nvgFillColor(vg, countColor);
        }

        NanoVG.nvgText(vg, x + width - 6, y + height * 0.5f + 2, String.valueOf(moduleCount));
    }

    private String formatCategoryName(String name) {
        if (name == null || name.isEmpty()) {
            return name;
        }
        return name.substring(0, 1).toUpperCase() + name.substring(1).toLowerCase();
    }

    public Type getType() {
        return type;
    }

    public int getModuleCount() {
        return moduleCount;
    }
}