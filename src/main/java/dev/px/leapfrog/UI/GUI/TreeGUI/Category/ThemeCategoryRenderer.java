package dev.px.leapfrog. UI.GUI.TreeGUI. Category;

import dev.px. leapfrog. Leapfrog;

import java.awt.Color;

/**
 * Renderer for Theme category
 */
public class ThemeCategoryRenderer extends TreeCategoryRenderer {

    @Override
    public void updateHighlightAnimations() {
        // Theme doesn't have highlighting
    }

    @Override
    public double renderTree(double x, double currentY, double width, double clipTop, double clipBottom,
                             double mouseX, double mouseY) {
        Color accentMain = Leapfrog.COLOR.getClientColor().getMainColor();

        // Placeholder
        Leapfrog.NANOVG.drawText(
                "Theme customization coming soon.. .",
                (float) (x + PADDING + 4),
                (float) (currentY + 30),
                11,
                TEXT_DIM
        );

        return currentY + 50;
    }

    @Override
    public boolean handleTreeClick(double mouseX, double mouseY, double x, double currentY, double width, int button) {
        return false;
    }
}