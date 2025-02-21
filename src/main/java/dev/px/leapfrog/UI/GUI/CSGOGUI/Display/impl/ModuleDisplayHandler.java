package dev.px.leapfrog.UI.GUI.CSGOGUI.Display.impl;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.UI.Containers.AbstractComponent;
import dev.px.leapfrog.UI.Containers.Scroll;
import dev.px.leapfrog.UI.GUI.CSGOGUI.Components.Module.ModuleButton;
import dev.px.leapfrog.UI.GUI.CSGOGUI.Display.DisplayHandler;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import net.minecraft.client.gui.DrawContext;

import java.util.LinkedList;

public class ModuleDisplayHandler extends DisplayHandler {

    private static final float MODULE_HEIGHT = 25f;
    private static final float MODULE_SPACING = 6f;
    private static final float START_Y_OFFSET = 5f;
    private static final float SIDE_PADDING = 2f;
    private static final float SCROLL_SPEED = 8f;

    private final Type moduleType;
    private final LinkedList<AbstractComponent> modules;
    private final Scroll scroll;
    private Module selectedModule;
    private double contentHeight;
    private Animation transitionAnimation;

    public ModuleDisplayHandler(Vec2d position, Vec2d size, Type moduleType) {
        super(position, size);
        this.moduleType = moduleType;
        this.modules = new LinkedList<>();
        this.scroll = new Scroll();
        this.transitionAnimation = new Animation(300f, false, Easing.SINE_IN_OUT);
        initModules();
    }

    public void initModules() {
        modules.clear();
        double currentY = getPosition().y + START_Y_OFFSET;
        float moduleWidth = (float) getSize().x - 2 * SIDE_PADDING;

        for (Module module : Leapfrog.MODULE.getModuleByType(moduleType)) {
            ModuleButton button = new ModuleButton(
                    new Vec2d(getPosition().x + SIDE_PADDING, currentY),
                    new Vec2d(moduleWidth, MODULE_HEIGHT),
                    module,
                    this
            );
            modules.add(button);
            currentY += MODULE_HEIGHT + MODULE_SPACING;
        }

        updateContentHeight();
    }

    private void updateContentHeight() {
        double currentY = getPosition().y + START_Y_OFFSET;

        for (AbstractComponent component : modules) {
            if (component instanceof ModuleButton moduleButton) {
                moduleButton.setPosition(new Vec2d(
                        moduleButton.getPosition().x,
                        currentY
                ));
                currentY += moduleButton.getCurrentHeight() + MODULE_SPACING;
            }
        }

        contentHeight = currentY - getPosition().y;
        scroll.setMaxScroll(Math.min(0, -(contentHeight - getSize().y)));
    }

    @Override
    public void render(DrawContext context, float mouseX, float mouseY, float delta) {
        updateContentHeight(); // Update positions before rendering

        context.getMatrices().push();
        context.getMatrices().translate(0, scroll.getScrollAmount(), 0);

        double viewportTop = -scroll.getScrollAmount();
        double viewportBottom = viewportTop + getSize().y;

        for (AbstractComponent component : modules) {
            if (component instanceof ModuleButton moduleButton) {
                // Only render if the button is in the viewport
                if (moduleButton.getPosition().y + moduleButton.getCurrentHeight() >= viewportTop &&
                        moduleButton.getPosition().y <= viewportBottom) {
                    moduleButton.draw(context, mouseX, mouseY - scroll.getScrollAmount(), delta);
                }
            }
        }

        context.getMatrices().pop();
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        double adjustedY = mouseY - scroll.getScrollAmount();

        for (AbstractComponent component : modules) {
            if (component instanceof ModuleButton moduleButton) {
                if (mouseX >= moduleButton.getPosition().x &&
                        mouseX <= moduleButton.getPosition().x + moduleButton.getSize().x &&
                        adjustedY >= moduleButton.getPosition().y &&
                        adjustedY <= moduleButton.getPosition().y + moduleButton.getCurrentHeight()) {

                    moduleButton.mouseClicked(mouseX, adjustedY, button);
                    updateContentHeight(); // Update positions after a click
                    break;
                }
            }
        }
    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {
        double adjustedY = mouseY - scroll.getScrollAmount();

        for (AbstractComponent component : modules) {
            component.mouseReleased(mouseX, adjustedY, button);
        }
    }

    @Override
    public void onScroll(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (isMouseOver(mouseX, mouseY)) {
            scroll.onScroll(verticalAmount, SCROLL_SPEED);
            updateContentHeight(); // Update positions after scrolling
        }
    }

    @Override
    public void onPress(int keyCode, int scanCode, int modifiers) {
        for (AbstractComponent component : modules) {
            component.onPress(keyCode, scanCode, modifiers);
        }
    }

    private boolean isMouseOver(double mouseX, double mouseY) {
        return mouseX >= getPosition().x &&
                mouseX <= getPosition().x + getSize().x &&
                mouseY >= getPosition().y &&
                mouseY <= getPosition().y + getSize().y;
    }

    @Override
    public void setPosition(Vec2d position) {
        Vec2d offset = new Vec2d(
                position.x - getPosition().x,
                position.y - getPosition().y
        );

        super.setPosition(position);

        // Update all module positions
        for (AbstractComponent component : modules) {
            component.setPosition(new Vec2d(
                    component.getPosition().x + offset.x,
                    component.getPosition().y + offset.y
            ));
        }

        updateContentHeight();
    }

    public void setSelectedModule(Module module) {
        this.selectedModule = module;
        this.transitionAnimation.setState(true);
        this.transitionAnimation.resetToDefault();
    }

    public Module getSelectedModule() {
        return selectedModule;
    }

    public Type getModuleType() {
        return moduleType;
    }
}