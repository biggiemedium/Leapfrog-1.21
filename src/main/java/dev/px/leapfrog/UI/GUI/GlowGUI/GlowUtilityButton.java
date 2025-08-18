package dev.px.leapfrog.UI.GUI.GlowGUI;

import dev.px.leapfrog.Util.Render.Color.ColorUtil;
import org.lwjgl.nanovg.NVGColor;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.system.MemoryStack;

public class GlowUtilityButton {

    private final String name;
    private final String description;
    private final String type;

    public GlowUtilityButton(String name, String description, String type) {
        this.name = name;
        this.description = description;
        this.type = type;
    }

    public void render(long vg, float x, float y, float width, float height, boolean isActive, boolean isHovered) {
        // Button background
        NanoVG.nvgBeginPath(vg);
        NanoVG.nvgRoundedRect(vg, x, y, width, height, 2f);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor buttonColor = NVGColor.calloc(stack);

            if (isActive) {
                buttonColor.r(0.10f);
                buttonColor.g(0.12f);
                buttonColor.b(0.15f);
                buttonColor.a(1.0f);
            } else if (isHovered) {
                buttonColor.r(0.08f);
                buttonColor.g(0.08f);
                buttonColor.b(0.08f);
                buttonColor.a(0.8f);
            } else {
                buttonColor.r(0.06f);
                buttonColor.g(0.06f);
                buttonColor.b(0.06f);
                buttonColor.a(0.4f);
            }

            NanoVG.nvgFillColor(vg, buttonColor);
        }

        NanoVG.nvgFill(vg);

        // Left accent bar
        if (isActive) {
            NanoVG.nvgBeginPath(vg);
            NanoVG.nvgRoundedRectVarying(vg, x, y + 3, 2, height - 6, 1f, 0, 0, 1f);

            try (MemoryStack stack = MemoryStack.stackPush()) {
                NVGColor accentColor = getAccentColor(stack, isActive);
                NanoVG.nvgFillColor(vg, accentColor);
            }

            NanoVG.nvgFill(vg);
        }

        // Button icon
        renderIcon(vg, x + 10, y + height * 0.5f, 6f, isActive, isHovered);

        // Button name
        NanoVG.nvgFontFace(vg, isActive ? "regular_bold" : "default");
        NanoVG.nvgFontSize(vg, 10);
        NanoVG.nvgTextAlign(vg, NanoVG.NVG_ALIGN_LEFT | NanoVG.NVG_ALIGN_MIDDLE);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor textColor = NVGColor.calloc(stack);
            if (isActive) {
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

        NanoVG.nvgText(vg, x + 22, y + height * 0.5f, name);

        // Border for active or hovered state
        if (isActive || isHovered) {
            NanoVG.nvgBeginPath(vg);
            NanoVG.nvgRoundedRect(vg, x, y, width, height, 2f);

            try (MemoryStack stack = MemoryStack.stackPush()) {
                NVGColor borderColor = getAccentColor(stack, isActive);
                borderColor.a(isActive ? 0.4f : 0.2f);
                NanoVG.nvgStrokeWidth(vg, 0.5f);
                NanoVG.nvgStrokeColor(vg, borderColor);
            }

            NanoVG.nvgStroke(vg);
        }
    }

    private void renderIcon(long vg, float centerX, float centerY, float size, boolean isActive, boolean isHovered) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor iconColor = getAccentColor(stack, isActive);
            if (!isActive) {
                iconColor.a(isHovered ? 0.8f : 0.6f);
            }

            switch (type) {
                case "search":
                    renderSearchIcon(vg, centerX, centerY, size, iconColor);
                    break;
                case "hud":
                    renderHudIcon(vg, centerX, centerY, size, iconColor);
                    break;
                case "theme":
                    renderThemeIcon(vg, centerX, centerY, size, iconColor);
                    break;
                case "settings":
                    renderSettingsIcon(vg, centerX, centerY, size, iconColor);
                    break;
            }
        }
    }

    private void renderSearchIcon(long vg, float centerX, float centerY, float size, NVGColor color) {
        float radius = size * 0.6f;
        float lineLength = size * 0.4f;

        // Search circle
        NanoVG.nvgBeginPath(vg);
        NanoVG.nvgCircle(vg, centerX - 1, centerY - 1, radius);
        NanoVG.nvgStrokeWidth(vg, 1.2f);
        NanoVG.nvgStrokeColor(vg, color);
        NanoVG.nvgStroke(vg);

        // Search handle
        float handleStartX = centerX + radius * 0.7f - 1;
        float handleStartY = centerY + radius * 0.7f - 1;
        float handleEndX = handleStartX + lineLength * 0.7f;
        float handleEndY = handleStartY + lineLength * 0.7f;

        NanoVG.nvgBeginPath(vg);
        NanoVG.nvgMoveTo(vg, handleStartX, handleStartY);
        NanoVG.nvgLineTo(vg, handleEndX, handleEndY);
        NanoVG.nvgStrokeWidth(vg, 1.2f);
        NanoVG.nvgStrokeColor(vg, color);
        NanoVG.nvgStroke(vg);
    }

    private void renderHudIcon(long vg, float centerX, float centerY, float size, NVGColor color) {
        float halfSize = size * 0.5f;
        float lineWidth = 1.0f;

        // Grid pattern
        NanoVG.nvgBeginPath(vg);
        NanoVG.nvgRect(vg, centerX - halfSize, centerY - halfSize + 1.5f, size, lineWidth);
        NanoVG.nvgRect(vg, centerX - halfSize, centerY, size, lineWidth);
        NanoVG.nvgRect(vg, centerX - halfSize, centerY + halfSize - 1.5f, size, lineWidth);
        NanoVG.nvgRect(vg, centerX - halfSize + 1.5f, centerY - halfSize, lineWidth, size);
        NanoVG.nvgRect(vg, centerX, centerY - halfSize, lineWidth, size);
        NanoVG.nvgRect(vg, centerX + halfSize - 1.5f, centerY - halfSize, lineWidth, size);
        NanoVG.nvgFillColor(vg, color);
        NanoVG.nvgFill(vg);
    }

    private void renderThemeIcon(long vg, float centerX, float centerY, float size, NVGColor color) {
        float radius = size * 0.4f;

        // Color wheel representation
        NanoVG.nvgBeginPath(vg);
        NanoVG.nvgCircle(vg, centerX, centerY, radius);
        NanoVG.nvgStrokeWidth(vg, 1.5f);
        NanoVG.nvgStrokeColor(vg, color);
        NanoVG.nvgStroke(vg);

        // Center dot
        NanoVG.nvgBeginPath(vg);
        NanoVG.nvgCircle(vg, centerX, centerY, 1f);
        NanoVG.nvgFillColor(vg, color);
        NanoVG.nvgFill(vg);
    }

    private void renderSettingsIcon(long vg, float centerX, float centerY, float size, NVGColor color) {
        float radius = size * 0.3f;

        // Gear representation
        NanoVG.nvgBeginPath(vg);
        NanoVG.nvgCircle(vg, centerX, centerY, radius);
        NanoVG.nvgStrokeWidth(vg, 1.5f);
        NanoVG.nvgStrokeColor(vg, color);
        NanoVG.nvgStroke(vg);

        // Gear teeth (simplified)
        for (int i = 0; i < 6; i++) {
            float angle = (float)(i * Math.PI / 3);
            float x1 = centerX + (float)Math.cos(angle) * radius;
            float y1 = centerY + (float)Math.sin(angle) * radius;
            float x2 = centerX + (float)Math.cos(angle) * (radius + 1.5f);
            float y2 = centerY + (float)Math.sin(angle) * (radius + 1.5f);

            NanoVG.nvgBeginPath(vg);
            NanoVG.nvgMoveTo(vg, x1, y1);
            NanoVG.nvgLineTo(vg, x2, y2);
            NanoVG.nvgStrokeWidth(vg, 1f);
            NanoVG.nvgStrokeColor(vg, color);
            NanoVG.nvgStroke(vg);
        }
    }

    private NVGColor getAccentColor(MemoryStack stack, boolean isActive) {
        switch (type) {
            case "search":
                return ColorUtil.getNVGColor(ColorUtil.getClientColor(200, isActive ? 255 : 180), stack);
            case "hud":
                return ColorUtil.getNVGColor(ColorUtil.getClientColor(45, isActive ? 255 : 180), stack);
            case "theme":
                return ColorUtil.getNVGColor(ColorUtil.getClientColor(270, isActive ? 255 : 180), stack);
            case "settings":
                return ColorUtil.getNVGColor(ColorUtil.getClientColor(180, isActive ? 255 : 180), stack);
            default:
                return ColorUtil.getNVGColor(ColorUtil.getClientColor(0, isActive ? 255 : 180), stack);
        }
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getType() {
        return type;
    }
}