package dev.px.leapfrog.UI.GUI.GlowGUI;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.UI.GUI.GlowGUI.Components.GlowCategoryTab;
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

import java.util.ArrayList;
import java.util.List;

public class GlowSidebar implements IComponent, IScroll {

    private static final float SCROLLBAR_WIDTH = 3.0f;
    private static final float TAB_HEIGHT = 22f;
    private static final float TAB_SPACING = 1f;
    private static final float TOP_PADDING = 6f;
    private static final float UTILITY_SECTION_HEIGHT = 100f; // Increased for search button
    private static final float SECTION_SEPARATOR = 8f;

    private Vec2d position;
    private Vec2d size;
    private List<GlowCategoryTab> categoryTabs = new ArrayList<>();
    private List<GlowUtilityButton> utilityButtons = new ArrayList<>();
    private int selectedCategory = 0;
    private int hoveredCategory = -1;
    private int hoveredUtility = -1;
    private Animation categorySelectAnimation;
    private GlowMasterFrame masterFrame;

    // Scrolling
    private float scrollOffset = 0f;
    private float maxScrollOffset = 0f;
    private boolean needsScrollbar = false;
    private boolean draggingScrollbar = false;
    private float scrollDragStartY = 0;
    private float scrollDragStartOffset = 0;

    public GlowSidebar(Vec2d position, Vec2d size, GlowMasterFrame masterFrame) {
        this.position = position;
        this.size = size;
        this.masterFrame = masterFrame;
        this.categorySelectAnimation = new Animation(250, false, Easing.CUBIC_OUT);

        initializeCategories();
        initializeUtilityButtons();
    }

    private void initializeCategories() {
        // Initialize with module categories
        for (Type type : Type.values()) {
            int moduleCount = Leapfrog.MODULE.getModuleByType(() -> type).size();
            if (moduleCount > 0) {
                categoryTabs.add(new GlowCategoryTab(type, moduleCount));
            }
        }
    }

    private void initializeUtilityButtons() {
        // Add utility buttons including search
        utilityButtons.add(new GlowUtilityButton("Search", "Find modules & elements", "search"));
        utilityButtons.add(new GlowUtilityButton("HUD Editor", "Edit HUD layout", "hud"));
        utilityButtons.add(new GlowUtilityButton("Themes", "Customize appearance", "theme"));
        utilityButtons.add(new GlowUtilityButton("Settings", "Client configuration", "settings"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // This will be called by the master frame with the VG context
    }

    public void render(DrawContext context, int mouseX, int mouseY, float delta, long vg, Vec2d masterPos) {
        float x = (float) position.x;
        float y = (float) position.y;
        float width = (float) size.x;
        float height = (float) size.y;

        calculateScrolling();
        updateHoverStates(mouseX, mouseY);

        // Sidebar background
        NanoVG.nvgBeginPath(vg);
        NanoVG.nvgRect(vg, x, y, width, height);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor sidebarColor = NVGColor.calloc(stack);
            sidebarColor.r(0.045f);
            sidebarColor.g(0.045f);
            sidebarColor.b(0.045f);
            sidebarColor.a(1.0f);
            NanoVG.nvgFillColor(vg, sidebarColor);
        }

        NanoVG.nvgFill(vg);

        // Subtle sidebar border
        NanoVG.nvgBeginPath(vg);
        NanoVG.nvgRect(vg, x + width - 0.5f, y, 0.5f, height);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor borderColor = NVGColor.calloc(stack);
            borderColor.r(0.1f);
            borderColor.g(0.1f);
            borderColor.b(0.1f);
            borderColor.a(0.8f);
            NanoVG.nvgFillColor(vg, borderColor);
        }

        NanoVG.nvgFill(vg);

        // Render content with clipping
        NanoVG.nvgSave(vg);
        NanoVG.nvgScissor(vg, x + 4, y + TOP_PADDING, width - 8, height - TOP_PADDING - 4);

        float contentY = y + TOP_PADDING - scrollOffset;

        // Render utility section
        contentY = renderUtilitySection(vg, x + 4, contentY, width - 8);

        // Render section separator
        renderSectionSeparator(vg, x + 8, contentY, width - 16);
        contentY += SECTION_SEPARATOR;

        // Render categories section
        renderCategoriesSection(vg, x + 4, contentY, width - 8);

        NanoVG.nvgRestore(vg);

        // Render scrollbar if needed
        if (needsScrollbar) {
            renderScrollbar(vg, x + width - SCROLLBAR_WIDTH - 1, y + TOP_PADDING, SCROLLBAR_WIDTH, height - TOP_PADDING - 4);
        }
    }

    private float renderUtilitySection(long vg, float x, float y, float width) {
        // Section title
        NanoVG.nvgFontFace(vg, "regular_bold");
        NanoVG.nvgFontSize(vg, 9);
        NanoVG.nvgTextAlign(vg, NanoVG.NVG_ALIGN_LEFT | NanoVG.NVG_ALIGN_TOP);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor titleColor = NVGColor.calloc(stack);
            titleColor.r(0.6f);
            titleColor.g(0.6f);
            titleColor.b(0.6f);
            titleColor.a(0.8f);
            NanoVG.nvgFillColor(vg, titleColor);
        }

        NanoVG.nvgText(vg, x, y, "UTILITIES");
        y += 16;

        // Render utility buttons
        for (int i = 0; i < utilityButtons.size(); i++) {
            GlowUtilityButton button = utilityButtons.get(i);
            boolean isHovered = i == hoveredUtility;
            boolean isActive = getButtonActiveState(button);

            button.render(vg, x, y, width, TAB_HEIGHT, isActive, isHovered);
            y += TAB_HEIGHT + TAB_SPACING;
        }

        return y + 4; // Add some spacing after utility section
    }

    private boolean getButtonActiveState(GlowUtilityButton button) {
        switch (button.getType()) {
            case "hud":
                return masterFrame.isHudEditorMode();
            case "search":
                // TODO: Add search active state when implemented
                return false;
            case "theme":
                // TODO: Add theme active state when implemented
                return false;
            case "settings":
                // TODO: Add settings active state when implemented
                return false;
            default:
                return false;
        }
    }

    private void renderSectionSeparator(long vg, float x, float y, float width) {
        NanoVG.nvgBeginPath(vg);
        NanoVG.nvgRect(vg, x, y, width, 0.5f);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor separatorColor = NVGColor.calloc(stack);
            separatorColor.r(0.15f);
            separatorColor.g(0.15f);
            separatorColor.b(0.15f);
            separatorColor.a(0.5f);
            NanoVG.nvgFillColor(vg, separatorColor);
        }

        NanoVG.nvgFill(vg);
    }

    private void renderCategoriesSection(long vg, float x, float y, float width) {
        // Section title
        NanoVG.nvgFontFace(vg, "regular_bold");
        NanoVG.nvgFontSize(vg, 9);
        NanoVG.nvgTextAlign(vg, NanoVG.NVG_ALIGN_LEFT | NanoVG.NVG_ALIGN_TOP);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor titleColor = NVGColor.calloc(stack);
            titleColor.r(0.6f);
            titleColor.g(0.6f);
            titleColor.b(0.6f);
            titleColor.a(0.8f);
            NanoVG.nvgFillColor(vg, titleColor);
        }

        NanoVG.nvgText(vg, x, y, "MODULES");
        y += 16;

        // Render category tabs
        for (int i = 0; i < categoryTabs.size(); i++) {
            GlowCategoryTab categoryTab = categoryTabs.get(i);

            boolean isSelected = i == selectedCategory;
            boolean isHovered = i == hoveredCategory;

            categoryTab.render(vg, x, y, width, TAB_HEIGHT, isSelected, isHovered);
            y += TAB_HEIGHT + TAB_SPACING;
        }
    }

    private void renderScrollbar(long vg, float x, float y, float width, float height) {
        if (maxScrollOffset <= 0) return;

        float contentHeight = UTILITY_SECTION_HEIGHT + SECTION_SEPARATOR + 16 + (categoryTabs.size() * (TAB_HEIGHT + TAB_SPACING));
        float visibleHeight = height;
        float scrollbarHeight = Math.max(15, (visibleHeight / contentHeight) * visibleHeight);

        float scrollRatio = scrollOffset / maxScrollOffset;
        float scrollableSpace = visibleHeight - scrollbarHeight;
        float scrollbarY = y + (scrollRatio * scrollableSpace);

        // Scrollbar track
        NanoVG.nvgBeginPath(vg);
        NanoVG.nvgRoundedRect(vg, x, y, width, visibleHeight, width * 0.5f);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor trackColor = NVGColor.calloc(stack);
            trackColor.r(0.06f);
            trackColor.g(0.06f);
            trackColor.b(0.06f);
            trackColor.a(0.4f);
            NanoVG.nvgFillColor(vg, trackColor);
        }

        NanoVG.nvgFill(vg);

        // Scrollbar thumb
        NanoVG.nvgBeginPath(vg);
        NanoVG.nvgRoundedRect(vg, x, scrollbarY, width, scrollbarHeight, width * 0.5f);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor thumbColor;
            if (draggingScrollbar) {
                thumbColor = ColorUtil.getNVGColor(ColorUtil.getClientColor(180, 200), stack);
            } else {
                thumbColor = ColorUtil.getNVGColor(
                        ColorUtil.applyOpacity(ColorUtil.getClientColor(0, 255), 80), stack);
            }
            NanoVG.nvgFillColor(vg, thumbColor);
        }

        NanoVG.nvgFill(vg);
    }

    private void updateHoverStates(int mouseX, int mouseY) {
        hoveredCategory = -1;
        hoveredUtility = -1;

        float effectiveTop = (float)position.y + TOP_PADDING;
        float effectiveHeight = (float)size.y - TOP_PADDING - 4;

        if (RenderUtil.isMouseOver(position.x + 4, effectiveTop, size.x - 8, effectiveHeight, mouseX, mouseY)) {
            float currentY = effectiveTop - scrollOffset;

            // Check utility buttons
            currentY += 16; // Title space
            for (int i = 0; i < utilityButtons.size(); i++) {
                if (mouseY >= currentY && mouseY <= currentY + TAB_HEIGHT &&
                        mouseX >= position.x + 4 && mouseX <= position.x + size.x - 4) {
                    hoveredUtility = i;
                    return;
                }
                currentY += TAB_HEIGHT + TAB_SPACING;
            }

            // Skip separator and categories title
            currentY += 4 + SECTION_SEPARATOR + 16;

            // Check category tabs
            for (int i = 0; i < categoryTabs.size(); i++) {
                if (mouseY >= currentY && mouseY <= currentY + TAB_HEIGHT &&
                        mouseX >= position.x + 4 && mouseX <= position.x + size.x - 4) {
                    hoveredCategory = i;
                    break;
                }
                currentY += TAB_HEIGHT + TAB_SPACING;
            }
        }
    }

    private void calculateScrolling() {
        float contentHeight = UTILITY_SECTION_HEIGHT + SECTION_SEPARATOR + 16 + (categoryTabs.size() * (TAB_HEIGHT + TAB_SPACING));
        float visibleHeight = (float)size.y - TOP_PADDING - 4;

        maxScrollOffset = Math.max(0, contentHeight - visibleHeight);
        needsScrollbar = maxScrollOffset > 0;
        scrollOffset = MathUtil.clamp(scrollOffset, 0, maxScrollOffset);
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        // Utility button clicking
        if (hoveredUtility >= 0 && hoveredUtility < utilityButtons.size() && button == 0) {
            GlowUtilityButton utilityButton = utilityButtons.get(hoveredUtility);
            handleUtilityButtonClick(utilityButton);
            return;
        }

        // Category clicking
        if (hoveredCategory >= 0 && hoveredCategory < categoryTabs.size() && button == 0) {
            selectedCategory = hoveredCategory;
            categorySelectAnimation.setState(true);
            return;
        }

        // Scrollbar interaction
        if (needsScrollbar && button == 0) {
            float scrollbarX = (float)position.x + (float)size.x - SCROLLBAR_WIDTH - 1;

            if (mouseX >= scrollbarX && mouseX <= scrollbarX + SCROLLBAR_WIDTH) {
                draggingScrollbar = true;
                scrollDragStartY = (float)mouseY;
                scrollDragStartOffset = scrollOffset;
                return;
            }
        }
    }

    private void handleUtilityButtonClick(dev.px.leapfrog.UI.GUI.GlowGUI.GlowUtilityButton button) {
        switch (button.getType()) {
            case "search":
                // TODO: Implement search functionality
                System.out.println("Search clicked - implement search GUI");
                break;
            case "hud":
                boolean currentState = masterFrame.isHudEditorMode();
                masterFrame.setHudEditorMode(!currentState);
                break;
            case "theme":
                // TODO: Implement theme selector
                System.out.println("Theme clicked - implement theme selector");
                break;
            case "settings":
                // TODO: Implement settings panel
                System.out.println("Settings clicked - implement settings panel");
                break;
        }
    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {
        this.draggingScrollbar = false;
    }

    @Override
    public void onScroll(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (RenderUtil.isMouseOver(position.x, position.y, size.x, size.y, mouseX, mouseY) && needsScrollbar) {
            float scrollSpeed = 12.0f;
            scrollOffset -= verticalAmount * scrollSpeed;
            scrollOffset = MathUtil.clamp(scrollOffset, 0, maxScrollOffset);
        }
    }

    public void mouseMoved(double mouseX, double mouseY) {
        if (draggingScrollbar && maxScrollOffset > 0) {
            float dragDelta = (float)mouseY - scrollDragStartY;
            float visibleHeight = (float)size.y - TOP_PADDING - 4;
            float contentHeight = UTILITY_SECTION_HEIGHT + SECTION_SEPARATOR + 16 + (categoryTabs.size() * (TAB_HEIGHT + TAB_SPACING));
            float scrollbarHeight = Math.max(15, (visibleHeight / contentHeight) * visibleHeight);

            float scrollableHeight = visibleHeight - scrollbarHeight;
            float scrollDelta = dragDelta / scrollableHeight * maxScrollOffset;

            scrollOffset = MathUtil.clamp(scrollDragStartOffset + scrollDelta, 0, maxScrollOffset);
        }
    }

    public int getSelectedCategory() {
        return selectedCategory;
    }

    public Type getSelectedCategoryType() {
        return selectedCategory >= 0 && selectedCategory < categoryTabs.size() ?
                categoryTabs.get(selectedCategory).getType() : null;
    }
}