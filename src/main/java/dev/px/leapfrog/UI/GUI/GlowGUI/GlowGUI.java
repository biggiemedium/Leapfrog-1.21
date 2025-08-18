package dev.px.leapfrog.UI.GUI.GlowGUI;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.UI.Hud.API.GUI.HUDEditor;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class GlowGUI extends Screen {

    private GlowMasterFrame masterFrame;
    private Animation launchAnimation;
    private boolean closing;
    private HUDEditor hudEditor;

    public GlowGUI() {
        super(Text.literal("Glow GUI"));
        this.launchAnimation = new Animation(300, false, Easing.EXPO_OUT);
        this.hudEditor = new HUDEditor();
    }

    @Override
    protected void init() {
        super.init();

        // Center the GUI properly
        Vec2d screenCenter = new Vec2d(
                width / 2.0 - 260, // Half of new width (520/2)
                height / 2.0 - 170 // Half of new height (340/2)
        );

        this.masterFrame = new GlowMasterFrame(screenCenter, launchAnimation);
        this.launchAnimation.setState(true);
        this.closing = false;
        this.hudEditor.setParent(this);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        if(this.closing && this.launchAnimation.getAnimationFactor() <= 0.01) {
            Global.mc.setScreen(null);
            return;
        }

        // Subtle background
        context.fill(0, 0, width, height, 0x60000000);

        boolean hudEditorActive = isHudEditorActive();

        // Render HUD editor if active
        if (hudEditorActive) {
            hudEditor.onRender(context, mouseX, mouseY, delta, true);
            hudEditor.updateElements(mouseX, mouseY, true);
        }

        if (!Leapfrog.NANOVG.isInitialized()) {
            super.render(context, mouseX, mouseY, delta);
            return;
        }

        // Render the master frame
        if (masterFrame != null) {
            masterFrame.render(context, mouseX, mouseY, delta);
        }

        // Render HUD editor instructions when active
        if (hudEditorActive) {
            renderHudInstructions(context);
        }
    }

    private void renderHudInstructions(DrawContext context) {
        // Only show instructions if GUI is visible
        if (masterFrame != null && !masterFrame.isGuiHidden()) {
            int y = 10;
            context.drawTextWithShadow(textRenderer, "HUD Editor Active", 10, y, 0xFFFFFF);
            y += 12;
            context.drawTextWithShadow(textRenderer, "H - Hide/Show GUI", 10, y, 0xAAAAAA);
            y += 10;
            context.drawTextWithShadow(textRenderer, "Left Click - Drag elements", 10, y, 0xAAAAAA);
            y += 10;
            context.drawTextWithShadow(textRenderer, "Right Click - Toggle elements", 10, y, 0xAAAAAA);
            y += 10;
            context.drawTextWithShadow(textRenderer, "Middle Click - Scale elements", 10, y, 0xAAAAAA);
        }
    }

    /**
     * Determines whether HUD editor is currently active
     */
    private boolean isHudEditorActive() {
        return masterFrame != null && masterFrame.isHudEditorMode();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        // Let the HUD editor handle mouse clicks when active
        if (hudEditor.onMouseClicked(mouseX, mouseY, button, isHudEditorActive())) {
            return true;
        }

        if (masterFrame != null) {
            masterFrame.mouseClicked(mouseX, mouseY, button);
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        // Pass mouse release events to the HUD editor for proper drag handling
        if (hudEditor.onMouseReleased(mouseX, mouseY, button, isHudEditorActive())) {
            return true;
        }

        if (masterFrame != null) {
            masterFrame.mouseReleased(mouseX, mouseY, button);
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        // Allow the HUD editor to handle element dragging operations
        if (hudEditor.onMouseDragged(mouseX, mouseY, button, deltaX, deltaY, isHudEditorActive())) {
            return true;
        }

        if (masterFrame != null) {
            masterFrame.mouseMoved(mouseX, mouseY);
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (masterFrame != null) {
            masterFrame.onScroll(mouseX, mouseY, horizontalAmount, verticalAmount);
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (masterFrame != null) {
            masterFrame.onKeyPressed(keyCode, scanCode, modifiers);
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (masterFrame != null) {
            masterFrame.onCharTyped(chr, modifiers);
        }
        return super.charTyped(chr, modifiers);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        if (masterFrame != null && masterFrame.shouldPreventClose()) {
            return false;
        }
        return true;
    }

    @Override
    public void close() {
        if (!closing) {
            this.closing = true;
            this.launchAnimation.setState(false);
        }

        // Make sure to stop any ongoing HUD editor operations before closing
        hudEditor.forceStopDragging();

        super.close();
    }

    public boolean shouldActuallyClose() {
        return masterFrame == null || masterFrame.shouldClose();
    }

    /**
     * Provides access to the embedded HUD editor for external use if needed
     */
    public HUDEditor getHudEditor() {
        return hudEditor;
    }
}