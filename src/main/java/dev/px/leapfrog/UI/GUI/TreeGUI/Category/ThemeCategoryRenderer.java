package dev.px.leapfrog.UI.GUI.TreeGUI.Category;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.Render.Color.AccentColor;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.nanovg.NVGColor;
import org.lwjgl.nanovg.NVGPaint;
import org.lwjgl.system.MemoryStack;

import java.awt.Color;
import java.util.*;

/**
 * Renderer for Theme category with tree structure
 */
public class ThemeCategoryRenderer extends TreeCategoryRenderer {

    private List<AccentColor> allThemes;

    // Animation
    private Map<String, Animation> themeHighlightAnimations = new HashMap<>();

    // Layout - following tree structure
    private static final double GRADIENT_BAR_HEIGHT = 16; // Changed from 18 to 16
    private static final double GRADIENT_BAR_RADIUS = 3;
    private static final double TOP_SPACING = 10;

    public ThemeCategoryRenderer() {
        allThemes = new ArrayList<>(Leapfrog.COLOR.getColors());

        // Initialize animations
        for (AccentColor theme : allThemes) {
            themeHighlightAnimations.put(theme.getName(), new Animation(300f, false, Easing.CUBIC_OUT));
        }
    }

    @Override
    public void updateHighlightAnimations() {
        AccentColor currentTheme = Leapfrog.COLOR.getClientColor();

        for (AccentColor theme : allThemes) {
            Animation highlightAnim = themeHighlightAnimations.get(theme.getName());
            if (highlightAnim != null) {
                highlightAnim.setState(theme.getName().equals(currentTheme.getName()));
            }
        }
    }

    @Override
    public double renderTree(double x, double currentY, double width, double clipTop, double clipBottom,
                             double mouseX, double mouseY) {
        long vg = Leapfrog.NANOVG.getContext();

        // Add top spacing to push themes down
        currentY += TOP_SPACING;
        double startY = currentY;

        // Render each theme with tree structure
        for (int i = 0; i < allThemes.size(); i++) {
            AccentColor theme = allThemes.get(i);
            boolean isLast = (i == allThemes.size() - 1);

            if (isVisible(currentY, clipTop, clipBottom)) {
                renderThemeNode(x + PADDING, currentY, width - PADDING * 2, theme,
                        isMouseOverRow(mouseX, mouseY, x, currentY, width), isLast, i);
            }
            currentY += ROW_HEIGHT;
        }

        return currentY;
    }

    private void renderThemeNode(double x, double y, double width, AccentColor theme, boolean hovered, boolean isLast, int index) {
        long vg = Leapfrog.NANOVG.getContext();
        Color accentMain = Leapfrog.COLOR.getClientColor().getMainColor();

        boolean isSelected = theme.getName().equals(Leapfrog.COLOR.getClientColor().getName());
        Animation highlightAnim = themeHighlightAnimations.get(theme.getName());
        double highlightFactor = highlightAnim != null ? highlightAnim.getAnimationFactor() : 0;

        // Background
        if (isSelected) {
            Leapfrog.NANOVG.drawRoundedRect((float) x, (float) y, (float) width, (float) ROW_HEIGHT, 3,
                    new Color(accentMain.getRed(), accentMain.getGreen(), accentMain.getBlue(), 30));
        } else if (hovered) {
            Leapfrog.NANOVG.drawRoundedRect((float) x, (float) y, (float) width, (float) ROW_HEIGHT, 3, ROW_HOVER);
        }

        // Highlight border animation
        if (highlightFactor > 0.01) {
            Color borderColor = new Color(
                    accentMain.getRed(),
                    accentMain.getGreen(),
                    accentMain.getBlue(),
                    (int) (60 * highlightFactor)
            );
            Leapfrog.NANOVG.drawRoundedRectOutline((float) x, (float) y, (float) width, (float) ROW_HEIGHT, 3, borderColor, 1.0f);
        }

        double currentX = x;

        // Draw tree lines
        drawTreeLines(x, y, 1, isLast, 1.0, highlightFactor);
        currentX += INDENT_SIZE;

        // Draw gradient bar - FIXED CENTERING
        double gradientX = currentX + 8;
        // This centers the gradient bar vertically in the row
        double gradientY = y + (ROW_HEIGHT - GRADIENT_BAR_HEIGHT) / 2.0;
        double gradientWidth = 60;

        renderGradientBar(gradientX, gradientY, gradientWidth, GRADIENT_BAR_HEIGHT, theme, isSelected);
        currentX += gradientWidth + 16;

        // Theme name
        Color textColor = isSelected ? accentMain : (hovered ? TEXT_COLOR : TEXT_DIM);
        NanoVG.nvgTextAlign(vg, NanoVG.NVG_ALIGN_LEFT | NanoVG.NVG_ALIGN_MIDDLE);
        Leapfrog.NANOVG.drawText(theme.getName(), (float) currentX, (float) (y + ROW_HEIGHT / 2), 10, textColor);
    }

    private void renderGradientBar(double x, double y, double width, double height, AccentColor theme, boolean selected) {
        long vg = Leapfrog.NANOVG.getContext();

        Leapfrog.NANOVG.saveState();

        try (MemoryStack stack = MemoryStack.stackPush()) {
            // Main gradient rectangle with varying corners for HUD-style look
            NanoVG.nvgBeginPath(vg);
            NanoVG.nvgRoundedRectVarying(vg, (float) x, (float) y, (float) width, (float) height,
                    (float) GRADIENT_BAR_RADIUS, (float) GRADIENT_BAR_RADIUS,
                    (float) GRADIENT_BAR_RADIUS, (float) GRADIENT_BAR_RADIUS);

            // Create gradient paint
            Color mainColor = theme.getMainColor();
            Color altColor = theme.getAlternativeColor();

            NVGColor startColor = NVGColor.calloc(stack);
            startColor.r(mainColor.getRed() / 255f);
            startColor.g(mainColor.getGreen() / 255f);
            startColor.b(mainColor.getBlue() / 255f);
            startColor.a(1.0f);

            NVGColor endColor = NVGColor.calloc(stack);
            endColor.r(altColor.getRed() / 255f);
            endColor.g(altColor.getGreen() / 255f);
            endColor.b(altColor.getBlue() / 255f);
            endColor.a(1.0f);

            NVGPaint paint = NVGPaint.calloc(stack);
            NanoVG.nvgLinearGradient(vg, (float) x, (float) y, (float) (x + width), (float) y,
                    startColor, endColor, paint);
            NanoVG.nvgFillPaint(vg, paint);
            NanoVG.nvgFill(vg);

            // Add subtle border
            NanoVG.nvgBeginPath(vg);
            NanoVG.nvgRoundedRectVarying(vg, (float) x, (float) y, (float) width, (float) height,
                    (float) GRADIENT_BAR_RADIUS, (float) GRADIENT_BAR_RADIUS,
                    (float) GRADIENT_BAR_RADIUS, (float) GRADIENT_BAR_RADIUS);

            NVGColor borderColor = NVGColor.calloc(stack);
            if (selected) {
                borderColor.r(1.0f);
                borderColor.g(1.0f);
                borderColor.b(1.0f);
                borderColor.a(0.4f);
            } else {
                borderColor.r(1.0f);
                borderColor.g(1.0f);
                borderColor.b(1.0f);
                borderColor.a(0.15f);
            }

            NanoVG.nvgStrokeWidth(vg, 1.0f);
            NanoVG.nvgStrokeColor(vg, borderColor);
            NanoVG.nvgStroke(vg);
        }

        Leapfrog.NANOVG.restoreState();
    }

    @Override
    public boolean handleTreeClick(double mouseX, double mouseY, double x, double currentY,
                                   double width, int button) {
        if (button != 0) return false; // Only handle left click

        // Add top spacing to match rendering
        currentY += TOP_SPACING;

        for (AccentColor theme : allThemes) {
            if (isMouseOverRow(mouseX, mouseY, x, currentY, width)) {
                Leapfrog.COLOR.setClientColor(theme);
                selectedItem = null; // Themes don't use SettingHolder

                if (contentPanel != null) {
                    contentPanel.resetScroll();
                }

                return true;
            }
            currentY += ROW_HEIGHT;
        }

        return false;
    }

    /**
     * Smooth scroll to a specific theme
     */
    public void scrollToTheme(AccentColor theme) {
        int index = allThemes.indexOf(theme);
        if (index >= 0) {
            scrollOffset = index * ROW_HEIGHT;
        }
    }
}