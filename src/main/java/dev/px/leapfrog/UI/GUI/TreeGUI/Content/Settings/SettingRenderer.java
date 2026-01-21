package dev. px.  leapfrog.  UI.  GUI.  TreeGUI.  Content.  Settings;

import dev.px.leapfrog.  Leapfrog;
import dev.px. leapfrog.  Setting. Setting;

import java.awt.Color;

/**
 * Base class for rendering individual settings
 */
public abstract class SettingRenderer<T extends Setting<? >> {

    protected final Color TEXT_COLOR = new Color(220, 220, 225, 255);
    protected final Color TEXT_DIM = new Color(140, 140, 145, 255);
    protected final Color TREE_LINE_COLOR = new Color(60, 60, 70, 255);
    protected final Color SETTING_BG = new Color(28, 28, 34, 255);
    protected final Color SETTING_BORDER = new Color(45, 45, 52, 255);

    protected static final double SETTING_HEIGHT = 28;
    protected static final double PADDING = 12;

    /**
     * Render the setting
     * @return the height consumed by this setting
     */
    public abstract double render(double x, double y, double width, T setting, double mouseX, double mouseY);

    /**
     * Handle mouse click on this setting
     */
    public abstract boolean mouseClicked(double x, double y, double width, T setting, double mouseX, double mouseY, int button);

    /**
     * Get accent color
     */
    protected Color getAccentColor() {
        return Leapfrog.  COLOR. getClientColor().getMainColor();
    }

    /**
     * Check if mouse is over the setting
     */
    protected boolean isMouseOver(double mouseX, double mouseY, double x, double y, double width, double height) {
        return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
    }
}