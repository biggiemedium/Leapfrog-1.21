package dev.px.leapfrog.UI.GUI.TreeGUI;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Setting.SettingHolder;
import dev.px.leapfrog.UI.GUI.TreeGUI.Content.ContentRenderer;
import dev.px.leapfrog.UI.GUI.TreeGUI.Content.ElementContentRenderer;
import dev.px.leapfrog.UI.GUI.TreeGUI.Content.ModuleContentRenderer;
import dev.px.leapfrog.UI.GUI.TreeGUI.Content.ThemeContentRenderer;
import dev.px.leapfrog.Util.Render.NanoVG.NanoVGRenderer;

import java.awt.Color;

/**
 * Content panel that displays selected module/element information
 * Uses renderer pattern for different content types
 */
public class TreeContentPanel {

    private final TreeFrame parentFrame;

    // Renderers
    private final ModuleContentRenderer moduleRenderer;
    private final ElementContentRenderer elementRenderer;
    private final ThemeContentRenderer themeRenderer;

    // Colors
    private final Color CONTENT_BG = new Color(22, 22, 27, 255);
    private final Color TEXT_DIM = new Color(140, 140, 145, 255);

    private static final double SCROLL_SPEED = 15;

    // Track current category
    private String currentCategory = "Module";

    public TreeContentPanel(TreeFrame parentFrame) {
        this.parentFrame = parentFrame;
        this.moduleRenderer = new ModuleContentRenderer();
        this.elementRenderer = new ElementContentRenderer();
        this.themeRenderer = new ThemeContentRenderer();
    }

    public void render(SettingHolder selectedItem) {
        double contentX = parentFrame.getX() + parentFrame.getSidebarWidth() + 1;
        double contentY = parentFrame.getY();
        double contentWidth = parentFrame.getWidth() - parentFrame.getSidebarWidth() - 1;
        double contentHeight = parentFrame.getHeight();

        // Background
        Leapfrog.NANOVG.drawRect((float) contentX, (float) contentY, (float) contentWidth, (float) contentHeight, CONTENT_BG);

        // Top accent
        Color accentMain = Leapfrog.COLOR.getClientColor().getMainColor();
        Leapfrog.NANOVG.drawRect((float) contentX, (float) contentY, (float) contentWidth, 1,
                new Color(accentMain.getRed(), accentMain.getGreen(), accentMain.getBlue(), 15));

        // Check if we're in Theme category - always render theme content
        if (currentCategory.equals("Theme")) {
            Leapfrog.NANOVG.saveState();

            // Apply scissor for content area
            NanoVGRenderer.scissor(Leapfrog.NANOVG.getContext(), (float) contentX, (float) contentY, (float) contentWidth, (float) contentHeight);

            // Get mouse coordinates from TreeFrame
            double mouseX = parentFrame.getMouseX();
            double mouseY = parentFrame.getMouseY();

            // Always render theme content (pass null as item since themes don't use SettingHolder)
            themeRenderer.render(contentX, contentY, contentWidth, contentHeight, null, mouseX, mouseY);

            Leapfrog.NANOVG.restoreState();

            // Scrollbar (outside scissor)
            renderScrollbar(contentX, contentY, contentWidth, contentHeight, themeRenderer);
        } else if (selectedItem == null) {
            renderEmptyState(contentX, contentY, contentWidth, contentHeight);
        } else {
            Leapfrog.NANOVG.saveState();

            // Apply scissor for content area
            NanoVGRenderer.scissor(Leapfrog.NANOVG.getContext(), (float) contentX, (float) contentY, (float) contentWidth, (float) contentHeight);

            // Get appropriate renderer
            ContentRenderer renderer = getRenderer(selectedItem);

            // Get mouse coordinates from TreeFrame
            double mouseX = parentFrame.getMouseX();
            double mouseY = parentFrame.getMouseY();

            // Pass mouse coords to renderer
            renderer.render(contentX, contentY, contentWidth, contentHeight, selectedItem, mouseX, mouseY);

            Leapfrog.NANOVG.restoreState();

            // Scrollbar (outside scissor)
            renderScrollbar(contentX, contentY, contentWidth, contentHeight, renderer);
        }
    }

    /**
     * Get the appropriate renderer for the given item
     */
    private ContentRenderer getRenderer(SettingHolder item) {
        if (item instanceof Module) {
            return moduleRenderer;
        } else {
            return elementRenderer;
        }
    }

    private void renderEmptyState(double x, double y, double width, double height) {
        Leapfrog.NANOVG.drawCenteredText(
                "Right-click a module to view details",
                (float) (x + width / 2),
                (float) (y + height / 2),
                11,
                TEXT_DIM
        );
    }

    public boolean keyPressed(int keyCode, int scanCode, int modifiers, SettingHolder selectedItem) {
        if (selectedItem instanceof Module) {
            return moduleRenderer.keyPressed(keyCode, scanCode, modifiers);
        }
        return false;
    }

    public boolean charTyped(char character, int modifiers, SettingHolder selectedItem) {
        if (selectedItem instanceof Module) {
            return moduleRenderer.charTyped(character, modifiers);
        }
        return false;
    }

    private void renderScrollbar(double x, double y, double width, double height, ContentRenderer renderer) {
        double maxScroll = renderer.getMaxScroll();
        if (maxScroll <= 0) return;

        double scrollOffset = renderer.getScrollOffset();
        double scrollbarWidth = 3;
        double thumbHeight = Math.max(20, height * (height / (height + maxScroll)));
        double thumbY = y + ((height - thumbHeight) * (scrollOffset / maxScroll));

        Color accentMain = Leapfrog.COLOR.getClientColor().getMainColor();
        Leapfrog.NANOVG.drawRoundedRect(
                (float) (x + width - scrollbarWidth - 3), (float) thumbY,
                (float) scrollbarWidth, (float) thumbHeight,
                1.5f,
                new Color(accentMain.getRed(), accentMain.getGreen(), accentMain.getBlue(), 80)
        );
    }


    public boolean mouseScrolled(double mouseX, double mouseY, double amount, SettingHolder selectedItem) {
        double contentX = parentFrame.getX() + parentFrame.getSidebarWidth() + 1;
        double contentY = parentFrame.getY();
        double contentWidth = parentFrame.getWidth() - parentFrame.getSidebarWidth() - 1;
        double contentHeight = parentFrame.getHeight();

        if (mouseX >= contentX && mouseX <= contentX + contentWidth &&
                mouseY >= contentY && mouseY <= contentY + contentHeight) {

            ContentRenderer renderer;
            if (currentCategory.equals("Theme")) {
                renderer = themeRenderer;
            } else if (selectedItem != null) {
                renderer = getRenderer(selectedItem);
            } else {
                return false;
            }

            double newOffset = renderer.getScrollOffset() - amount * SCROLL_SPEED;
            renderer.setScrollOffset(newOffset);
            return true;
        }

        return false;
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button, SettingHolder selectedItem) {
        double contentX = parentFrame.getX() + parentFrame.getSidebarWidth() + 1;
        double contentY = parentFrame.getY();
        double contentWidth = parentFrame.getWidth() - parentFrame.getSidebarWidth() - 1;
        double contentHeight = parentFrame.getHeight();

        if (mouseX >= contentX && mouseX <= contentX + contentWidth &&
                mouseY >= contentY && mouseY <= contentY + contentHeight) {

            // Handle theme recommendation clicks
            if (currentCategory.equals("Theme")) {
                return themeRenderer.handleRecommendationClick(mouseX, mouseY, button);
            }

            // Handle module setting clicks
            if (selectedItem instanceof Module) {
                return moduleRenderer.handleSettingClick(mouseX, mouseY, button);
            }
        }

        return false;
    }

    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY, SettingHolder selectedItem) {
        if (selectedItem instanceof Module) {
            return moduleRenderer.handleMouseDragged(mouseX, mouseY);
        }
        return false;
    }

    public boolean mouseReleased(double mouseX, double mouseY, int button, SettingHolder selectedItem) {
        if (selectedItem instanceof Module) {
            return moduleRenderer.handleMouseReleased(mouseX, mouseY, button);
        }
        return false;
    }

    public void resetScroll() {
        moduleRenderer.resetScroll();
        elementRenderer.resetScroll();
        themeRenderer.resetScroll();
    }

    /**
     * Update the current category
     */
    public void setCurrentCategory(String category) {
        this.currentCategory = category;
    }
}