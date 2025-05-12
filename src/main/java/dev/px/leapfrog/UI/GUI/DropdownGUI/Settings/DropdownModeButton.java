package dev.px.leapfrog.UI.GUI.DropdownGUI.Settings;

import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Mode;
import dev.px.leapfrog.Util.Math.MathUtil;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import dev.px.leapfrog.Util.Render.Color.ColorUtil;
import dev.px.leapfrog.Util.Render.NanoVG.NanoVGRenderer;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.nanovg.NVGColor;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.system.MemoryStack;

import java.util.List;

/**
 * Button for mode settings that allows selection from multiple mode options
 */
public class DropdownModeButton extends DropdownSettingButton<Mode<?>> {

    private boolean expanded;
    private Animation hoverAnimation;
    private Animation expandAnimation;

    private static final float MODE_BOX_HEIGHT = 15f;
    private static final float MODE_ITEM_HEIGHT = 15f;
    private static final float CORNER_RADIUS = 3.0f;
    private static final float MODE_LEFT_PADDING = 6f;
    private static final float ACCENT_WIDTH = 2.0f;
    private static final float MAX_DROPDOWN_HEIGHT = 120f;

    private int hoveredItemIndex = -1;
    private float scrollOffset = 0f;
    private float maxScrollOffset = 0f;

    private float dropdownX;
    private float dropdownY;
    private float dropdownWidth;
    private float dropdownHeight;

    /**
     * Creates a new mode dropdown button
     */
    public DropdownModeButton(Vec2d position, Vec2d size, ModeSetting setting) {
        super(position, size, setting);
        this.expanded = false;
        this.hoverAnimation = new Animation(150, false, Easing.CUBIC_OUT);
        this.expandAnimation = new Animation(180, false, Easing.CUBIC_OUT);
    }

    @Override
    protected void renderSetting(DrawContext context, int mouseX, int mouseY, float delta, long vg) {
        hoverAnimation.setState(hovered);
        expandAnimation.setState(expanded);

        float x = (float) getPosition().x;
        float y = (float) getPosition().y;
        float width = (float) getSize().x;
        float height = SETTING_HEIGHT;
        float hoverProgress = (float) hoverAnimation.getAnimationFactor();

        ModeSetting modeSetting = (ModeSetting) setting;
        Mode<?> currentValue = modeSetting.getValue();
        List<Mode<?>> options = modeSetting.getModes();

        float nameX = x + NAME_PADDING;
        float nameY = y + height / 2;

        renderSettingName(vg, setting.getName(), nameX, nameY);

        float boxWidth = width * 0.5f;
        float boxX = x + width - boxWidth - NAME_PADDING;
        float boxY = y + (height - MODE_BOX_HEIGHT) / 2;

        renderSelectionBox(vg, boxX, boxY, boxWidth, MODE_BOX_HEIGHT, hoverProgress);

        String currentText = currentValue != null ? currentValue.getName() : "None";
        renderCurrentValue(vg, currentText, boxX, boxY, boxWidth, MODE_BOX_HEIGHT);

        if (expanded) {
            float expandProgress = (float) expandAnimation.getAnimationFactor();
            if (expandProgress > 0.01f) {
                updateMaxScrollOffset(options);

                // Store dropdown dimensions for hit testing
                dropdownX = boxX;
                dropdownY = boxY + MODE_BOX_HEIGHT;
                dropdownWidth = boxWidth;
                dropdownHeight = Math.min(options.size() * MODE_ITEM_HEIGHT, MAX_DROPDOWN_HEIGHT) * expandProgress;

                renderExpandedModeList(vg, dropdownX, dropdownY, dropdownWidth, options, expandProgress, mouseX, mouseY);
            }
        } else {
            scrollOffset = 0;
        }
    }

    /**
     * Updates the maximum scroll offset based on content height
     */
    private void updateMaxScrollOffset(List<Mode<?>> options) {
        float totalContentHeight = options.size() * MODE_ITEM_HEIGHT;
        float visibleHeight = Math.min(totalContentHeight, MAX_DROPDOWN_HEIGHT);
        maxScrollOffset = Math.max(0, totalContentHeight - visibleHeight);
        scrollOffset = MathUtil.clamp(scrollOffset, 0, maxScrollOffset);
    }

    /**
     * Renders the main selection box
     */
    private void renderSelectionBox(long vg, float x, float y, float width, float height, float hoverProgress) {
        NanoVGRenderer.beginPath(vg);
        NanoVGRenderer.roundedRect(vg, x, y, width, height, CORNER_RADIUS);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor bgColor = NVGColor.calloc(stack);

            if (expanded) {
                bgColor.r(0.22f);
                bgColor.g(0.22f);
                bgColor.b(0.24f);
                bgColor.a(0.9f);
            } else {
                bgColor.r(0.18f + hoverProgress * 0.04f);
                bgColor.g(0.18f + hoverProgress * 0.04f);
                bgColor.b(0.19f + hoverProgress * 0.04f);
                bgColor.a(0.9f);
            }

            NanoVG.nvgFillColor(vg, bgColor);
        }

        NanoVGRenderer.fill(vg);

        NanoVGRenderer.beginPath(vg);
        NanoVGRenderer.roundedRectVarying(vg, x, y, ACCENT_WIDTH, height,
                CORNER_RADIUS, 0, 0, CORNER_RADIUS);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor accentColor = ColorUtil.getNVGColor(ColorUtil.getClientColor(0, 255), stack);
            NanoVG.nvgFillColor(vg, accentColor);
        }

        NanoVGRenderer.fill(vg);

        renderArrow(vg, x + width - 10, y + height / 2, expanded);
    }

    /**
     * Renders the current selected value
     */
    private void renderCurrentValue(long vg, String text, float x, float y, float width, float height) {
        NanoVGRenderer.fontFace(vg, "default");
        NanoVGRenderer.fontSize(vg, TEXT_SIZE);
        NanoVGRenderer.textAlign(vg, NanoVG.NVG_ALIGN_LEFT | NanoVG.NVG_ALIGN_MIDDLE);

        float maxWidth = width - 20;
        text = truncateText(vg, text, maxWidth);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor textColor = NVGColor.calloc(stack);
            textColor.r(0.85f);
            textColor.g(0.85f);
            textColor.b(0.85f);
            textColor.a(0.9f);

            NanoVG.nvgFillColor(vg, textColor);
        }

        NanoVG.nvgText(vg, x + MODE_LEFT_PADDING + ACCENT_WIDTH, y + height / 2, text);
    }

    /**
     * Renders the expanded dropdown list
     */
    private void renderExpandedModeList(long vg, float x, float y, float width, List<Mode<?>> options,
                                        float expandProgress, int mouseX, int mouseY) {
        if (options == null || options.isEmpty()) {
            return;
        }

        float itemHeight = MODE_ITEM_HEIGHT;
        float totalContentHeight = options.size() * itemHeight;
        float visibleHeight = Math.min(totalContentHeight, MAX_DROPDOWN_HEIGHT);
        float listHeight = visibleHeight * expandProgress;

        if (listHeight < 2) return;

        NanoVGRenderer.beginPath(vg);
        NanoVGRenderer.roundedRect(vg, x, y, width, listHeight, CORNER_RADIUS);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor bgColor = NVGColor.calloc(stack);
            bgColor.r(0.16f);
            bgColor.g(0.16f);
            bgColor.b(0.18f);
            bgColor.a(0.95f);

            NanoVG.nvgFillColor(vg, bgColor);
        }

        NanoVGRenderer.fill(vg);

        // Calculate hovered item
        hoveredItemIndex = -1;
        if (mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + listHeight) {
            float relativeY = mouseY - y + scrollOffset;
            int index = (int)(relativeY / itemHeight);
            if (index >= 0 && index < options.size()) {
                hoveredItemIndex = index;
            }
        }

        NanoVG.nvgSave(vg);
        NanoVG.nvgIntersectScissor(vg, x, y, width, listHeight);

        for (int i = 0; i < options.size(); i++) {
            float itemY = y + (i * itemHeight) - scrollOffset;

            if (itemY + itemHeight < y || itemY > y + listHeight) {
                continue;
            }

            boolean isSelected = options.get(i).equals(setting.getValue());
            boolean isHovered = i == hoveredItemIndex;

            if (isHovered || isSelected) {
                NanoVGRenderer.beginPath(vg);
                NanoVGRenderer.rect(vg, x, itemY, width, itemHeight);

                try (MemoryStack stack = MemoryStack.stackPush()) {
                    NVGColor itemBgColor = NVGColor.calloc(stack);

                    if (isSelected) {
                        itemBgColor = ColorUtil.getNVGColor(ColorUtil.getClientColor(0, 150), stack);
                    } else {
                        itemBgColor.r(0.22f);
                        itemBgColor.g(0.22f);
                        itemBgColor.b(0.24f);
                        itemBgColor.a(0.7f);
                    }

                    NanoVG.nvgFillColor(vg, itemBgColor);
                }

                NanoVGRenderer.fill(vg);
            }

            NanoVGRenderer.beginPath(vg);
            NanoVGRenderer.rect(vg, x, itemY, ACCENT_WIDTH, itemHeight);

            try (MemoryStack stack = MemoryStack.stackPush()) {
                NVGColor accentColor;
                if (isSelected) {
                    accentColor = ColorUtil.getNVGColor(ColorUtil.getClientColor(0, 255), stack);
                } else if (isHovered) {
                    accentColor = ColorUtil.getNVGColor(ColorUtil.getClientColor(180, 200), stack);
                } else {
                    accentColor = NVGColor.calloc(stack);
                    accentColor.r(0.3f);
                    accentColor.g(0.3f);
                    accentColor.b(0.3f);
                    accentColor.a(0.8f);
                }

                NanoVG.nvgFillColor(vg, accentColor);
            }

            NanoVGRenderer.fill(vg);

            String itemText = options.get(i).getName();
            itemText = truncateText(vg, itemText, width - MODE_LEFT_PADDING * 2 - ACCENT_WIDTH);

            NanoVGRenderer.fontFace(vg, "default");
            NanoVGRenderer.fontSize(vg, TEXT_SIZE);
            NanoVGRenderer.textAlign(vg, NanoVG.NVG_ALIGN_LEFT | NanoVG.NVG_ALIGN_MIDDLE);

            try (MemoryStack stack = MemoryStack.stackPush()) {
                NVGColor textColor = NVGColor.calloc(stack);

                if (isSelected) {
                    textColor.r(1.0f);
                    textColor.g(1.0f);
                    textColor.b(1.0f);
                    textColor.a(1.0f);
                } else {
                    textColor.r(0.85f);
                    textColor.g(0.85f);
                    textColor.b(0.85f);
                    textColor.a(0.8f);
                }

                NanoVG.nvgFillColor(vg, textColor);
            }

            NanoVG.nvgText(vg, x + MODE_LEFT_PADDING + ACCENT_WIDTH, itemY + itemHeight / 2, itemText);
        }

        NanoVG.nvgRestore(vg);

        if (maxScrollOffset > 0) {
            renderScrollIndicator(vg, x, y, width, listHeight);
        }

        NanoVGRenderer.beginPath(vg);
        NanoVGRenderer.roundedRect(vg, x, y, width, listHeight, CORNER_RADIUS);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor borderColor = NVGColor.calloc(stack);
            borderColor.r(0.3f);
            borderColor.g(0.3f);
            borderColor.b(0.3f);
            borderColor.a(0.5f);

            NanoVG.nvgStrokeWidth(vg, 1.0f);
            NanoVG.nvgStrokeColor(vg, borderColor);
        }

        NanoVGRenderer.stroke(vg);
    }

    /**
     * Renders a scroll indicator when content is scrollable
     */
    private void renderScrollIndicator(long vg, float x, float y, float width, float height) {
        float totalContentHeight = ((ModeSetting) setting).getModes().size() * MODE_ITEM_HEIGHT;
        float scrollRatio = scrollOffset / maxScrollOffset;
        float scrollBarHeight = (height / totalContentHeight) * height;
        scrollBarHeight = Math.max(15, scrollBarHeight);

        float scrollBarY = y + (scrollRatio * (height - scrollBarHeight));

        NanoVGRenderer.beginPath(vg);
        NanoVGRenderer.roundedRect(vg, x + width - 3, scrollBarY, 2, scrollBarHeight, 1);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor scrollColor = NVGColor.calloc(stack);
            scrollColor.r(0.7f);
            scrollColor.g(0.7f);
            scrollColor.b(0.7f);
            scrollColor.a(0.6f);

            NanoVG.nvgFillColor(vg, scrollColor);
        }

        NanoVGRenderer.fill(vg);
    }

    /**
     * Renders a dropdown arrow
     */
    private void renderArrow(long vg, float x, float y, boolean expanded) {
        float size = 4f;

        NanoVGRenderer.beginPath(vg);

        if (expanded) {
            NanoVG.nvgMoveTo(vg, x - size, y + size * 0.3f);
            NanoVG.nvgLineTo(vg, x, y - size * 0.3f);
            NanoVG.nvgLineTo(vg, x + size, y + size * 0.3f);
        } else {
            NanoVG.nvgMoveTo(vg, x - size, y - size * 0.3f);
            NanoVG.nvgLineTo(vg, x, y + size * 0.3f);
            NanoVG.nvgLineTo(vg, x + size, y - size * 0.3f);
        }

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor arrowColor = NVGColor.calloc(stack);
            arrowColor.r(0.8f);
            arrowColor.g(0.8f);
            arrowColor.b(0.8f);
            arrowColor.a(0.9f);

            NanoVG.nvgStrokeWidth(vg, 1.0f);
            NanoVG.nvgStrokeColor(vg, arrowColor);
        }

        NanoVGRenderer.stroke(vg);
    }

    /**
     * Truncates text to fit within a given width
     */
    private String truncateText(long vg, String text, float maxWidth) {
        NanoVGRenderer.fontFace(vg, "default");
        NanoVGRenderer.fontSize(vg, TEXT_SIZE);

        float[] bounds = NanoVGRenderer.textBounds(vg, 0, 0, text);
        float textWidth = bounds[2] - bounds[0];

        if (textWidth <= maxWidth) {
            return text;
        }

        int charCount = text.length();
        while (charCount > 0) {
            String trimmed = text.substring(0, charCount) + "...";
            float[] trimmedBounds = NanoVGRenderer.textBounds(vg, 0, 0, trimmed);
            float trimmedWidth = trimmedBounds[2] - trimmedBounds[0];

            if (trimmedWidth <= maxWidth) {
                return trimmed;
            }
            charCount--;
        }

        return "...";
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (!hovered && !isClickInDropdown(mouseX, mouseY)) return;

        if (button == 0) {
            float x = (float) getPosition().x;
            float y = (float) getPosition().y;
            float width = (float) getSize().x;

            float boxWidth = width * 0.5f;
            float boxX = x + width - boxWidth - NAME_PADDING;
            float boxY = y + (SETTING_HEIGHT - MODE_BOX_HEIGHT) / 2;

            // Click on the main dropdown selector
            if (RenderUtil.isMouseOver(boxX, boxY, boxWidth, MODE_BOX_HEIGHT, mouseX, mouseY)) {
                expanded = !expanded;
                expandAnimation.setState(expanded);
                return;
            }

            // Click on an item in the expanded dropdown
            if (expanded && expandAnimation.getAnimationFactor() > 0.5f &&
                    isClickInDropdown(mouseX, mouseY)) {

                ModeSetting modeSetting = (ModeSetting) setting;
                List<Mode<?>> options = modeSetting.getModes();

                // Calculate the clicked index based on mouse position and scroll offset
                float relativeY = (float)(mouseY - dropdownY + scrollOffset);
                int clickedIndex = (int)(relativeY / MODE_ITEM_HEIGHT);

                if (clickedIndex >= 0 && clickedIndex < options.size()) {
                    modeSetting.setValue(options.get(clickedIndex));
                    expanded = false;
                    expandAnimation.setState(false);
                }
            }
        }
    }

    /**
     * Checks if the mouse is within the dropdown area
     */
    private boolean isClickInDropdown(double mouseX, double mouseY) {
        return expanded &&
                expandAnimation.getAnimationFactor() > 0.01f &&
                mouseX >= dropdownX &&
                mouseX <= dropdownX + dropdownWidth &&
                mouseY >= dropdownY &&
                mouseY <= dropdownY + dropdownHeight;
    }

    @Override
    public void onScroll(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        // If expanded and either hovering over the main button or the dropdown
        if (expanded && expandAnimation.getAnimationFactor() > 0.01f) {
            boolean overDropdown = mouseX >= dropdownX &&
                    mouseX <= dropdownX + dropdownWidth &&
                    mouseY >= dropdownY &&
                    mouseY <= dropdownY + dropdownHeight;

            boolean overMainButton = hovered;

            if (overDropdown || overMainButton) {
                float scrollSpeed = 10.0f;
                scrollOffset += verticalAmount * scrollSpeed;
                scrollOffset = MathUtil.clamp(scrollOffset, 0, maxScrollOffset);
            }
        }
    }

    @Override
    public float getExpandedHeight() {
        if (expanded) {
            ModeSetting modeSetting = (ModeSetting) setting;
            List<Mode<?>> options = modeSetting.getModes();
            float listHeight = Math.min(options.size() * MODE_ITEM_HEIGHT, MAX_DROPDOWN_HEIGHT);

            return listHeight * (float)expandAnimation.getAnimationFactor();
        }
        return 0;
    }

    @Override
    public boolean isExpanded() {
        return expanded;
    }
}