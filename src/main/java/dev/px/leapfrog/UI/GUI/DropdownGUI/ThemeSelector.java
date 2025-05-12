package dev.px.leapfrog.UI.GUI.DropdownGUI;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import dev.px.leapfrog.Util.Render.Color.AccentColor;
import dev.px.leapfrog.Util.Render.Color.ColorUtil;
import dev.px.leapfrog.Util.Render.NanoVG.NanoVGRenderer;
import dev.px.leapfrog.Util.Render.RenderUtil;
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
 * Compact theme selector component
 */
public class ThemeSelector {
    private Vec2d position;
    private float width;
    private float height;

    private static final int THEMES_PER_ROW = 6;
    private static final float THEME_ITEM_SIZE = 48f;
    private static final float THEME_SPACING = 12f;
    private static final float HEADER_HEIGHT = 36f;
    private static final float CONTENT_PADDING = 12f;
    private static final float CONTAINER_PADDING = 15f;
    private static final float BORDER_WIDTH = 1.5f;
    private static final float CORNER_RADIUS = 6f;
    private static final int HOVER_ANIM_DURATION = 120;

    private int hoveredThemeIndex = -1;
    private int selectedThemeIndex = -1;

    private Map<AccentColor, Animation> hoverAnimations = new HashMap<>();
    private Map<AccentColor, Animation> selectAnimations = new HashMap<>();

    /**
     * Creates a theme selector
     */
    public ThemeSelector(Vec2d position, float width) {
        this.position = position;
        this.width = width;
        this.height = calculateHeight();

        initializeAnimations();
        findCurrentTheme();
    }

    /**
     * Initializes animations for all themes
     */
    private void initializeAnimations() {
        for (AccentColor theme : Leapfrog.COLOR.getColors()) {
            hoverAnimations.put(theme, new Animation(HOVER_ANIM_DURATION, false, Easing.CUBIC_OUT));
            selectAnimations.put(theme, new Animation(200, false, Easing.CUBIC_OUT));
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
                break;
            }
        }
    }

    /**
     * Calculates the total height needed for the theme grid
     */
    private float calculateHeight() {
        int themeCount = Leapfrog.COLOR.getColors().size();
        int rows = (int) Math.ceil(themeCount / (float) THEMES_PER_ROW);
        return HEADER_HEIGHT + CONTENT_PADDING + rows * (THEME_ITEM_SIZE + THEME_SPACING) + CONTENT_PADDING;
    }

    /**
     * Renders the theme selector
     */
    public void render(DrawContext context, int mouseX, int mouseY, float delta, long vg) {
        float x = (float) position.x;
        float y = (float) position.y;

        updateHoveredTheme(mouseX, mouseY);

        renderContainerBackground(vg, x + CONTAINER_PADDING, y + CONTAINER_PADDING,
                width - 2 * CONTAINER_PADDING, height - 2 * CONTAINER_PADDING);

        renderHeader(vg, x, y, width);

        renderThemeGrid(vg, x, y + HEADER_HEIGHT + CONTENT_PADDING, width);
    }

    /**
     * Renders the container background with client color outline
     */
    private void renderContainerBackground(long vg, float x, float y, float width, float height) {
        NanoVGRenderer.beginPath(vg);
        NanoVGRenderer.roundedRect(vg, x, y, width, height, CORNER_RADIUS);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor bgColor = NVGColor.calloc(stack);
            bgColor.r(0.14f);
            bgColor.g(0.14f);
            bgColor.b(0.15f);
            bgColor.a(0.92f);

            NanoVG.nvgFillColor(vg, bgColor);
        }

        NanoVGRenderer.fill(vg);

        NanoVGRenderer.beginPath(vg);
        NanoVGRenderer.roundedRect(vg, x, y, width, height, CORNER_RADIUS);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor startColor = ColorUtil.getNVGColor(ColorUtil.getClientColor(0, 220), stack);
            NVGColor endColor = ColorUtil.getNVGColor(ColorUtil.getClientColor(180, 220), stack);

            NanoVG.nvgStrokeWidth(vg, BORDER_WIDTH);

            NVGPaint paint = NVGPaint.calloc(stack);
            NanoVG.nvgLinearGradient(vg, x, y, x + width, y, startColor, endColor, paint);
            NanoVG.nvgStrokePaint(vg, paint);
        }

        NanoVGRenderer.stroke(vg);
    }

    /**
     * Renders the header with title
     */
    private void renderHeader(long vg, float x, float y, float width) {
        float headerX = x + CONTAINER_PADDING;
        float headerY = y + CONTAINER_PADDING;
        float headerWidth = width - 2 * CONTAINER_PADDING;

        NanoVGRenderer.fontFace(vg, "regular_bold");
        NanoVGRenderer.fontSize(vg, 14f);
        NanoVGRenderer.textAlign(vg, NanoVG.NVG_ALIGN_LEFT | NanoVG.NVG_ALIGN_MIDDLE);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor textColor = NVGColor.calloc(stack);
            textColor.r(1.0f);
            textColor.g(1.0f);
            textColor.b(1.0f);
            textColor.a(1.0f);

            NanoVG.nvgFillColor(vg, textColor);
        }

        NanoVG.nvgText(vg, headerX + 12, headerY + HEADER_HEIGHT/2, "Client Themes");

        NanoVGRenderer.fontFace(vg, "default");
        NanoVGRenderer.fontSize(vg, 11f);
        NanoVGRenderer.textAlign(vg, NanoVG.NVG_ALIGN_RIGHT | NanoVG.NVG_ALIGN_MIDDLE);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor textColor = NVGColor.calloc(stack);
            textColor.r(1.0f);
            textColor.g(1.0f);
            textColor.b(1.0f);
            textColor.a(0.7f);

            NanoVG.nvgFillColor(vg, textColor);
        }

        NanoVG.nvgText(vg, headerX + headerWidth - 12, headerY + HEADER_HEIGHT/2, "Click to Select");
    }

    /**
     * Renders the grid of themes
     */
    private void renderThemeGrid(long vg, float x, float y, float width) {
        List<AccentColor> themes = Leapfrog.COLOR.getColors();

        float gridWidth = THEMES_PER_ROW * THEME_ITEM_SIZE + (THEMES_PER_ROW - 1) * THEME_SPACING;
        float startX = x + (width - gridWidth) / 2;
        float startY = y;

        for (int i = 0; i < themes.size(); i++) {
            AccentColor theme = themes.get(i);

            int row = i / THEMES_PER_ROW;
            int col = i % THEMES_PER_ROW;

            float themeX = startX + col * (THEME_ITEM_SIZE + THEME_SPACING);
            float themeY = startY + row * (THEME_ITEM_SIZE + THEME_SPACING);

            boolean isHovered = i == hoveredThemeIndex;
            boolean isSelected = i == selectedThemeIndex;

            renderThemeItem(vg, theme, themeX, themeY, isHovered, isSelected);
        }
    }

    /**
     * Renders an individual theme item
     */
    private void renderThemeItem(long vg, AccentColor theme, float x, float y, boolean hovered, boolean selected) {
        Animation hoverAnim = hoverAnimations.get(theme);
        Animation selectAnim = selectAnimations.get(theme);

        hoverAnim.setState(hovered);
        selectAnim.setState(selected);

        float hoverProgress = (float)hoverAnim.getAnimationFactor();
        float selectProgress = (float)selectAnim.getAnimationFactor();

        float baseSize = THEME_ITEM_SIZE;
        float borderSize = 2f + 2f * selectProgress;
        float scaleEffect = hovered ? 0.05f * hoverProgress : 0f;
        float scaledSize = baseSize * (1f + scaleEffect);

        if (selected) {
            NanoVGRenderer.beginPath(vg);
            NanoVGRenderer.roundedRect(
                    vg,
                    x - borderSize + (baseSize - scaledSize) / 2,
                    y - borderSize + (baseSize - scaledSize) / 2,
                    scaledSize + borderSize * 2,
                    scaledSize + borderSize * 2,
                    4f
            );

            try (MemoryStack stack = MemoryStack.stackPush()) {
                NVGColor borderColor = ColorUtil.getNVGColor(ColorUtil.getClientColor(0, 200), stack);
                NanoVG.nvgFillColor(vg, borderColor);
            }

            NanoVGRenderer.fill(vg);
        }

        NanoVGRenderer.beginPath(vg);
        NanoVGRenderer.roundedRect(
                vg,
                x + (baseSize - scaledSize) / 2,
                y + (baseSize - scaledSize) / 2,
                scaledSize,
                scaledSize,
                4f
        );

        try (MemoryStack stack = MemoryStack.stackPush()) {
            Color startColor = theme.getMainColor();
            Color endColor = theme.getAlternativeColor();

            NVGColor nvgStartColor = NVGColor.calloc(stack);
            nvgStartColor.r(startColor.getRed() / 255f);
            nvgStartColor.g(startColor.getGreen() / 255f);
            nvgStartColor.b(startColor.getBlue() / 255f);
            nvgStartColor.a(1.0f);

            NVGColor nvgEndColor = NVGColor.calloc(stack);
            nvgEndColor.r(endColor.getRed() / 255f);
            nvgEndColor.g(endColor.getGreen() / 255f);
            nvgEndColor.b(endColor.getBlue() / 255f);
            nvgEndColor.a(1.0f);

            NVGPaint paint = NVGPaint.calloc(stack);
            NanoVG.nvgLinearGradient(
                    vg,
                    x + (baseSize - scaledSize) / 2,
                    y + (baseSize - scaledSize) / 2,
                    x + (baseSize - scaledSize) / 2 + scaledSize,
                    y + (baseSize - scaledSize) / 2 + scaledSize,
                    nvgStartColor,
                    nvgEndColor,
                    paint
            );
            NanoVG.nvgFillPaint(vg, paint);
        }

        NanoVGRenderer.fill(vg);

        if (hovered && hoverProgress > 0.5f) {
            String name = theme.getName();

            NanoVGRenderer.fontFace(vg, "default");
            NanoVGRenderer.fontSize(vg, 11f);

            float[] bounds = NanoVGRenderer.textBounds(vg, 0, 0, name);
            float tooltipWidth = bounds[2] - bounds[0] + 10;
            float tooltipHeight = 18f;

            float tooltipX = x + (THEME_ITEM_SIZE - tooltipWidth) / 2;
            float tooltipY = y - tooltipHeight - 5;

            NanoVGRenderer.beginPath(vg);
            NanoVGRenderer.roundedRect(vg, tooltipX, tooltipY, tooltipWidth, tooltipHeight, 3f);

            try (MemoryStack stack = MemoryStack.stackPush()) {
                NVGColor bgColor = NVGColor.calloc(stack);
                bgColor.r(0.1f);
                bgColor.g(0.1f);
                bgColor.b(0.1f);
                bgColor.a(0.9f * (hoverProgress - 0.5f) * 2);

                NanoVG.nvgFillColor(vg, bgColor);
            }

            NanoVGRenderer.fill(vg);

            NanoVGRenderer.textAlign(vg, NanoVG.NVG_ALIGN_CENTER | NanoVG.NVG_ALIGN_MIDDLE);

            try (MemoryStack stack = MemoryStack.stackPush()) {
                NVGColor textColor = NVGColor.calloc(stack);
                textColor.r(1.0f);
                textColor.g(1.0f);
                textColor.b(1.0f);
                textColor.a(0.9f * (hoverProgress - 0.5f) * 2);

                NanoVG.nvgFillColor(vg, textColor);
            }

            NanoVG.nvgText(vg, tooltipX + tooltipWidth / 2, tooltipY + tooltipHeight / 2, name);
        }
    }

    /**
     * Updates which theme is currently being hovered
     */
    private void updateHoveredTheme(int mouseX, int mouseY) {
        hoveredThemeIndex = -1;

        float contentX = (float) position.x + CONTAINER_PADDING;
        float contentY = (float) position.y + CONTAINER_PADDING;
        float contentWidth = width - 2 * CONTAINER_PADDING;
        float contentHeight = height - 2 * CONTAINER_PADDING;

        if (!RenderUtil.isMouseOver(contentX, contentY, contentWidth, contentHeight, mouseX, mouseY)) {
            return;
        }

        List<AccentColor> themes = Leapfrog.COLOR.getColors();

        float gridWidth = THEMES_PER_ROW * THEME_ITEM_SIZE + (THEMES_PER_ROW - 1) * THEME_SPACING;
        float startX = (float) position.x + (width - gridWidth) / 2;
        float startY = (float) position.y + HEADER_HEIGHT + CONTENT_PADDING;

        for (int i = 0; i < themes.size(); i++) {
            int row = i / THEMES_PER_ROW;
            int col = i % THEMES_PER_ROW;

            float themeX = startX + col * (THEME_ITEM_SIZE + THEME_SPACING);
            float themeY = startY + row * (THEME_ITEM_SIZE + THEME_SPACING);

            if (mouseX >= themeX && mouseX <= themeX + THEME_ITEM_SIZE &&
                    mouseY >= themeY && mouseY <= themeY + THEME_ITEM_SIZE) {
                hoveredThemeIndex = i;
                break;
            }
        }
    }

    /**
     * Handles mouse clicks to select themes
     */
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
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
}