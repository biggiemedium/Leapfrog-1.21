package dev.px.leapfrog.UI.GUI.DropdownGUI;

import dev.px.leapfrog.Leapfrog;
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
 * Tab selector with individual rounded buttons for each tab
 */
public class TabSelector {
    private Vec2d position;
    private float width;
    private float height;
    private int activeTabIndex;
    private int hoveredTabIndex = -1;

    private List<String> tabs;
    private List<Animation> tabHoverAnimations;
    private List<Vec2d> tabPositions;
    private List<Float> tabWidths;

    private static final float TAB_PADDING_X = 20f;
    private static final float TAB_SPACING = 20f;
    private static final float CORNER_RADIUS = 4f;
    private static final float OUTLINE_WIDTH = 1.5f;
    private static final float FONT_SIZE = 11f;

    private Consumer<Integer> onTabSelected;

    /**
     * Creates a new tab selector
     */
    public TabSelector(Vec2d position, float width, float height, String... tabNames) {
        this.position = position;
        this.width = width;
        this.height = height;
        this.activeTabIndex = 0;

        this.tabs = new ArrayList<>();
        for (String tab : tabNames) {
            this.tabs.add(tab);
        }

        this.tabHoverAnimations = new ArrayList<>();
        this.tabPositions = new ArrayList<>();
        this.tabWidths = new ArrayList<>();

        for (int i = 0; i < tabs.size(); i++) {
            this.tabHoverAnimations.add(new Animation(150, false, Easing.CUBIC_OUT));
            this.tabPositions.add(new Vec2d(0, 0));
            this.tabWidths.add(0f);
        }

        recalculateTabPositions();
    }

    /**
     * Recalculates tab positions to ensure proper centering
     */
    private void recalculateTabPositions() {
        MinecraftClient mc = MinecraftClient.getInstance();
        float screenWidth = mc.getWindow().getScaledWidth();

        long vg = NanoVGRenderer.getContext();
        if (vg == 0) return;

        float totalWidth = 0;

        // First calculate each tab's width
        for (int i = 0; i < tabs.size(); i++) {
            float tabWidth = calculateTabWidth(vg, tabs.get(i));
            tabWidths.set(i, tabWidth);
            totalWidth += tabWidth;
        }

        totalWidth += TAB_SPACING * (tabs.size() - 1);

        // Calculate the starting position for centered alignment
        float startX = screenWidth / 2 - totalWidth / 2;
        float y = (float) position.y;

        // Set each tab's position
        float currentX = startX;
        for (int i = 0; i < tabs.size(); i++) {
            tabPositions.set(i, new Vec2d(currentX, y));
            currentX += tabWidths.get(i) + TAB_SPACING;
        }
    }

    /**
     * Renders the tab selector
     */
    public void render(DrawContext context, int mouseX, int mouseY, float delta, long vg) {
        updateHoveredState(mouseX, mouseY);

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
    }

    /**
     * Calculates the width needed for a tab
     */
    private float calculateTabWidth(long vg, String label) {
        NanoVGRenderer.fontFace(vg, "default");
        NanoVGRenderer.fontSize(vg, FONT_SIZE);

        float[] bounds = NanoVGRenderer.textBounds(vg, 0, 0, label);
        float textWidth = bounds[2] - bounds[0];

        return textWidth + TAB_PADDING_X * 2;
    }

    /**
     * Renders a single tab button
     */
    private void renderTabButton(long vg, String label, float x, float y, float width, float height,
                                 boolean isActive, boolean isHovered) {
        Animation hoverAnim = tabHoverAnimations.get(tabs.indexOf(label));
        hoverAnim.setState(isHovered || isActive);
        float hoverProgress = (float) hoverAnim.getAnimationFactor();

        // Draw background
        NanoVGRenderer.beginPath(vg);
        NanoVGRenderer.roundedRect(vg, x, y, width, height, CORNER_RADIUS);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor bgColor = NVGColor.calloc(stack);

            if (isActive) {
                bgColor.r(0.16f);
                bgColor.g(0.16f);
                bgColor.b(0.18f);
                bgColor.a(0.96f);
            } else {
                bgColor.r(0.14f);
                bgColor.g(0.14f);
                bgColor.b(0.15f);
                bgColor.a(0.9f + 0.06f * hoverProgress);
            }

            NanoVG.nvgFillColor(vg, bgColor);
        }

        NanoVGRenderer.fill(vg);

        // Draw outline if active
        if (isActive) {
            NanoVGRenderer.beginPath(vg);
            NanoVGRenderer.roundedRect(vg, x, y, width, height, CORNER_RADIUS);

            try (MemoryStack stack = MemoryStack.stackPush()) {
                NVGColor outlineColor = ColorUtil.getNVGColor(ColorUtil.getClientColor(0, 255), stack);
                NanoVG.nvgStrokeWidth(vg, OUTLINE_WIDTH);
                NanoVG.nvgStrokeColor(vg, outlineColor);
            }

            NanoVGRenderer.stroke(vg);
        }

        // Draw label
        NanoVGRenderer.fontFace(vg, isActive ? "regular_bold" : "default");
        NanoVGRenderer.fontSize(vg, FONT_SIZE);
        NanoVGRenderer.textAlign(vg, NanoVG.NVG_ALIGN_CENTER | NanoVG.NVG_ALIGN_MIDDLE);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor textColor = NVGColor.calloc(stack);

            if (isActive) {
                textColor.r(1.0f);
                textColor.g(1.0f);
                textColor.b(1.0f);
                textColor.a(1.0f);
            } else {
                float baseAlpha = 0.65f;
                float targetAlpha = 0.9f;
                float alpha = baseAlpha + (targetAlpha - baseAlpha) * hoverProgress;

                textColor.r(0.85f + 0.15f * hoverProgress);
                textColor.g(0.85f + 0.15f * hoverProgress);
                textColor.b(0.85f + 0.15f * hoverProgress);
                textColor.a(alpha);
            }

            NanoVG.nvgFillColor(vg, textColor);
        }

        NanoVG.nvgText(vg, x + width / 2, y + height / 2, label);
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
            this.activeTabIndex = index;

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
        recalculateTabPositions();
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