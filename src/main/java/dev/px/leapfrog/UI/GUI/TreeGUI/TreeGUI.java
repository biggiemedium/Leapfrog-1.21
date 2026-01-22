package dev.px.leapfrog.UI.GUI.TreeGUI;

import dev.px.leapfrog.UI.Hud.API.GUI.HUDEditor;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class TreeGUI extends Screen {

    private TreeFrame frame;
    private HUDEditor hudEditor;
    private boolean showingHudEditor = false;

    public TreeGUI() {
        super(Text.literal("Tree GUI"));
    }

    @Override
    protected void init() {
        super.init();
        frame = new TreeFrame();
        hudEditor = new HUDEditor().setParent(this);

        // Set up the callback for the EDIT HUD button
        frame.contentPanel.setOnEditHudClicked(this::openHudEditor);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        if (showingHudEditor) {
            // Render HUD Editor
            hudEditor.onRender(context, mouseX, mouseY, delta, true);

            // Render back button
            renderBackButton(context, mouseX, mouseY);
        } else {
            // Render Tree GUI
            if (frame != null) {
                frame.render(mouseX, mouseY, delta);
            }
        }
    }

    private void renderBackButton(DrawContext context, int mouseX, int mouseY) {
        // Simple button in top-left corner
        int buttonX = 10;
        int buttonY = 10;
        int buttonWidth = 100;
        int buttonHeight = 24;

        boolean isHovering = mouseX >= buttonX && mouseX <= buttonX + buttonWidth &&
                mouseY >= buttonY && mouseY <= buttonY + buttonHeight;

        // Use NanoVG for consistent styling
        if (dev.px.leapfrog.Leapfrog.NANOVG != null) {
            java.awt.Color bgColor = isHovering
                    ? new java.awt.Color(70, 70, 80, 200)
                    : new java.awt.Color(50, 50, 60, 180);

            dev.px.leapfrog.Leapfrog.NANOVG.drawRoundedRect(
                    buttonX, buttonY, buttonWidth, buttonHeight, 4, bgColor);

            java.awt.Color borderColor = new java.awt.Color(90, 90, 100, 255);
            dev.px.leapfrog.Leapfrog.NANOVG.drawRoundedRectOutline(
                    buttonX, buttonY, buttonWidth, buttonHeight, 4, borderColor, 1.0f);

            dev.px.leapfrog.Leapfrog.NANOVG.drawCenteredText(
                    "← Back to GUI",
                    buttonX + buttonWidth / 2f,
                    buttonY + buttonHeight / 2f + 4,
                    10,
                    java.awt.Color.WHITE);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (showingHudEditor) {
            // Check if back button was clicked
            if (isBackButtonClicked(mouseX, mouseY)) {
                closeHudEditor();
                return true;
            }

            // Forward to HUD editor
            return hudEditor.onMouseClicked(mouseX, mouseY, button, true) ||
                    super.mouseClicked(mouseX, mouseY, button);
        } else {
            // Forward to Tree GUI
            return (frame != null && frame.mouseClicked(mouseX, mouseY, button)) ||
                    super.mouseClicked(mouseX, mouseY, button);
        }
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (showingHudEditor) {
            return hudEditor.onMouseReleased(mouseX, mouseY, button, true) ||
                    super.mouseReleased(mouseX, mouseY, button);
        } else {
            return (frame != null && frame.mouseReleased(mouseX, mouseY, button)) ||
                    super.mouseReleased(mouseX, mouseY, button);
        }
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (showingHudEditor) {
            return hudEditor.onMouseDragged(mouseX, mouseY, button, deltaX, deltaY, true) ||
                    super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
        } else {
            if (frame != null && button == 0) {
                frame.mouseDragged(mouseX, mouseY);
                return true;
            }
            return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (showingHudEditor) {
            return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
        } else {
            return (frame != null && frame.mouseScrolled(mouseX, mouseY, verticalAmount)) ||
                    super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        // ESC key handling
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            if (showingHudEditor) {
                closeHudEditor();
                return true;
            } else {
                // Close the entire GUI
                this.close();
                return true;
            }
        }

        if (showingHudEditor) {
            return super.keyPressed(keyCode, scanCode, modifiers);
        } else {
            if (frame != null && frame.keyPressed(keyCode, scanCode, modifiers)) {
                return true;
            }
            return super.keyPressed(keyCode, scanCode, modifiers);
        }
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (showingHudEditor) {
            return super.charTyped(chr, modifiers);
        } else {
            if (frame != null && frame.charTyped(chr, modifiers)) {
                return true;
            }
            return super.charTyped(chr, modifiers);
        }
    }

    private void openHudEditor() {
        showingHudEditor = true;
    }

    private void closeHudEditor() {
        showingHudEditor = false;
        // Clean up any dragging state in the HUD editor
        if (hudEditor != null) {
            hudEditor.forceStopDragging();
        }
    }

    private boolean isBackButtonClicked(double mouseX, double mouseY) {
        int buttonX = 10;
        int buttonY = 10;
        int buttonWidth = 100;
        int buttonHeight = 24;

        return mouseX >= buttonX && mouseX <= buttonX + buttonWidth &&
                mouseY >= buttonY && mouseY <= buttonY + buttonHeight;
    }

    @Override
    public void close() {
        if (showingHudEditor) {
            closeHudEditor();
        } else {
            // Save state before closing
            if (frame != null) {
                frame.saveState();
            }
            super.close();
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        // Handle ESC manually in keyPressed
        return false;
    }
}