package dev.px.leapfrog.UI.GUI.TreeGUI;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Setting.SettingHolder;
import dev.px.leapfrog.UI.GUI.TreeGUI.Category.ElementCategoryRenderer;
import dev.px.leapfrog.UI.GUI.TreeGUI.Content.*;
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
    private final GeneralSettingsContentRenderer generalSettingsRenderer;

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
        this.generalSettingsRenderer = new GeneralSettingsContentRenderer();
    }

    /**
     * Set callback for when EDIT HUD button is clicked
     */
    public void setOnEditHudClicked(Runnable callback) {
        generalSettingsRenderer.setOnEditHudClicked(callback);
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
            NanoVGRenderer.scissor(Leapfrog.NANOVG.getContext(), (float) contentX, (float) contentY, (float) contentWidth, (float) contentHeight);

            double mouseX = parentFrame.getMouseX();
            double mouseY = parentFrame.getMouseY();

            themeRenderer.render(contentX, contentY, contentWidth, contentHeight, null, mouseX, mouseY);
            Leapfrog.NANOVG.restoreState();
            renderScrollbar(contentX, contentY, contentWidth, contentHeight, themeRenderer);
        }
        // Check if General Settings is selected
        else if (selectedItem instanceof ElementCategoryRenderer.GeneralSettingsItem) {
            Leapfrog.NANOVG.saveState();
            NanoVGRenderer.scissor(Leapfrog.NANOVG.getContext(), (float) contentX, (float) contentY, (float) contentWidth, (float) contentHeight);

            double mouseX = parentFrame.getMouseX();
            double mouseY = parentFrame.getMouseY();

            generalSettingsRenderer.render(contentX, contentY, contentWidth, contentHeight, selectedItem, mouseX, mouseY);
            Leapfrog.NANOVG.restoreState();
            renderScrollbar(contentX, contentY, contentWidth, contentHeight, generalSettingsRenderer);
        } else if (selectedItem == null) {
            renderEmptyState(contentX, contentY, contentWidth, contentHeight);
        } else {
            Leapfrog.NANOVG.saveState();
            NanoVGRenderer.scissor(Leapfrog.NANOVG.getContext(), (float) contentX, (float) contentY, (float) contentWidth, (float) contentHeight);

            ContentRenderer renderer = getRenderer(selectedItem);
            double mouseX = parentFrame.getMouseX();
            double mouseY = parentFrame.getMouseY();

            renderer.render(contentX, contentY, contentWidth, contentHeight, selectedItem, mouseX, mouseY);
            Leapfrog.NANOVG.restoreState();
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
        if (selectedItem != null && !(selectedItem instanceof Module) && !(selectedItem instanceof ElementCategoryRenderer.GeneralSettingsItem)) {
            return elementRenderer.keyPressed(keyCode, scanCode, modifiers);
        }
        return false;
    }

    public boolean charTyped(char character, int modifiers, SettingHolder selectedItem) {
        if (selectedItem instanceof Module) {
            return moduleRenderer.charTyped(character, modifiers);
        }
        if (selectedItem != null && !(selectedItem instanceof Module) && !(selectedItem instanceof ElementCategoryRenderer.GeneralSettingsItem)) {
            return elementRenderer.charTyped(character, modifiers);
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
            } else if (selectedItem instanceof ElementCategoryRenderer.GeneralSettingsItem) {
                renderer = generalSettingsRenderer;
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

            // Handle general settings clicks
            if (selectedItem instanceof ElementCategoryRenderer.GeneralSettingsItem) {
                return generalSettingsRenderer.handleClick(mouseX, mouseY, button);
            }

            // Handle module setting clicks
            if (selectedItem instanceof Module) {
                return moduleRenderer.handleSettingClick(mouseX, mouseY, button);
            }

            // Handle element setting clicks
            if (selectedItem != null && !(selectedItem instanceof Module)) {
                return elementRenderer.handleSettingClick(mouseX, mouseY, button);
            }
        }

        return false;
    }

    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY, SettingHolder selectedItem) {
        // Handle general settings dragging
        if (selectedItem instanceof ElementCategoryRenderer.GeneralSettingsItem) {
            return generalSettingsRenderer.handleMouseDragged(mouseX, mouseY);
        }

        if (selectedItem instanceof Module) {
            return moduleRenderer.handleMouseDragged(mouseX, mouseY);
        }

        // Handle element slider dragging
        if (selectedItem != null && !(selectedItem instanceof Module)) {
            return elementRenderer.handleMouseDragged(mouseX, mouseY);
        }

        return false;
    }


    public boolean mouseReleased(double mouseX, double mouseY, int button, SettingHolder selectedItem) {
        // Handle general settings release
        if (selectedItem instanceof ElementCategoryRenderer.GeneralSettingsItem) {
            return generalSettingsRenderer.handleMouseReleased(mouseX, mouseY, button);
        }

        if (selectedItem instanceof Module) {
            return moduleRenderer.handleMouseReleased(mouseX, mouseY, button);
        }

        // Handle element mouse release
        if (selectedItem != null && !(selectedItem instanceof Module)) {
            return elementRenderer.handleMouseReleased(mouseX, mouseY, button);
        }

        return false;
    }

    public void resetScroll() {
        moduleRenderer.resetScroll();
        elementRenderer.resetScroll();
        themeRenderer.resetScroll();
    }

    public void setCurrentCategory(String category) {
        this.currentCategory = category;
    }
}