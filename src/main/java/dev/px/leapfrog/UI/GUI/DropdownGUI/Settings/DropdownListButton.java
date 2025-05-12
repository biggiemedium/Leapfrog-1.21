package dev.px.leapfrog.UI.GUI.DropdownGUI.Settings;

import dev.px.leapfrog.Setting.Impl.ListSetting;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import dev.px.leapfrog.Util.Render.Color.ColorUtil;
import dev.px.leapfrog.Util.Render.NanoVG.NanoVGRenderer;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.nanovg.NVGColor;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.system.MemoryStack;

import java.util.List;

/**
 * Button for list settings that allows selection from multiple options
 *
 * @param <T> Type of the list elements
 */
public class DropdownListButton<T> extends DropdownSettingButton<T> {

    private boolean expanded;
    private Animation hoverAnimation;
    private Animation expandAnimation;

    private static final float LIST_BOX_HEIGHT = 14f;
    private static final float LIST_ITEM_HEIGHT = 14f;
    private static final float CORNER_RADIUS = 3.0f;
    private static final float LIST_LEFT_PADDING = 6f;
    private static final float MAX_LIST_HEIGHT = 120f;

    private int hoveredItemIndex = -1;

    /**
     * Creates a new list dropdown button
     *
     * @param position Position of the button
     * @param size Size of the button
     * @param setting The list setting to control
     */
    public DropdownListButton(Vec2d position, Vec2d size, ListSetting<T> setting) {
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

        ListSetting<T> listSetting = (ListSetting<T>) setting;
        T currentValue = listSetting.getValue();
        List<T> options = listSetting.getModes();

        float nameX = x + NAME_PADDING;
        float nameY = y + height / 2;

        renderSettingName(vg, setting.getName(), nameX, nameY);

        float boxWidth = width * 0.5f;
        float boxX = x + width - boxWidth - NAME_PADDING;
        float boxY = y + (height - LIST_BOX_HEIGHT) / 2;

        renderSelectionBox(vg, boxX, boxY, boxWidth, LIST_BOX_HEIGHT, hoverProgress);

        String currentText = currentValue != null ? String.valueOf(currentValue) : "None";
        renderCurrentValue(vg, currentText, boxX, boxY, boxWidth, LIST_BOX_HEIGHT);

        if (expanded) {
            float expandProgress = (float) expandAnimation.getAnimationFactor();
            if (expandProgress > 0.01f) {
                renderExpandedList(vg, boxX, boxY + LIST_BOX_HEIGHT, boxWidth, options, expandProgress, mouseX, mouseY);
            }
        }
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

        renderArrow(vg, x + width - 10, y + height / 2, expanded);
    }

    /**
     * Renders the current selected value
     */
    private void renderCurrentValue(long vg, String text, float x, float y, float width, float height) {
        NanoVGRenderer.fontFace(vg, "default");
        NanoVGRenderer.fontSize(vg, TEXT_SIZE);
        NanoVGRenderer.textAlign(vg, NanoVG.NVG_ALIGN_LEFT | NanoVG.NVG_ALIGN_MIDDLE);

        float maxWidth = width - 20; // Allow space for the arrow
        text = truncateText(vg, text, maxWidth);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor textColor = NVGColor.calloc(stack);
            textColor.r(0.85f);
            textColor.g(0.85f);
            textColor.b(0.85f);
            textColor.a(0.9f);

            NanoVG.nvgFillColor(vg, textColor);
        }

        NanoVG.nvgText(vg, x + LIST_LEFT_PADDING, y + height / 2, text);
    }

    /**
     * Renders the expanded dropdown list
     */
    private void renderExpandedList(long vg, float x, float y, float width, List<T> options, float expandProgress,
                                    int mouseX, int mouseY) {
        if (options == null || options.isEmpty()) {
            return;
        }

        float itemHeight = LIST_ITEM_HEIGHT;
        int visibleItemCount = Math.min(options.size(), 8); // Limit visible items
        float listHeight = visibleItemCount * itemHeight * expandProgress;

        if (listHeight < 2) return; // Too small to render

        // Background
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
        if (mouseX >= x && mouseX <= x + width) {
            for (int i = 0; i < options.size(); i++) {
                float itemY = y + i * itemHeight;
                if (mouseY >= itemY && mouseY <= itemY + itemHeight) {
                    hoveredItemIndex = i;
                    break;
                }
            }
        }

        // Save state before scissoring
        NanoVG.nvgSave(vg);
        NanoVG.nvgIntersectScissor(vg, x, y, width, listHeight);

        // Draw each item
        for (int i = 0; i < options.size(); i++) {
            float itemY = y + i * itemHeight;
            boolean isSelected = options.get(i).equals(setting.getValue());
            boolean isHovered = i == hoveredItemIndex;

            // Item background if hovered or selected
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

            // Item text
            String itemText = String.valueOf(options.get(i));
            itemText = truncateText(vg, itemText, width - LIST_LEFT_PADDING * 2);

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

            NanoVG.nvgText(vg, x + LIST_LEFT_PADDING, itemY + itemHeight / 2, itemText);
        }

        // Restore scissor
        NanoVG.nvgRestore(vg);

        // Draw a subtle border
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
        if (button == 0 && hovered) {
            float x = (float) getPosition().x;
            float y = (float) getPosition().y;
            float width = (float) getSize().x;

            float boxWidth = width * 0.5f;
            float boxX = x + width - boxWidth - NAME_PADDING;
            float boxY = y + (SETTING_HEIGHT - LIST_BOX_HEIGHT) / 2;

            if (mouseX >= boxX && mouseX <= boxX + boxWidth &&
                    mouseY >= boxY && mouseY <= boxY + LIST_BOX_HEIGHT) {
                expanded = !expanded;
                expandAnimation.setState(expanded);
                return;
            }
        }

        // Handle clicking on list items when expanded
        if (button == 0 && expanded && expandAnimation.getAnimationFactor() > 0.5f) {
            ListSetting<T> listSetting = (ListSetting<T>) setting;
            List<T> options = listSetting.getModes();

            if (hoveredItemIndex >= 0 && hoveredItemIndex < options.size()) {
                listSetting.setValue(options.get(hoveredItemIndex));
                expanded = false;
                expandAnimation.setState(false);
            }
        }
    }

    @Override
    public float getExpandedHeight() {
        if (expanded) {
            ListSetting<T> listSetting = (ListSetting<T>) setting;
            List<T> options = listSetting.getModes();

            int visibleItemCount = Math.min(options.size(), 8);
            float listHeight = visibleItemCount * LIST_ITEM_HEIGHT;

            return listHeight * (float)expandAnimation.getAnimationFactor();
        }
        return 0;
    }

    @Override
    public boolean isExpanded() {
        return expanded;
    }
}