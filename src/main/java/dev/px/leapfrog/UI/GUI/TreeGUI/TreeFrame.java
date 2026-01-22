package dev.px.leapfrog.UI.GUI.TreeGUI;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.File.Impl.TreeGUIConfig;
import net.minecraft.client.MinecraftClient;

import java.awt.Color;

/**
 * Main frame for the TreeGUI
 * Contains a resizable sidebar and content panel
 */
public class TreeFrame {

    // Positioning
    private double x, y, width, height;

    // Dimensions
    private double minWidth = 280, minHeight = 200;
    private double maxWidth, maxHeight;

    // Sidebar & Content
    public final TreeSidebar sidebar;
    public final TreeContentPanel contentPanel;
    private double sidebarWidth = 140;
    private double minSidebarWidth = 100;
    private double maxSidebarWidth = 250;

    // Divider
    private static final double DIVIDER_WIDTH = 1;
    private boolean isDraggingDivider = false;
    private double dragOffsetX = 0;

    // Mouse
    private double mouseX, mouseY;

    // Resizing
    private boolean isResizingFrame = false;
    private ResizeDirection resizeDirection = ResizeDirection.NONE;
    private static final double RESIZE_BORDER = 5;

    // Dragging (NEW)
    private boolean isDraggingFrame = false;
    private double dragStartX = 0;
    private double dragStartY = 0;
    private static final double DRAG_BAR_HEIGHT = 32; // Height of draggable top area

    // Colors
    private final Color FRAME_BG = new Color(18, 18, 22, 255);
    private final Color DIVIDER_COLOR = new Color(40, 40, 48, 255);
    private final Color BORDER_COLOR = new Color(55, 55, 65, 255);

    private enum ResizeDirection {
        NONE, N, S, E, W, NE, NW, SE, SW
    }

    public TreeFrame() {
        MinecraftClient mc = MinecraftClient.getInstance();

        this.maxWidth = mc.getWindow().getScaledWidth();
        this.maxHeight = mc.getWindow().getScaledHeight();

        this.width = 480;
        this.height = 320;
        this.x = (maxWidth - width) / 2;
        this.y = (maxHeight - height) / 2;

        this.sidebar = new TreeSidebar(this);
        this.contentPanel = new TreeContentPanel(this);
        this.sidebar.setContentPanel(this.contentPanel);
    }

    public void render(double mouseX, double mouseY, float delta) {
        this.mouseX = mouseX;
        this.mouseY = mouseY;

        Leapfrog.NANOVG.beginRender();

        // Frame background
        Leapfrog.NANOVG.drawRoundedRect((float) x, (float) y, (float) width, (float) height, 6, FRAME_BG);

        // Frame border
        Color accentBorder = getSubtleAccent(BORDER_COLOR, 0.35f);
        Leapfrog.NANOVG.drawRoundedRectOutline((float) x, (float) y, (float) width, (float) height, 6, accentBorder, 1.0f);

        // Draggable top bar indicator (subtle highlight when hovering)
        if (isMouseOverDragBar()) {
            Color accentMain = Leapfrog.COLOR.getClientColor().getMainColor();
            Leapfrog.NANOVG.drawRect((float) x, (float) y, (float) width, 1,
                    new Color(accentMain.getRed(), accentMain.getGreen(), accentMain.getBlue(), 40));
        }

        // Content panel (render first, behind sidebar)
        contentPanel.render(sidebar.getSelectedItem());

        // Sidebar
        sidebar.render(mouseX, mouseY, delta);

        // Divider
        drawDivider();

        Leapfrog.NANOVG.endRender();
    }

    private void drawDivider() {
        double dividerX = x + sidebarWidth;
        boolean isHovering = isMouseOverDivider();

        Color dividerColor = isHovering || isDraggingDivider
                ? getSubtleAccent(DIVIDER_COLOR, 0.6f)
                : DIVIDER_COLOR;

        Leapfrog.NANOVG.drawRect((float) dividerX, (float) y, (float) DIVIDER_WIDTH, (float) height, dividerColor);

        if (isHovering || isDraggingDivider) {
            Color accentMain = Leapfrog.COLOR.getClientColor().getMainColor();
            Color glowColor = new Color(accentMain.getRed(), accentMain.getGreen(), accentMain.getBlue(), 40);
            Leapfrog.NANOVG.drawRect((float) (dividerX - 1), (float) y, (float) (DIVIDER_WIDTH + 2), (float) height, glowColor);
        }
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 || button == 1) {
            // Check if clicking on drag bar (top area)
            if (isMouseOverDragBar()) {
                isDraggingFrame = true;
                dragStartX = mouseX - x;
                dragStartY = mouseY - y;
                return true;
            }

            if (isMouseOverDivider()) {
                isDraggingDivider = true;
                dragOffsetX = mouseX - (x + sidebarWidth);
                return true;
            }

            ResizeDirection direction = getResizeDirection(mouseX, mouseY);
            if (direction != ResizeDirection.NONE) {
                isResizingFrame = true;
                resizeDirection = direction;
                return true;
            }

            // Try content panel clicks first
            if (contentPanel.mouseClicked(mouseX, mouseY, button, sidebar.getSelectedItem())) {
                return true;
            }

            // Then sidebar
            if (sidebar.mouseClicked(mouseX, mouseY, button)) {
                return true;
            }
        }

        return false;
    }

    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) {
            isDraggingDivider = false;
            isDraggingFrame = false;
            isResizingFrame = false;
            resizeDirection = ResizeDirection.NONE;
            sidebar.mouseReleased(mouseX, mouseY, button);
            contentPanel.mouseReleased(mouseX, mouseY, button, sidebar.getSelectedItem());
            return true;
        }
        return false;
    }

    public void mouseDragged(double mouseX, double mouseY) {
        // Handle frame dragging
        if (isDraggingFrame) {
            x = mouseX - dragStartX;
            y = mouseY - dragStartY;

            // Clamp to screen bounds
            x = Math.max(0, Math.min(maxWidth - width, x));
            y = Math.max(0, Math.min(maxHeight - height, y));
            return;
        }

        if (isDraggingDivider) {
            double newSidebarWidth = mouseX - x - dragOffsetX;
            sidebarWidth = Math.max(minSidebarWidth, Math.min(maxSidebarWidth, newSidebarWidth));
        }

        if (isResizingFrame) {
            handleFrameResize(mouseX, mouseY);
        }

        // Handle slider dragging
        contentPanel.mouseDragged(mouseX, mouseY, 0, 0, 0, sidebar.getSelectedItem());
    }

    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return contentPanel.keyPressed(keyCode, scanCode, modifiers, sidebar.getSelectedItem());
    }

    public boolean charTyped(char character, int modifiers) {
        return contentPanel.charTyped(character, modifiers, sidebar.getSelectedItem());
    }

    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        // Try content panel first
        if (contentPanel.mouseScrolled(mouseX, mouseY, amount, sidebar.getSelectedItem())) {
            return true;
        }

        // Then sidebar
        return sidebar.mouseScrolled(mouseX, mouseY, amount);
    }

    private void handleFrameResize(double mouseX, double mouseY) {
        switch (resizeDirection) {
            case E:
                width = Math.max(minWidth, Math.min(maxWidth, mouseX - x));
                break;
            case S:
                height = Math.max(minHeight, Math.min(maxHeight, mouseY - y));
                break;
            case SE:
                width = Math.max(minWidth, Math.min(maxWidth, mouseX - x));
                height = Math.max(minHeight, Math.min(maxHeight, mouseY - y));
                break;
            case W:
                double newWidth = width + (x - mouseX);
                if (newWidth >= minWidth) {
                    x = mouseX;
                    width = newWidth;
                }
                break;
            case N:
                double newHeight = height + (y - mouseY);
                if (newHeight >= minHeight) {
                    y = mouseY;
                    height = newHeight;
                }
                break;
        }
    }

    private boolean isMouseOverDivider() {
        double dividerX = x + sidebarWidth;
        double hitbox = 3;
        return mouseX >= dividerX - hitbox && mouseX <= dividerX + DIVIDER_WIDTH + hitbox &&
                mouseY >= y && mouseY <= y + height;
    }

    /**
     * Check if mouse is over the draggable top bar area
     */
    private boolean isMouseOverDragBar() {
        return mouseX >= x && mouseX <= x + width &&
                mouseY >= y && mouseY <= y + DRAG_BAR_HEIGHT &&
                !isMouseOverDivider() &&
                getResizeDirection(mouseX, mouseY) == ResizeDirection.NONE;
    }

    private ResizeDirection getResizeDirection(double mouseX, double mouseY) {
        boolean onLeft = mouseX >= x - RESIZE_BORDER && mouseX <= x + RESIZE_BORDER;
        boolean onRight = mouseX >= x + width - RESIZE_BORDER && mouseX <= x + width + RESIZE_BORDER;
        boolean onTop = mouseY >= y - RESIZE_BORDER && mouseY <= y + RESIZE_BORDER;
        boolean onBottom = mouseY >= y + height - RESIZE_BORDER && mouseY <= y + height + RESIZE_BORDER;

        if (onRight && onBottom) return ResizeDirection.SE;
        if (onRight && onTop) return ResizeDirection.NE;
        if (onLeft && onBottom) return ResizeDirection.SW;
        if (onLeft && onTop) return ResizeDirection.NW;
        if (onRight) return ResizeDirection.E;
        if (onLeft) return ResizeDirection.W;
        if (onBottom) return ResizeDirection.S;
        if (onTop) return ResizeDirection.N;

        return ResizeDirection.NONE;
    }

    private Color getSubtleAccent(Color baseColor, float strength) {
        Color accent = Leapfrog.COLOR.getClientColor().getMainColor();
        int r = (int) (baseColor.getRed() * (1 - strength) + accent.getRed() * strength);
        int g = (int) (baseColor.getGreen() * (1 - strength) + accent.getGreen() * strength);
        int b = (int) (baseColor.getBlue() * (1 - strength) + accent.getBlue() * strength);
        return new Color(r, g, b, baseColor.getAlpha());
    }

    public void saveState() {
        TreeGUIConfig config = Leapfrog.CONFIG.getConfig(TreeGUIConfig.class);
        if (config != null) {
            config.updateWindowState(x, y, width, height, sidebarWidth);
            config.setSelectedCategoryIndex(sidebar.getSelectedCategoryIndex());

            // Save selected item if available
            var selectedItem = sidebar.getSelectedItem();
            if (selectedItem != null) {
                config.setSelectedItemId(selectedItem.getClass().getSimpleName());
            }

            config.save();
        }
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }

    public double getSidebarWidth() {
        return sidebarWidth;
    }

    public double getMouseX() {
        return mouseX;
    }

    public double getMouseY() {
        return mouseY;
    }
}