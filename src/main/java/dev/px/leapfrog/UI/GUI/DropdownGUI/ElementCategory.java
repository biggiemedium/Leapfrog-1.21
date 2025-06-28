package dev.px.leapfrog.UI.GUI.DropdownGUI;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Setting.Setting;
import dev.px.leapfrog.Setting.Impl.*;
import dev.px.leapfrog.UI.Containers.Container;
import dev.px.leapfrog.UI.Containers.Draggable;
import dev.px.leapfrog.UI.GUI.CSGOGUI.Components.Setting.SettingButton;
import dev.px.leapfrog.UI.GUI.DropdownGUI.Settings.*;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.UI.Hud.API.HUDEditorSettings;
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
 * Category display for HUD elements with slide-out panel for global HUD settings
 */
public class ElementCategory extends Container implements IComponent, IScroll {

    private final String name;
    private int headerHeight = 15;
    private int totalHeight;
    private boolean hovered = false;
    private float scaleStartDelay = 0f;
    private int hoveredButtonIndex = -1;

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

    private float maxVisibleHeight = 300;

    /**
     * HUD Settings Panel - slides out from the right
     */
    private boolean hudSettingsPanelOpen = false;
    private Animation hudSettingsPanelAnimation;
    private List<SettingButton<?>> hudEditorSettingButtons = new ArrayList<>();
    private static final float SETTINGS_PANEL_WIDTH = 140f;
    private static final float SETTINGS_BUTTON_SIZE = 10f;
    private static final float SETTINGS_BUTTON_MARGIN = 4f;
    private static final float SETTING_SPACING = 1.0f;
    private static final float SETTINGS_LEFT_INDENT = 4.0f;
    private static final float SETTING_BOTTOM_PADDING = 3.0f;
    private float hudSettingsPanelHeight = 0;
    private float hudSettingsScrollAmount = 0f;
    private float hudSettingsMaxScrollOffset = 0f;
    private boolean hudSettingsNeedsScrollbar = false;
    private boolean draggingHudSettingsScrollbar = false;
    private float hudSettingsScrollDragStartY = 0;
    private float hudSettingsScrollDragStartOffset = 0;

    public ElementCategory(String name, Vec2d position) {
        super(position, new Vec2d(CATEGORY_WIDTH, 15));
        this.name = name;
        this.drag = new Draggable();
        this.hudSettingsPanelAnimation = new Animation(300, false, Easing.CUBIC_OUT);

        initializeButtons();
        initializeHUDSettingsPanel();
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
                    new Vec2d((float) getSize().x, ElementButton.getHeight()),
                    new Vec2d(0, 0),
                    element));
        }
    }

    /**
     * Initialize the slide-out HUD settings panel
     */
    private void initializeHUDSettingsPanel() {
        hudEditorSettingButtons.clear();
        dev.px.leapfrog.UI.Hud.API.HUDEditorSettings hudSettings = Leapfrog.ELEMENT.getHudEditorSettings();

        for (Setting<?> s : hudSettings.getSettings()) {
            SettingButton<?> button = createHudSettingButton(s);

            if (button != null) {
                hudEditorSettingButtons.add(button);
            }
        }

        updateHudSettingsHeight();
        updateHudSettingsScrollInfo();
    }

    /**
     * Creates setting buttons for HUD editor settings
     */
    private SettingButton<?> createHudSettingButton(Setting<?> setting) {
        Vec2d buttonPosition = new Vec2d(SETTINGS_LEFT_INDENT, 0);
        Vec2d buttonSize = new Vec2d(SETTINGS_PANEL_WIDTH - SETTINGS_LEFT_INDENT - SETTING_BOTTOM_PADDING, DropdownSettingButton.SETTING_HEIGHT);

        if (setting instanceof BooleanSetting) {
            return new DropdownBooleanButton(buttonPosition, buttonSize, (BooleanSetting) setting);
        } else if (setting instanceof NumberSetting) {
            return new DropdownSliderButton(buttonPosition, buttonSize, (NumberSetting) setting);
        } else if (setting instanceof ModeSetting) {
            return new DropdownModeButton(buttonPosition, buttonSize, (ModeSetting) setting);
        } else if (setting instanceof ColorSetting) {
            return new DropdownColorButton(buttonPosition, buttonSize, (ColorSetting) setting);
        }

        return null;
    }

    /**
     * Update the total height calculation for HUD settings
     */
    private void updateHudSettingsHeight() {
        float height = 0;
        for (SettingButton<?> setting : hudEditorSettingButtons) {
            if (isSettingVisible(setting.setting)) {
                height += setting.getSize().y + SETTING_SPACING;

                if (setting instanceof DropdownSettingButton) {
                    DropdownSettingButton<?> dropdownSetting = (DropdownSettingButton<?>) setting;
                    if (dropdownSetting.isExpanded()) {
                        height += dropdownSetting.getExpandedHeight();
                    }
                }
            }
        }

        if (!hudEditorSettingButtons.isEmpty()) {
            height += SETTING_BOTTOM_PADDING;
        }

        hudSettingsPanelHeight = height + 25; /* header space */
    }

    /**
     * Update positions of HUD setting buttons based on their heights and expanded states
     */
    private void updateHudSettingsButtonPositions() {
        hudSettingsScrollAmount = MathUtil.clamp(hudSettingsScrollAmount, 0, hudSettingsMaxScrollOffset);

        float panelX = (float) getPosition().x + (float) getSize().x + 5;
        float panelY = (float) getPosition().y + 25;
        float currentY = panelY - hudSettingsScrollAmount;

        for (SettingButton<?> button : hudEditorSettingButtons) {
            if (isSettingVisible(button.setting)) {
                button.setPosition(new Vec2d(panelX + SETTINGS_LEFT_INDENT, currentY));

                float settingHeight = (float) button.getSize().y + SETTING_SPACING;
                currentY += settingHeight;

                if (button instanceof DropdownSettingButton) {
                    DropdownSettingButton<?> dropdownSetting = (DropdownSettingButton<?>) button;
                    if (dropdownSetting.isExpanded()) {
                        float expandedHeight = dropdownSetting.getExpandedHeight();
                        currentY += expandedHeight;
                    }
                }
            }
        }
    }

    private void updateTotalHeight() {
        float totalContentHeight = calculateTotalContentHeight();
        float visibleHeight = Math.min(totalContentHeight, maxVisibleHeight);

        this.totalHeight = headerHeight + (int) visibleHeight;

        maxScrollOffset = Math.max(0, totalContentHeight - visibleHeight);
        needsScrollbar = totalContentHeight > visibleHeight;
    }

    /**
     * Update scroll information for HUD settings panel
     */
    private void updateHudSettingsScrollInfo() {
        float visibleHeight = Math.min(hudSettingsPanelHeight, totalHeight - 25);
        hudSettingsMaxScrollOffset = Math.max(0, hudSettingsPanelHeight - visibleHeight);
        hudSettingsNeedsScrollbar = hudSettingsPanelHeight > visibleHeight;
    }

    /**
     * Check if a setting should be visible
     */
    private boolean isSettingVisible(Setting<?> setting) {
        return setting.getHideIf() == null || !setting.getHideIf().getAsBoolean();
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

        updateHudSettingsButtonPositions();
    }

    public boolean isMouseOver(double mouseX, double mouseY) {
        boolean categoryHover = RenderUtil.isMouseOver(getPosition().x, getPosition().y, (float) getSize().x, totalHeight, mouseX, mouseY);

        if (hudSettingsPanelOpen) {
            float panelAnimProgress = (float) hudSettingsPanelAnimation.getAnimationFactor();
            if (panelAnimProgress > 0.01f) {
                float panelX = (float) getPosition().x + (float) getSize().x + 5;
                float panelY = (float) getPosition().y;
                float panelWidth = SETTINGS_PANEL_WIDTH * panelAnimProgress;
                float panelHeight = totalHeight;

                boolean panelHover = RenderUtil.isMouseOver(panelX, panelY, panelWidth, panelHeight, mouseX, mouseY);
                return categoryHover || panelHover;
            }
        }

        return categoryHover;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        render(context, mouseX, mouseY, delta, NanoVGRenderer.getContext());
    }

    public void render(DrawContext context, int mouseX, int mouseY, float delta, long vg) {
        this.drag.updateDragging(getPosition(), mouseX, mouseY);
        hudSettingsPanelAnimation.setState(hudSettingsPanelOpen);
        updateButtonPositions();
        updateHudSettingsHeight();
        updateHudSettingsScrollInfo();

        float x = (float) getPosition().x;
        float y = (float) getPosition().y;
        float width = (float) (float) getSize().x;

        float totalContentHeight = calculateTotalContentHeight();
        float visibleHeight = Math.min(totalContentHeight, maxVisibleHeight);
        float totalRenderHeight = headerHeight + visibleHeight;

        hoveredButtonIndex = -1;

        /**
         * Update hovered state based on mouse position
         */
        for (int i = 0; i < elementButtons.size(); i++) {
            ElementButton button = elementButtons.get(i);
            float buttonTop = (float) button.getPosition().y;
            float buttonHeight = ElementButton.getHeight();

            if (buttonTop >= y + headerHeight &&
                    buttonTop < y + totalRenderHeight &&
                    mouseY >= buttonTop && mouseY < buttonTop + buttonHeight &&
                    mouseX >= x && mouseX <= x + width) {
                hoveredButtonIndex = i;
                break;
            }
        }

        /**
         * Set hovered state for visual feedback
         */
        this.hovered = isMouseOver(mouseX, mouseY);

        renderExpandedBackground(vg, x, y, width, totalRenderHeight);
        renderOutline(vg, x, y, width, totalRenderHeight);

        if (hovered) {
            renderGlow(vg, x, y, width, headerHeight);
        }

        renderHeaderText(vg, name);
        renderSettingsButton(vg, x, y, width, mouseX, mouseY);

        NanoVGRenderer.save(vg);
        NanoVGRenderer.scissor(vg, x, y + headerHeight, width, visibleHeight);

        for (ElementButton button : elementButtons) {
            float buttonY = (float) button.getPosition().y;
            float buttonHeight = button.getTotalHeight();

            if (buttonY + buttonHeight >= y + headerHeight && buttonY < y + headerHeight + visibleHeight) {
                button.setHovered(elementButtons.indexOf(button) == hoveredButtonIndex);
                button.render(context, mouseX, mouseY, delta, vg);
            }
        }

        NanoVGRenderer.resetScissor(vg);
        NanoVGRenderer.restore(vg);

        if (needsScrollbar) {
            renderScrollbar(vg, x, y + headerHeight, width, visibleHeight);
        }

        /**
         * Render HUD settings slide-out panel
         */
        float panelAnimProgress = (float) hudSettingsPanelAnimation.getAnimationFactor();
        if (panelAnimProgress > 0.01f) {
            renderHudSettingsPanel(vg, context, mouseX, mouseY, delta, panelAnimProgress);
        }

        updateTotalHeight();
    }

    /**
     * Renders the settings button next to the header text
     */
    private void renderSettingsButton(long vg, float x, float y, float width, int mouseX, int mouseY) {
        float buttonX = x + width - SETTINGS_BUTTON_SIZE - SETTINGS_BUTTON_MARGIN;
        float buttonY = y + (headerHeight - SETTINGS_BUTTON_SIZE) / 2;

        boolean buttonHovered = mouseX >= buttonX && mouseX <= buttonX + SETTINGS_BUTTON_SIZE &&
                mouseY >= buttonY && mouseY <= buttonY + SETTINGS_BUTTON_SIZE;

        /**
         * Button background
         */
        NanoVGRenderer.beginPath(vg);
        NanoVGRenderer.roundedRect(vg, buttonX, buttonY, SETTINGS_BUTTON_SIZE, SETTINGS_BUTTON_SIZE, 2f);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor buttonColor = NVGColor.calloc(stack);

            if (hudSettingsPanelOpen) {
                buttonColor.r(0.4f);
                buttonColor.g(0.4f);
                buttonColor.b(0.6f);
                buttonColor.a(0.8f);
            } else if (buttonHovered) {
                buttonColor.r(0.3f);
                buttonColor.g(0.3f);
                buttonColor.b(0.3f);
                buttonColor.a(0.7f);
            } else {
                buttonColor.r(0.2f);
                buttonColor.g(0.2f);
                buttonColor.b(0.2f);
                buttonColor.a(0.6f);
            }

            NanoVG.nvgFillColor(vg, buttonColor);
        }

        NanoVGRenderer.fill(vg);

        /**
         * Settings icon (three horizontal lines)
         */
        float iconSize = 6f;
        float iconX = buttonX + (SETTINGS_BUTTON_SIZE - iconSize) / 2;
        float iconY = buttonY + (SETTINGS_BUTTON_SIZE - iconSize) / 2;

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor iconColor = NVGColor.calloc(stack);
            iconColor.r(0.9f);
            iconColor.g(0.9f);
            iconColor.b(0.9f);
            iconColor.a(0.9f);

            NanoVG.nvgStrokeWidth(vg, 1.0f);
            NanoVG.nvgStrokeColor(vg, iconColor);
        }

        for (int i = 0; i < 3; i++) {
            float lineY = iconY + i * 2;
            NanoVGRenderer.beginPath(vg);
            NanoVG.nvgMoveTo(vg, iconX, lineY);
            NanoVG.nvgLineTo(vg, iconX + iconSize, lineY);
            NanoVGRenderer.stroke(vg);
        }
    }

    /**
     * Renders the slide-out HUD settings panel
     */
    /**
     * Renders the slide-out HUD settings panel
     */
    private void renderHudSettingsPanel(long vg, DrawContext context, int mouseX, int mouseY, float delta, float animProgress) {
        float panelX = (float) getPosition().x + (float) getSize().x + 5;
        float panelY = (float) getPosition().y;
        float panelWidth = SETTINGS_PANEL_WIDTH * animProgress;
        float panelHeight = totalHeight;

        /**
         * Panel background
         */
        NanoVGRenderer.beginPath(vg);
        NanoVGRenderer.roundedRect(vg, panelX, panelY, panelWidth, panelHeight, CORNER_RADIUS);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor panelBg = NVGColor.calloc(stack);
            panelBg.r(0.15f);
            panelBg.g(0.15f);
            panelBg.b(0.2f);
            panelBg.a(0.95f);

            NanoVG.nvgFillColor(vg, panelBg);
        }

        NanoVGRenderer.fill(vg);

        /**
         * Panel border
         */
        NanoVGRenderer.beginPath(vg);
        NanoVGRenderer.roundedRect(vg, panelX, panelY, panelWidth, panelHeight, CORNER_RADIUS);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor borderColor = ColorUtil.getNVGColor(ColorUtil.getClientColor(280, 180), stack);
            NanoVG.nvgStrokeWidth(vg, 1.0f);
            NanoVG.nvgStrokeColor(vg, borderColor);
        }

        NanoVGRenderer.stroke(vg);

        /**
         * Panel header
         */
        if (animProgress > 0.7f) {
            NanoVGRenderer.fontFace(vg, "regular_bold");
            NanoVGRenderer.fontSize(vg, 10f);
            NanoVGRenderer.textAlign(vg, NanoVG.NVG_ALIGN_CENTER | NanoVG.NVG_ALIGN_MIDDLE);

            try (MemoryStack stack = MemoryStack.stackPush()) {
                NVGColor headerColor = NVGColor.calloc(stack);
                headerColor.r(0.8f);
                headerColor.g(0.8f);
                headerColor.b(1.0f);
                headerColor.a(0.9f);

                NanoVG.nvgFillColor(vg, headerColor);
            }

            NanoVG.nvgText(vg, panelX + panelWidth / 2, panelY + 12, "Global HUD Settings");
        }

        /**
         * Settings content area with proper scissor bounds
         */
        if (animProgress > 0.3f) {
            float contentY = panelY + 25;
            float contentHeight = panelHeight - 30;

            NanoVGRenderer.save(vg);

            /**
             * Apply scissor that strictly clips to the panel bounds
             * This ensures no content can render outside the panel area
             */
            NanoVGRenderer.scissor(vg, panelX, contentY, panelWidth, contentHeight);

            /**
             * Render all settings with proper bounds checking
             */
            for (SettingButton<?> button : hudEditorSettingButtons) {
                if (isSettingVisible(button.setting)) {
                    float buttonY = (float) button.getPosition().y;
                    float buttonHeight = (float) button.getSize().y;

                    /**
                     * Check if button is within visible content area
                     */
                    if (buttonY + buttonHeight >= contentY && buttonY <= contentY + contentHeight) {
                        if (button instanceof DropdownSettingButton) {
                            DropdownSettingButton<?> dropdownButton = (DropdownSettingButton<?>) button;

                            /**
                             * For expanded mode buttons, we need to ensure the dropdown
                             * content is rendered but properly clipped
                             */
                            if (dropdownButton.isExpanded() && dropdownButton instanceof DropdownModeButton) {
                                DropdownModeButton modeButton = (DropdownModeButton) dropdownButton;
                                float expandedHeight = modeButton.getExpandedHeight();
                                float expandedEndY = buttonY + buttonHeight + expandedHeight;

                                /**
                                 * Only render if any part of the expanded content is visible
                                 */
                                if (buttonY <= contentY + contentHeight && expandedEndY >= contentY) {
                                    modeButton.render(context, mouseX, mouseY, delta, vg);
                                }
                            } else {
                                /**
                                 * Standard rendering for non-expanded or other setting types
                                 */
                                dropdownButton.render(context, mouseX, mouseY, delta, vg);
                            }
                        }
                    }
                }
            }

            NanoVGRenderer.resetScissor(vg);
            NanoVGRenderer.restore(vg);

            /**
             * HUD settings panel scrollbar
             */
            if (hudSettingsNeedsScrollbar && animProgress > 0.8f) {
                renderHudSettingsScrollbar(vg, panelX, contentY, panelWidth, contentHeight);
            }
        }
    }

    /**
     * Renders scrollbar for HUD settings panel
     */
    private void renderHudSettingsScrollbar(long vg, float x, float y, float width, float visibleHeight) {
        if (hudSettingsMaxScrollOffset <= 0) return;

        float scrollbarHeight = (visibleHeight / hudSettingsPanelHeight) * visibleHeight;
        scrollbarHeight = Math.max(15, scrollbarHeight);

        float scrollRatio = hudSettingsScrollAmount / hudSettingsMaxScrollOffset;
        float scrollableSpace = visibleHeight - scrollbarHeight;
        float scrollbarY = y + (scrollRatio * scrollableSpace);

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

            if (draggingHudSettingsScrollbar) {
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

        float centerX = (float) getPosition().x + (float) (float) getSize().x / 2 - SETTINGS_BUTTON_SIZE / 2;
        float centerY = (float) getPosition().y + headerHeight / 2;
        NanoVG.nvgText(vg, centerX, centerY, text);
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        /**
         * Check settings button click first
         */
        float settingsButtonX = (float) getPosition().x + (float) getSize().x - SETTINGS_BUTTON_SIZE - SETTINGS_BUTTON_MARGIN;
        float settingsButtonY = (float) getPosition().y + (headerHeight - SETTINGS_BUTTON_SIZE) / 2;

        if (mouseX >= settingsButtonX && mouseX <= settingsButtonX + SETTINGS_BUTTON_SIZE &&
                mouseY >= settingsButtonY && mouseY <= settingsButtonY + SETTINGS_BUTTON_SIZE && button == 0) {
            hudSettingsPanelOpen = !hudSettingsPanelOpen;
            return;
        }

        /**
         * Handle HUD settings panel clicks
         */
        float panelAnimProgress = (float) hudSettingsPanelAnimation.getAnimationFactor();
        if (hudSettingsPanelOpen && panelAnimProgress > 0.3f) {
            float panelX = (float) getPosition().x + (float) (float) getSize().x + 5;
            float panelY = (float) getPosition().y;
            float panelWidth = SETTINGS_PANEL_WIDTH * panelAnimProgress;
            float panelHeight = totalHeight;

            if (mouseX >= panelX && mouseX <= panelX + panelWidth &&
                    mouseY >= panelY && mouseY <= panelY + panelHeight) {

                /**
                 * Handle HUD settings scrollbar
                 */
                if (hudSettingsNeedsScrollbar) {
                    float contentY = panelY + 25;
                    float contentHeight = panelHeight - 30;

                    float scrollbarHeight = (contentHeight / hudSettingsPanelHeight) * contentHeight;
                    scrollbarHeight = Math.max(15, scrollbarHeight);

                    float scrollRatio = hudSettingsScrollAmount / hudSettingsMaxScrollOffset;
                    float scrollableSpace = contentHeight - scrollbarHeight;
                    float scrollbarY = contentY + (scrollRatio * scrollableSpace);

                    if (mouseX >= panelX + panelWidth - SCROLLBAR_WIDTH - SCROLLBAR_PADDING &&
                            mouseX <= panelX + panelWidth - SCROLLBAR_PADDING) {

                        if (mouseY >= scrollbarY && mouseY <= scrollbarY + scrollbarHeight) {
                            draggingHudSettingsScrollbar = true;
                            hudSettingsScrollDragStartY = (float) mouseY;
                            hudSettingsScrollDragStartOffset = hudSettingsScrollAmount;
                            return;
                        }
                    }
                }

                /**
                 * Handle HUD settings button clicks with proper expanded handling
                 */
                for (SettingButton<?> settingButton : hudEditorSettingButtons) {
                    if (isSettingVisible(settingButton.setting) && settingButton instanceof DropdownSettingButton) {
                        DropdownSettingButton<?> dropdownSetting = (DropdownSettingButton<?>) settingButton;

                        /**
                         * Check expanded dropdown areas first (like mode dropdowns)
                         */
                        if (dropdownSetting.isExpanded() && dropdownSetting instanceof DropdownModeButton) {
                            DropdownModeButton modeButton = (DropdownModeButton) dropdownSetting;

                            float modeExpandedHeight = modeButton.getExpandedHeight();
                            float modeX = (float) modeButton.getPosition().x;
                            float modeY = (float) modeButton.getPosition().y + DropdownSettingButton.SETTING_HEIGHT;
                            float modeWidth = (float) modeButton.getSize().x;

                            if (mouseY >= modeY && mouseY <= modeY + modeExpandedHeight &&
                                    mouseX >= modeX && mouseX <= modeX + modeWidth) {
                                modeButton.mouseClicked(mouseX, mouseY, button);
                                updateHudSettingsHeight();
                                return;
                            }
                        }
                        else if (dropdownSetting.isExpanded() && dropdownSetting instanceof DropdownColorButton) {
                            DropdownColorButton colorButton = (DropdownColorButton) dropdownSetting;

                            float colorExpandedHeight = colorButton.getExpandedHeight();
                            float colorX = (float) colorButton.getPosition().x;
                            float colorY = (float) colorButton.getPosition().y + DropdownSettingButton.SETTING_HEIGHT;
                            float colorWidth = (float) colorButton.getSize().x;

                            if (mouseY >= colorY && mouseY <= colorY + colorExpandedHeight &&
                                    mouseX >= colorX && mouseX <= colorX + colorWidth) {
                                colorButton.mouseClicked(mouseX, mouseY, button);
                                updateHudSettingsHeight();
                                return;
                            }
                        }
                    }
                }

                /**
                 * Then check normal setting button areas
                 */
                for (SettingButton<?> settingButton : hudEditorSettingButtons) {
                    if (isSettingVisible(settingButton.setting)) {
                        if (RenderUtil.isMouseOver(
                                settingButton.getPosition().x,
                                settingButton.getPosition().y,
                                settingButton.getSize().x,
                                settingButton.getSize().y,
                                mouseX, mouseY)) {

                            settingButton.mouseClicked(mouseX, mouseY, button);
                            updateHudSettingsHeight();
                            return;
                        }
                    }
                }
                return;
            }
        }

        /**
         * Handle header dragging
         */
        if (RenderUtil.isMouseOver(getPosition().x, getPosition().y, (float) getSize().x, headerHeight, mouseX, mouseY)) {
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
        if (needsScrollbar) {
            float x = (float) getPosition().x;
            float y = (float) getPosition().y + headerHeight;
            float width = (float) (float) getSize().x;
            float visibleHeight = Math.min(calculateTotalContentHeight(), maxVisibleHeight);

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
         * FIXED: Direct hit testing for each element button with proper coordinate handling
         */
        float categoryX = (float) getPosition().x;
        float categoryWidth = (float) getSize().x;
        float contentStartY = (float) getPosition().y + headerHeight;
        float visibleHeight = Math.min(calculateTotalContentHeight(), maxVisibleHeight);
        float contentEndY = contentStartY + visibleHeight;

        for (ElementButton elementButton : elementButtons) {
            float elementButtonY = (float) elementButton.getPosition().y;
            float elementButtonHeight = ElementButton.getHeight();
            float totalElementHeight = elementButton.getTotalHeight();

            /**
             * Check if mouse is within the category bounds and element button is visible
             */
            if (mouseX >= categoryX && mouseX <= categoryX + categoryWidth &&
                    mouseY >= contentStartY && mouseY <= contentEndY &&
                    elementButtonY + elementButtonHeight >= contentStartY &&
                    elementButtonY < contentEndY) {

                /**
                 * Check if mouse is over this button's main clickable area (the top part)
                 */
                if (mouseY >= elementButtonY && mouseY <= elementButtonY + elementButtonHeight) {
                    elementButton.mouseClicked(mouseX, mouseY, button);
                    return;
                }

                /**
                 * Check if mouse is over expanded settings area
                 */
                if (elementButton.isExpanded() &&
                        mouseY > elementButtonY + elementButtonHeight &&
                        mouseY <= elementButtonY + totalElementHeight) {
                    elementButton.mouseClicked(mouseX, mouseY, button);
                    return;
                }
            }
        }
    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {
        this.drag.dragging = false;
        this.draggingScrollbar = false;
        this.draggingHudSettingsScrollbar = false;

        /**
         * Handle HUD settings releases
         */
        for (SettingButton<?> settingButton : hudEditorSettingButtons) {
            if (isSettingVisible(settingButton.setting)) {
                settingButton.mouseReleased(mouseX, mouseY, button);
                updateHudSettingsHeight();
            }
        }

        /**
         * FIXED: Direct hit testing for each element button on mouse release with proper bounds
         */
        float categoryX = (float) getPosition().x;
        float categoryWidth = (float) getSize().x;
        float contentStartY = (float) getPosition().y + headerHeight;
        float visibleHeight = Math.min(calculateTotalContentHeight(), maxVisibleHeight);
        float contentEndY = contentStartY + visibleHeight;

        for (ElementButton elementButton : elementButtons) {
            float elementButtonY = (float) elementButton.getPosition().y;
            float elementButtonHeight = ElementButton.getHeight();
            float totalElementHeight = elementButton.getTotalHeight();

            /**
             * Check if mouse is within category bounds and element is visible
             */
            if (mouseX >= categoryX && mouseX <= categoryX + categoryWidth &&
                    mouseY >= contentStartY && mouseY <= contentEndY &&
                    elementButtonY + elementButtonHeight >= contentStartY &&
                    elementButtonY < contentEndY) {

                /**
                 * Check if mouse is over this button's main clickable area
                 */
                if (mouseY >= elementButtonY && mouseY <= elementButtonY + elementButtonHeight) {
                    elementButton.mouseReleased(mouseX, mouseY, button);
                    return;
                }

                /**
                 * Check if mouse is over expanded settings area
                 */
                if (elementButton.isExpanded() &&
                        mouseY > elementButtonY + elementButtonHeight &&
                        mouseY <= elementButtonY + totalElementHeight) {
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
        /**
         * Handle HUD settings typing
         */
        for (SettingButton<?> button : hudEditorSettingButtons) {
            if (isSettingVisible(button.setting) && button instanceof DropdownSettingButton) {
                ((DropdownSettingButton<?>) button).onTyped(chr, modifiers);
            }
        }

        if (hoveredButtonIndex >= 0 && hoveredButtonIndex < elementButtons.size()) {
            elementButtons.get(hoveredButtonIndex).onCharTyped(chr, modifiers);
        }
    }

    /**
     * Handles key press events
     */
    public void onKeyPressed(int keyCode, int scanCode, int modifiers) {
        /**
         * Handle HUD settings key presses
         */
        for (SettingButton<?> button : hudEditorSettingButtons) {
            if (isSettingVisible(button.setting)) {
                button.onPress(keyCode, scanCode, modifiers);
            }
        }

        if (hoveredButtonIndex >= 0 && hoveredButtonIndex < elementButtons.size()) {
            elementButtons.get(hoveredButtonIndex).onPress(keyCode, scanCode, modifiers);
        }
    }

    @Override
    public void onScroll(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        /**
         * Handle HUD settings panel scrolling
         */
        float panelAnimProgress = (float) hudSettingsPanelAnimation.getAnimationFactor();
        if (hudSettingsPanelOpen && panelAnimProgress > 0.3f) {
            float panelX = (float) getPosition().x + (float) getSize().x + 5;
            float panelY = (float) getPosition().y;
            float panelWidth = SETTINGS_PANEL_WIDTH * panelAnimProgress;
            float panelHeight = totalHeight;

            if (mouseX >= panelX && mouseX <= panelX + panelWidth &&
                    mouseY >= panelY && mouseY <= panelY + panelHeight) {

                if (hudSettingsNeedsScrollbar) {
                    float scrollSpeed = 15.0f;
                    hudSettingsScrollAmount -= verticalAmount * scrollSpeed;
                    hudSettingsScrollAmount = MathUtil.clamp(hudSettingsScrollAmount, 0, hudSettingsMaxScrollOffset);
                    updateHudSettingsButtonPositions();
                }
                return;
            }
        }

        if (needsScrollbar) {
            float x = (float) getPosition().x;
            float y = (float) getPosition().y;
            float width = (float) (float) getSize().x;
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
        /**
         * Handle HUD settings dragging
         */
        for (SettingButton<?> settingButton : hudEditorSettingButtons) {
            if (isSettingVisible(settingButton.setting)) {
                if (settingButton instanceof DropdownColorButton) {
                    DropdownColorButton colorButton = (DropdownColorButton) settingButton;
                    if (colorButton.isDragging()) {
                        colorButton.mouseMoved(mouseX, mouseY);
                        updateHudSettingsHeight();
                    }
                }
            }
        }

        if (hoveredButtonIndex >= 0 && hoveredButtonIndex < elementButtons.size()) {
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
            float totalContentHeight = calculateTotalContentHeight();
            float scrollbarHeight = (visibleHeight / totalContentHeight) * visibleHeight;
            scrollbarHeight = Math.max(20, scrollbarHeight);

            float scrollableHeight = visibleHeight - scrollbarHeight;
            float scrollDelta = dragDelta / scrollableHeight * maxScrollOffset;

            elementScrollAmount = MathUtil.clamp(scrollDragStartOffset + scrollDelta, 0, maxScrollOffset);
            updateButtonPositions();
        }

        if (draggingHudSettingsScrollbar && hudSettingsMaxScrollOffset > 0) {
            float dragDelta = (float) mouseY - hudSettingsScrollDragStartY;

            float contentHeight = totalHeight - 30;
            float scrollbarHeight = (contentHeight / hudSettingsPanelHeight) * contentHeight;
            scrollbarHeight = Math.max(15, scrollbarHeight);

            float scrollableHeight = contentHeight - scrollbarHeight;
            float scrollDelta = dragDelta / scrollableHeight * hudSettingsMaxScrollOffset;

            hudSettingsScrollAmount = MathUtil.clamp(hudSettingsScrollDragStartOffset + scrollDelta, 0, hudSettingsMaxScrollOffset);
            updateHudSettingsButtonPositions();
        }

        /**
         * Handle HUD settings mouse movement
         */
        for (SettingButton<?> settingButton : hudEditorSettingButtons) {
            if (isSettingVisible(settingButton.setting)) {
                if (settingButton instanceof DropdownColorButton) {
                    DropdownColorButton colorButton = (DropdownColorButton) settingButton;
                    if (colorButton.isDragging()) {
                        colorButton.mouseMoved(mouseX, mouseY);
                        updateHudSettingsHeight();
                    }
                }
                else if (settingButton instanceof DropdownModeButton) {
                    DropdownModeButton modeButton = (DropdownModeButton) settingButton;
                    if (modeButton.isExpanded()) {
                        modeButton.onScroll(mouseX, mouseY, 0, 0);
                        updateHudSettingsHeight();
                    }
                }
            }
        }

        if (hoveredButtonIndex >= 0 && hoveredButtonIndex < elementButtons.size()) {
            elementButtons.get(hoveredButtonIndex).mouseMoved(mouseX, mouseY);
        }
    }

    @Override
    public void setPosition(Vec2d position) {
        super.setPosition(position);
        updateButtonPositions();
    }

    public boolean isExpanded() {
        return true;
    }

    public int getWidth() {
        return (int) (float) getSize().x;
    }

    public int getHeight() {
        return totalHeight;
    }

    public float getScaleDelay() {
        return scaleStartDelay;
    }
}