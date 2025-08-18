package dev.px.leapfrog.UI.GUI.GlowGUI;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.UI.Containers.Draggable;
import dev.px.leapfrog.Util.Interfaces.IComponent;
import dev.px.leapfrog.Util.Interfaces.IScroll;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.nanovg.NanoVG;

public final class GlowMasterFrame implements IComponent, IScroll {

    private static final float MAIN_WIDTH = 520.0f;
    private static final float MAIN_HEIGHT = 340.0f;

    private Vec2d position;
    private Vec2d size;
    private Animation launchAnimation;
    private Animation hideAnimation; // New animation for hiding GUI
    private Draggable drag;

    // Components
    private GlowTitleBar titleBar;
    private GlowSidebar sidebar;
    private GlowContentArea contentArea;
    private GlowEffectRenderer effectsRenderer;

    // Mouse handling
    private Vec2d lastMousePos = new Vec2d(0, 0);
    private boolean isScaling = true;
    private boolean hudEditorMode = false;
    private boolean guiHidden = false;

    public GlowMasterFrame(Vec2d position, Animation launchAnimation) {
        this.position = position;
        this.size = new Vec2d(MAIN_WIDTH, MAIN_HEIGHT);
        this.launchAnimation = launchAnimation;
        this.hideAnimation = new Animation(200, false, Easing.CUBIC_OUT);
        this.drag = new Draggable();

        initializeComponents();
    }

    private void initializeComponents() {
        // Initialize title bar
        this.titleBar = new GlowTitleBar(
                new Vec2d(0, 0),
                new Vec2d(MAIN_WIDTH, 24),
                drag
        );

        // Initialize sidebar
        this.sidebar = new GlowSidebar(
                new Vec2d(0, 24),
                new Vec2d(110, MAIN_HEIGHT - 24),
                this // Pass reference to master frame
        );

        // Initialize content area
        this.contentArea = new GlowContentArea(
                new Vec2d(110, 24),
                new Vec2d(MAIN_WIDTH - 110, MAIN_HEIGHT - 24),
                sidebar
        );

        // Initialize effects renderer
        this.effectsRenderer = new GlowEffectRenderer();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        if (!Leapfrog.NANOVG.isInitialized()) return;

        float openProgress = (float) launchAnimation.getAnimationFactor();
        if (openProgress < 0.01f) return;

        // Handle GUI hiding for HUD editor
        float hideProgress = (float) hideAnimation.getAnimationFactor();
        if (guiHidden && hideProgress < 0.01f) return;

        // Update scaling state
        isScaling = openProgress < 0.98f;

        Leapfrog.NANOVG.beginRender();
        long vg = Leapfrog.NANOVG.getContext();

        // Store current mouse position
        lastMousePos = new Vec2d(mouseX, mouseY);

        // Update dragging with correct coordinates
        Vec2d localMouse = getLocalMousePos(mouseX, mouseY);
        this.drag.updateDragging(position, localMouse.x + position.x, localMouse.y + position.y);

        float x = (float) position.x;
        float y = (float) position.y;

        // Apply opening animation (scale from center)
        Leapfrog.NANOVG.saveState();

        if (isScaling) {
            float scale = 0.8f + (openProgress * 0.2f);
            Leapfrog.NANOVG.translate(x + MAIN_WIDTH * 0.5f, y + MAIN_HEIGHT * 0.5f);
            Leapfrog.NANOVG.scale(scale, scale);
            Leapfrog.NANOVG.translate(-MAIN_WIDTH * 0.5f, -MAIN_HEIGHT * 0.5f);
        } else {
            Leapfrog.NANOVG.translate(x, y);
        }

        // Apply hide animation (fade and slight scale)
        if (guiHidden) {
            float alpha = 1.0f - hideProgress;
            float scale = 1.0f - (hideProgress * 0.1f);

            Leapfrog.NANOVG.translate(MAIN_WIDTH * 0.5f, MAIN_HEIGHT * 0.5f);
            Leapfrog.NANOVG.scale(scale, scale);
            Leapfrog.NANOVG.translate(-MAIN_WIDTH * 0.5f, -MAIN_HEIGHT * 0.5f);

            // Set global alpha for fading
            NanoVG.nvgGlobalAlpha(vg, alpha);
        }

        // Render background effects
        effectsRenderer.renderDropShadow(vg, 0, 0, MAIN_WIDTH, MAIN_HEIGHT);
        effectsRenderer.renderMainBackground(vg, 0, 0, MAIN_WIDTH, MAIN_HEIGHT);

        // Render components with local mouse coordinates
        titleBar.render(context, (int)localMouse.x, (int)localMouse.y, delta, vg, position);
        sidebar.render(context, (int)localMouse.x, (int)localMouse.y, delta, vg, position);
        contentArea.render(context, (int)localMouse.x, (int)localMouse.y, delta, vg, position);

        // Render subtle border
        effectsRenderer.renderBorder(vg, 0, 0, MAIN_WIDTH, MAIN_HEIGHT,
                isMouseOver(mouseX, mouseY));

        // Reset global alpha
        if (guiHidden) {
            NanoVG.nvgGlobalAlpha(vg, 1.0f);
        }

        Leapfrog.NANOVG.restoreState();
        Leapfrog.NANOVG.endRender();
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (!isMouseOver(mouseX, mouseY)) return;

        // Convert mouse coordinates to local space
        Vec2d localMouse = getLocalMousePos(mouseX, mouseY);

        titleBar.mouseClicked(localMouse.x, localMouse.y, button);
        sidebar.mouseClicked(localMouse.x, localMouse.y, button);
        contentArea.mouseClicked(localMouse.x, localMouse.y, button);
    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {
        drag.dragging = false;

        Vec2d localMouse = getLocalMousePos(mouseX, mouseY);
        titleBar.mouseReleased(localMouse.x, localMouse.y, button);
        sidebar.mouseReleased(localMouse.x, localMouse.y, button);
        contentArea.mouseReleased(localMouse.x, localMouse.y, button);
    }

    @Override
    public void onScroll(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (!isMouseOver(mouseX, mouseY)) return;

        Vec2d localMouse = getLocalMousePos(mouseX, mouseY);
        sidebar.onScroll(localMouse.x, localMouse.y, horizontalAmount, verticalAmount);
        contentArea.onScroll(localMouse.x, localMouse.y, horizontalAmount, verticalAmount);
    }

    public void mouseMoved(double mouseX, double mouseY) {
        Vec2d localMouse = getLocalMousePos(mouseX, mouseY);
        sidebar.mouseMoved(localMouse.x, localMouse.y);
        contentArea.mouseMoved(localMouse.x, localMouse.y);
    }

    public void onKeyPressed(int keyCode, int scanCode, int modifiers) {
        // Handle H key for hiding/showing GUI in HUD editor mode
        if (hudEditorMode && keyCode == 72) { // H key
            toggleGuiVisibility();
            return;
        }

        contentArea.onKeyPressed(keyCode, scanCode, modifiers);
    }

    public void onCharTyped(char chr, int modifiers) {
        contentArea.onCharTyped(chr, modifiers);
    }

    private Vec2d getLocalMousePos(double mouseX, double mouseY) {
        if (isScaling) {
            float openProgress = (float) launchAnimation.getAnimationFactor();
            float scale = 0.8f + (openProgress * 0.2f);

            // Calculate the scaled bounds
            float centerX = (float) position.x + MAIN_WIDTH * 0.5f;
            float centerY = (float) position.y + MAIN_HEIGHT * 0.5f;

            // Reverse the scaling transformation
            float localX = ((float) mouseX - centerX) / scale + MAIN_WIDTH * 0.5f;
            float localY = ((float) mouseY - centerY) / scale + MAIN_HEIGHT * 0.5f;

            return new Vec2d(localX, localY);
        } else {
            return new Vec2d(mouseX - position.x, mouseY - position.y);
        }
    }

    public boolean isMouseOver(double mouseX, double mouseY) {
        // If GUI is hidden, don't block mouse events
        if (guiHidden && hideAnimation.getAnimationFactor() > 0.95f) {
            return false;
        }

        if (isScaling) {
            // Check if mouse is within scaled bounds
            float openProgress = (float) launchAnimation.getAnimationFactor();
            float scale = 0.8f + (openProgress * 0.2f);

            float centerX = (float) position.x + MAIN_WIDTH * 0.5f;
            float centerY = (float) position.y + MAIN_HEIGHT * 0.5f;

            float scaledWidth = MAIN_WIDTH * scale;
            float scaledHeight = MAIN_HEIGHT * scale;

            return mouseX >= centerX - scaledWidth * 0.5f &&
                    mouseX <= centerX + scaledWidth * 0.5f &&
                    mouseY >= centerY - scaledHeight * 0.5f &&
                    mouseY <= centerY + scaledHeight * 0.5f;
        } else {
            return RenderUtil.isMouseOver(position.x, position.y, MAIN_WIDTH, MAIN_HEIGHT, mouseX, mouseY);
        }
    }

    public void close() {
        launchAnimation.setState(false);
    }

    public boolean shouldClose() {
        return !launchAnimation.getState() && launchAnimation.getAnimationFactor() < 0.01;
    }

    public boolean shouldPreventClose() {
        return contentArea.hasActiveInput();
    }

    public void setPosition(Vec2d position) {
        this.position = position;
    }

    public Vec2d getPosition() {
        return position;
    }

    public Vec2d getSize() {
        return size;
    }

    /**
     * Sets HUD editor mode state
     */
    public void setHudEditorMode(boolean hudEditorMode) {
        this.hudEditorMode = hudEditorMode;

        // If disabling HUD editor mode, make sure GUI is visible
        if (!hudEditorMode && guiHidden) {
            setGuiHidden(false);
        }
    }

    /**
     * Returns whether HUD editor mode is active
     */
    public boolean isHudEditorMode() {
        return hudEditorMode;
    }

    /**
     * Toggles GUI visibility (for HUD editor mode)
     */
    public void toggleGuiVisibility() {
        if (!hudEditorMode) return;
        setGuiHidden(!guiHidden);
    }

    /**
     * Sets GUI hidden state
     */
    public void setGuiHidden(boolean hidden) {
        this.guiHidden = hidden;
        this.hideAnimation.setState(hidden);
    }

    /**
     * Returns whether GUI is currently hidden
     */
    public boolean isGuiHidden() {
        return guiHidden;
    }
}