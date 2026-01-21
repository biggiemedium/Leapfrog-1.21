package dev.px.leapfrog.UI.GUI.TreeGUI.Content;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Setting.SettingHolder;

import java.awt.Color;

/**
 * Base class for rendering content in the TreeGUI
 */
public abstract class ContentRenderer {

    // Colors
    protected final Color CONTENT_BG = new Color(22, 22, 27, 255);
    protected final Color TEXT_COLOR = new Color(220, 220, 225, 255);
    protected final Color TEXT_DIM = new Color(140, 140, 145, 255);
    protected final Color TREE_LINE_COLOR = new Color(60, 60, 70, 255);

    // Layout constants
    protected static final double PADDING = 12;
    protected static final double ACCENT_BAR_OFFSET = 8;
    protected static final double TREE_LINE_OFFSET = 24;
    protected static final double METADATA_INDENT = 16;
    protected static final double TITLE_TEXT_OFFSET = 14; // Module name offset from left (reduced from 18)

    protected double scrollOffset = 0;
    protected double maxScroll = 0;

    /**
     * Render the content for the given item
     *
     * @param x      Content area X position
     * @param y      Content area Y position
     * @param width  Content area width
     * @param height Content area height
     * @param item   The item to render
     */
    public abstract void render(double x, double y, double width, double height, SettingHolder item);

    /**
     * Render with mouse coordinates (for hover effects)
     */
    public void render(double x, double y, double width, double height, SettingHolder item, double mouseX, double mouseY) {
        render(x, y, width, height, item);
    }

    /**
     * Get the name to display for this item
     */
    protected abstract String getItemName(SettingHolder item);

    /**
     * Calculate the total tree line height for this item
     */
    protected abstract double calculateTreeLineHeight(SettingHolder item);

    /**
     * Render the metadata items for this content
     */
    protected abstract void renderMetadata(double x, double currentY, double lineX, SettingHolder item);

    /**
     * Render the title section with accent bar and underline
     */
    protected double renderTitle(double x, double y, String title, double treeLineHeight) {
        Color accentMain = Leapfrog.COLOR.getClientColor().getMainColor();
        double currentY = y;
        double accentBarX = x + ACCENT_BAR_OFFSET;
        double titleTextX = x + PADDING + TITLE_TEXT_OFFSET;

        // Vertical accent bar on the left (spans entire content height)
        Leapfrog.NANOVG.drawLine(
                (float) accentBarX, (float) currentY,
                (float) accentBarX, (float) (currentY + treeLineHeight),
                TREE_LINE_COLOR, 1.5f
        );

        // Title text (moved down slightly)
        Leapfrog.NANOVG.drawText(
                title,
                (float) titleTextX,
                (float) (currentY + 8),
                16,
                accentMain
        );

        currentY += 20; // Increased from 18 for more space

        // Underline under title - connected to vertical bar
        double underlineStartX = accentBarX;
        double underlineEndX = titleTextX + getTextWidth(title, 16) + 40; // +40 for extra length
        Leapfrog.NANOVG.drawLine(
                (float) underlineStartX, (float) currentY,
                (float) underlineEndX, (float) currentY,
                TREE_LINE_COLOR, 1.5f
        );

        return currentY + 8; // Small gap
    }

    /**
     * Render a tree item (metadata row)
     */
    protected void renderTreeItem(double x, double y, double lineX, String label, String value, Color valueColor, boolean isLast) {
        // Vertical line extension (if not last)
        if (!isLast) {
            Leapfrog.NANOVG.drawLine(
                    (float) lineX, (float) y,
                    (float) lineX, (float) (y + 22),
                    TREE_LINE_COLOR, 1.0f
            );
        } else {
            // Half vertical line for last item
            Leapfrog.NANOVG.drawLine(
                    (float) lineX, (float) y,
                    (float) lineX, (float) (y + 11),
                    TREE_LINE_COLOR, 1.0f
            );
        }

        // Horizontal connector line (├─ or └─)
        Leapfrog.NANOVG.drawLine(
                (float) lineX, (float) (y + 11),
                (float) (lineX + 8), (float) (y + 11),
                TREE_LINE_COLOR, 1.0f
        );

        // Label (indented further right)
        double labelX = x + PADDING + 4 + METADATA_INDENT;
        Leapfrog.NANOVG.drawText(
                label,
                (float) labelX,
                (float) (y + 12),
                10,
                TEXT_DIM
        );

        // Value (tighter spacing - no colon, minimal gap)
        float labelWidth = getTextWidth(label, 10);
        Leapfrog.NANOVG.drawText(
                value,
                (float) (labelX + labelWidth + 6), // Reduced gap from ~10px to 6px
                (float) (y + 12),
                10,
                valueColor
        );
    }

    /**
     * Get text width approximation
     */
    protected float getTextWidth(String text, float fontSize) {
        return text.length() * fontSize * 0.55f;
    }

    /**
     * Get scroll offset
     */
    public double getScrollOffset() {
        return scrollOffset;
    }

    /**
     * Set scroll offset
     */
    public void setScrollOffset(double offset) {
        this.scrollOffset = Math.max(0, Math.min(maxScroll, offset));
    }

    /**
     * Get max scroll
     */
    public double getMaxScroll() {
        return maxScroll;
    }

    /**
     * Reset scroll
     */
    public void resetScroll() {
        scrollOffset = 0;
    }
}