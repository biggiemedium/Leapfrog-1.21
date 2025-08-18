package dev.px.leapfrog.UI.GUI.GlowGUI;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Setting;
import dev.px.leapfrog.UI.GUI.GlowGUI.Settings.GlowSettingManager;
import dev.px.leapfrog.Util.Interfaces.IComponent;
import dev.px.leapfrog.Util.Interfaces.IScroll;
import dev.px.leapfrog.Util.Math.MathUtil;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import dev.px.leapfrog.Util.Render.Color.ColorUtil;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.nanovg.NVGColor;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.system.MemoryStack;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GlowContentArea implements IComponent, IScroll {

    private static final float CONTENT_PADDING = 10.0f;
    private static final float CARD_SPACING = 4.0f;
    private static final float CARD_HEIGHT = 32.0f;
    private static final float SETTING_SPACING = 3.0f;
    private static final float SCROLLBAR_WIDTH = 3.0f;

    private Vec2d position;
    private Vec2d size;
    private GlowSidebar sidebar;

    // Module expansion
    private Map<String, Boolean> expandedModules = new HashMap<>();
    private Map<String, Animation> expandAnimations = new HashMap<>();

    // Scrolling
    private float scrollOffset = 0f;
    private float maxScrollOffset = 0f;
    private boolean needsScrollbar = false;
    private boolean draggingScrollbar = false;
    private float scrollDragStartY = 0;
    private float scrollDragStartOffset = 0;

    // Hover tracking
    private int hoveredModule = -1;
    private int hoveredSetting = -1;
    private String hoveredModuleName = "";

    public GlowContentArea(Vec2d position, Vec2d size, GlowSidebar sidebar) {
        this.position = position;
        this.size = size;
        this.sidebar = sidebar;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {}

    public void render(DrawContext context, int mouseX, int mouseY, float delta, long vg, Vec2d masterPos) {
        Type selectedType = sidebar.getSelectedCategoryType();
        if (selectedType == null) return;

        List<Module> modules = Leapfrog.MODULE.getModuleByType(() -> selectedType);

        updateHover(mouseX, mouseY, modules);
        updateScrolling(modules);

        float x = (float) position.x;
        float y = (float) position.y;
        float width = (float) size.x;
        float height = (float) size.y;

        // Background
        renderBackground(vg, x, y, width, height);

        // Calculate simple bounds
        float contentX = x + CONTENT_PADDING;
        float contentY = y + CONTENT_PADDING;
        float contentWidth = width - (CONTENT_PADDING * 2) - (needsScrollbar ? SCROLLBAR_WIDTH + 4 : 0);
        float contentHeight = height - (CONTENT_PADDING * 2);

        // Simple scissoring - just use the current transform stack
        NanoVG.nvgSave(vg);
        NanoVG.nvgScissor(vg, contentX, contentY, contentWidth, contentHeight);

        renderContent(vg, contentX, contentY, contentWidth, contentHeight, modules, selectedType, mouseX, mouseY);

        NanoVG.nvgRestore(vg);

        // Scrollbar (outside scissor)
        if (needsScrollbar) {
            renderScrollbar(vg, x + width - SCROLLBAR_WIDTH - 1, y + 4, SCROLLBAR_WIDTH, height - 8);
        }
    }

    private void renderBackground(long vg, float x, float y, float width, float height) {
        NanoVG.nvgBeginPath(vg);
        NanoVG.nvgRect(vg, x, y, width, height);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor bgColor = NVGColor.calloc(stack);
            bgColor.r(0.035f); bgColor.g(0.035f); bgColor.b(0.035f); bgColor.a(1.0f);
            NanoVG.nvgFillColor(vg, bgColor);
        }

        NanoVG.nvgFill(vg);
    }

    private void renderContent(long vg, float x, float y, float width, float height,
                               List<Module> modules, Type selectedType, int mouseX, int mouseY) {
        float currentY = y - scrollOffset;

        // Header
        renderHeader(vg, x, currentY, width, selectedType.name(), modules.size());
        currentY += 35;

        // Module cards
        for (int i = 0; i < modules.size(); i++) {
            Module module = modules.get(i);
            float moduleHeight = getModuleHeight(module);

            renderModuleCard(vg, x, currentY, width, moduleHeight, module, i == hoveredModule, mouseX, mouseY);
            currentY += moduleHeight + CARD_SPACING;
        }
    }

    private void renderHeader(long vg, float x, float y, float width, String categoryName, int moduleCount) {
        // Title
        NanoVG.nvgFontFace(vg, "regular_bold");
        NanoVG.nvgFontSize(vg, 13);
        NanoVG.nvgTextAlign(vg, NanoVG.NVG_ALIGN_LEFT | NanoVG.NVG_ALIGN_TOP);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor titleColor = NVGColor.calloc(stack);
            titleColor.r(0.9f); titleColor.g(0.9f); titleColor.b(0.9f); titleColor.a(1.0f);
            NanoVG.nvgFillColor(vg, titleColor);
        }

        String formattedName = categoryName.substring(0, 1).toUpperCase() + categoryName.substring(1).toLowerCase();
        NanoVG.nvgText(vg, x, y, formattedName);

        // Count
        NanoVG.nvgFontFace(vg, "default");
        NanoVG.nvgFontSize(vg, 9);
        NanoVG.nvgTextAlign(vg, NanoVG.NVG_ALIGN_RIGHT | NanoVG.NVG_ALIGN_TOP);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor countColor = ColorUtil.getNVGColor(
                    ColorUtil.applyOpacity(ColorUtil.getClientColor(90, 255), 160), stack);
            NanoVG.nvgFillColor(vg, countColor);
        }

        NanoVG.nvgText(vg, x + width, y + 15, moduleCount + " modules");
    }

    private void renderModuleCard(long vg, float x, float y, float width, float moduleHeight,
                                  Module module, boolean isHovered, int mouseX, int mouseY) {
        boolean isExpanded = expandedModules.getOrDefault(module.getName(), false);
        Animation expandAnim = expandAnimations.computeIfAbsent(module.getName(),
                k -> new Animation(250, false, Easing.CUBIC_OUT));
        expandAnim.setState(isExpanded);

        float expandProgress = (float) expandAnim.getAnimationFactor();
        boolean hasSettings = GlowSettingManager.hasSettings(module);

        // Module card background
        renderModuleBackground(vg, x, y, width, CARD_HEIGHT, module, isHovered);

        // Module content
        renderModuleContent(vg, x, y, width, module, isHovered, hasSettings, expandProgress);

        // Settings area - SIMPLIFIED
        if (hasSettings && expandProgress > 0.01f && moduleHeight > CARD_HEIGHT) {
            float settingsStartY = y + CARD_HEIGHT;
            float settingsHeight = moduleHeight - CARD_HEIGHT;

            renderSettingsArea(vg, x, settingsStartY, width, settingsHeight, module, expandProgress, mouseX, mouseY);
        }

        // Border
        if (isHovered) {
            renderModuleBorder(vg, x, y, width, moduleHeight);
        }
    }

    private void renderModuleBackground(long vg, float x, float y, float width, float height, Module module, boolean isHovered) {
        NanoVG.nvgBeginPath(vg);
        NanoVG.nvgRoundedRect(vg, x, y, width, height, 3f);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor cardColor = NVGColor.calloc(stack);
            if (module.isToggled()) {
                float intensity = isHovered ? 0.07f : 0.055f;
                cardColor.r(intensity);
                cardColor.g(intensity + 0.01f);
                cardColor.b(intensity + 0.025f);
            } else {
                float intensity = isHovered ? 0.065f : 0.05f;
                cardColor.r(intensity);
                cardColor.g(intensity);
                cardColor.b(intensity);
            }
            cardColor.a(1.0f);
            NanoVG.nvgFillColor(vg, cardColor);
        }

        NanoVG.nvgFill(vg);

        // Left accent
        if (module.isToggled()) {
            NanoVG.nvgBeginPath(vg);
            NanoVG.nvgRoundedRectVarying(vg, x, y, 2, height, 3f, 0, 0, 3f);

            try (MemoryStack stack = MemoryStack.stackPush()) {
                NVGColor accentColor = ColorUtil.getNVGColor(
                        ColorUtil.applyOpacity(ColorUtil.getClientColor(120, 255), isHovered ? 200 : 150), stack);
                NanoVG.nvgFillColor(vg, accentColor);
            }

            NanoVG.nvgFill(vg);
        }
    }

    private void renderModuleContent(long vg, float x, float y, float width, Module module,
                                     boolean isHovered, boolean hasSettings, float expandProgress) {
        // Module name
        NanoVG.nvgFontFace(vg, module.isToggled() ? "regular_bold" : "default");
        NanoVG.nvgFontSize(vg, 11);
        NanoVG.nvgTextAlign(vg, NanoVG.NVG_ALIGN_LEFT | NanoVG.NVG_ALIGN_MIDDLE);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor nameColor = NVGColor.calloc(stack);
            if (module.isToggled()) {
                nameColor.r(0.95f); nameColor.g(0.95f); nameColor.b(0.95f);
            } else {
                float intensity = isHovered ? 0.8f : 0.7f;
                nameColor.r(intensity); nameColor.g(intensity); nameColor.b(intensity);
            }
            nameColor.a(1.0f);
            NanoVG.nvgFillColor(vg, nameColor);
        }

        float nameWidth = hasSettings ? width - 50 : width - 30;
        String displayName = truncateText(vg, module.getName(), nameWidth);
        NanoVG.nvgText(vg, x + 8, y + CARD_HEIGHT * 0.5f, displayName);

        // Status dot
        renderStatusDot(vg, x + width - 20, y + CARD_HEIGHT * 0.5f, module.isToggled());

        // Expand icon
        if (hasSettings) {
            renderExpandIcon(vg, x + width - 35, y + CARD_HEIGHT * 0.5f, expandProgress);
        }
    }

    private void renderStatusDot(long vg, float centerX, float centerY, boolean enabled) {
        float dotSize = 3f;
        NanoVG.nvgBeginPath(vg);
        NanoVG.nvgCircle(vg, centerX, centerY, dotSize);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor dotColor;
            if (enabled) {
                dotColor = ColorUtil.getNVGColor(ColorUtil.getClientColor(120, 255), stack);
            } else {
                dotColor = NVGColor.calloc(stack);
                dotColor.r(0.4f); dotColor.g(0.4f); dotColor.b(0.4f); dotColor.a(0.7f);
            }
            NanoVG.nvgFillColor(vg, dotColor);
        }

        NanoVG.nvgFill(vg);
    }

    private void renderExpandIcon(long vg, float centerX, float centerY, float expandProgress) {
        float size = 3f;
        float rotation = expandProgress * 90f;

        NanoVG.nvgSave(vg);
        NanoVG.nvgTranslate(vg, centerX, centerY);
        NanoVG.nvgRotate(vg, (float)Math.toRadians(rotation));

        NanoVG.nvgBeginPath(vg);
        NanoVG.nvgMoveTo(vg, -size, -size * 0.5f);
        NanoVG.nvgLineTo(vg, 0, size * 0.5f);
        NanoVG.nvgLineTo(vg, size, -size * 0.5f);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor iconColor = NVGColor.calloc(stack);
            iconColor.r(0.6f); iconColor.g(0.6f); iconColor.b(0.6f); iconColor.a(0.8f);
            NanoVG.nvgStrokeWidth(vg, 1f);
            NanoVG.nvgStrokeColor(vg, iconColor);
        }

        NanoVG.nvgStroke(vg);
        NanoVG.nvgRestore(vg);
    }

    private void renderModuleBorder(long vg, float x, float y, float width, float height) {
        NanoVG.nvgBeginPath(vg);
        NanoVG.nvgRoundedRect(vg, x, y, width, height, 3f);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor borderColor = ColorUtil.getNVGColor(
                    ColorUtil.applyOpacity(ColorUtil.getClientColor(120, 255), 80), stack);
            NanoVG.nvgStrokeWidth(vg, 0.5f);
            NanoVG.nvgStrokeColor(vg, borderColor);
        }

        NanoVG.nvgStroke(vg);
    }

    private void renderSettingsArea(long vg, float x, float y, float width, float settingsHeight, Module module,
                                    float expandProgress, int mouseX, int mouseY) {
        float actualHeight = settingsHeight * expandProgress;

        // Settings background
        if (actualHeight > 1) {
            NanoVG.nvgBeginPath(vg);
            NanoVG.nvgRect(vg, x, y, width, actualHeight);

            try (MemoryStack stack = MemoryStack.stackPush()) {
                NVGColor bgColor = NVGColor.calloc(stack);
                bgColor.r(0.03f); bgColor.g(0.03f); bgColor.b(0.03f);
                bgColor.a(0.9f * Math.min(1.0f, expandProgress * 2));
                NanoVG.nvgFillColor(vg, bgColor);
            }

            NanoVG.nvgFill(vg);
        }

        // Render settings - NO EXTRA SCISSORING
        if (expandProgress > 0.3f && actualHeight > 10) {
            float settingY = y + SETTING_SPACING;
            float settingAlpha = Math.min(1.0f, (expandProgress - 0.3f) / 0.7f);

            List<Setting<?>> allSettings = GlowSettingManager.getAllSettings(module);

            for (int i = 0; i < allSettings.size(); i++) {
                Setting<?> setting = allSettings.get(i);
                float settingVisibility = GlowSettingManager.getSettingVisibility(setting, module.getName());
                float settingRenderHeight = GlowSettingManager.getSettingRenderHeight(setting, module.getName());

                if (settingRenderHeight > 0.1f && settingVisibility > 0.01f) {
                    boolean isSettingHovered = (i == hoveredSetting && hoveredModuleName.equals(module.getName()));

                    // Simple bounds check - if setting is within the animated height, render it
                    if (settingY + settingRenderHeight <= y + actualHeight + 5) { // Small margin
                        GlowSettingManager.renderSetting(vg, x + 10, settingY, width - 20,
                                setting, isSettingHovered, settingAlpha * settingVisibility, module.getName());
                    }

                    settingY += settingRenderHeight + SETTING_SPACING;

                    // Stop if we're way beyond the visible area
                    if (settingY > y + actualHeight + 50) {
                        break;
                    }
                }
            }
        }
    }

    private void renderScrollbar(long vg, float x, float y, float width, float height) {
        if (maxScrollOffset <= 0) return;

        Type selectedType = sidebar.getSelectedCategoryType();
        if (selectedType == null) return;

        List<Module> modules = Leapfrog.MODULE.getModuleByType(() -> selectedType);
        float contentHeight = getTotalContentHeight(modules);
        float visibleHeight = height;
        float scrollbarHeight = Math.max(15, (visibleHeight / contentHeight) * visibleHeight);

        float scrollRatio = scrollOffset / maxScrollOffset;
        float scrollableSpace = visibleHeight - scrollbarHeight;
        float scrollbarY = y + (scrollRatio * scrollableSpace);

        // Track
        NanoVG.nvgBeginPath(vg);
        NanoVG.nvgRoundedRect(vg, x, y, width, visibleHeight, width * 0.5f);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor trackColor = NVGColor.calloc(stack);
            trackColor.r(0.05f); trackColor.g(0.05f); trackColor.b(0.05f); trackColor.a(0.4f);
            NanoVG.nvgFillColor(vg, trackColor);
        }

        NanoVG.nvgFill(vg);

        // Thumb
        NanoVG.nvgBeginPath(vg);
        NanoVG.nvgRoundedRect(vg, x, scrollbarY, width, scrollbarHeight, width * 0.5f);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor thumbColor = ColorUtil.getNVGColor(
                    ColorUtil.applyOpacity(ColorUtil.getClientColor(0, 255),
                            draggingScrollbar ? 180 : 100), stack);
            NanoVG.nvgFillColor(vg, thumbColor);
        }

        NanoVG.nvgFill(vg);
    }

    private float getModuleHeight(Module module) {
        boolean isExpanded = expandedModules.getOrDefault(module.getName(), false);
        Animation expandAnim = expandAnimations.get(module.getName());

        float baseHeight = CARD_HEIGHT;

        if (isExpanded && expandAnim != null && expandAnim.getAnimationFactor() > 0.01) {
            float settingsHeight = GlowSettingManager.calculateSettingsHeight(module, SETTING_SPACING);
            baseHeight += settingsHeight * (float) expandAnim.getAnimationFactor();
        }

        return baseHeight;
    }

    private float getTotalContentHeight(List<Module> modules) {
        float height = 35; // Header
        for (Module module : modules) {
            height += getModuleHeight(module) + CARD_SPACING;
        }
        return height;
    }

    private void updateHover(int mouseX, int mouseY, List<Module> modules) {
        hoveredModule = -1;
        hoveredSetting = -1;
        hoveredModuleName = "";

        float contentX = (float)position.x + CONTENT_PADDING;
        float contentY = (float)position.y + CONTENT_PADDING + 35;
        float contentWidth = (float)size.x - (CONTENT_PADDING * 2) - (needsScrollbar ? SCROLLBAR_WIDTH + 4 : 0);

        float currentY = contentY - scrollOffset;

        for (int i = 0; i < modules.size(); i++) {
            Module module = modules.get(i);
            float moduleHeight = getModuleHeight(module);

            if (mouseY >= currentY && mouseY <= currentY + moduleHeight &&
                    mouseX >= contentX && mouseX <= contentX + contentWidth) {

                if (mouseY <= currentY + CARD_HEIGHT) {
                    hoveredModule = i;
                } else {
                    boolean isExpanded = expandedModules.getOrDefault(module.getName(), false);
                    if (isExpanded) {
                        Animation expandAnim = expandAnimations.get(module.getName());
                        if (expandAnim != null && expandAnim.getAnimationFactor() > 0.3) {
                            updateSettingsHover((float)mouseY, currentY, module);
                        }
                    }
                }
                break;
            }

            currentY += moduleHeight + CARD_SPACING;
        }
    }

    private void updateSettingsHover(float mouseY, float moduleY, Module module) {
        float settingY = moduleY + CARD_HEIGHT + SETTING_SPACING;
        List<Setting<?>> settings = GlowSettingManager.getAllSettings(module);

        for (int j = 0; j < settings.size(); j++) {
            Setting<?> setting = settings.get(j);
            float settingHeight = GlowSettingManager.getSettingRenderHeight(setting, module.getName());

            if (settingHeight > 5 && mouseY >= settingY && mouseY <= settingY + settingHeight) {
                hoveredSetting = j;
                hoveredModuleName = module.getName();
                break;
            }
            settingY += settingHeight + SETTING_SPACING;
        }
    }

    private void updateScrolling(List<Module> modules) {
        float contentHeight = getTotalContentHeight(modules);
        float visibleHeight = (float)size.y - (CONTENT_PADDING * 2);

        maxScrollOffset = Math.max(0, contentHeight - visibleHeight);
        needsScrollbar = maxScrollOffset > 0;
        scrollOffset = MathUtil.clamp(scrollOffset, 0, maxScrollOffset);
    }

    private String truncateText(long vg, String text, float maxWidth) {
        float[] bounds = new float[4];
        NanoVG.nvgTextBounds(vg, 0, 0, text, bounds);
        if (bounds[2] - bounds[0] <= maxWidth) return text;

        int charCount = text.length();
        while (charCount > 0) {
            String trimmed = text.substring(0, charCount) + "...";
            NanoVG.nvgTextBounds(vg, 0, 0, trimmed, bounds);
            if (bounds[2] - bounds[0] <= maxWidth) return trimmed;
            charCount--;
        }
        return "...";
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return;

        Type selectedType = sidebar.getSelectedCategoryType();
        if (selectedType == null) return;

        List<Module> modules = Leapfrog.MODULE.getModuleByType(() -> selectedType);

        // Handle setting clicks
        if (hoveredSetting >= 0 && !hoveredModuleName.isEmpty()) {
            Module module = modules.stream()
                    .filter(m -> m.getName().equals(hoveredModuleName))
                    .findFirst().orElse(null);

            if (module != null) {
                List<Setting<?>> settings = GlowSettingManager.getAllSettings(module);
                if (hoveredSetting < settings.size()) {
                    Setting<?> setting = settings.get(hoveredSetting);
                    float visibility = GlowSettingManager.getSettingVisibility(setting, module.getName());
                    if (visibility > 0.5f) {
                        float[] pos = calculateSettingPosition(module, hoveredSetting);
                        if (GlowSettingManager.handleSettingClick(setting, mouseX, mouseY, pos[0], pos[1], pos[2])) {
                            return;
                        }
                    }
                }
            }
        }

        // Handle module clicks
        if (hoveredModule >= 0 && hoveredModule < modules.size()) {
            Module module = modules.get(hoveredModule);
            float contentX = (float)position.x + CONTENT_PADDING;
            float contentWidth = (float)size.x - (CONTENT_PADDING * 2) - (needsScrollbar ? SCROLLBAR_WIDTH + 4 : 0);
            boolean hasSettings = GlowSettingManager.hasSettings(module);

            // Check expand button
            if (hasSettings && mouseX >= contentX + contentWidth - 45 && mouseX <= contentX + contentWidth - 25) {
                expandedModules.put(module.getName(), !expandedModules.getOrDefault(module.getName(), false));
                return;
            }

            // Toggle module
            module.toggle();
        }

        // Scrollbar
        if (needsScrollbar) {
            float scrollbarX = (float)position.x + (float)size.x - SCROLLBAR_WIDTH - 1;
            if (mouseX >= scrollbarX && mouseX <= scrollbarX + SCROLLBAR_WIDTH) {
                draggingScrollbar = true;
                scrollDragStartY = (float)mouseY;
                scrollDragStartOffset = scrollOffset;
            }
        }
    }

    private float[] calculateSettingPosition(Module module, int settingIndex) {
        float contentX = (float)position.x + CONTENT_PADDING + 10;
        float contentY = (float)position.y + CONTENT_PADDING + 35;
        float settingWidth = (float)size.x - (CONTENT_PADDING * 2) - 20 - (needsScrollbar ? SCROLLBAR_WIDTH + 4 : 0);

        Type selectedType = sidebar.getSelectedCategoryType();
        List<Module> modules = Leapfrog.MODULE.getModuleByType(() -> selectedType);

        float currentY = contentY - scrollOffset;
        for (Module m : modules) {
            if (m.getName().equals(module.getName())) {
                break;
            }
            currentY += getModuleHeight(m) + CARD_SPACING;
        }

        float settingY = currentY + CARD_HEIGHT + SETTING_SPACING;
        List<Setting<?>> settings = GlowSettingManager.getAllSettings(module);

        for (int i = 0; i < settingIndex && i < settings.size(); i++) {
            Setting<?> s = settings.get(i);
            float height = GlowSettingManager.getSettingRenderHeight(s, module.getName());
            settingY += height + SETTING_SPACING;
        }

        return new float[]{contentX, settingY, settingWidth};
    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {
        draggingScrollbar = false;
    }

    @Override
    public void onScroll(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (RenderUtil.isMouseOver(position.x, position.y, size.x, size.y, mouseX, mouseY) && needsScrollbar) {
            scrollOffset -= verticalAmount * 20.0f;
            scrollOffset = MathUtil.clamp(scrollOffset, 0, maxScrollOffset);
        }
    }

    public void mouseMoved(double mouseX, double mouseY) {
        if (draggingScrollbar && maxScrollOffset > 0) {
            float dragDelta = (float)mouseY - scrollDragStartY;
            float visibleHeight = (float)size.y - 8;

            Type selectedType = sidebar.getSelectedCategoryType();
            if (selectedType != null) {
                List<Module> modules = Leapfrog.MODULE.getModuleByType(() -> selectedType);
                float contentHeight = getTotalContentHeight(modules);
                float scrollbarHeight = Math.max(15, (visibleHeight / contentHeight) * visibleHeight);

                float scrollableHeight = visibleHeight - scrollbarHeight;
                float scrollDelta = dragDelta / scrollableHeight * maxScrollOffset;

                scrollOffset = MathUtil.clamp(scrollDragStartOffset + scrollDelta, 0, maxScrollOffset);
            }
        }
    }

    public void onKeyPressed(int keyCode, int scanCode, int modifiers) {
        Type selectedType = sidebar.getSelectedCategoryType();
        if (selectedType == null) return;

        List<Module> modules = Leapfrog.MODULE.getModuleByType(() -> selectedType);

        for (Module module : modules) {
            if (GlowSettingManager.handleModuleKeyPress(module, keyCode, scanCode, modifiers)) {
                return;
            }
        }
    }

    public void onCharTyped(char chr, int modifiers) {
        // Available for future use
    }

    public boolean hasActiveInput() {
        Type selectedType = sidebar.getSelectedCategoryType();
        if (selectedType == null) return false;

        List<Module> modules = Leapfrog.MODULE.getModuleByType(() -> selectedType);
        return GlowSettingManager.hasAnyActiveInput(modules);
    }
}