package dev. px.leapfrog.UI.GUI.TreeGUI.Content;

import dev.px.leapfrog.Leapfrog;
import dev.px. leapfrog.Setting.SettingHolder;

import java.awt.Color;

/**
 * Renderer for Element (HUD) content
 */
public class ElementContentRenderer extends ContentRenderer {

    @Override
    public void render(double x, double y, double width, double height, SettingHolder item) {
        double currentY = y + PADDING + 8 - scrollOffset;
        double startY = currentY;

        // Calculate tree line height
        double treeLineHeight = calculateTreeLineHeight(item);

        // Render title section
        currentY = renderTitle(x, currentY, getItemName(item), treeLineHeight);

        // Render metadata with tree line offset
        double lineX = x + TREE_LINE_OFFSET;
        renderMetadata(x, currentY, lineX, item);

        // Update max scroll
        maxScroll = Math.max(0, (currentY + 44) - startY - height + PADDING * 2); // 2 rows * 22px
    }

    @Override
    protected String getItemName(SettingHolder item) {
        return item.getClass().getSimpleName();
    }

    @Override
    protected double calculateTreeLineHeight(SettingHolder item) {
        // Title + underline + gap + Type (22) + Status (11 half)
        return 28 + 22 + 11; // Increased from 26
    }

    @Override
    protected void renderMetadata(double x, double currentY, double lineX, SettingHolder item) {
        Color accentMain = Leapfrog.COLOR.getClientColor().getMainColor();

        // Type
        renderTreeItem(x, currentY, lineX, "Type", "HUD Element", TEXT_COLOR, false);
        currentY += 22;

        // Status
        String status = item.isToggled() ? "Enabled" : "Disabled";
        Color statusColor = item.isToggled() ? accentMain : TEXT_DIM;
        renderTreeItem(x, currentY, lineX, "Status", status, statusColor, true);
    }
}