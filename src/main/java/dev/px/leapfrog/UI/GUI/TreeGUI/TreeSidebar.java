package dev.px.leapfrog.UI.GUI.TreeGUI;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Setting.SettingHolder;
import dev.px.leapfrog.UI.GUI.TreeGUI.Category.*;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import net.minecraft.util.Identifier;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.nanovg.NVGPaint;

import java.awt.Color;
import java.util.*;

/**
 * Sidebar for the TreeGUI with tree structure
 */
public class TreeSidebar {

    private final TreeFrame parentFrame;
    private final List<String> comboBoxOptions = List.of("Module", "Element", "Theme");
    private final List<SidebarCategory> categories = new ArrayList<>();

    // Category renderers
    private final ModuleCategoryRenderer moduleRenderer;
    private final ElementCategoryRenderer elementRenderer;
    private final ThemeCategoryRenderer themeRenderer;
    private TreeCategoryRenderer currentRenderer;

    // ADD THIS FIELD - Store reference to content panel
    private TreeContentPanel contentPanel;

    // State
    private int selectedComboIndex = 0;

    private boolean isComboBoxOpen = false;
    private Animation comboBoxAnimation = new Animation(200f, false, Easing.CUBIC_OUT);

    // Image handle for dropdown icon
    private static Map<String, Integer> imageCache = new HashMap<>();
    private int dropdownIconHandle = 0;

    // Colors
    private final Color SIDEBAR_BG = new Color(16, 16, 20, 255);
    private final Color TEXT_COLOR = new Color(220, 220, 225, 255);
    private final Color TEXT_DIM = new Color(140, 140, 145, 255);
    private final Color COMBOBOX_BG = new Color(28, 28, 34, 255);
    private final Color COMBOBOX_BORDER = new Color(45, 45, 52, 255);

    // Layout constants
    private static final double HEADER_HEIGHT = 32;
    private static final double COMBOBOX_HEIGHT = 22;
    private static final double PADDING = 6;
    private static final double SCROLL_SPEED = 15;
    private static final int DROPDOWN_SIZE = 8;

    public TreeSidebar(TreeFrame parentFrame) {
        this.parentFrame = parentFrame;

        categories.add(new SidebarCategory("Module", ""));
        categories.add(new SidebarCategory("Element", ""));
        categories.add(new SidebarCategory("Theme", ""));

        // Initialize renderers
        this.moduleRenderer = new ModuleCategoryRenderer();
        this.elementRenderer = new ElementCategoryRenderer();
        this.themeRenderer = new ThemeCategoryRenderer();
        this.currentRenderer = moduleRenderer;

        // Load dropdown icon
        loadIcons();
    }

    private void loadIcons() {
        dropdownIconHandle = loadIcon("dropdown");
    }

    private int loadIcon(String iconName) {
        if (imageCache.containsKey(iconName)) {
            return imageCache.get(iconName);
        }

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

    private void drawIcon(int imageHandle, float x, float y, float size, Color tintColor) {
        if (imageHandle == 0) return;

        long vg = Leapfrog.NANOVG.getContext();

        NVGPaint paint = NVGPaint.create();
        NanoVG.nvgImagePattern(vg, x, y, size, size, 0, imageHandle, 1.0f, paint);

        NanoVG.nvgBeginPath(vg);
        NanoVG.nvgRect(vg, x, y, size, size);

        NanoVG.nvgGlobalAlpha(vg, tintColor.getAlpha() / 255.0f);
        NanoVG.nvgFillPaint(vg, paint);
        NanoVG.nvgFill(vg);
        NanoVG.nvgGlobalAlpha(vg, 1.0f);
    }

    // UPDATED METHOD - Store the content panel reference
    public void setContentPanel(TreeContentPanel contentPanel) {
        this.contentPanel = contentPanel;
        moduleRenderer.setContentPanel(contentPanel);
        elementRenderer.setContentPanel(contentPanel);
        themeRenderer.setContentPanel(contentPanel);

        // Initialize category
        if (contentPanel != null) {
            contentPanel.setCurrentCategory(comboBoxOptions.get(selectedComboIndex));
        }
    }

    public void render(double mouseX, double mouseY, float delta) {
        double x = parentFrame.getX();
        double y = parentFrame.getY();
        double width = parentFrame.getSidebarWidth();
        double height = parentFrame.getHeight();

        // Update current renderer
        updateCurrentRenderer();
        currentRenderer.updateHighlightAnimations();

        // Background with top accent
        Leapfrog.NANOVG.drawRect((float) x, (float) y, (float) width, (float) height, SIDEBAR_BG);
        Color accentMain = Leapfrog.COLOR.getClientColor().getMainColor();
        Leapfrog.NANOVG.drawRect((float) x, (float) y, (float) width, 1,
                new Color(accentMain.getRed(), accentMain.getGreen(), accentMain.getBlue(), 30));

        double currentY = y + PADDING;

        // Header
        long vg = Leapfrog.NANOVG.getContext();
        NanoVG.nvgTextAlign(vg, NanoVG.NVG_ALIGN_LEFT | NanoVG.NVG_ALIGN_TOP);
        Leapfrog.NANOVG.drawText("LeapFrog", (float) (x + PADDING + 4), (float) (currentY + 4), 13, accentMain);
        currentY += HEADER_HEIGHT + PADDING;

        // ComboBox
        renderComboBox(x, currentY, width, mouseX, mouseY);
        currentY += COMBOBOX_HEIGHT + PADDING;

        // Tree area
        comboBoxAnimation.setState(isComboBoxOpen);
        currentY += (comboBoxOptions.size() * 24 + 4) * comboBoxAnimation.getAnimationFactor();

        double treeAreaHeight = height - (currentY - y) - PADDING;
        renderTreeContent(x, currentY, width, treeAreaHeight, mouseX, mouseY);
        renderScrollbar(x, currentY, width, treeAreaHeight);
    }

    private void updateCurrentRenderer() {
        String category = comboBoxOptions.get(selectedComboIndex);
        if (category.equals("Module")) {
            currentRenderer = moduleRenderer;
        } else if (category.equals("Element")) {
            currentRenderer = elementRenderer;
        } else {
            currentRenderer = themeRenderer;
        }
    }

    private void renderComboBox(double x, double y, double width, double mouseX, double mouseY) {
        Color accentMain = Leapfrog.COLOR.getClientColor().getMainColor();
        double comboX = x + PADDING;
        double comboWidth = width - PADDING * 2;
        boolean isHovered = isMouseOver(mouseX, mouseY, comboX, y, comboWidth, COMBOBOX_HEIGHT);

        Leapfrog.NANOVG.drawRoundedRect((float) comboX, (float) y, (float) comboWidth, (float) COMBOBOX_HEIGHT, 4,
                isHovered ? new Color(32, 32, 38, 255) : COMBOBOX_BG);
        Leapfrog.NANOVG.drawRoundedRectOutline((float) comboX, (float) y, (float) comboWidth, (float) COMBOBOX_HEIGHT, 4,
                isHovered ? new Color(accentMain.getRed(), accentMain.getGreen(), accentMain.getBlue(), 60) : COMBOBOX_BORDER, 1.0f);

        long vg = Leapfrog.NANOVG.getContext();

        // Draw category text (left-aligned)
        NanoVG.nvgTextAlign(vg, NanoVG.NVG_ALIGN_LEFT | NanoVG.NVG_ALIGN_MIDDLE);
        Leapfrog.NANOVG.drawText(comboBoxOptions.get(selectedComboIndex),
                (float) (comboX + 10),
                (float) (y + COMBOBOX_HEIGHT / 2),
                10,
                TEXT_COLOR);

        // Draw dropdown arrow
        if (dropdownIconHandle != 0) {
            Leapfrog.NANOVG.saveState();
            float dropdownX = (float) (comboX + comboWidth - DROPDOWN_SIZE - 8);
            float dropdownY = (float) (y + COMBOBOX_HEIGHT / 2 - DROPDOWN_SIZE / 2);

            if (isComboBoxOpen) {
                // Down (V) when expanded
                drawIcon(dropdownIconHandle, dropdownX, dropdownY, DROPDOWN_SIZE, TEXT_DIM);
            } else {
                // Rotate 90 degrees right when collapsed
                Leapfrog.NANOVG.translate(dropdownX + DROPDOWN_SIZE / 2, dropdownY + DROPDOWN_SIZE / 2);
                Leapfrog.NANOVG.rotate((float) Math.toRadians(-90));
                drawIcon(dropdownIconHandle, -DROPDOWN_SIZE / 2, -DROPDOWN_SIZE / 2, DROPDOWN_SIZE, TEXT_DIM);
            }

            Leapfrog.NANOVG.restoreState();
        } else {
            // Fallback to text arrow
            Leapfrog.NANOVG.saveState();
            Leapfrog.NANOVG.translate((float) (comboX + comboWidth - 12), (float) (y + COMBOBOX_HEIGHT / 2));
            Leapfrog.NANOVG.rotate((float) Math.toRadians(comboBoxAnimation.getAnimationFactor() * 180));
            NanoVG.nvgTextAlign(vg, NanoVG.NVG_ALIGN_CENTER | NanoVG.NVG_ALIGN_MIDDLE);
            Leapfrog.NANOVG.drawText("▾", 0, 1, 9, TEXT_DIM);
            Leapfrog.NANOVG.restoreState();
        }

        if (isComboBoxOpen || comboBoxAnimation.getAnimationFactor() > 0.01) {
            renderDropdown(comboX, y + COMBOBOX_HEIGHT + 2, comboWidth, mouseX, mouseY);
        }
    }

    private void renderDropdown(double x, double y, double width, double mouseX, double mouseY) {
        Color accentMain = Leapfrog.COLOR.getClientColor().getMainColor();
        double animFactor = comboBoxAnimation.getAnimationFactor();
        double totalHeight = 24 * comboBoxOptions.size() * animFactor;
        if (totalHeight < 1) return;

        int alpha = (int) (255 * animFactor);
        Leapfrog.NANOVG.drawRoundedRect((float) x, (float) y, (float) width, (float) totalHeight, 4,
                new Color(28, 28, 34, alpha));
        Leapfrog.NANOVG.drawRoundedRectOutline((float) x, (float) y, (float) width, (float) totalHeight, 4,
                new Color(accentMain.getRed(), accentMain.getGreen(), accentMain.getBlue(), (int) (60 * animFactor)), 1.0f);

        long vg = Leapfrog.NANOVG.getContext();

        for (int i = 0; i < comboBoxOptions.size(); i++) {
            double optionY = y + i * 24 * animFactor;
            double visibleHeight = 24 * animFactor;
            if (visibleHeight < 2) continue;

            boolean isHovered = isMouseOver(mouseX, mouseY, x, optionY, width, visibleHeight);
            boolean isSelected = i == selectedComboIndex;

            if (isHovered) {
                Leapfrog.NANOVG.drawRect((float) x, (float) optionY, (float) width, (float) visibleHeight,
                        new Color(accentMain.getRed(), accentMain.getGreen(), accentMain.getBlue(), (int) (25 * animFactor)));
            }

            Color textColor = withAlpha(isSelected ? accentMain : (isHovered ? TEXT_COLOR : TEXT_DIM), alpha);

            // Draw category text (left-aligned)
            NanoVG.nvgTextAlign(vg, NanoVG.NVG_ALIGN_LEFT | NanoVG.NVG_ALIGN_MIDDLE);
            Leapfrog.NANOVG.drawText(comboBoxOptions.get(i),
                    (float) (x + 10),
                    (float) (optionY + visibleHeight / 2),
                    10,
                    textColor);
        }
    }

    private void renderTreeContent(double x, double y, double width, double height, double mouseX, double mouseY) {
        long vg = Leapfrog.NANOVG.getContext();

        // Apply scissor to clip content to the tree area
        Leapfrog.NANOVG.saveState();
        NanoVG.nvgScissor(vg, (float) x, (float) y, (float) width, (float) height);

        double currentY = y - currentRenderer.getScrollOffset();
        double startY = currentY;

        // Render the tree and get final Y position
        double endY = currentRenderer.renderTree(x, currentY, width, y, y + height, mouseX, mouseY);

        // Calculate content height and update maxScroll
        double contentHeight = endY - startY;
        currentRenderer.updateMaxScroll(contentHeight, height);

        // Reset scissor and restore state
        NanoVG.nvgResetScissor(vg);
        Leapfrog.NANOVG.restoreState();
    }

    private void renderScrollbar(double x, double y, double width, double height) {
        double maxScroll = currentRenderer.getMaxScroll();
        if (maxScroll <= 0) return;

        double scrollOffset = currentRenderer.getScrollOffset();
        double scrollbarWidth = 3;
        double thumbHeight = Math.max(20, height * (height / (height + maxScroll)));
        double thumbY = y + ((height - thumbHeight) * (scrollOffset / maxScroll));

        Color accentMain = Leapfrog.COLOR.getClientColor().getMainColor();
        Leapfrog.NANOVG.drawRoundedRect((float) (x + width - scrollbarWidth - 3), (float) thumbY,
                (float) scrollbarWidth, (float) thumbHeight, 1.5f,
                new Color(accentMain.getRed(), accentMain.getGreen(), accentMain.getBlue(), 80));
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        double x = parentFrame.getX();
        double y = parentFrame.getY() + PADDING + HEADER_HEIGHT + PADDING;
        double width = parentFrame.getSidebarWidth();

        double comboX = x + PADDING;
        double comboWidth = width - PADDING * 2;
        if (button == 0 && isMouseOver(mouseX, mouseY, comboX, y, comboWidth, COMBOBOX_HEIGHT)) {
            isComboBoxOpen = !isComboBoxOpen;
            return true;
        }

        if (button == 0 && isComboBoxOpen) {
            for (int i = 0; i < comboBoxOptions.size(); i++) {
                double optionY = y + COMBOBOX_HEIGHT + 2 + i * 24;
                if (isMouseOver(mouseX, mouseY, comboX, optionY, comboWidth, 24)) {
                    selectedComboIndex = i;
                    isComboBoxOpen = false;

                    // Notify content panel of category change
                    if (contentPanel != null) {
                        contentPanel.setCurrentCategory(comboBoxOptions.get(i));
                    }

                    return true;
                }
            }
        }

        double treeY = y + COMBOBOX_HEIGHT + PADDING + (comboBoxOptions.size() * 24 + 4) * comboBoxAnimation.getAnimationFactor();
        return currentRenderer.handleTreeClick(mouseX, mouseY, x, treeY - currentRenderer.getScrollOffset(), width, button);
    }

    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        double x = parentFrame.getX();
        double y = parentFrame.getY();
        double width = parentFrame.getSidebarWidth();
        double height = parentFrame.getHeight();

        if (mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height) {
            double newOffset = currentRenderer.getScrollOffset() - amount * SCROLL_SPEED;
            currentRenderer.setScrollOffset(newOffset);
            return true;
        }
        return false;
    }

    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (isComboBoxOpen && button == 0) {
            double x = parentFrame.getX() + PADDING;
            double y = parentFrame.getY() + PADDING + HEADER_HEIGHT + PADDING;
            double width = parentFrame.getSidebarWidth() - PADDING * 2;
            if (!isMouseOver(mouseX, mouseY, x, y, width, COMBOBOX_HEIGHT + comboBoxOptions.size() * 24 + 2)) {
                isComboBoxOpen = false;
            }
        }
        return false;
    }

    private boolean isMouseOver(double mx, double my, double x, double y, double w, double h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    private Color withAlpha(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
    }

    public static class SidebarCategory {
        public String name;
        public String icon;

        SidebarCategory(String name, String icon) {
            this.name = name;
            this.icon = icon;
        }
    }

    public SidebarCategory getSelectedCategory() {
        return categories.get(selectedComboIndex);
    }

    public SettingHolder getSelectedItem() {
        return currentRenderer.getSelectedItem();
    }

    public void cleanup() {
        TreeCategoryRenderer.cleanup();

        // Clean up dropdown icon handle
        if (dropdownIconHandle != 0) Leapfrog.NANOVG.deleteImage(dropdownIconHandle);

        imageCache.clear();
    }

    public int getSelectedCategoryIndex() {
        return selectedComboIndex;
    }

    public void setSelectedCategoryIndex(int index) {
        if (index >= 0 && index < comboBoxOptions.size()) {
            this.selectedComboIndex = index;
            if (contentPanel != null) {
                contentPanel.setCurrentCategory(comboBoxOptions.get(index));
            }
        }
    }
}