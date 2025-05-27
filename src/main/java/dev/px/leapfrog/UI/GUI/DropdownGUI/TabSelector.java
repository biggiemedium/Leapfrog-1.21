package dev.px.leapfrog.UI.GUI.DropdownGUI;

import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import dev.px.leapfrog.Util.Render.Color.ColorUtil;
import dev.px.leapfrog.Util.Render.NanoVG.NanoVGRenderer;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.nanovg.NVGColor;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.system.MemoryStack;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Sleek minimalist tab selector for navigation
 */
public class TabSelector {
    private Vec2d position;
    private float width;
    private float height;
    private int activeTabIndex;
    private int previousTabIndex;
    private int hoveredTabIndex = -1;

    private List<String> tabs;
    private List<Animation> tabHoverAnimations;
    private List<Vec2d> tabPositions;
    private List<Float> tabWidths;

    private Animation slideAnimation;
    private float indicatorPosition;
    private float targetIndicatorPosition;
    private boolean needsInitialization = true;

    private static final float TAB_PADDING_X = 12f;
    private static final float TAB_SPACING = 8f;
    private static final float CORNER_RADIUS = 3f;
    private static final float FONT_SIZE = 10f;
    private static final float TOP_MARGIN = 5f;
    private static final float INDICATOR_WIDTH_RATIO = 0.6f;
    private static final float INDICATOR_HEIGHT = 1.5f;

    private Consumer<Integer> onTabSelected;

    /**
     * Creates a new tab selector
     */
    public TabSelector(Vec2d position, float width, float height, String... tabNames) {
        this.position = position;
        this.height = height / 2;
        this.activeTabIndex = 0;
        this.previousTabIndex = 0;

        this.tabs = new ArrayList<>();
        for (String tab : tabNames) {
            this.tabs.add(tab);
        }

        this.tabHoverAnimations = new ArrayList<>();
        this.tabPositions = new ArrayList<>();
        this.tabWidths = new ArrayList<>();

        for (int i = 0; i < tabs.size(); i++) {
            this.tabHoverAnimations.add(new Animation(200, false, Easing.CUBIC_OUT));
            this.tabPositions.add(new Vec2d(0, 0));
            this.tabWidths.add(0f);
        }

        this.slideAnimation = new Animation(250, false, Easing.CUBIC_OUT);

        /**
         * Initialize with a default indicator position to prevent it from starting off-screen
         * This will be corrected on first render
         */
        MinecraftClient mc = MinecraftClient.getInstance();
        this.indicatorPosition = mc.getWindow().getScaledWidth() / 2;
        this.targetIndicatorPosition = this.indicatorPosition;
    }

    /**
     * Forces immediate recalculation of tab positions
     * Call this when the GUI is first displayed
     */
    public void forceInitialization(long vg) {
        if (needsInitialization) {
            recalculateTabPositions(vg);
            indicatorPosition = getTabCenterX(activeTabIndex);
            targetIndicatorPosition = indicatorPosition;
            needsInitialization = false;
        }
    }

    /**
     * Recalculates tab positions for proper centering
     */
    private void recalculateTabPositions(long vg) {
        MinecraftClient mc = MinecraftClient.getInstance();
        float screenWidth = mc.getWindow().getScaledWidth();

        NanoVGRenderer.fontFace(vg, "default");
        NanoVGRenderer.fontSize(vg, FONT_SIZE);

        float totalWidth = 0;
        for (int i = 0; i < tabs.size(); i++) {
            String tabText = tabs.get(i);
            float textWidth = measureTextWidth(vg, tabText);
            float tabWidth = textWidth + TAB_PADDING_X * 2;
            tabWidths.set(i, tabWidth);
            totalWidth += tabWidth;
        }

        totalWidth += TAB_SPACING * (tabs.size() - 1);
        this.width = totalWidth;

        float startX = screenWidth / 2 - totalWidth / 2;
        float y = TOP_MARGIN;

        float currentX = startX;
        for (int i = 0; i < tabs.size(); i++) {
            tabPositions.set(i, new Vec2d(currentX, y));
            currentX += tabWidths.get(i) + TAB_SPACING;

            if (i == activeTabIndex) {
                targetIndicatorPosition = (float) tabPositions.get(i).x + tabWidths.get(i) / 2;
                if (needsInitialization) {
                    indicatorPosition = targetIndicatorPosition;
                }
            }
        }
    }

    /**
     * Measures text width using NanoVG
     */
    private float measureTextWidth(long vg, String text) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            float[] bounds = new float[4];
            float boundWidth = NanoVG.nvgTextBounds(vg, 0, 0, text, stack.mallocFloat(4).put(bounds).flip());
            return boundWidth;
        }
    }

    /**
     * Renders the tab selector
     */
    public void render(DrawContext context, int mouseX, int mouseY, float delta, long vg) {
        if (vg == 0) {
            return;
        }

        /**
         * Force initialization on first render
         */
        if (needsInitialization) {
            forceInitialization(vg);
        }

        recalculateTabPositions(vg);
        updateHoveredState(mouseX, mouseY);

        /**
         * Animate indicator position
         */
        if (slideAnimation.getState()) {
            indicatorPosition = (float) slideAnimation.getCurrent(
                    getTabCenterX(previousTabIndex),
                    getTabCenterX(activeTabIndex)
            );

            if (slideAnimation.getAnimationFactor() >= 0.99) {
                slideAnimation.setState(false);
                indicatorPosition = targetIndicatorPosition;
            }
        }

        /**
         * Draw subtle background
         */
        drawBackground(vg);

        /**
         * Draw all tabs
         */
        for (int i = 0; i < tabs.size(); i++) {
            boolean isActive = i == activeTabIndex;
            boolean isHovered = i == hoveredTabIndex;
            renderTabButton(vg, tabs.get(i),
                    (float)tabPositions.get(i).x,
                    (float)tabPositions.get(i).y,
                    tabWidths.get(i),
                    height,
                    isActive,
                    isHovered);
        }

        /**
         * Draw sliding indicator - always visible
         */
        drawSlideIndicator(vg);
    }

    /**
     * Draws a subtle background for the tab bar
     */
    private void drawBackground(long vg) {
        if (tabs.isEmpty()) return;

        float startX = (float)tabPositions.get(0).x - 12f;
        float endX = (float)tabPositions.get(tabs.size() - 1).x + tabWidths.get(tabs.size() - 1) + 12f;
        float y = (float)tabPositions.get(0).y - 2f;
        float barWidth = endX - startX;
        float barHeight = height + 4f;

        NanoVGRenderer.beginPath(vg);
        NanoVGRenderer.roundedRect(vg, startX, y, barWidth, barHeight, CORNER_RADIUS);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor bgColor = NVGColor.calloc(stack);
            bgColor.r(0.12f);
            bgColor.g(0.12f);
            bgColor.b(0.13f);
            bgColor.a(0.6f);
            NanoVG.nvgFillColor(vg, bgColor);
        }

        NanoVGRenderer.fill(vg);
    }

    /**
     * Draws the sliding indicator for active tab
     */
    private void drawSlideIndicator(long vg) {
        float lineWidth = getActiveTabWidth() * INDICATOR_WIDTH_RATIO;
        float lineX = indicatorPosition - lineWidth / 2;
        float lineY = (float)tabPositions.get(activeTabIndex).y + height - 0.5f;

        NanoVGRenderer.beginPath(vg);
        NanoVGRenderer.roundedRect(vg, lineX, lineY, lineWidth, INDICATOR_HEIGHT, 1.0f);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor accentColor = ColorUtil.getNVGColor(ColorUtil.getClientColor(0, 255), stack);
            NanoVG.nvgFillColor(vg, accentColor);
        }

        NanoVGRenderer.fill(vg);
    }

    /**
     * Gets the center X position of a tab
     */
    private float getTabCenterX(int tabIndex) {
        return (float)tabPositions.get(tabIndex).x + tabWidths.get(tabIndex) / 2;
    }

    /**
     * Gets the width of the active tab
     */
    private float getActiveTabWidth() {
        return tabWidths.get(activeTabIndex);
    }

    /**
     * Renders a single tab button
     */
    private void renderTabButton(long vg, String label, float x, float y, float width, float height,
                                 boolean isActive, boolean isHovered) {
        Animation hoverAnim = tabHoverAnimations.get(tabs.indexOf(label));
        hoverAnim.setState(isHovered || isActive);
        float hoverProgress = (float) hoverAnim.getAnimationFactor();

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NanoVGRenderer.fontFace(vg, isActive ? "regular_bold" : "default");
            NanoVGRenderer.fontSize(vg, FONT_SIZE);
            NanoVGRenderer.textAlign(vg, NanoVG.NVG_ALIGN_CENTER | NanoVG.NVG_ALIGN_MIDDLE);

            NVGColor textColor = NVGColor.calloc(stack);
            if (isActive) {
                textColor.r(1.0f);
                textColor.g(1.0f);
                textColor.b(1.0f);
                textColor.a(1.0f);
            } else {
                float opacity = 0.6f + 0.4f * hoverProgress;
                textColor.r(0.75f + 0.25f * hoverProgress);
                textColor.g(0.75f + 0.25f * hoverProgress);
                textColor.b(0.75f + 0.25f * hoverProgress);
                textColor.a(opacity);
            }
            NanoVG.nvgFillColor(vg, textColor);

            float centerX = x + width / 2;
            float centerY = y + height / 2;
            NanoVG.nvgText(vg, centerX, centerY, label);

            NanoVGRenderer.textAlign(vg, NanoVG.NVG_ALIGN_LEFT | NanoVG.NVG_ALIGN_TOP);
        }
    }

    /**
     * Updates which tab is currently being hovered
     */
    private void updateHoveredState(double mouseX, double mouseY) {
        hoveredTabIndex = -1;
        for (int i = 0; i < tabs.size(); i++) {
            Vec2d pos = tabPositions.get(i);
            float tabWidth = tabWidths.get(i);
            if (RenderUtil.isMouseOver(pos.x, pos.y, tabWidth, height, mouseX, mouseY)) {
                hoveredTabIndex = i;
                break;
            }
        }
    }

    /**
     * Handles mouse click events
     */
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && hoveredTabIndex != -1 && hoveredTabIndex != activeTabIndex) {
            setActiveTab(hoveredTabIndex);
            return true;
        }
        return false;
    }

    /**
     * Sets the active tab
     */
    public void setActiveTab(int index) {
        if (index >= 0 && index < tabs.size() && index != activeTabIndex) {
            this.previousTabIndex = this.activeTabIndex;
            this.activeTabIndex = index;
            this.slideAnimation.setState(true);

            if (onTabSelected != null) {
                onTabSelected.accept(index);
            }
        }
    }

    /**
     * Gets the currently active tab index
     */
    public int getActiveTabIndex() {
        return activeTabIndex;
    }

    /**
     * Sets the tab change callback
     */
    public void setOnTabSelected(Consumer<Integer> callback) {
        this.onTabSelected = callback;
    }

    /**
     * Sets the position of the tab selector
     */
    public void setPosition(Vec2d position) {
        this.position = position;
    }

    /**
     * Gets the position of the tab selector
     */
    public Vec2d getPosition() {
        return position;
    }

    /**
     * Gets the height of the tab selector
     */
    public float getHeight() {
        return height;
    }
}