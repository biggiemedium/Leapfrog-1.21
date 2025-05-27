package dev.px.leapfrog.UI.GUI.DropdownGUI;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.File.Impl.DropdownGUIConfig;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class DropdownGUI extends Screen implements Global {

    public DropdownMasterContainer masterContainer;
    private Animation openAnimation;
    private boolean closing;

    public DropdownGUI() {
        super(Text.of("Leapfrog UI"));
        this.openAnimation = new Animation(400, false, Easing.CUBIC_OUT);
        this.masterContainer = new DropdownMasterContainer(new Vec2d(25, 25));
    }

    @Override
    protected void init() {
        this.openAnimation.setState(true);
        this.closing = false;
        this.masterContainer.init();

        Leapfrog.CONFIG.getConfig(() -> DropdownGUIConfig.class).applyConfig();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        if(this.closing && this.openAnimation.getAnimationFactor() <= 0.01) {
            mc.setScreen(null);
            return;
        }

        Leapfrog.NANOVG.beginRender();

        double animProgress = this.openAnimation.getAnimationFactor();
        this.masterContainer.render(context, mouseX, mouseY, delta, animProgress);
        this.masterContainer.mouseMoved(mouseX, mouseY);

        Leapfrog.NANOVG.endRender();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        this.masterContainer.mouseClicked(mouseX, mouseY, button);
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        this.masterContainer.mouseReleased(mouseX, mouseY, button);
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        this.masterContainer.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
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
        Leapfrog.CONFIG.getConfig(() -> DropdownGUIConfig.class).save();
        Leapfrog.CONFIG.saveAll();

        if (!closing) {
            this.closing = true;
            this.openAnimation.setState(false);
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return true;
    }
}