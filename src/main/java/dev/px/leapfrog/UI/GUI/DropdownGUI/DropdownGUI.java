package dev.px.leapfrog.UI.GUI.DropdownGUI;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.UI.GUI.DropdownGUI.DropdownGUI;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.UI.Hud.API.HUDEditor;
import dev.px.leapfrog.UI.Hud.API.LayoutHandler;
import dev.px.leapfrog.Util.File.Impl.DropdownGUIConfig;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;

public class DropdownGUI extends Screen implements Global {

    public DropdownMasterContainer masterContainer;
    private Animation openAnimation;
    private boolean closing;
    private HUDEditor hudEditor;

    public DropdownGUI() {
        super(Text.of("Leapfrog UI"));
        this.openAnimation = new Animation(400, false, Easing.CUBIC_OUT);
        this.masterContainer = new DropdownMasterContainer(new Vec2d(25, 25));
        this.hudEditor = new HUDEditor();
    }

    @Override
    protected void init() {
        this.openAnimation.setState(true);
        this.closing = false;
        this.masterContainer.init();
        this.hudEditor.setParent(this);
        Leapfrog.CONFIG.getConfig(() -> DropdownGUIConfig.class).applyConfig();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        if(this.closing && this.openAnimation.getAnimationFactor() <= 0.01) {
            mc.setScreen(null);
            return;
        }

        /**
         * Render HUD elements when in the Elements tab using the modular editor
         */
        boolean elementsTabActive = isElementsTabActive();
        if (elementsTabActive) {
            hudEditor.onRender(context, mouseX, mouseY, delta, true);
        }

        Leapfrog.NANOVG.beginRender();

        double animProgress = this.openAnimation.getAnimationFactor();
        this.masterContainer.render(context, mouseX, mouseY, delta, animProgress);
        this.masterContainer.mouseMoved(mouseX, mouseY);

        Leapfrog.NANOVG.endRender();
    }

    /**
     * Determines whether the Elements tab is currently active for HUD editing
     */
    private boolean isElementsTabActive() {
        return masterContainer.getActiveTabIndex() == 1;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        /**
         * Let the HUD editor handle mouse clicks when in Elements tab
         */
        if (hudEditor.onMouseClicked(mouseX, mouseY, button, isElementsTabActive())) {
            return true;
        }

        this.masterContainer.mouseClicked(mouseX, mouseY, button);
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        /**
         * Pass mouse release events to the HUD editor for proper drag handling
         */
        if (hudEditor.onMouseReleased(mouseX, mouseY, button, isElementsTabActive())) {
            return true;
        }

        this.masterContainer.mouseReleased(mouseX, mouseY, button);
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        /**
         * Allow the HUD editor to handle element dragging operations
         */
        if (hudEditor.onMouseDragged(mouseX, mouseY, button, deltaX, deltaY, isElementsTabActive())) {
            return true;
        }

        this.masterContainer.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        /**
         * Forward scroll events to HUD editor for element scaling when appropriate
         */
        if (hudEditor.onMouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount, isElementsTabActive())) {
            return true;
        }

        this.masterContainer.onScroll(mouseX, mouseY, horizontalAmount, verticalAmount);
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        this.masterContainer.onCharTyped(chr, modifiers);
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (super.keyPressed(keyCode, scanCode, modifiers)) {
            return true;
        }

        this.masterContainer.onKeyPressed(keyCode, scanCode, modifiers);
        return true;
    }

    @Override
    public void close() {
        if (!closing) {
            this.closing = true;
            this.openAnimation.setState(false);
        }

        /**
         * Make sure to stop any ongoing HUD editor operations before closing
         */
        hudEditor.forceStopDragging();

        Leapfrog.CONFIG.saveAll();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return true;
    }

    public DropdownMasterContainer getMasterContainer() {
        return masterContainer;
    }

    /**
     * Provides access to the embedded HUD editor for external use if needed
     */
    public HUDEditor getHudEditor() {
        return hudEditor;
    }
}