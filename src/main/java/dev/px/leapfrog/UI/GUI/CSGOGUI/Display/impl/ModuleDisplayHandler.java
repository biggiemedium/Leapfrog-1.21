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
    private static final float SCROLL_SPEED = 15f;
    private static final float EXTRA_SCROLL_PADDING = 50f;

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
        double totalHeight = 0;

        // First pass: Calculate total height including expanded states
        for (AbstractComponent component : modules) {
            if (component instanceof ModuleButton moduleButton) {
                moduleButton.setPosition(new Vec2d(
                        moduleButton.getPosition().x,
                        currentY
                ));

                // Get the full height including expanded state
                double buttonTotalHeight = moduleButton.getCurrentHeight() + MODULE_SPACING;
                currentY += buttonTotalHeight;
                totalHeight += buttonTotalHeight;
            }
        }

        contentHeight = totalHeight;

        // Calculate maximum scroll based on total content height
        double maxScroll = Math.min(0, -(contentHeight - getSize().y));

        // Update scroll bounds
        scroll.setMaxScroll(maxScroll);

        // Ensure scroll amount stays within bounds
        if (scroll.getScrollAmount() < maxScroll) {
            scroll.setScrollAmount(maxScroll);
        }
    }

    @Override
    public void render(DrawContext context, float mouseX, float mouseY, float delta) {
        // Update content height before rendering to account for any changes in expanded states
        updateContentHeight();

        context.getMatrices().push();
        context.getMatrices().translate(0, scroll.getScrollAmount(), 0);

        double viewportTop = -scroll.getScrollAmount();
        double viewportBottom = viewportTop + getSize().y + EXTRA_SCROLL_PADDING;

        for (AbstractComponent component : modules) {
            if (component instanceof ModuleButton moduleButton) {
                double moduleTop = moduleButton.getPosition().y;
                double moduleBottom = moduleTop + moduleButton.getCurrentHeight();

                // Only render if module is within the viewport
                if (moduleBottom >= viewportTop - EXTRA_SCROLL_PADDING &&
                        moduleTop <= viewportBottom + EXTRA_SCROLL_PADDING) {
                    moduleButton.draw(context, mouseX, mouseY - scroll.getScrollAmount(), delta);
                }
            }
        }

        context.getMatrices().pop();
    }

    @Override
    public void onScroll(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (isMouseOver(mouseX, mouseY)) {
            // Calculate new scroll amount with increased sensitivity
            double scrollAmount = -verticalAmount * SCROLL_SPEED;
            double newScrollAmount = scroll.getScrollAmount() + scrollAmount;

            // Get the current max scroll value
            double maxScroll = Math.min(0, -(contentHeight - getSize().y));

            // Clamp scroll amount between max scroll and 0
            newScrollAmount = Math.max(maxScroll, Math.min(0, newScrollAmount));

            scroll.setScrollAmount(newScrollAmount);

            updateContentHeight();
        }
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        double adjustedY = mouseY - scroll.getScrollAmount();

        for (AbstractComponent component : modules) {
            if (component instanceof ModuleButton moduleButton) {
                double moduleTop = moduleButton.getPosition().y;
                double moduleBottom = moduleTop + moduleButton.getCurrentHeight();

                if (mouseX >= moduleButton.getPosition().x &&
                        mouseX <= moduleButton.getPosition().x + moduleButton.getSize().x &&
                        adjustedY >= moduleTop &&
                        adjustedY <= moduleBottom) {

                    moduleButton.mouseClicked(mouseX, adjustedY, button);
                    // Update height immediately after click to account for expansion
                    updateContentHeight();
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
        // Update height after release to account for any changes
        updateContentHeight();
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