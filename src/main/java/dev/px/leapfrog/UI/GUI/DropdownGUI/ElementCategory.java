package dev.px.leapfrog.UI.GUI.DropdownGUI;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.UI.Containers.Container;
import dev.px.leapfrog.UI.Containers.Draggable;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.Util.Interfaces.IComponent;
import dev.px.leapfrog.Util.Interfaces.IScroll;
import dev.px.leapfrog.Util.Math.MathUtil;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import dev.px.leapfrog.Util.Render.Color.ColorUtil;
import dev.px.leapfrog.Util.Render.NanoVG.NanoVGRenderer;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.nanovg.NVGColor;
import org.lwjgl.nanovg.NVGPaint;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.system.MemoryStack;

import java.util.ArrayList;
import java.util.List;

/**
 * Category display for HUD elements
 */
public class ElementCategory extends Container implements IComponent, IScroll {

    private final String name;
    private int headerHeight = 15;
    private int totalHeight;
    private boolean expanded = true;
    private boolean hovered = false;
    private float scaleStartDelay = 0f;
    private int hoveredButtonIndex = -1;

    private Animation expandAnimation;
    private Draggable drag;

    private List<ElementButton> elementButtons = new ArrayList<>();
    private float elementScrollAmount = 0f;
    private float maxScrollOffset = 0f;
    private static final int CATEGORY_WIDTH = 115;
    private static final float SCROLLBAR_WIDTH = 3.0f;
    private static final float SCROLLBAR_PADDING = 2.0f;
    private static final float CORNER_RADIUS = 4.0f;
    private static final float BORDER_WIDTH = 1.0f;
    private static final float GLOW_INTENSITY = 8.0f;

    private boolean needsScrollbar = false;
    private boolean draggingScrollbar = false;
    private float scrollDragStartY = 0;
    private float scrollDragStartOffset = 0;

    /**
     * Maximum visible content height before scrolling is needed
     */
    private float maxVisibleHeight = 300;

    public ElementCategory(String name, Vec2d position) {
        super(position, new Vec2d(CATEGORY_WIDTH, 15));
        this.name = name;
        this.drag = new Draggable();
        this.expandAnimation = new Animation(250, false, Easing.CUBIC_OUT);
        this.expandAnimation.setState(true);

        initializeButtons();
        updateTotalHeight();
    }

    public void setScaleDelay(float delay) {
        this.scaleStartDelay = delay;
    }

    public void setHovered(boolean hovered) {
        this.hovered = hovered;
    }

    private void initializeButtons() {
        for (Element element : Leapfrog.ELEMENT.getAllElements()) {
            this.elementButtons.add(new ElementButton(
                    new Vec2d(getSize().x, ElementButton.getHeight()),
                    new Vec2d(0, 0),
                    element));
        }
    }

    private void updateTotalHeight() {
        this.totalHeight = headerHeight;

        if (expanded) {
            float totalContentHeight = calculateTotalContentHeight();
            float visibleHeight = Math.min(totalContentHeight, maxVisibleHeight);

            float animFactor = (float) expandAnimation.getAnimationFactor();
            float expandedHeight = visibleHeight * animFactor;

            this.totalHeight += expandedHeight;

            maxScrollOffset = Math.max(0, totalContentHeight - visibleHeight);
            needsScrollbar = totalContentHeight > visibleHeight;
        }
    }

    /**
     * Calculates the total height of all element buttons
     */
    private float calculateTotalContentHeight() {
        float height = 0;
        for (ElementButton button : elementButtons) {
            height += button.getTotalHeight();
        }
        return height;
    }

    private void updateButtonPositions() {
        elementScrollAmount = MathUtil.clamp(elementScrollAmount, 0, maxScrollOffset);

        float yOffset = (float)getPosition().y + headerHeight;
        yOffset -= elementScrollAmount;

        for (int i = 0; i < elementButtons.size(); i++) {
            ElementButton button = elementButtons.get(i);
            button.setPosition(new Vec2d(getPosition().x, yOffset));

            boolean isLast = i == elementButtons.size() - 1;
            button.setLastButton(isLast);

            yOffset += button.getTotalHeight();
        }
    }

    public boolean isMouseOver(double mouseX, double mouseY) {
        return RenderUtil.isMouseOver(getPosition().x, getPosition().y, getSize().x, totalHeight, mouseX, mouseY);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        render(context, mouseX, mouseY, delta, NanoVGRenderer.getContext());
    }

    public void render(DrawContext context, int mouseX, int mouseY, float delta, long vg) {
        this.drag.updateDragging(getPosition(), mouseX, mouseY);
        updateButtonPositions();

        float x = (float) getPosition().x;
        float y = (float) getPosition().y;
        float width = (float) getSize().x;

        double animFactor = expandAnimation.getAnimationFactor();

        float totalContentHeight = calculateTotalContentHeight();
        float visibleHeight = Math.min(totalContentHeight, maxVisibleHeight);
        float expandedHeight = (float) (visibleHeight * animFactor);
        float totalRenderHeight = headerHeight + expandedHeight;

        hoveredButtonIndex = -1;

        /**
         * Update hovered state based on mouse position
         * This affects the visual representation but not the click detection
         */
        if (expandedHeight > 0.01f) {
            for (int i = 0; i < elementButtons.size(); i++) {
                ElementButton button = elementButtons.get(i);
                float buttonTop = (float) button.getPosition().y;
                float buttonHeight = ElementButton.getHeight(); // Use just the button height, not total height

                if (buttonTop >= y + headerHeight &&
                        buttonTop < y + totalRenderHeight &&
                        mouseY >= buttonTop && mouseY < buttonTop + buttonHeight &&
                        mouseX >= x && mouseX <= x + width) {
                    hoveredButtonIndex = i;
                    break;
                }
            }
        }

        /**
         * Set hovered state for visual feedback
         */
        this.hovered = isMouseOver(mouseX, mouseY);

        if (expandedHeight > 0.01f) {
            renderExpandedBackground(vg, x, y, width, totalRenderHeight);
        } else {
            renderHeaderBackground(vg, x, y, width, headerHeight);
        }

        renderOutline(vg, x, y, width, totalRenderHeight);

        if (hovered) {
            renderGlow(vg, x, y, width, headerHeight);
        }

        renderHeaderText(vg, name);

        if (expandedHeight > 0.01f) {
            NanoVGRenderer.save(vg);
            NanoVGRenderer.scissor(vg, x, y + headerHeight, width, expandedHeight);

            for (ElementButton button : elementButtons) {
                float buttonY = (float) button.getPosition().y;
                float buttonHeight = button.getTotalHeight();

                if (buttonY + buttonHeight >= y + headerHeight && buttonY < y + headerHeight + expandedHeight) {
                    button.setHovered(elementButtons.indexOf(button) == hoveredButtonIndex);
                    button.render(context, mouseX, mouseY, delta, vg);
                }
            }

            NanoVGRenderer.resetScissor(vg);
            NanoVGRenderer.restore(vg);

            if (needsScrollbar) {
                renderScrollbar(vg, x, y + headerHeight, width, expandedHeight);
            }
        }

        updateTotalHeight();
    }

    private void renderScrollbar(long vg, float x, float y, float width, float visibleHeight) {
        if (maxScrollOffset <= 0) return;

        float totalContentHeight = calculateTotalContentHeight();
        float scrollbarHeight = (visibleHeight / totalContentHeight) * visibleHeight;
        scrollbarHeight = Math.max(20, scrollbarHeight);

        float scrollRatio = elementScrollAmount / maxScrollOffset;
        float scrollableSpace = visibleHeight - scrollbarHeight;
        float scrollbarY = y + (scrollRatio * scrollableSpace);

        scrollbarY = MathUtil.clamp(scrollbarY, y, y + visibleHeight - scrollbarHeight);

        NanoVGRenderer.beginPath(vg);
        NanoVGRenderer.rect(vg, x + width - SCROLLBAR_WIDTH - SCROLLBAR_PADDING, y, SCROLLBAR_WIDTH, visibleHeight);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor trackColor = NVGColor.calloc(stack);
            trackColor.r(0.2f);
            trackColor.g(0.2f);
            trackColor.b(0.2f);
            trackColor.a(0.4f);

            NanoVG.nvgFillColor(vg, trackColor);
        }

        NanoVGRenderer.fill(vg);

        NanoVGRenderer.beginPath(vg);
        NanoVGRenderer.roundedRect(vg, x + width - SCROLLBAR_WIDTH - SCROLLBAR_PADDING,
                scrollbarY, SCROLLBAR_WIDTH, scrollbarHeight, SCROLLBAR_WIDTH / 2);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor thumbColor = NVGColor.calloc(stack);

            if (draggingScrollbar) {
                thumbColor.r(0.6f);
                thumbColor.g(0.6f);
                thumbColor.b(0.6f);
                thumbColor.a(0.8f);
            } else {
                thumbColor.r(0.5f);
                thumbColor.g(0.5f);
                thumbColor.b(0.5f);
                thumbColor.a(0.6f);
            }

            NanoVG.nvgFillColor(vg, thumbColor);
        }

        NanoVGRenderer.fill(vg);
    }

    private void renderExpandedBackground(long vg, float x, float y, float width, float height) {
        NanoVGRenderer.beginPath(vg);
        NanoVGRenderer.roundedRect(vg, x, y, width, height, CORNER_RADIUS);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor bgColor = NVGColor.calloc(stack);
            bgColor.r(0.12f);
            bgColor.g(0.12f);
            bgColor.b(0.12f);
            bgColor.a(0.95f);

            NanoVG.nvgFillColor(vg, bgColor);
        }

        NanoVGRenderer.fill(vg);

        NanoVGRenderer.beginPath(vg);
        NanoVGRenderer.roundedRectVarying(vg, x, y, width, headerHeight, CORNER_RADIUS, CORNER_RADIUS, 0, 0);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor startColor = ColorUtil.getNVGColor(ColorUtil.getClientColor(0, 255), stack);
            NVGColor endColor = ColorUtil.getNVGColor(ColorUtil.getClientColor(270, 255), stack);

            NVGPaint paint = NVGPaint.calloc(stack);
            NanoVG.nvgLinearGradient(vg, x, y, x + width, y, startColor, endColor, paint);
            NanoVG.nvgFillPaint(vg, paint);
        }

        NanoVGRenderer.fill(vg);
    }

    private void renderHeaderBackground(long vg, float x, float y, float width, float height) {
        NanoVGRenderer.beginPath(vg);
        NanoVGRenderer.roundedRect(vg, x, y, width, height, CORNER_RADIUS);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor startColor = ColorUtil.getNVGColor(ColorUtil.getClientColor(0, 255), stack);
            NVGColor endColor = ColorUtil.getNVGColor(ColorUtil.getClientColor(270, 255), stack);

            NVGPaint paint = NVGPaint.calloc(stack);
            NanoVG.nvgLinearGradient(vg, x, y, x + width, y, startColor, endColor, paint);
            NanoVG.nvgFillPaint(vg, paint);
        }

        NanoVGRenderer.fill(vg);
    }

    private void renderOutline(long vg, float x, float y, float width, float height) {
        NanoVGRenderer.beginPath(vg);
        NanoVGRenderer.roundedRect(vg, x, y, width, height, CORNER_RADIUS);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor borderColor;

            if (hovered) {
                borderColor = ColorUtil.getNVGColor(ColorUtil.getClientColor(180, 255), stack);
            } else {
                NVGColor color = NVGColor.calloc(stack);
                color.r(1.0f);
                color.g(1.0f);
                color.b(1.0f);
                color.a(0.35f);
                borderColor = color;
            }

            NanoVG.nvgStrokeWidth(vg, BORDER_WIDTH);
            NanoVG.nvgStrokeColor(vg, borderColor);
        }

        NanoVGRenderer.stroke(vg);
    }

    private void renderGlow(long vg, float x, float y, float width, float height) {
        NanoVGRenderer.beginPath(vg);
        NanoVGRenderer.roundedRect(vg, x, y, width, height, CORNER_RADIUS);

        NanoVGRenderer.glow(vg, x, y, width, height, GLOW_INTENSITY,
                ColorUtil.applyOpacity(ColorUtil.getClientColorInterpolation()[0], 100));
    }

    private void renderHeaderText(long vg, String text) {
        NanoVGRenderer.fontFace(vg, "regular_bold");
        NanoVGRenderer.fontSize(vg, 12);
        NanoVGRenderer.textAlign(vg, NanoVG.NVG_ALIGN_CENTER | NanoVG.NVG_ALIGN_MIDDLE);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor textColor = NVGColor.calloc(stack);
            textColor.r(1.0f);
            textColor.g(1.0f);
            textColor.b(1.0f);
            textColor.a(1.0f);

            NanoVG.nvgFillColor(vg, textColor);
        }

        float centerX = (float) getPosition().x + (float) getSize().x / 2;
        float centerY = (float) getPosition().y + headerHeight / 2;
        NanoVG.nvgText(vg, centerX, centerY, text);
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        /**
         * Handle header dragging
         */
        if (RenderUtil.isMouseOver(getPosition().x, getPosition().y, getSize().x, headerHeight, mouseX, mouseY)) {
            if (button == 0) {
                this.drag.dragging = true;
                this.drag.dragPositions.x = (mouseX - getPosition().x);
                this.drag.dragPositions.y = (mouseY - getPosition().y);
            }
            return;
        }

        /**
         * Handle scrollbar interaction
         */
        if (expanded && needsScrollbar) {
            float x = (float) getPosition().x;
            float y = (float) getPosition().y + headerHeight;
            float width = (float) getSize().x;
            float visibleHeight = Math.min(calculateTotalContentHeight(), maxVisibleHeight) *
                    (float)expandAnimation.getAnimationFactor();

            float scrollbarHeight = (visibleHeight / calculateTotalContentHeight()) * visibleHeight;
            scrollbarHeight = Math.max(20, scrollbarHeight);

            float scrollRatio = elementScrollAmount / maxScrollOffset;
            float scrollableSpace = visibleHeight - scrollbarHeight;
            float scrollbarY = y + (scrollRatio * scrollableSpace);

            if (mouseX >= x + width - SCROLLBAR_WIDTH - SCROLLBAR_PADDING &&
                    mouseX <= x + width - SCROLLBAR_PADDING) {

                if (mouseY >= scrollbarY && mouseY <= scrollbarY + scrollbarHeight) {
                    draggingScrollbar = true;
                    scrollDragStartY = (float) mouseY;
                    scrollDragStartOffset = elementScrollAmount;
                    return;
                }

                if (mouseY >= y && mouseY < scrollbarY) {
                    elementScrollAmount = Math.max(0, elementScrollAmount - visibleHeight * 0.8f);
                    return;
                }

                if (mouseY > scrollbarY + scrollbarHeight && mouseY <= y + visibleHeight) {
                    elementScrollAmount = Math.min(maxScrollOffset, elementScrollAmount + visibleHeight * 0.8f);
                    return;
                }
            }
        }

        /**
         * Direct hit testing for each element button
         */
        if (expanded) {
            float x = (float) getPosition().x;
            float width = (float) getSize().x;

            for (ElementButton b : elementButtons) {
                float buttonY = (float) b.getPosition().y;

                /**
                 * Check if mouse is over this button's main clickable area (the top part)
                 */
                if (mouseX >= x && mouseX <= x + width &&
                        mouseY >= buttonY && mouseY <= buttonY + ElementButton.getHeight()) {
                    /**
                     * Delegate click to button using exact same coordinates
                     */
                    b.mouseClicked(mouseX, mouseY, button);
                    return;
                }

                /**
                 * Check if mouse is over expanded settings area
                 */
                if (b.isExpanded() &&
                        mouseX >= x && mouseX <= x + width &&
                        mouseY > buttonY + ElementButton.getHeight() &&
                        mouseY <= buttonY + b.getTotalHeight()) {
                    b.mouseClicked(mouseX, mouseY, button);
                    return;
                }
            }
        }
    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {
        this.drag.dragging = false;
        this.draggingScrollbar = false;

        /**
         * Direct hit testing for each element button on mouse release
         */
        if (expanded) {
            float x = (float) getPosition().x;
            float width = (float) getSize().x;

            for (ElementButton elementButton : elementButtons) {
                float buttonY = (float) elementButton.getPosition().y;

                /**
                 * Check if mouse is over this button's main clickable area
                 */
                if (mouseX >= x && mouseX <= x + width &&
                        mouseY >= buttonY && mouseY <= buttonY + ElementButton.getHeight()) {
                    elementButton.mouseReleased(mouseX, mouseY, button);
                    return;
                }

                /**
                 * Check if mouse is over expanded settings area
                 */
                if (elementButton.isExpanded() &&
                        mouseX >= x && mouseX <= x + width &&
                        mouseY > buttonY + ElementButton.getHeight() &&
                        mouseY <= buttonY + elementButton.getTotalHeight()) {
                    elementButton.mouseReleased(mouseX, mouseY, button);
                    return;
                }
            }
        }
    }

    /**
     * Handles character typing events
     */
    public void onCharTyped(char chr, int modifiers) {
        if (expanded && hoveredButtonIndex >= 0 && hoveredButtonIndex < elementButtons.size()) {
            elementButtons.get(hoveredButtonIndex).onCharTyped(chr, modifiers);
        }
    }

    /**
     * Handles key press events
     */
    public void onKeyPressed(int keyCode, int scanCode, int modifiers) {
        if (expanded && hoveredButtonIndex >= 0 && hoveredButtonIndex < elementButtons.size()) {
            elementButtons.get(hoveredButtonIndex).onPress(keyCode, scanCode, modifiers);
        }
    }

    @Override
    public void onScroll(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (expanded && needsScrollbar) {
            float x = (float) getPosition().x;
            float y = (float) getPosition().y;
            float width = (float) getSize().x;
            float height = totalHeight;

            if (mouseX >= x && mouseX <= x + width &&
                    mouseY >= y && mouseY <= y + height) {

                float scrollSpeed = 15.0f;
                elementScrollAmount -= verticalAmount * scrollSpeed;
                elementScrollAmount = MathUtil.clamp(elementScrollAmount, 0, maxScrollOffset);
                updateButtonPositions();
            }
        }
    }

    /**
     * Handles mouse drag events for settings
     */
    public void mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (expanded && hoveredButtonIndex >= 0 && hoveredButtonIndex < elementButtons.size()) {
            elementButtons.get(hoveredButtonIndex).mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
        }
    }

    /**
     * Get all element buttons in this category
     */
    public List<ElementButton> getElementButtons() {
        return elementButtons;
    }

    public void mouseMoved(double mouseX, double mouseY) {
        if (draggingScrollbar && maxScrollOffset > 0) {
            float dragDelta = (float) mouseY - scrollDragStartY;

            float visibleHeight = Math.min(calculateTotalContentHeight(), maxVisibleHeight);
            visibleHeight *= (float)expandAnimation.getAnimationFactor();

            float totalContentHeight = calculateTotalContentHeight();
            float scrollbarHeight = (visibleHeight / totalContentHeight) * visibleHeight;
            scrollbarHeight = Math.max(20, scrollbarHeight);

            float scrollableHeight = visibleHeight - scrollbarHeight;
            float scrollDelta = dragDelta / scrollableHeight * maxScrollOffset;

            elementScrollAmount = MathUtil.clamp(scrollDragStartOffset + scrollDelta, 0, maxScrollOffset);
            updateButtonPositions();
        }

        if (expanded && hoveredButtonIndex >= 0 && hoveredButtonIndex < elementButtons.size()) {
            elementButtons.get(hoveredButtonIndex).mouseMoved(mouseX, mouseY);
        }
    }

    @Override
    public void setPosition(Vec2d position) {
        super.setPosition(position);
        updateButtonPositions();
    }

    public boolean isExpanded() {
        return expanded;
    }

    public int getWidth() {
        return (int) getSize().x;
    }

    public int getHeight() {
        return totalHeight;
    }

    public float getScaleDelay() {
        return scaleStartDelay;
    }
}