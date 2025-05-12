package dev.px.leapfrog.UI.GUI.DropdownGUI;

import dev.px.leapfrog.Setting.Setting;
import dev.px.leapfrog.UI.Containers.AbstractComponent;
import dev.px.leapfrog.UI.GUI.CSGOGUI.Components.Setting.SettingButton;
import dev.px.leapfrog.UI.GUI.DropdownGUI.Settings.DropdownBoundNumberButton;
import dev.px.leapfrog.UI.GUI.DropdownGUI.Settings.DropdownColorButton;
import dev.px.leapfrog.UI.GUI.DropdownGUI.Settings.DropdownSettingButton;
import dev.px.leapfrog.UI.GUI.DropdownGUI.Settings.DropdownSliderButton;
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
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.system.MemoryStack;

import java.util.ArrayList;
import java.util.List;

/**
 * Button for HUD elements in dropdown GUI
 */
public class ElementButton extends AbstractComponent implements IComponent, IScroll {

    private Element element;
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

    private List<SettingButton<?>> settingButtons = new ArrayList<>();
    private float totalSettingsHeight = 0;
    private boolean hasSliderSettings = false;

    /**
     * Creates a new element button
     */
    public ElementButton(Vec2d size, Vec2d position, Element element) {
        super(position, size);
        this.element = element;
        this.isLastButton = false;
        this.expanded = false;
        this.expandAnimation = new Animation(200, false, Easing.CUBIC_OUT);

        initSettings();
    }

    /**
     * Initialize settings for this element
     */
    private void initSettings() {
        settingButtons.clear();
        float currentY = BUTTON_HEIGHT + SETTING_SPACING;

        // Add settings from element's setting holder
        for (Setting<?> s : this.element.getAllSettings()) {
            SettingButton<?> button = DropdownButtonFactory.createSettingButton(
                    s,
                    new Vec2d(SETTINGS_LEFT_INDENT, currentY),
                    new Vec2d(getSize().x - SETTINGS_LEFT_INDENT - SETTING_BOTTOM_PADDING, DropdownSettingButton.SETTING_HEIGHT)
            );

            if (button != null) {
                settingButtons.add(button);
                currentY += button.getSize().y + SETTING_SPACING;

                if (button instanceof DropdownSliderButton || button instanceof DropdownBoundNumberButton) {
                    hasSliderSettings = true;
                }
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
        double currentY = BUTTON_HEIGHT + SETTING_SPACING;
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
            float height = BUTTON_HEIGHT + (totalSettingsHeight * animFactor);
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
        updateSettingsHeight();

        boolean isToggled = element.isToggled();
        boolean hasSettings = !settingButtons.isEmpty();
        float expandProgress = (float) expandAnimation.getAnimationFactor();

        // Render button background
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

        // Render accent bar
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

        // Render element name
        renderText(vg, element.getName(), isToggled, width, hasSettings);

        // Render separator line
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

        // Render settings if expanded
        if (hasSettings && expandProgress > 0.01f) {
            float expandedHeight = totalSettingsHeight * expandProgress;
            expandedHeight = Math.max(0.1f, expandedHeight);

            // Render settings background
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

            // Save NanoVG state before applying scissor
            NanoVG.nvgSave(vg);

            // Calculate scissor that accounts for the full expanded content
            float scissorHeight = expandedHeight;
            for (SettingButton<?> settingButton : settingButtons) {
                if (isSettingVisible(settingButton.setting) && settingButton instanceof DropdownSettingButton) {
                    DropdownSettingButton<?> dropdownSetting = (DropdownSettingButton<?>) settingButton;
                    if (dropdownSetting.isExpanded() &&
                            (dropdownSetting instanceof DropdownColorButton)) {
                        // Use a much larger scissor area for these special settings
                        scissorHeight = Math.max(expandedHeight * 3, dropdownSetting.getExpandedHeight() * 2);
                        break;
                    }
                }
            }

            // Apply the scissor with the calculated height
            NanoVG.nvgIntersectScissor(vg, x, y + BUTTON_HEIGHT, width, scissorHeight);

            // Render settings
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

            // Restore NanoVG state
            NanoVG.nvgRestore(vg);
        }
    }

    /**
     * Renders the element name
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
                element.toggle();
            } else if (button == 1 && !settingButtons.isEmpty()) {
                expanded = !expanded;
                expandAnimation.setState(expanded);
                updateSettingsHeight();
            }
            return;
        }

        float expandProgress = (float) expandAnimation.getAnimationFactor();

        if (expanded && expandProgress > 0.01) {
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
                            updateSettingsHeight();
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
                        updateSettingsHeight();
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

    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {
        if (expandAnimation.getAnimationFactor() > 0.01) {
            for (SettingButton<?> settingButton : settingButtons) {
                if (isSettingVisible(settingButton.setting)) {
                    settingButton.mouseReleased(mouseX, mouseY, button);
                    updateSettingsHeight();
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
        // Pass through scrolling to parent container
    }

    /**
     * Handle mouse movement for drag operations
     */
    public void mouseMoved(double mouseX, double mouseY) {
        if (expandAnimation.getAnimationFactor() > 0.01) {
            boolean heightUpdated = false;

            for (SettingButton<?> settingButton : settingButtons) {
                if (isSettingVisible(settingButton.setting)) {
                    if (settingButton instanceof DropdownColorButton) {
                        DropdownColorButton colorButton = (DropdownColorButton) settingButton;
                        if (colorButton.isDragging()) {
                            colorButton.mouseMoved(mouseX, mouseY);
                            heightUpdated = true;
                        }
                    }
                }
            }

            if (heightUpdated) {
                updateSettingsHeight();
            }
        }
    }

    /**
     * Handle mouse dragging
     */
    public void mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (expandAnimation.getAnimationFactor() > 0.01) {
            for (SettingButton<?> settingButton : settingButtons) {
                if (isSettingVisible(settingButton.setting)) {
                    if (settingButton instanceof DropdownColorButton) {
                        DropdownColorButton colorButton = (DropdownColorButton) settingButton;
                        if (colorButton.isDragging()) {
                            colorButton.mouseMoved(mouseX, mouseY);
                            updateSettingsHeight();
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
     * Check if settings are expanded
     */
    public boolean isExpanded() {
        return expanded;
    }

    /**
     * Get the element for this button
     */
    public Element getElement() {
        return element;
    }

    @Override
    public void setPosition(Vec2d position) {
        super.setPosition(position);
        updateSettingPositions();
    }

    /**
     * Helper class for creating setting buttons based on setting type
     */
    private static class DropdownButtonFactory {
        public static SettingButton<?> createSettingButton(Setting<?> setting, Vec2d position, Vec2d size) {
            // Factory method to create the correct setting button based on setting type
            // Would need to be implemented based on your Setting types and DropdownSettingButton implementations
            return null; // Placeholder - implement based on your setting types
        }
    }
}