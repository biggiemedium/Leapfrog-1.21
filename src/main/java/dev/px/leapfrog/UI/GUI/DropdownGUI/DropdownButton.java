package dev.px.leapfrog.UI.GUI.DropdownGUI;

import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Setting.Impl.*;
import dev.px.leapfrog.Setting.Setting;
import dev.px.leapfrog.UI.Containers.AbstractComponent;
import dev.px.leapfrog.UI.GUI.CSGOGUI.Components.Setting.SettingButton;
import dev.px.leapfrog.UI.GUI.DropdownGUI.Settings.*;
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
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.system.MemoryStack;

import java.util.ArrayList;
import java.util.List;

/**
 * Button in dropdown GUI that represents a module
 */
public class DropdownButton extends AbstractComponent implements IComponent, IScroll {

    private Module module;
    private boolean hovered;
    private boolean isLastButton;
    private boolean expanded;
    private Animation expandAnimation;

    private static final int BUTTON_HEIGHT = 14;
    private static final float HORIZONTAL_PADDING = 8.0f;
    private static final float TEXT_SIZE = 12.0f;
    private static final float TEXT_RIGHT_MARGIN = 6.0f;
    private static final float CORNER_RADIUS = 4.0f;
    private static final float SETTING_SPACING = 1.0f;
    private static final float SETTINGS_LEFT_INDENT = 4.0f;
    private static final float SETTING_BOTTOM_PADDING = 3.0f;
    private static final float SCROLLBAR_WIDTH = 3.0f;
    private static final float SCROLLBAR_PADDING = 2.0f;
    private static final float MAX_VISIBLE_HEIGHT = 200.0f;

    private List<SettingButton<?>> settingButtons = new ArrayList<>();
    private float totalSettingsHeight = 0;
    private double settingsScrollOffset = 0;
    private double maxScrollOffset = 0;
    private float visibleSettingsAreaHeight = 0;

    private boolean draggingScrollbar = false;
    private float scrollDragStartY = 0;
    private double scrollDragStartOffset = 0;

    private boolean hasSliderSettings = false;

    public DropdownButton(Vec2d size, Vec2d position, Module module) {
        super(position, size);
        this.module = module;
        this.isLastButton = false;
        this.expanded = false;
        this.expandAnimation = new Animation(200, false, Easing.CUBIC_OUT);

        initSettings();
    }

    /**
     * Initialize settings for this module
     */
    private void initSettings() {
        settingButtons.clear();
        float currentY = BUTTON_HEIGHT + SETTING_SPACING;

        for (Setting<?> s : this.module.getAllSettings()) {
            SettingButton<?> button = null;

            if (s instanceof BooleanSetting) {
                button = new DropdownBooleanButton(
                        new Vec2d(SETTINGS_LEFT_INDENT, currentY),
                        new Vec2d(getSize().x - SETTINGS_LEFT_INDENT - SETTING_BOTTOM_PADDING, DropdownSettingButton.SETTING_HEIGHT),
                        (BooleanSetting) s
                );
            } else if (s instanceof NumberSetting) {
                button = new DropdownSliderButton(
                        new Vec2d(SETTINGS_LEFT_INDENT, currentY),
                        new Vec2d(getSize().x - SETTINGS_LEFT_INDENT - SETTING_BOTTOM_PADDING, DropdownSettingButton.SETTING_HEIGHT),
                        (NumberSetting) s
                );
                hasSliderSettings = true;
            } else if(s instanceof BindSetting) {
                button = new DropdownKeybindButton(
                        new Vec2d(SETTINGS_LEFT_INDENT, currentY),
                        new Vec2d(getSize().x - SETTINGS_LEFT_INDENT - SETTING_BOTTOM_PADDING, DropdownSettingButton.SETTING_HEIGHT),
                        (BindSetting) s
                );
            } else if(s instanceof BoundNumberSetting) {
                button = new DropdownBoundNumberButton(
                        new Vec2d(SETTINGS_LEFT_INDENT, currentY),
                        new Vec2d(getSize().x - SETTINGS_LEFT_INDENT - SETTING_BOTTOM_PADDING, DropdownSettingButton.SETTING_HEIGHT),
                        (BoundNumberSetting) s
                );
                hasSliderSettings = true;
            } else if(s instanceof StringSetting) {
                button = new DropdownStringButton(
                        new Vec2d(SETTINGS_LEFT_INDENT, currentY),
                        new Vec2d(getSize().x - SETTINGS_LEFT_INDENT - SETTING_BOTTOM_PADDING, DropdownSettingButton.SETTING_HEIGHT),
                        (StringSetting) s
                );
            } else if(s instanceof ColorSetting) {
                button = new DropdownColorButton(
                        new Vec2d(SETTINGS_LEFT_INDENT, currentY),
                        new Vec2d(getSize().x - SETTINGS_LEFT_INDENT - SETTING_BOTTOM_PADDING, DropdownSettingButton.SETTING_HEIGHT),
                        (ColorSetting) s
                );
            } else if(s instanceof ModeSetting) {
                button = new DropdownModeButton(
                        new Vec2d(SETTINGS_LEFT_INDENT, currentY),
                        new Vec2d(getSize().x - SETTINGS_LEFT_INDENT - SETTING_BOTTOM_PADDING, DropdownSettingButton.SETTING_HEIGHT),
                        (ModeSetting) s
                );
            } else if(s instanceof ListSetting && !(s instanceof ModeSetting)) {
                button = new DropdownListButton<>(
                        new Vec2d(SETTINGS_LEFT_INDENT, currentY),
                        new Vec2d(getSize().x - SETTINGS_LEFT_INDENT - SETTING_BOTTOM_PADDING, DropdownSettingButton.SETTING_HEIGHT),
                        (ListSetting<?>) s
                );
            }

            if (button != null) {
                settingButtons.add(button);
                currentY += button.getSize().y + SETTING_SPACING;
            }
        }

        updateSettingsHeight();
    }

    /**
     * Update the total height calculation for settings
     */
    private void updateSettingsHeight() {
        float height = 0;
        for (SettingButton<?> setting : settingButtons) {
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

        if (!settingButtons.isEmpty() && hasSliderSettings) {
            height += SETTING_BOTTOM_PADDING;
        }

        totalSettingsHeight = height;

        visibleSettingsAreaHeight = Math.min(totalSettingsHeight, MAX_VISIBLE_HEIGHT);
        maxScrollOffset = Math.max(0, totalSettingsHeight - visibleSettingsAreaHeight);
        settingsScrollOffset = MathUtil.clamp(settingsScrollOffset, 0, maxScrollOffset);
    }

    /**
     * Check if a setting should be visible
     */
    private boolean isSettingVisible(Setting<?> setting) {
        return setting.getHideIf() == null || !setting.getHideIf().getAsBoolean();
    }

    /**
     * Update positions of setting buttons
     */
    private void updateSettingPositions() {
        double currentY = BUTTON_HEIGHT + SETTING_SPACING - settingsScrollOffset;
        float baseX = (float) getPosition().x;

        for (SettingButton<?> setting : settingButtons) {
            if (isSettingVisible(setting.setting)) {
                setting.setPosition(new Vec2d(
                        baseX + SETTINGS_LEFT_INDENT,
                        getPosition().y + currentY
                ));

                double settingHeight = setting.getSize().y + SETTING_SPACING;
                currentY += settingHeight;

                if (setting instanceof DropdownSettingButton) {
                    DropdownSettingButton<?> dropdownSetting = (DropdownSettingButton<?>) setting;
                    if (dropdownSetting.isExpanded()) {
                        float expandedHeight = dropdownSetting.getExpandedHeight();
                        currentY += expandedHeight;
                    }
                }
            }
        }
    }

    /**
     * Set hover state
     */
    public void setHovered(boolean hovered) {
        this.hovered = hovered;
    }

    /**
     * Set last button state
     */
    public void setLastButton(boolean isLast) {
        this.isLastButton = isLast;
    }

    /**
     * Get the total height of this button including expanded settings
     */
    public float getTotalHeight() {
        if (expandAnimation.getAnimationFactor() < 0.01) {
            return BUTTON_HEIGHT;
        } else {
            float animFactor = (float)expandAnimation.getAnimationFactor();
            float visibleHeight = Math.min(totalSettingsHeight, visibleSettingsAreaHeight);
            float height = BUTTON_HEIGHT + (visibleHeight * animFactor);
            return height;
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        render(context, mouseX, mouseY, delta, NanoVGRenderer.getContext());
    }

    /**
     * Render the button with context
     */
    public void render(DrawContext context, int mouseX, int mouseY, float delta, long vg) {
        float x = (float) getPosition().x;
        float y = (float) getPosition().y;
        float width = (float) getSize().x;

        updateSettingPositions();
        boolean isToggled = module.isToggled();
        boolean hasSettings = !settingButtons.isEmpty();
        float expandProgress = (float) expandAnimation.getAnimationFactor();

        NanoVGRenderer.beginPath(vg);

        if (isLastButton && expandProgress < 0.01) {
            NanoVGRenderer.roundedRectVarying(vg, x, y, width, BUTTON_HEIGHT, 0, 0, CORNER_RADIUS, CORNER_RADIUS);
        } else {
            NanoVGRenderer.rect(vg, x, y, width, BUTTON_HEIGHT);
        }

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor fillColor = NVGColor.calloc(stack);

            if (isToggled) {
                if (hovered) {
                    fillColor.r(0.22f);
                    fillColor.g(0.34f);
                    fillColor.b(0.48f);
                    fillColor.a(1.0f);
                } else {
                    fillColor.r(0.18f);
                    fillColor.g(0.30f);
                    fillColor.b(0.42f);
                    fillColor.a(0.95f);
                }
            } else {
                if (hovered) {
                    fillColor.r(0.25f);
                    fillColor.g(0.25f);
                    fillColor.b(0.25f);
                    fillColor.a(1.0f);
                } else {
                    fillColor.r(0.18f);
                    fillColor.g(0.18f);
                    fillColor.b(0.18f);
                    fillColor.a(0.95f);
                }
            }

            NanoVG.nvgFillColor(vg, fillColor);
        }

        NanoVGRenderer.fill(vg);

        NanoVGRenderer.beginPath(vg);

        if (isLastButton && expandProgress < 0.01) {
            NanoVGRenderer.roundedRectVarying(vg, x, y, 2, BUTTON_HEIGHT, 0, 0, 0, CORNER_RADIUS);
        } else {
            NanoVGRenderer.rect(vg, x, y, 2, BUTTON_HEIGHT);
        }

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor accentColor;

            if (isToggled) {
                accentColor = ColorUtil.getNVGColor(ColorUtil.getClientColor(0, hovered ? 255 : 220), stack);
            } else {
                accentColor = ColorUtil.getNVGColor(ColorUtil.getClientColor(180, hovered ? 200 : 150), stack);
            }

            NanoVG.nvgFillColor(vg, accentColor);
        }

        NanoVGRenderer.fill(vg);

        renderText(vg, module.getName(), isToggled, width, hasSettings);

        if (expandProgress < 0.01 && !isLastButton) {
            NanoVGRenderer.beginPath(vg);
            NanoVGRenderer.rect(vg, x, y + BUTTON_HEIGHT - 1, width, 1);

            try (MemoryStack stack = MemoryStack.stackPush()) {
                NVGColor separatorColor = NVGColor.calloc(stack);
                separatorColor.r(0.25f);
                separatorColor.g(0.25f);
                separatorColor.b(0.25f);
                separatorColor.a(0.4f);

                NanoVG.nvgFillColor(vg, separatorColor);
            }

            NanoVGRenderer.fill(vg);
        }

        if (hasSettings && expandProgress > 0.01f) {
            float actualVisibleHeight = Math.min(totalSettingsHeight, visibleSettingsAreaHeight);
            float expandedHeight = actualVisibleHeight * expandProgress;
            expandedHeight = Math.max(0.1f, expandedHeight);

            NanoVGRenderer.beginPath(vg);
            if (isLastButton) {
                NanoVGRenderer.roundedRectVarying(vg, x, y + BUTTON_HEIGHT, width, expandedHeight, 0, 0, CORNER_RADIUS, CORNER_RADIUS);
            } else {
                NanoVGRenderer.rect(vg, x, y + BUTTON_HEIGHT, width, expandedHeight);
            }

            try (MemoryStack stack = MemoryStack.stackPush()) {
                NVGColor bgColor = NVGColor.calloc(stack);
                bgColor.r(0.15f);
                bgColor.g(0.15f);
                bgColor.b(0.15f);
                bgColor.a(0.95f);

                NanoVG.nvgFillColor(vg, bgColor);
            }

            NanoVGRenderer.fill(vg);

            NanoVG.nvgSave(vg);
            NanoVG.nvgIntersectScissor(vg, x, y + BUTTON_HEIGHT, width, expandedHeight);

            for (SettingButton<?> settingButton : settingButtons) {
                if (isSettingVisible(settingButton.setting)) {
                    float settingY = (float) settingButton.getPosition().y;
                    float settingHeight = (float) settingButton.getSize().y;

                    if (settingY + settingHeight >= y + BUTTON_HEIGHT &&
                            settingY <= y + BUTTON_HEIGHT + expandedHeight) {

                        if (settingButton instanceof DropdownSettingButton) {
                            ((DropdownSettingButton<?>) settingButton).render(context, mouseX, mouseY, delta, vg);
                        }
                    }
                }
            }

            NanoVG.nvgRestore(vg);

            if (maxScrollOffset > 0 && expandedHeight >= 10) {
                renderScrollbar(vg, x, y + BUTTON_HEIGHT, width, expandedHeight);
            }
        }
    }

    /**
     * Renders the scrollbar
     */
    private void renderScrollbar(long vg, float x, float y, float width, float height) {
        float actualVisibleHeight = Math.min(height, visibleSettingsAreaHeight);
        float scrollbarRatio = actualVisibleHeight / Math.max(1, totalSettingsHeight);
        float scrollbarHeight = Math.max(20, height * scrollbarRatio);

        double scrollRatio = settingsScrollOffset / Math.max(0.1, maxScrollOffset);
        float scrollableSpace = Math.max(0.1f, height - scrollbarHeight);
        double scrollbarY = y + (scrollRatio * scrollableSpace);

        scrollbarY = MathUtil.clamp(scrollbarY, y, y + height - scrollbarHeight);

        NanoVGRenderer.beginPath(vg);
        NanoVGRenderer.roundedRect(vg, x + width - SCROLLBAR_WIDTH - SCROLLBAR_PADDING, y,
                SCROLLBAR_WIDTH, height, SCROLLBAR_WIDTH/2);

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
                (float) scrollbarY, SCROLLBAR_WIDTH, scrollbarHeight, SCROLLBAR_WIDTH / 2);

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

    /**
     * Renders the module name
     */
    private void renderText(long vg, String text, boolean isToggled, float width, boolean hasSettings) {
        NanoVGRenderer.fontFace(vg, "default");
        NanoVGRenderer.fontSize(vg, TEXT_SIZE);

        float maxTextWidth = width - HORIZONTAL_PADDING - TEXT_RIGHT_MARGIN - (hasSettings ? 10 : 0);
        String displayText = text;

        float[] bounds = NanoVGRenderer.textBounds(vg, 0, 0, text);
        float textWidth = bounds[2] - bounds[0];

        if (textWidth > maxTextWidth) {
            int charCount = text.length();
            while (charCount > 0) {
                String trimmed = text.substring(0, charCount) + "...";
                float[] trimmedBounds = NanoVGRenderer.textBounds(vg, 0, 0, trimmed);
                float trimmedWidth = trimmedBounds[2] - trimmedBounds[0];

                if (trimmedWidth <= maxTextWidth) {
                    displayText = trimmed;
                    break;
                }
                charCount--;
            }
        }

        NanoVGRenderer.textAlign(vg, NanoVG.NVG_ALIGN_LEFT | NanoVG.NVG_ALIGN_MIDDLE);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor textColor;

            if (isToggled) {
                textColor = ColorUtil.getNVGColor(ColorUtil.getClientColor(0, 255), stack);
            } else if (hovered) {
                textColor = ColorUtil.getNVGColor(ColorUtil.getClientColor(180, 230), stack);
            } else {
                textColor = NVGColor.calloc(stack);
                textColor.r(0.9f);
                textColor.g(0.9f);
                textColor.b(0.9f);
                textColor.a(1.0f);
            }

            NanoVG.nvgFillColor(vg, textColor);
        }

        float textX = (float) getPosition().x + HORIZONTAL_PADDING;
        float textY = (float) getPosition().y + BUTTON_HEIGHT/2;
        NanoVG.nvgText(vg, textX, textY, displayText);

        if (hasSettings) {
            renderExpandIndicator(vg);
        }
    }

    /**
     * Renders the expansion indicator arrow
     */
    private void renderExpandIndicator(long vg) {
        float size = 6f;
        float x = (float) (getPosition().x + getSize().x - size - 5);
        float y = (float) getPosition().y + BUTTON_HEIGHT/2;

        NanoVGRenderer.beginPath(vg);

        if (expanded) {
            NanoVG.nvgMoveTo(vg, x - size/2, y + size/4);
            NanoVG.nvgLineTo(vg, x, y - size/4);
            NanoVG.nvgLineTo(vg, x + size/2, y + size/4);
        } else {
            NanoVG.nvgMoveTo(vg, x - size/2, y - size/4);
            NanoVG.nvgLineTo(vg, x, y + size/4);
            NanoVG.nvgLineTo(vg, x + size/2, y - size/4);
        }

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor arrowColor = NVGColor.calloc(stack);
            arrowColor.r(1.0f);
            arrowColor.g(1.0f);
            arrowColor.b(1.0f);
            arrowColor.a(0.8f);

            NanoVG.nvgStrokeWidth(vg, 1.5f);
            NanoVG.nvgStrokeColor(vg, arrowColor);
            NanoVG.nvgStroke(vg);
        }
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (RenderUtil.isMouseOver(getPosition().x, getPosition().y, getSize().x, BUTTON_HEIGHT, mouseX, mouseY)) {
            if (button == 0) {
                module.toggle();
            } else if (button == 1 && !settingButtons.isEmpty()) {
                expanded = !expanded;
                expandAnimation.setState(expanded);
            }
            return;
        }

        float expandProgress = (float) expandAnimation.getAnimationFactor();

        if (expandProgress > 0.01) {
            float actualVisibleHeight = Math.min(totalSettingsHeight, visibleSettingsAreaHeight);
            float expandedHeight = actualVisibleHeight * expandProgress;
            float x = (float) getPosition().x;
            float y = (float) getPosition().y + BUTTON_HEIGHT;
            float width = (float) getSize().x;

            if (maxScrollOffset > 0) {
                float scrollbarRatio = expandedHeight / Math.max(1, totalSettingsHeight);
                float scrollbarHeight = Math.max(20, expandedHeight * scrollbarRatio);

                double scrollRatio = settingsScrollOffset / Math.max(0.1, maxScrollOffset);
                float scrollableSpace = expandedHeight - scrollbarHeight;
                double scrollbarY = y + (scrollRatio * scrollableSpace);

                if (mouseX >= x + width - SCROLLBAR_WIDTH - SCROLLBAR_PADDING &&
                        mouseX <= x + width - SCROLLBAR_PADDING) {

                    if (mouseY >= scrollbarY && mouseY <= scrollbarY + scrollbarHeight) {
                        draggingScrollbar = true;
                        scrollDragStartY = (float) mouseY;
                        scrollDragStartOffset = settingsScrollOffset;
                        return;
                    }

                    if (mouseY >= y && mouseY < scrollbarY) {
                        settingsScrollOffset = Math.max(0, settingsScrollOffset - expandedHeight * 0.8f);
                        return;
                    }

                    if (mouseY > scrollbarY + scrollbarHeight && mouseY <= y + expandedHeight) {
                        settingsScrollOffset = Math.min(maxScrollOffset,
                                settingsScrollOffset + expandedHeight * 0.8f);
                        return;
                    }
                }
            }

            for (SettingButton<?> settingButton : settingButtons) {
                if (isSettingVisible(settingButton.setting) && settingButton instanceof DropdownSettingButton) {
                    DropdownSettingButton<?> dropdownSetting = (DropdownSettingButton<?>) settingButton;

                    if (dropdownSetting.isExpanded() && dropdownSetting instanceof DropdownColorButton) {
                        DropdownColorButton colorButton = (DropdownColorButton) dropdownSetting;

                        float colorExpandedHeight = colorButton.getExpandedHeight();
                        float colorX = (float) colorButton.getPosition().x;
                        float colorY = (float) colorButton.getPosition().y + DropdownSettingButton.SETTING_HEIGHT;
                        float colorWidth = (float) colorButton.getSize().x;

                        if (mouseY >= colorY && mouseY <= colorY + colorExpandedHeight &&
                                mouseX >= colorX && mouseX <= colorX + colorWidth) {
                            colorButton.mouseClicked(mouseX, mouseY, button);
                            return;
                        }
                    }
                }
            }

            for (SettingButton<?> settingButton : settingButtons) {
                if (isSettingVisible(settingButton.setting)) {
                    if (RenderUtil.isMouseOver(
                            settingButton.getPosition().x,
                            settingButton.getPosition().y,
                            settingButton.getSize().x,
                            settingButton.getSize().y,
                            mouseX, mouseY)) {

                        settingButton.mouseClicked(mouseX, mouseY, button);
                        return;
                    }
                }
            }
        }
    }

    /**
     * Handles character typing
     */
    public void onCharTyped(char chr, int modifiers) {
        if (expandAnimation.getAnimationFactor() > 0.01) {
            for (SettingButton<?> settingButton : settingButtons) {
                if (isSettingVisible(settingButton.setting) && settingButton instanceof DropdownSettingButton) {
                    ((DropdownSettingButton<?>) settingButton).onTyped(chr, modifiers);
                }
            }
        }
    }

    /**
     * Get all setting buttons
     */
    public List<SettingButton<?>> getSettingButtons() {
        return settingButtons;
    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {
        draggingScrollbar = false;

        if (expandAnimation.getAnimationFactor() > 0.01) {
            for (SettingButton<?> settingButton : settingButtons) {
                if (isSettingVisible(settingButton.setting)) {
                    settingButton.mouseReleased(mouseX, mouseY, button);
                }
            }
        }
    }

    @Override
    public void onPress(int keyCode, int scanCode, int modifiers) {
        if (expandAnimation.getAnimationFactor() > 0.01) {
            for (SettingButton<?> settingButton : settingButtons) {
                if (isSettingVisible(settingButton.setting)) {
                    settingButton.onPress(keyCode, scanCode, modifiers);
                }
            }
        }
    }

    @Override
    public void onScroll(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (expandAnimation.getAnimationFactor() > 0.01 && maxScrollOffset > 0) {
            float x = (float) getPosition().x;
            float y = (float) getPosition().y + BUTTON_HEIGHT;
            float width = (float) getSize().x;
            float actualVisibleHeight = Math.min(totalSettingsHeight, visibleSettingsAreaHeight);
            float expandedHeight = actualVisibleHeight * (float)expandAnimation.getAnimationFactor();

            if (RenderUtil.isMouseOver(x, y, width, expandedHeight, mouseX, mouseY)) {
                float scrollSpeed = 15.0f;
                settingsScrollOffset -= verticalAmount * scrollSpeed;
                settingsScrollOffset = MathUtil.clamp(settingsScrollOffset, 0, maxScrollOffset);
                updateSettingPositions();
                return;
            }
        }

        if (expandAnimation.getAnimationFactor() > 0.01) {
            for (SettingButton<?> settingButton : settingButtons) {
                if (isSettingVisible(settingButton.setting)) {
                    float settingY = (float) settingButton.getPosition().y;
                    float buttonY = (float) getPosition().y + BUTTON_HEIGHT;
                    float expandedHeight = Math.min(totalSettingsHeight, visibleSettingsAreaHeight);
                    expandedHeight *= (float)expandAnimation.getAnimationFactor();

                    if (settingY + settingButton.getSize().y >= buttonY &&
                            settingY < buttonY + expandedHeight) {

                        if (RenderUtil.isMouseOver(
                                settingButton.getPosition().x,
                                settingButton.getPosition().y,
                                settingButton.getSize().x,
                                settingButton.getSize().y,
                                mouseX, mouseY)) {

                            settingButton.onScroll(mouseX, mouseY, horizontalAmount, verticalAmount);
                            return;
                        }
                    }
                }
            }
        }
    }

    /**
     * Handle mouse movement for drag operations
     */
    public void mouseMoved(double mouseX, double mouseY) {
        if (draggingScrollbar && maxScrollOffset > 0) {
            float dragDelta = (float) mouseY - scrollDragStartY;
            float actualVisibleHeight = Math.min(totalSettingsHeight, visibleSettingsAreaHeight);
            float expandedHeight = actualVisibleHeight * (float)expandAnimation.getAnimationFactor();

            float scrollbarRatio = expandedHeight / Math.max(1, totalSettingsHeight);
            float scrollbarHeight = Math.max(20, expandedHeight * scrollbarRatio);

            float scrollableSpace = Math.max(0.1f, expandedHeight - scrollbarHeight);
            float scrollRatio = dragDelta / scrollableSpace;
            double scrollDelta = scrollRatio * maxScrollOffset;

            settingsScrollOffset = MathUtil.clamp(scrollDragStartOffset + scrollDelta, 0, maxScrollOffset);
            updateSettingPositions();
        }

        if (expandAnimation.getAnimationFactor() > 0.01) {
            for (SettingButton<?> settingButton : settingButtons) {
                if (isSettingVisible(settingButton.setting)) {
                    if (settingButton instanceof DropdownColorButton) {
                        DropdownColorButton colorButton = (DropdownColorButton) settingButton;
                        if (colorButton.isDragging()) {
                            colorButton.mouseMoved(mouseX, mouseY);
                            return;
                        }
                    }
                }
            }
        }
    }

    /**
     * Handle mouse dragging
     */
    public void mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (draggingScrollbar && maxScrollOffset > 0) {
            mouseMoved(mouseX, mouseY);
            return;
        }

        if (expandAnimation.getAnimationFactor() > 0.01) {
            for (SettingButton<?> settingButton : settingButtons) {
                if (isSettingVisible(settingButton.setting)) {
                    if (settingButton instanceof DropdownColorButton) {
                        DropdownColorButton colorButton = (DropdownColorButton) settingButton;
                        if (colorButton.isDragging()) {
                            colorButton.mouseMoved(mouseX, mouseY);
                        }
                    }
                }
            }
        }
    }

    @Override
    public void draw(DrawContext context, double mouseX, double mouseY, float delta) {
        render(context, (int)mouseX, (int)mouseY, delta);
        mouseMoved(mouseX, mouseY);
    }

    /**
     * Get the height of the button
     */
    public static int getHeight() {
        return BUTTON_HEIGHT;
    }

    /**
     * Get the module for this button
     */
    public Module getModule() {
        return module;
    }

    /**
     * Check if settings are expanded
     */
    public boolean isExpanded() {
        return expanded;
    }

    @Override
    public void setPosition(Vec2d position) {
        super.setPosition(position);
        updateSettingPositions();
    }
}