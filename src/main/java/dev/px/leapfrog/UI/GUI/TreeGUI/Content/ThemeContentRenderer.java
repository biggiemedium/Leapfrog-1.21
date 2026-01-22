package dev.px.leapfrog.UI.GUI.TreeGUI.Content;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Setting.SettingHolder;
import dev.px.leapfrog.Util.Render.Color.AccentColor;
import dev.px.leapfrog.Util.Render.Color.ColorUtil;
import dev.px.leapfrog.Util.Render.NanoVG.NanoVGRenderer;
import org.lwjgl.nanovg.NVGColor;
import org.lwjgl.nanovg.NVGPaint;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.system.MemoryStack;

import java.awt.Color;

/**
 * Renderer for Theme content with tree structure (optimized & compact)
 */
public class ThemeContentRenderer extends ContentRenderer {

    private static final double COLOR_SWATCH_SIZE = 28;
    private static final double COLOR_SWATCH_RADIUS = 4;
    private static final double COLOR_ITEM_HEIGHT = 55;
    private static final double RECOMMENDATION_ITEM_HEIGHT = 38;
    private static final double COMBINED_PREVIEW_HEIGHT = 80;

    // Store rendered recommendation items for click handling (fixed array)
    private final RecommendationItem[] recommendationItems = new RecommendationItem[3];
    private int recommendationCount = 0;

    @Override
    public void render(double x, double y, double width, double height, SettingHolder item) {
        render(x, y, width, height, item, 0, 0);
    }

    public void render(double x, double y, double width, double height, SettingHolder item, double mouseX, double mouseY) {
        AccentColor currentTheme = Leapfrog.COLOR.getClientColor();

        recommendationCount = 0;

        double currentY = y + PADDING + 8 - scrollOffset;
        double startY = currentY;

        // Calculate tree line height
        double treeLineHeight = calculateThemeTreeLineHeight();

        // Render theme info section
        currentY = renderThemeInfoSection(x, currentY, currentTheme, treeLineHeight);

        // Combined color preview section
        currentY += 12;
        currentY = renderCombinedPreviewSection(x, currentY, width, currentTheme, y, height);

        // Color palette section
        currentY += 12;
        currentY = renderColorPaletteSection(x, currentY, width, currentTheme);

        // Recommended themes section
        currentY += 12;
        currentY = renderRecommendedThemesSection(x, currentY, width, currentTheme, mouseX, mouseY);

        maxScroll = Math.max(0, currentY - startY - height + PADDING * 2);
    }

    private double renderThemeInfoSection(double x, double currentY, AccentColor theme, double treeLineHeight) {
        Color accentMain = Leapfrog.COLOR.getClientColor().getMainColor();
        double accentBarX = x + ACCENT_BAR_OFFSET;
        double titleTextX = x + PADDING + TITLE_TEXT_OFFSET;

        // Vertical bar
        Leapfrog.NANOVG.drawLine((float) accentBarX, (float) currentY,
                (float) accentBarX, (float) (currentY + treeLineHeight), TREE_LINE_COLOR, 1.5f);

        // Title (smaller)
        Leapfrog.NANOVG.drawText(theme.getName(), (float) titleTextX, (float) (currentY + 6), 14, accentMain);
        currentY += 16;

        // Underline
        double underlineEndX = titleTextX + getTextWidth(theme.getName(), 14) + 30;
        Leapfrog.NANOVG.drawLine((float) accentBarX, (float) currentY, (float) underlineEndX, (float) currentY, TREE_LINE_COLOR, 1.5f);
        currentY += 6;

        // Metadata
        renderThemeMetadata(x, currentY, x + TREE_LINE_OFFSET, theme);
        return currentY + 20;
    }

    private void renderThemeMetadata(double x, double currentY, double lineX, AccentColor theme) {
        renderTreeItem(x, currentY, lineX, "Type", "Accent Color", TEXT_COLOR, true);
    }

    private double renderCombinedPreviewSection(double x, double currentY, double contentWidth, AccentColor theme, double clipY, double clipHeight) {
        Color accentMain = Leapfrog.COLOR.getClientColor().getMainColor();
        double accentBarX = x + ACCENT_BAR_OFFSET;
        double titleTextX = x + PADDING + TITLE_TEXT_OFFSET;

        // Calculate total height for tree line
        double sectionHeight = 14 + 10 + COMBINED_PREVIEW_HEIGHT;

        // Vertical bar
        Leapfrog.NANOVG.drawLine((float) accentBarX, (float) currentY,
                (float) accentBarX, (float) (currentY + sectionHeight), TREE_LINE_COLOR, 1.5f);

        // Title
        Leapfrog.NANOVG.drawText("Combined Preview", (float) titleTextX, (float) (currentY + 6), 11, accentMain);
        currentY += 14;

        // Underline
        double underlineEndX = titleTextX + getTextWidth("Combined Preview", 11) + 30;
        Leapfrog.NANOVG.drawLine((float) accentBarX, (float) currentY, (float) underlineEndX, (float) currentY, TREE_LINE_COLOR, 1.5f);
        currentY += 10;

        // Render combined preview with scissor bounds
        double previewX = x + PADDING + 20;
        double previewWidth = contentWidth - PADDING * 2 - 30;

        currentY = renderCombinedPreview(previewX, currentY, previewWidth, theme, x + TREE_LINE_OFFSET, clipY, clipHeight);

        return currentY;
    }

    private double renderCombinedPreview(double x, double y, double width, AccentColor theme, double treeLineX, double clipY, double clipHeight) {
        long vg = Leapfrog.NANOVG.getContext();

        // Tree structure
        double labelCenterY = y + 11;

        // Vertical line to this item
        Leapfrog.NANOVG.drawLine((float) treeLineX, (float) (y - 10),
                (float) treeLineX, (float) labelCenterY, TREE_LINE_COLOR, 1.0f);

        // Horizontal connector
        Leapfrog.NANOVG.drawLine((float) treeLineX, (float) labelCenterY,
                (float) (treeLineX + 8), (float) labelCenterY, TREE_LINE_COLOR, 1.0f);

        // Background container
        double containerHeight = COMBINED_PREVIEW_HEIGHT - 10;
        Leapfrog.NANOVG.drawRoundedRect((float) x, (float) y, (float) width, (float) containerHeight,
                3, new Color(30, 30, 35, 255));
        Leapfrog.NANOVG.drawRoundedRectOutline((float) x, (float) y, (float) width, (float) containerHeight,
                3, new Color(45, 45, 52, 255), 1.0f);

        // Label
        Leapfrog.NANOVG.drawText("Gradient Blend", (float) (x + 10), (float) (y + 9), 10, TEXT_COLOR);

        // Gradient preview area
        double gradientX = x + 10;
        double gradientY = y + 24;
        double gradientWidth = width - 20;
        double gradientHeight = containerHeight - 34;

        // Apply scissor for the gradient to respect clipping bounds
        Leapfrog.NANOVG.saveState();
        NanoVG.nvgScissor(vg, (float) gradientX, (float) Math.max(gradientY, clipY),
                (float) gradientWidth, (float) Math.min(gradientHeight, clipY + clipHeight - gradientY));

        // Get the 4 corner colors
        Color[] cornerColors = ColorUtil.getClientColorInterpolation();

        // Render 4-corner gradient with proper blending
        renderFourCornerGradient(vg, gradientX, gradientY, gradientWidth, gradientHeight,
                cornerColors[0], cornerColors[1], cornerColors[2], cornerColors[3]);

        Leapfrog.NANOVG.restoreState();

        // Border around gradient (outside scissor)
        Leapfrog.NANOVG.drawRoundedRectOutline((float) gradientX, (float) gradientY,
                (float) gradientWidth, (float) gradientHeight, 3,
                new Color(255, 255, 255, 40), 1.0f);

        return y + COMBINED_PREVIEW_HEIGHT;
    }

    /**
     * Renders a 4-corner gradient with proper color interpolation
     * color1 = top-left, color2 = top-right, color3 = bottom-left, color4 = bottom-right
     */
    private void renderFourCornerGradient(long vg, double x, double y, double width, double height,
                                          Color color1, Color color2, Color color3, Color color4) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            // Draw base rectangle
            NanoVG.nvgBeginPath(vg);
            NanoVG.nvgRoundedRect(vg, (float) x, (float) y, (float) width, (float) height, 3);

            // First diagonal gradient (top-left to bottom-right)
            NVGColor c1 = ColorUtil.getNVGColor(color1, stack);
            NVGColor c4 = ColorUtil.getNVGColor(color4, stack);
            NVGPaint paint1 = NVGPaint.calloc(stack);
            NanoVG.nvgLinearGradient(vg, (float) x, (float) y, (float) (x + width), (float) (y + height),
                    c1, c4, paint1);
            NanoVG.nvgFillPaint(vg, paint1);
            NanoVG.nvgFill(vg);

            // Second diagonal gradient (top-right to bottom-left) with blending
            NanoVG.nvgBeginPath(vg);
            NanoVG.nvgRoundedRect(vg, (float) x, (float) y, (float) width, (float) height, 3);

            NVGColor c2 = ColorUtil.getNVGColor(color2, stack);
            NVGColor c3 = ColorUtil.getNVGColor(color3, stack);
            NVGPaint paint2 = NVGPaint.calloc(stack);
            NanoVG.nvgLinearGradient(vg, (float) (x + width), (float) y, (float) x, (float) (y + height),
                    c2, c3, paint2);

            // Use lighter blend mode for better color mixing
            NanoVG.nvgGlobalCompositeOperation(vg, NanoVG.NVG_LIGHTER);
            NanoVG.nvgGlobalAlpha(vg, 0.5f);
            NanoVG.nvgFillPaint(vg, paint2);
            NanoVG.nvgFill(vg);

            // Reset blend mode
            NanoVG.nvgGlobalCompositeOperation(vg, NanoVG.NVG_SOURCE_OVER);
            NanoVG.nvgGlobalAlpha(vg, 1.0f);
        }
    }

    private double renderColorPaletteSection(double x, double currentY, double contentWidth, AccentColor theme) {
        Color accentMain = Leapfrog.COLOR.getClientColor().getMainColor();
        double accentBarX = x + ACCENT_BAR_OFFSET;
        double titleTextX = x + PADDING + TITLE_TEXT_OFFSET;

        // Calculate total height for tree line
        double sectionHeight = 14 + 10 + COLOR_ITEM_HEIGHT * 2;

        // Vertical bar
        Leapfrog.NANOVG.drawLine((float) accentBarX, (float) currentY,
                (float) accentBarX, (float) (currentY + sectionHeight), TREE_LINE_COLOR, 1.5f);

        // Title (smaller)
        Leapfrog.NANOVG.drawText("Color Palette", (float) titleTextX, (float) (currentY + 6), 11, accentMain);
        currentY += 14;

        // Underline
        double underlineEndX = titleTextX + getTextWidth("Color Palette", 11) + 30;
        Leapfrog.NANOVG.drawLine((float) accentBarX, (float) currentY, (float) underlineEndX, (float) currentY, TREE_LINE_COLOR, 1.5f);
        currentY += 10;

        // Render color items
        double colorX = x + PADDING + 20;
        double colorWidth = contentWidth - PADDING * 2 - 30;

        // Primary color
        currentY = renderColorItem(colorX, currentY, colorWidth, "Primary Color",
                theme.getMainColor(), x + TREE_LINE_OFFSET, false);

        // Secondary color
        currentY = renderColorItem(colorX, currentY, colorWidth, "Secondary Color",
                theme.getAlternativeColor(), x + TREE_LINE_OFFSET, true);

        return currentY;
    }

    private double renderRecommendedThemesSection(double x, double currentY, double contentWidth,
                                                  AccentColor currentTheme, double mouseX, double mouseY) {
        Color accentMain = Leapfrog.COLOR.getClientColor().getMainColor();
        double accentBarX = x + ACCENT_BAR_OFFSET;
        double titleTextX = x + PADDING + TITLE_TEXT_OFFSET;

        // Get recommendations (array)
        AccentColor[] recommendations = Leapfrog.COLOR.getRecommendationsBasedOff(currentTheme);

        // Count valid recommendations
        int validCount = 0;
        for (AccentColor rec : recommendations) {
            if (rec != null) validCount++;
        }

        if (validCount == 0) {
            return currentY;
        }

        // Calculate total height for tree line
        double sectionHeight = 14 + 10 + (RECOMMENDATION_ITEM_HEIGHT) * validCount;

        // Vertical bar
        Leapfrog.NANOVG.drawLine((float) accentBarX, (float) currentY,
                (float) accentBarX, (float) (currentY + sectionHeight), TREE_LINE_COLOR, 1.5f);

        // Title (smaller)
        Leapfrog.NANOVG.drawText("Recommended Themes", (float) titleTextX, (float) (currentY + 6), 11, accentMain);
        currentY += 14;

        // Underline
        double underlineEndX = titleTextX + getTextWidth("Recommended Themes", 11) + 30;
        Leapfrog.NANOVG.drawLine((float) accentBarX, (float) currentY, (float) underlineEndX, (float) currentY, TREE_LINE_COLOR, 1.5f);
        currentY += 10;

        // Render recommendation items
        double recX = x + PADDING + 20;
        double recWidth = contentWidth - PADDING * 2 - 30;

        int renderedIndex = 0;
        for (int i = 0; i < recommendations.length; i++) {
            AccentColor recTheme = recommendations[i];
            if (recTheme == null) continue;

            boolean isLast = (renderedIndex == validCount - 1);
            boolean isHovered = mouseX >= recX && mouseX <= recX + recWidth &&
                    mouseY >= currentY && mouseY <= currentY + RECOMMENDATION_ITEM_HEIGHT - 6;

            currentY = renderRecommendationItem(recX, currentY, recWidth, recTheme,
                    x + TREE_LINE_OFFSET, isLast, isHovered, mouseX, mouseY);
            renderedIndex++;
        }

        return currentY;
    }

    private double renderRecommendationItem(double x, double y, double width, AccentColor theme,
                                            double treeLineX, boolean isLast, boolean isHovered,
                                            double mouseX, double mouseY) {
        // Tree structure
        double labelCenterY = y + 9;

        // Vertical line
        if (!isLast) {
            // Draw from previous connection to next
            Leapfrog.NANOVG.drawLine((float) treeLineX, (float) (y - 10),
                    (float) treeLineX, (float) (y + RECOMMENDATION_ITEM_HEIGHT), TREE_LINE_COLOR, 1.0f);
        } else {
            // Last item - only draw to horizontal connector
            Leapfrog.NANOVG.drawLine((float) treeLineX, (float) (y - 10),
                    (float) treeLineX, (float) labelCenterY, TREE_LINE_COLOR, 1.0f);
        }

        // Horizontal connector
        Leapfrog.NANOVG.drawLine((float) treeLineX, (float) labelCenterY,
                (float) (treeLineX + 8), (float) labelCenterY, TREE_LINE_COLOR, 1.0f);

        // Background container
        Color bgColor = isHovered ? new Color(35, 35, 40, 255) : new Color(30, 30, 35, 255);
        Leapfrog.NANOVG.drawRoundedRect((float) x, (float) y, (float) width, (float) RECOMMENDATION_ITEM_HEIGHT - 6,
                3, bgColor);

        Color borderColor = isHovered ? new Color(55, 55, 65, 255) : new Color(45, 45, 52, 255);
        Leapfrog.NANOVG.drawRoundedRectOutline((float) x, (float) y, (float) width, (float) RECOMMENDATION_ITEM_HEIGHT - 6,
                3, borderColor, 1.0f);

        // Gradient bar preview
        double gradientX = x + 10;
        double gradientY = y + 8;
        double gradientWidth = 32;
        double gradientHeight = 16;

        renderSmallGradientBar(gradientX, gradientY, gradientWidth, gradientHeight, theme);

        // Theme name
        double nameX = gradientX + gradientWidth + 10;
        Leapfrog.NANOVG.drawText(theme.getName(), (float) nameX, (float) (y + 16), 9,
                isHovered ? TEXT_COLOR : TEXT_DIM);

        // Store for click handling
        if (recommendationCount < 3) {
            if (recommendationItems[recommendationCount] == null) {
                recommendationItems[recommendationCount] = new RecommendationItem();
            }
            RecommendationItem item = recommendationItems[recommendationCount];
            item.theme = theme;
            item.x = x;
            item.y = y;
            item.width = width;
            item.height = RECOMMENDATION_ITEM_HEIGHT - 6;
            recommendationCount++;
        }

        return y + RECOMMENDATION_ITEM_HEIGHT;
    }

    private void renderSmallGradientBar(double x, double y, double width, double height, AccentColor theme) {
        long vg = Leapfrog.NANOVG.getContext();

        Leapfrog.NANOVG.saveState();

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NanoVG.nvgBeginPath(vg);
            NanoVG.nvgRoundedRect(vg, (float) x, (float) y, (float) width, (float) height, 2);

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

            // Border
            NanoVG.nvgBeginPath(vg);
            NanoVG.nvgRoundedRect(vg, (float) x, (float) y, (float) width, (float) height, 2);

            NVGColor borderColor = NVGColor.calloc(stack);
            borderColor.r(1.0f);
            borderColor.g(1.0f);
            borderColor.b(1.0f);
            borderColor.a(0.15f);

            NanoVG.nvgStrokeWidth(vg, 1.0f);
            NanoVG.nvgStrokeColor(vg, borderColor);
            NanoVG.nvgStroke(vg);
        }

        Leapfrog.NANOVG.restoreState();
    }

    private double renderColorItem(double x, double y, double width, String label, Color color,
                                   double treeLineX, boolean isLast) {
        // Tree structure
        double labelCenterY = y + 9;

        // Vertical line - FIXED TO CONNECT ALL NODES LIKE RECOMMENDED THEMES
        if (!isLast) {
            // Draw from previous connection to next
            Leapfrog.NANOVG.drawLine((float) treeLineX, (float) (y - 10),
                    (float) treeLineX, (float) (y + COLOR_ITEM_HEIGHT), TREE_LINE_COLOR, 1.0f);
        } else {
            // Last item - only draw to horizontal connector
            Leapfrog.NANOVG.drawLine((float) treeLineX, (float) (y - 10),
                    (float) treeLineX, (float) labelCenterY, TREE_LINE_COLOR, 1.0f);
        }

        // Horizontal connector
        Leapfrog.NANOVG.drawLine((float) treeLineX, (float) labelCenterY,
                (float) (treeLineX + 8), (float) labelCenterY, TREE_LINE_COLOR, 1.0f);

        // Background container (compact)
        double containerHeight = COLOR_ITEM_HEIGHT - 10;
        Leapfrog.NANOVG.drawRoundedRect((float) x, (float) y, (float) width, (float) containerHeight,
                3, new Color(30, 30, 35, 255));
        Leapfrog.NANOVG.drawRoundedRectOutline((float) x, (float) y, (float) width, (float) containerHeight,
                3, new Color(45, 45, 52, 255), 1.0f);

        // Label (smaller)
        Leapfrog.NANOVG.drawText(label, (float) (x + 10), (float) (y + 9), 10, TEXT_COLOR);

        // Color swatch - MOVED UP
        double swatchX = x + 10;
        double swatchSize = COLOR_SWATCH_SIZE;
        // Moved up by positioning closer to label
        double swatchY = y + 15; // Moved up from previous calculation

        Leapfrog.NANOVG.drawRoundedRect(
                (float) swatchX,
                (float) swatchY,
                (float) swatchSize,
                (float) swatchSize,
                (float) COLOR_SWATCH_RADIUS,
                color
        );

        // Border around swatch
        Leapfrog.NANOVG.drawRoundedRectOutline(
                (float) swatchX,
                (float) swatchY,
                (float) swatchSize,
                (float) swatchSize,
                (float) COLOR_SWATCH_RADIUS,
                new Color(255, 255, 255, 40),
                1.0f
        );

        // Color info (compact) - position relative to swatch
        double infoX = swatchX + swatchSize + 10;

        // RGB values - vertically centered with swatch
        String rgbText = String.format("RGB(%d, %d, %d)",
                color.getRed(), color.getGreen(), color.getBlue());
        Leapfrog.NANOVG.drawText(rgbText, (float) infoX, (float) (swatchY + 8), 9, TEXT_COLOR);

        // Hex value
        String hexText = String.format("#%02X%02X%02X",
                color.getRed(), color.getGreen(), color.getBlue());
        Leapfrog.NANOVG.drawText(hexText, (float) infoX, (float) (swatchY + 20), 8, TEXT_DIM);

        return y + COLOR_ITEM_HEIGHT;
    }

    private double calculateThemeTreeLineHeight() {
        return 16 + 6 + 20;
    }

    /**
     * Handle clicks on recommended themes (optimized with array)
     */
    public boolean handleRecommendationClick(double mouseX, double mouseY, int button) {
        if (button != 0) return false;

        for (int i = 0; i < recommendationCount; i++) {
            RecommendationItem item = recommendationItems[i];
            if (mouseX >= item.x && mouseX <= item.x + item.width &&
                    mouseY >= item.y && mouseY <= item.y + item.height) {

                // Switch to the recommended theme
                Leapfrog.COLOR.setClientColor(item.theme);
                return true;
            }
        }

        return false;
    }

    @Override
    protected String getItemName(SettingHolder item) {
        return "Theme";
    }

    @Override
    protected double calculateTreeLineHeight(SettingHolder item) {
        return 0;
    }

    @Override
    protected void renderMetadata(double x, double currentY, double itemLineX, SettingHolder item) {
        // Not used for themes
    }

    // Reusable object to reduce GC pressure
    private static class RecommendationItem {
        AccentColor theme;
        double x, y, width, height;
    }
}