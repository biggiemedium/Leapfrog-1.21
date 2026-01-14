package dev.px.leapfrog.UI.GUI.DropdownGUI;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.UI.Containers.Draggable;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Math.MathUtil;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import dev.px.leapfrog.Util.Render.Color.AccentColor;
import dev.px.leapfrog.Util.Render.Color.ColorUtil;
import dev.px.leapfrog.Util.Render.NanoVG.NanoVGRenderer;
import dev.px.leapfrog.Util.Render.RenderUtil;
import dev.px.leapfrog.Util.Interfaces.IScroll;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.nanovg.NVGColor;
import org.lwjgl.nanovg.NVGPaint;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.system.MemoryStack;

import java.awt.Color;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Compact, scrollable theme selector component
 */
public class ThemeSelector implements IScroll {
    private Vec2d position;
    private float width;
    private float height;
    private float visibleHeight;
    private float scaleDelay = 0f;
    private boolean hovered = false;

    private Draggable drag;

    /**
     * Layout constants
     */
    private static final int THEMES_PER_ROW = 6;
    private static final float THEME_ITEM_SIZE = 50f;
    private static final float THEME_SPACING = 7f;
    private static final float HEADER_HEIGHT = 15f;
    private static final float CONTENT_PADDING = 10f;
    private static final float CORNER_RADIUS = 4f;
    private static final float MAX_VISIBLE_ROWS = 6f;

    /**
     * Animation settings
     */
    private static final int HOVER_ANIM_DURATION = 150;
    private static final int SELECT_ANIM_DURATION = 250;
    private static final long SPINNER_SPEED = 3000;

    /**
     * Scroll settings
     */
    private float scrollOffset = 0f;
    private float maxScrollOffset = 0f;
    private Animation scrollAnimation = new Animation(300, false, Easing.CUBIC_OUT);
    private float targetScrollOffset = 0f;
    private static final float SCROLL_SENSITIVITY = 30f;
    private static final float SCROLLBAR_WIDTH = 3.0f;
    private static final float SCROLLBAR_PADDING = 2.0f;

    /**
     * State tracking
     */
    private int hoveredThemeIndex = -1;
    private int selectedThemeIndex = -1;
    private long startTime = System.currentTimeMillis();
    private boolean draggingScrollbar = false;
    private float scrollDragStartY = 0;
    private float scrollDragStartOffset = 0;
    private boolean expanded = true;

    /**
     * Animation maps
     */
    private Map<AccentColor, Animation> hoverAnimations = new HashMap<>();
    private Map<AccentColor, Animation> selectAnimations = new HashMap<>();
    private Animation expandAnimation;

    /**
     * Creates a theme selector
     */
    public ThemeSelector(Vec2d position, float width) {
        this.position = position;
        this.width = 400f;
        this.drag = new Draggable();
        this.expandAnimation = new Animation(250, true, Easing.CUBIC_OUT);

        initializeAnimations();
        findCurrentTheme();

        this.height = calculateHeight();
        updateMaxScrollOffset();
    }

    /**
     * Initializes animations for all themes
     */
    private void initializeAnimations() {
        for (AccentColor theme : Leapfrog.COLOR.getColors()) {
            hoverAnimations.put(theme, new Animation(HOVER_ANIM_DURATION, false, Easing.CUBIC_OUT));
            selectAnimations.put(theme, new Animation(SELECT_ANIM_DURATION, false, Easing.CUBIC_OUT));
        }
    }

    /**
     * Finds and sets the currently selected theme
     */
    private void findCurrentTheme() {
        AccentColor currentTheme = Leapfrog.COLOR.getClientColor();
        List<AccentColor> themes = Leapfrog.COLOR.getColors();

        for (int i = 0; i < themes.size(); i++) {
            if (themes.get(i).getName().equals(currentTheme.getName())) {
                selectedThemeIndex = i;
                selectAnimations.get(themes.get(i)).setState(true);
                scrollToTheme(i);
                break;
            }
        }
    }

    /**
     * Calculates the total height needed for the visible area
     */
    private float calculateHeight() {
        float totalContentHeight = calculateTotalContentHeight();
        visibleHeight = Math.min(totalContentHeight, MAX_VISIBLE_ROWS * (THEME_ITEM_SIZE + THEME_SPACING));

        if (expanded) {
            float animFactor = (float) expandAnimation.getAnimationFactor();
            return HEADER_HEIGHT + visibleHeight * animFactor;
        } else {
            return HEADER_HEIGHT;
        }
    }

    /**
     * Calculates total content height without animation
     */
    private float calculateTotalContentHeight() {
        int themeCount = Leapfrog.COLOR.getColors().size();
        int rows = (int) Math.ceil(themeCount / (float) THEMES_PER_ROW);
        return rows * (THEME_ITEM_SIZE + THEME_SPACING) + CONTENT_PADDING * 2;
    }

    /**
     * Updates the maximum scroll offset based on content height
     */
    private void updateMaxScrollOffset() {
        float totalContentHeight = calculateTotalContentHeight() - CONTENT_PADDING;
        maxScrollOffset = Math.max(0, totalContentHeight - visibleHeight);
    }

    /**
     * Scrolls to make the specified theme visible
     */
    private void scrollToTheme(int themeIndex) {
        int row = themeIndex / THEMES_PER_ROW;
        float targetY = row * (THEME_ITEM_SIZE + THEME_SPACING) + CONTENT_PADDING;

        float rowCenter = targetY + THEME_ITEM_SIZE / 2;
        float visibleCenter = visibleHeight / 2;

        targetScrollOffset = Math.max(0, Math.min(maxScrollOffset, rowCenter - visibleCenter));
        scrollOffset = targetScrollOffset;
    }

    public void setHovered(boolean hovered) {
        this.hovered = hovered;
    }

    public boolean isMouseOver(double mouseX, double mouseY) {
        return RenderUtil.isMouseOver(position.x, position.y, width, height, mouseX, mouseY);
    }

    /**
     * Standard render method - delegates to render with animation
     */
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        render(context, mouseX, mouseY, delta, NanoVGRenderer.getContext(), 1.0);
    }

    /**
     * Renders the theme selector
     */
    public void render(DrawContext context, int mouseX, int mouseY, float delta, long vg) {
        render(context, mouseX, mouseY, delta, vg, 1.0);
    }

    /**
     * Renders the theme selector with scaling animation
     */
    public void render(DrawContext context, int mouseX, int mouseY, float delta, long vg, double masterProgress) {
        this.drag.updateDragging(position, mouseX, mouseY);

        float x = (float) position.x;
        float y = (float) position.y;

        double scaleProgress = calculateStaggeredProgress(masterProgress, scaleDelay);
        float scale = (float) scaleProgress;

        if (scale <= 0.01f) {
            return;
        }

        if (scrollAnimation.getState()) {
            scrollOffset = (float) scrollAnimation.getCurrent(scrollOffset, targetScrollOffset);
            if (scrollAnimation.getAnimationFactor() >= 0.99) {
                scrollAnimation.setState(false);
                scrollOffset = targetScrollOffset;
            }
        }

        this.height = calculateHeight();
        updateHoveredTheme(mouseX, mouseY);

        NanoVGRenderer.save(vg);

        float centerX = x + width / 2;
        float centerY = y + height / 2;

        NanoVGRenderer.translate(vg, centerX, centerY);
        NanoVGRenderer.scale(vg, scale, scale);
        NanoVGRenderer.translate(vg, -centerX, -centerY);

        double animFactor = expandAnimation.getAnimationFactor();
        float expandedHeight = (float) (visibleHeight * animFactor);
        float totalRenderHeight = HEADER_HEIGHT + expandedHeight;

        if (expandedHeight > 0.01f) {
            renderExpandedBackground(vg, x, y, width, totalRenderHeight);
        } else {
            renderHeaderBackground(vg, x, y, width, HEADER_HEIGHT);
        }

        renderOutline(vg, x, y, width, totalRenderHeight);

        if (hovered) {
            renderGlow(vg, x, y, width, HEADER_HEIGHT);
        }

        renderHeader(vg, x, y);

        if (expandedHeight > 0.01f) {
            float contentY = y + HEADER_HEIGHT;
            float contentHeight = expandedHeight;

            NanoVGRenderer.scissor(vg, x, contentY, width, contentHeight);
            renderThemeGrid(vg, x, contentY - scrollOffset, width);
            NanoVGRenderer.resetScissor(vg);

            if (maxScrollOffset > 0 && expandAnimation.getAnimationFactor() > 0.5) {
                renderScrollbar(vg, x, contentY, width, contentHeight);
            }
        }

        NanoVGRenderer.restore(vg);
    }

    /**
     * Calculates staggered animation progress
     */
    private double calculateStaggeredProgress(double masterProgress, float delay) {
        if (masterProgress <= delay) return 0;

        double frameProgress = (masterProgress - delay) / (1.0 - delay);
        return Math.min(1.0, frameProgress);
    }

    /**
     * Renders expanded background like other categories
     */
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
        NanoVGRenderer.roundedRectVarying(vg, x, y, width, HEADER_HEIGHT, CORNER_RADIUS, CORNER_RADIUS, 0, 0);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor startColor = ColorUtil.getNVGColor(ColorUtil.getClientColor(0, 255), stack);
            NVGColor endColor = ColorUtil.getNVGColor(ColorUtil.getClientColor(270, 255), stack);

            NVGPaint paint = NVGPaint.calloc(stack);
            NanoVG.nvgLinearGradient(vg, x, y, x + width, y, startColor, endColor, paint);
            NanoVG.nvgFillPaint(vg, paint);
        }

        NanoVGRenderer.fill(vg);
    }

    /**
     * Renders header background when collapsed
     */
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

    /**
     * Renders outline like other categories
     */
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

            NanoVG.nvgStrokeWidth(vg, 1.0f);
            NanoVG.nvgStrokeColor(vg, borderColor);
        }

        NanoVGRenderer.stroke(vg);
    }

    /**
     * Renders glow effect when hovered
     */
    private void renderGlow(long vg, float x, float y, float width, float height) {
        NanoVGRenderer.beginPath(vg);
        NanoVGRenderer.roundedRect(vg, x, y, width, height, CORNER_RADIUS);

        NanoVGRenderer.glow(vg, x, y, width, height, 8.0f,
                ColorUtil.applyOpacity(ColorUtil.getClientColorInterpolation()[0], 100));
    }

    /**
     * Renders scrollbar for content navigation
     */
    private void renderScrollbar(long vg, float x, float y, float width, float visibleHeight) {
        if (maxScrollOffset <= 0) return;

        float totalContentHeight = calculateTotalContentHeight();
        float scrollbarHeight = (visibleHeight / totalContentHeight) * visibleHeight;
        scrollbarHeight = Math.max(20, scrollbarHeight);

        float scrollRatio = scrollOffset / maxScrollOffset;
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

    /**
     * Renders the header with elegant title and expand indicator
     */
    private void renderHeader(long vg, float x, float y) {
        NanoVGRenderer.fontFace(vg, "regular_bold");
        NanoVGRenderer.fontSize(vg, 12f);
        NanoVGRenderer.textAlign(vg, NanoVG.NVG_ALIGN_CENTER | NanoVG.NVG_ALIGN_MIDDLE);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor textColor = NVGColor.calloc(stack);
            textColor.r(1.0f);
            textColor.g(1.0f);
            textColor.b(1.0f);
            textColor.a(1.0f);

            NanoVG.nvgFillColor(vg, textColor);
        }

        float centerX = x + width / 2;
        float centerY = y + HEADER_HEIGHT / 2;
        NanoVG.nvgText(vg, centerX, centerY, "Theme Selection");

        if (Leapfrog.COLOR.getColors().size() > 0) {
            renderExpandIndicator(vg, x, y);
        }

        NanoVGRenderer.textAlign(vg, NanoVG.NVG_ALIGN_LEFT | NanoVG.NVG_ALIGN_TOP);
    }

    /**
     * Renders expand/collapse indicator arrow
     */
    private void renderExpandIndicator(long vg, float x, float y) {
        float size = 6f;
        float arrowX = x + width - size - 5;
        float arrowY = y + HEADER_HEIGHT / 2;

        NanoVGRenderer.beginPath(vg);

        if (expanded) {
            NanoVG.nvgMoveTo(vg, arrowX - size / 2, arrowY + size / 4);
            NanoVG.nvgLineTo(vg, arrowX, arrowY - size / 4);
            NanoVG.nvgLineTo(vg, arrowX + size / 2, arrowY + size / 4);
        } else {
            NanoVG.nvgMoveTo(vg, arrowX - size / 2, arrowY - size / 4);
            NanoVG.nvgLineTo(vg, arrowX, arrowY + size / 4);
            NanoVG.nvgLineTo(vg, arrowX + size / 2, arrowY - size / 4);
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

    /**
     * Renders the grid of theme options
     */
    private void renderThemeGrid(long vg, float startX, float startY, float containerWidth) {
        List<AccentColor> themes = Leapfrog.COLOR.getColors();

        float gridWidth = THEMES_PER_ROW * THEME_ITEM_SIZE + (THEMES_PER_ROW - 1) * THEME_SPACING;

        float gridX = startX + (containerWidth - gridWidth) / 2;
        float gridY = startY + CONTENT_PADDING;

        float rotationProgress = (float)((System.currentTimeMillis() - startTime) % SPINNER_SPEED) / SPINNER_SPEED;
        float rotationAngle = rotationProgress * 360f;

        for (int i = 0; i < themes.size(); i++) {
            AccentColor theme = themes.get(i);

            int row = i / THEMES_PER_ROW;
            int col = i % THEMES_PER_ROW;

            float themeX = gridX + col * (THEME_ITEM_SIZE + THEME_SPACING);
            float themeY = gridY + row * (THEME_ITEM_SIZE + THEME_SPACING);

            boolean isHovered = i == hoveredThemeIndex;
            boolean isSelected = i == selectedThemeIndex;

            renderThemeItem(vg, theme, themeX, themeY, isHovered, isSelected, rotationAngle);
        }
    }

    /**
     * Renders an individual theme item with spinning gradient.json
     */
    private void renderThemeItem(long vg, AccentColor theme, float x, float y,
                                 boolean hovered, boolean selected, float rotationAngle) {
        Animation hoverAnim = hoverAnimations.get(theme);
        Animation selectAnim = selectAnimations.get(theme);

        hoverAnim.setState(hovered);
        selectAnim.setState(selected);

        float hoverProgress = (float)hoverAnim.getAnimationFactor();
        float selectProgress = (float)selectAnim.getAnimationFactor();

        float selectionRing = 2f * selectProgress;

        NanoVGRenderer.save(vg);

        if (selected) {
            NanoVGRenderer.beginPath(vg);
            NanoVGRenderer.roundedRect(vg,
                    x - selectionRing - 1f,
                    y - selectionRing - 1f,
                    THEME_ITEM_SIZE + selectionRing * 2 + 2f,
                    THEME_ITEM_SIZE + selectionRing * 2 + 2f,
                    CORNER_RADIUS + selectionRing);

            try (MemoryStack stack = MemoryStack.stackPush()) {
                Color mainColor = theme.getMainColor();

                NVGColor ringColor = NVGColor.calloc(stack);
                ringColor.r(mainColor.getRed() / 255f);
                ringColor.g(mainColor.getGreen() / 255f);
                ringColor.b(mainColor.getBlue() / 255f);
                ringColor.a(0.8f);

                NanoVG.nvgFillColor(vg, ringColor);
            }

            NanoVGRenderer.fill(vg);
        }

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NanoVGRenderer.beginPath(vg);
            NanoVGRenderer.roundedRect(vg, x, y, THEME_ITEM_SIZE, THEME_ITEM_SIZE, CORNER_RADIUS);

            NVGPaint paint = NVGPaint.calloc(stack);
            float centerX = x + THEME_ITEM_SIZE/2;
            float centerY = y + THEME_ITEM_SIZE/2;

            float angle = (float)Math.toRadians(rotationAngle);
            float radius = THEME_ITEM_SIZE * 0.7f;

            Color mainColor = theme.getMainColor();
            Color altColor = theme.getAlternativeColor();

            float[] mainHSB = Color.RGBtoHSB(mainColor.getRed(), mainColor.getGreen(), mainColor.getBlue(), null);
            float[] altHSB = Color.RGBtoHSB(altColor.getRed(), altColor.getGreen(), altColor.getBlue(), null);

            mainHSB[1] = Math.min(1.0f, mainHSB[1] * 1.2f);
            altHSB[1] = Math.min(1.0f, altHSB[1] * 1.2f);

            mainColor = new Color(Color.HSBtoRGB(mainHSB[0], mainHSB[1], mainHSB[2]));
            altColor = new Color(Color.HSBtoRGB(altHSB[0], altHSB[1], altHSB[2]));

            float cos = (float)Math.cos(angle);
            float sin = (float)Math.sin(angle);

            NVGColor startColor = ColorUtil.getNVGColor(mainColor, stack);
            NVGColor endColor = ColorUtil.getNVGColor(altColor, stack);

            NanoVG.nvgLinearGradient(vg,
                    centerX - radius * cos, centerY - radius * sin,
                    centerX + radius * cos, centerY + radius * sin,
                    startColor, endColor, paint);

            NanoVG.nvgFillPaint(vg, paint);
            NanoVG.nvgFill(vg);

            NanoVGRenderer.beginPath(vg);
            NanoVGRenderer.roundedRect(vg, x, y, THEME_ITEM_SIZE, THEME_ITEM_SIZE, CORNER_RADIUS);

            NVGPaint crossPaint = NVGPaint.calloc(stack);
            NanoVG.nvgLinearGradient(vg,
                    centerX + radius * sin, centerY - radius * cos,
                    centerX - radius * sin, centerY + radius * cos,
                    endColor, startColor, crossPaint);

            NanoVG.nvgGlobalAlpha(vg, 0.7f);
            NanoVG.nvgFillPaint(vg, crossPaint);
            NanoVG.nvgFill(vg);
            NanoVG.nvgGlobalAlpha(vg, 1.0f);
        }

        float nameHeight = THEME_ITEM_SIZE / 4;

        NanoVGRenderer.beginPath(vg);
        NanoVGRenderer.roundedRectVarying(vg,
                x - 1,
                y + THEME_ITEM_SIZE - nameHeight - 1,
                THEME_ITEM_SIZE + 2,
                nameHeight + 2,
                0, 0, CORNER_RADIUS, CORNER_RADIUS);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor bgColor = NVGColor.calloc(stack);
            bgColor.r(0.1f);
            bgColor.g(0.1f);
            bgColor.b(0.1f);
            bgColor.a(0.8f + 0.2f * hoverProgress);

            NanoVG.nvgFillColor(vg, bgColor);
        }

        NanoVGRenderer.fill(vg);

        NanoVGRenderer.fontFace(vg, "regular_bold");
        NanoVGRenderer.fontSize(vg, 9f);
        NanoVGRenderer.textAlign(vg, NanoVG.NVG_ALIGN_CENTER | NanoVG.NVG_ALIGN_MIDDLE);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor textColor = NVGColor.calloc(stack);
            textColor.r(1.0f);
            textColor.g(1.0f);
            textColor.b(1.0f);
            textColor.a(0.9f + 0.1f * hoverProgress);

            NanoVG.nvgFillColor(vg, textColor);
        }

        float nameY = y + THEME_ITEM_SIZE - (nameHeight / 2);
        float nameX = x + THEME_ITEM_SIZE / 2;

        String name = theme.getName();
        if (name.length() > 9) {
            name = name.substring(0, 8) + "...";
        }

        NanoVG.nvgText(vg, nameX, nameY, name);

        NanoVGRenderer.textAlign(vg, NanoVG.NVG_ALIGN_LEFT | NanoVG.NVG_ALIGN_TOP);

        if (selected) {
            float checkSize = 14f;
            float checkX = x + 2;
            float checkY = y + 2;

            drawCheckmarkBadge(vg, checkX, checkY, checkSize);
        }

        NanoVGRenderer.restore(vg);
    }

    /**
     * Draws a checkmark badge to indicate selection
     */
    private void drawCheckmarkBadge(long vg, float x, float y, float size) {
        NanoVGRenderer.beginPath(vg);
        NanoVGRenderer.circle(vg, x + size/2, y + size/2, size/2);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor bgColor = NVGColor.calloc(stack);
            bgColor.r(0.1f);
            bgColor.g(0.1f);
            bgColor.b(0.1f);
            bgColor.a(0.7f);

            NanoVG.nvgFillColor(vg, bgColor);
        }

        NanoVGRenderer.fill(vg);

        NanoVGRenderer.beginPath(vg);

        float centerX = x + size/2;
        float centerY = y + size/2;

        NanoVG.nvgMoveTo(vg, centerX - size/4, centerY);
        NanoVG.nvgLineTo(vg, centerX - size/10, centerY + size/4);
        NanoVG.nvgLineTo(vg, centerX + size/3, centerY - size/4);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor checkColor = NVGColor.calloc(stack);
            checkColor.r(1f);
            checkColor.g(1f);
            checkColor.b(1f);
            checkColor.a(1f);

            NanoVG.nvgStrokeWidth(vg, 1.5f);
            NanoVG.nvgStrokeColor(vg, checkColor);
            NanoVG.nvgLineCap(vg, NanoVG.NVG_ROUND);
            NanoVG.nvgLineJoin(vg, NanoVG.NVG_ROUND);
        }

        NanoVGRenderer.stroke(vg);
    }

    /**
     * Updates which theme is currently being hovered
     */
    private void updateHoveredTheme(int mouseX, int mouseY) {
        hoveredThemeIndex = -1;

        float x = (float) position.x;
        float y = (float) position.y + HEADER_HEIGHT;

        if (!expanded || !RenderUtil.isMouseOver(x, y, width, height - HEADER_HEIGHT, mouseX, mouseY) ||
                expandAnimation.getAnimationFactor() < 0.5) {
            return;
        }

        List<AccentColor> themes = Leapfrog.COLOR.getColors();

        float gridWidth = THEMES_PER_ROW * THEME_ITEM_SIZE + (THEMES_PER_ROW - 1) * THEME_SPACING;
        float gridX = x + (width - gridWidth) / 2;
        float gridY = y + CONTENT_PADDING - scrollOffset;

        for (int i = 0; i < themes.size(); i++) {
            int row = i / THEMES_PER_ROW;
            int col = i % THEMES_PER_ROW;

            float themeX = gridX + col * (THEME_ITEM_SIZE + THEME_SPACING);
            float themeY = gridY + row * (THEME_ITEM_SIZE + THEME_SPACING);

            if (themeY + THEME_ITEM_SIZE < y || themeY > y + height - HEADER_HEIGHT) {
                continue;
            }

            if (mouseX >= themeX && mouseX <= themeX + THEME_ITEM_SIZE &&
                    mouseY >= themeY && mouseY <= themeY + THEME_ITEM_SIZE) {
                hoveredThemeIndex = i;
                break;
            }
        }
    }

    /**
     * Handles mouse scrolling for navigation
     */
    @Override
    public void onScroll(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        float x = (float) position.x;
        float y = (float) position.y;

        if (!expanded || !RenderUtil.isMouseOver(x, y, width, height, mouseX, mouseY) ||
                expandAnimation.getAnimationFactor() < 0.5) {
            return;
        }

        targetScrollOffset -= verticalAmount * SCROLL_SENSITIVITY;
        targetScrollOffset = Math.max(0, Math.min(maxScrollOffset, targetScrollOffset));

        scrollAnimation.setState(true);
    }

    /**
     * Handles mouse clicks to select themes, control scrollbar, and toggle expansion
     */
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        /**
         * Handle header clicks for dragging and expansion
         */
        if (RenderUtil.isMouseOver(position.x, position.y, width, HEADER_HEIGHT, mouseX, mouseY)) {
            if (button == 0) {
                this.drag.dragging = true;
                this.drag.dragPositions = new Vec2d(mouseX - position.x, mouseY - position.y);
            } else if (button == 1) {
                expanded = !expanded;
                expandAnimation.setState(expanded);
                return true;
            }
            return true;
        }

        if (!expanded || expandAnimation.getAnimationFactor() < 0.5) {
            return false;
        }

        float x = (float) position.x;
        float y = (float) position.y + HEADER_HEIGHT;
        float visibleHeight = height - HEADER_HEIGHT;

        /**
         * Handle scrollbar interaction
         */
        if (maxScrollOffset > 0 && mouseX >= x + width - SCROLLBAR_WIDTH - SCROLLBAR_PADDING &&
                mouseX <= x + width - SCROLLBAR_PADDING && mouseY >= y && mouseY <= y + visibleHeight) {

            float totalContentHeight = calculateTotalContentHeight();
            float scrollbarHeight = (visibleHeight / totalContentHeight) * visibleHeight;
            scrollbarHeight = Math.max(20, scrollbarHeight);

            float scrollRatio = scrollOffset / maxScrollOffset;
            float scrollableSpace = visibleHeight - scrollbarHeight;
            float scrollbarY = y + (scrollRatio * scrollableSpace);

            if (mouseY >= scrollbarY && mouseY <= scrollbarY + scrollbarHeight) {
                draggingScrollbar = true;
                scrollDragStartY = (float) mouseY;
                scrollDragStartOffset = scrollOffset;
                return true;
            }

            if (mouseY >= y && mouseY < scrollbarY) {
                targetScrollOffset = Math.max(0, scrollOffset - visibleHeight * 0.8f);
                scrollAnimation.setState(true);
                return true;
            }

            if (mouseY > scrollbarY + scrollbarHeight && mouseY <= y + visibleHeight) {
                targetScrollOffset = Math.min(maxScrollOffset, scrollOffset + visibleHeight * 0.8f);
                scrollAnimation.setState(true);
                return true;
            }
        }

        /**
         * Handle theme selection
         */
        if (button == 0 && hoveredThemeIndex != -1) {
            List<AccentColor> themes = Leapfrog.COLOR.getColors();

            if (selectedThemeIndex >= 0 && selectedThemeIndex < themes.size()) {
                selectAnimations.get(themes.get(selectedThemeIndex)).setState(false);
            }

            selectedThemeIndex = hoveredThemeIndex;
            selectAnimations.get(themes.get(selectedThemeIndex)).setState(true);

            Leapfrog.COLOR.setClientColor(themes.get(selectedThemeIndex));
            return true;
        }

        return false;
    }

    /**
     * Handles mouse release events
     */
    public void mouseReleased(double mouseX, double mouseY, int button) {
        this.drag.dragging = false;
        draggingScrollbar = false;
    }

    /**
     * Handles mouse movement for scrollbar dragging
     */
    public void mouseMoved(double mouseX, double mouseY) {
        if (draggingScrollbar && maxScrollOffset > 0) {
            float dragDelta = (float) mouseY - scrollDragStartY;

            float visibleHeight = height - HEADER_HEIGHT;
            float totalContentHeight = calculateTotalContentHeight();
            float scrollbarHeight = (visibleHeight / totalContentHeight) * visibleHeight;
            scrollbarHeight = Math.max(20, scrollbarHeight);

            float scrollableHeight = visibleHeight - scrollbarHeight;
            float scrollDelta = dragDelta / scrollableHeight * maxScrollOffset;

            scrollOffset = MathUtil.clamp(scrollDragStartOffset + scrollDelta, 0, maxScrollOffset);
        }
    }

    /**
     * Handles mouse drag events
     */
    public void mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        mouseMoved(mouseX, mouseY);
    }

    /**
     * Gets the height of the theme selector
     */
    public float getHeight() {
        return height;
    }

    /**
     * Sets the position of the theme selector
     */
    public void setPosition(Vec2d position) {
        this.position = position;
    }

    /**
     * Gets the position of the theme selector
     */
    public Vec2d getPosition() {
        return position;
    }

    /**
     * Gets the width of the theme selector
     */
    public float getWidth() {
        return width;
    }

    /**
     * Sets the scale delay for staggered animations
     */
    public void setScaleDelay(float delay) {
        this.scaleDelay = delay;
    }

    public float getScaleDelay() {
        return scaleDelay;
    }

    /**
     * Gets whether this component is expanded
     */
    public boolean isExpanded() {
        return expanded;
    }
}