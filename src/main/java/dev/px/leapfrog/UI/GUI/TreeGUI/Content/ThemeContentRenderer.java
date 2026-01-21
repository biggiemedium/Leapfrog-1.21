package dev.px.leapfrog.UI.GUI. TreeGUI.Content;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Setting.SettingHolder;

import java.awt.Color;

/**
 * Renderer for Theme content
 */
public class ThemeContentRenderer extends ContentRenderer {

    @Override
    public void render(double x, double y, double width, double height, SettingHolder item) {
        double currentY = y + PADDING + 8 - scrollOffset;

        Color accentMain = Leapfrog.COLOR.getClientColor().getMainColor();

        // Placeholder for theme settings
        Leapfrog.NANOVG.drawText(
                "Theme Settings",
                (float) (x + PADDING),
                (float) currentY,
                16,
                accentMain
        );

        currentY += 30;

        Leapfrog.NANOVG.drawText(
                "Theme customization coming soon.. .",
                (float) (x + PADDING),
                (float) currentY,
                11,
                TEXT_DIM
        );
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
        // Theme doesn't have metadata yet
    }
}