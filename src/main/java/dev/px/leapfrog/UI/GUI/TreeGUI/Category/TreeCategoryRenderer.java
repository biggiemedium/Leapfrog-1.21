package dev.px.leapfrog.UI.GUI.TreeGUI.Category;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Setting.SettingHolder;
import dev.px.leapfrog.UI.GUI.TreeGUI.TreeContentPanel;
import net.minecraft.util.Identifier;
import org.lwjgl.nanovg.NanoVG;

import java.awt.Color;
import java.util.HashMap;
import java.util.Map;

/**
 * Base class for rendering tree categories (Module, Element, Theme)
 */
public abstract class TreeCategoryRenderer {

    protected TreeContentPanel contentPanel;
    protected SettingHolder selectedItem = null;
    protected double scrollOffset = 0;
    protected double maxScroll = 0;

    // Image handles cache
    protected static Map<String, Integer> imageCache = new HashMap<>();
    protected static final int ICON_SIZE = 12;
    protected static final int DROPDOWN_SIZE = 8;

    // Colors
    protected final Color SIDEBAR_BG = new Color(16, 16, 20, 255);
    protected final Color TEXT_COLOR = new Color(220, 220, 225, 255);
    protected final Color TEXT_DIM = new Color(140, 140, 145, 255);
    protected final Color ROW_HOVER = new Color(32, 32, 38, 255);
    protected final Color TREE_LINE_COLOR = new Color(60, 60, 70, 255);

    // Layout constants
    protected static final double ROW_HEIGHT = 22;
    protected static final double INDENT_SIZE = 14;
    protected static final double TREE_LINE_OFFSET = 6;
    protected static final double SCROLL_SPEED = 15;
    protected static final double PADDING = 6;

    /**
     * Render the tree content and return the final Y position
     */
    public abstract double renderTree(double x, double y, double width, double clipTop, double clipBottom,
                                      double mouseX, double mouseY);

    /**
     * Handle tree click events
     */
    public abstract boolean handleTreeClick(double mouseX, double mouseY, double x, double currentY,
                                            double width, int button);

    /**
     * Update highlight animations
     */
    public abstract void updateHighlightAnimations();

    /**
     * Calculate and update maxScroll based on content height
     */
    public void updateMaxScroll(double contentHeight, double viewportHeight) {
        maxScroll = Math.max(0, contentHeight - viewportHeight);
    }

    /**
     * Load an image icon from resources
     */
    protected int loadIcon(String iconName) {
        if (imageCache.containsKey(iconName)) {
            return imageCache.get(iconName);
        }

        // Convert to lowercase for the file path (Minecraft identifiers must be lowercase)
        String iconPath = iconName.toLowerCase();
        Identifier iconIdentifier = Identifier.of("leapfrog", "textures/icons/" + iconPath + ".png");
        int imageHandle = Leapfrog.NANOVG.createImage(iconIdentifier.toString(), false);

        if (imageHandle != 0) {
            imageCache.put(iconName, imageHandle);
        } else {
            Leapfrog.LOGGER.error("Failed to load icon: " + iconIdentifier);
        }

        return imageHandle;
    }

    /**
     * Draw an image icon with color tinting
     */
    protected void drawIcon(int imageHandle, float x, float y, float size, Color tintColor) {
        if (imageHandle == 0) return;

        long vg = Leapfrog.NANOVG.getContext();

        // Create image pattern
        org.lwjgl.nanovg.NVGPaint paint = org.lwjgl.nanovg.NVGPaint.create();
        NanoVG.nvgImagePattern(vg, x, y, size, size, 0, imageHandle, 1.0f, paint);

        // Apply color tint
        NanoVG.nvgBeginPath(vg);
        NanoVG.nvgRect(vg, x, y, size, size);

        // Set global alpha for tinting
        NanoVG.nvgGlobalAlpha(vg, tintColor.getAlpha() / 255.0f);
        NanoVG.nvgFillPaint(vg, paint);
        NanoVG.nvgFill(vg);
        NanoVG.nvgGlobalAlpha(vg, 1.0f);
    }

    protected void renderNode(double x, double y, double width, String text, int indent, boolean expanded,
                              boolean hovered, boolean expandable, SettingHolder item, boolean isLast,
                              double animFactor, double highlightFactor) {
        Color accentMain = Leapfrog.COLOR.getClientColor().getMainColor();
        int alpha = (int) (255 * animFactor);

        // Background
        if (item != null && selectedItem == item) {
            Leapfrog.NANOVG.drawRoundedRect((float) x, (float) y, (float) width, (float) ROW_HEIGHT, 3,
                    new Color(accentMain.getRed(), accentMain.getGreen(), accentMain.getBlue(), (int) (30 * animFactor)));
        } else if (hovered) {
            Leapfrog.NANOVG.drawRoundedRect((float) x, (float) y, (float) width, (float) ROW_HEIGHT, 3,
                    withAlpha(ROW_HOVER, alpha));
        }

        double currentX = x;

        // Tree lines with highlight
        if (indent > 0) {
            drawTreeLines(x, y, indent, isLast, animFactor, highlightFactor);
            currentX += indent * INDENT_SIZE;
        }

        // Expand icon (use dropdown.png for subcategories)
        if (expandable) {
            Color iconColor = highlightFactor > 0.01 ?
                    blendColors(TEXT_DIM, accentMain, highlightFactor * 0.5) : TEXT_DIM;
            iconColor = withAlpha(hovered ? accentMain : iconColor, alpha);

            if (indent == 1) {
                // Subcategory - use dropdown.png
                int dropdownIcon = loadIcon("dropdown");
                if (dropdownIcon != 0) {
                    Leapfrog.NANOVG.saveState();
                    float iconX = (float) currentX;
                    float iconY = (float) (y + ROW_HEIGHT / 2 - DROPDOWN_SIZE / 2);

                    if (!expanded) {
                        // Rotate 90 degrees right when collapsed
                        Leapfrog.NANOVG.translate(iconX + DROPDOWN_SIZE / 2, iconY + DROPDOWN_SIZE / 2);
                        Leapfrog.NANOVG.rotate((float) Math.toRadians(-90));
                        drawIcon(dropdownIcon, -DROPDOWN_SIZE / 2, -DROPDOWN_SIZE / 2, DROPDOWN_SIZE, iconColor);
                    } else {
                        // Down (V) when expanded
                        drawIcon(dropdownIcon, iconX, iconY, DROPDOWN_SIZE, iconColor);
                    }

                    Leapfrog.NANOVG.restoreState();
                } else {
                    // Fallback to text icon
                    Leapfrog.NANOVG.drawCenteredText(expanded ? "▾" : "▸", (float) currentX, (float) (y + ROW_HEIGHT / 2), 9, iconColor);
                }
            } else {
                // Top-level category - use text arrow
                Leapfrog.NANOVG.drawCenteredText(expanded ? "▾" : "▸", (float) currentX, (float) (y + ROW_HEIGHT / 2), 9, iconColor);
            }

            // Move subcategory text to the right of dropdown, keep module text at original position
            if (indent == 1) {
                currentX += DROPDOWN_SIZE + 10;  // Subcategory - move right
            } else {
                currentX += 14;  // Module - original spacing
            }
        } else if (indent > 0) {
            currentX += 4;
        }

        // Text - only highlight if selected
        Color baseTextColor = indent == 0 ? (hovered ? TEXT_COLOR : TEXT_DIM) :
                indent == 1 ? (hovered ? TEXT_COLOR : TEXT_DIM) :
                        (hovered ? TEXT_COLOR : TEXT_DIM);

        // Only apply accent color if this item is selected
        if (item != null && selectedItem == item) {
            baseTextColor = accentMain;
        }

        int fontSize = indent == 0 ? 11 : 10;

        long vg = Leapfrog.NANOVG.getContext();
        NanoVG.nvgTextAlign(vg, NanoVG.NVG_ALIGN_LEFT | NanoVG.NVG_ALIGN_MIDDLE);
        Leapfrog.NANOVG.drawText(text, (float) currentX, (float) (y + ROW_HEIGHT / 2), fontSize, withAlpha(baseTextColor, alpha));

        // Toggle indicator
        if (item != null && item.isToggled()) {
            Leapfrog.NANOVG.drawCircle((float) (x + width - 8), (float) (y + ROW_HEIGHT / 2), 3,
                    withAlpha(accentMain, alpha));
        }
    }

    protected void drawTreeLines(double x, double y, int indent, boolean isLast, double animFactor, double highlightFactor) {
        Color baseLineColor = TREE_LINE_COLOR;
        Color accentMain = Leapfrog.COLOR.getClientColor().getMainColor();

        Color lineColor = highlightFactor > 0.01 ?
                blendColors(baseLineColor, accentMain, highlightFactor * 0.8) : baseLineColor;
        lineColor = withAlpha(lineColor, (int) (lineColor.getAlpha() * animFactor));

        for (int i = 1; i <= indent; i++) {
            double lineX = x + (i - 1) * INDENT_SIZE + TREE_LINE_OFFSET;
            if (i < indent || !isLast) {
                Leapfrog.NANOVG.drawLine((float) lineX, (float) y, (float) lineX, (float) (y + ROW_HEIGHT), lineColor, 1.0f);
            } else {
                Leapfrog.NANOVG.drawLine((float) lineX, (float) y, (float) lineX, (float) (y + ROW_HEIGHT / 2), lineColor, 1.0f);
            }
            if (i == indent) {
                Leapfrog.NANOVG.drawLine((float) lineX, (float) (y + ROW_HEIGHT / 2), (float) (lineX + 8),
                        (float) (y + ROW_HEIGHT / 2), lineColor, 1.0f);
            }
        }
    }

    protected boolean isVisible(double y, double top, double bottom) {
        return y + ROW_HEIGHT >= top && y <= bottom;
    }

    protected boolean isMouseOverRow(double mx, double my, double x, double y, double w) {
        return mx >= x && mx <= x + w && my >= y && my <= y + ROW_HEIGHT;
    }

    protected Color blendColors(Color color1, Color color2, double factor) {
        int r = (int) (color1.getRed() * (1 - factor) + color2.getRed() * factor);
        int g = (int) (color1.getGreen() * (1 - factor) + color2.getGreen() * factor);
        int b = (int) (color1.getBlue() * (1 - factor) + color2.getBlue() * factor);
        int a = (int) (color1.getAlpha() * (1 - factor) + color2.getAlpha() * factor);
        return new Color(r, g, b, a);
    }

    protected Color withAlpha(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
    }

    // Getters/Setters
    public void setContentPanel(TreeContentPanel contentPanel) {
        this.contentPanel = contentPanel;
    }

    public SettingHolder getSelectedItem() {
        return selectedItem;
    }

    public double getScrollOffset() {
        return scrollOffset;
    }

    public double getMaxScroll() {
        return maxScroll;
    }

    public void setScrollOffset(double offset) {
        this.scrollOffset = Math.max(0, Math.min(maxScroll, offset));
    }

    /**
     * Cleanup image resources
     */
    public static void cleanup() {
        for (Integer imageHandle : imageCache.values()) {
            if (imageHandle != 0) {
                Leapfrog.NANOVG.deleteImage(imageHandle);
            }
        }
        imageCache.clear();
    }
}