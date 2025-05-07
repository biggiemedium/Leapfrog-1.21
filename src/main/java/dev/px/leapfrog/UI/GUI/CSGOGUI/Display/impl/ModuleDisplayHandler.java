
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
import dev.px.leapfrog.Util.Render.RenderUtil;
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
    public final Scroll scroll;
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

        for (Module module : Leapfrog.MODULE.getModuleByType(() -> moduleType)) {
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

    public void updateContentHeight() {
        double currentY = getPosition().y + START_Y_OFFSET;
        double totalHeight = 0;

        // Calculate total height including expanded states and their settings
        for (AbstractComponent component : modules) {
            if (component instanceof ModuleButton moduleButton) {
                moduleButton.setPosition(new Vec2d(
                        moduleButton.getPosition().x,
                        currentY
                ));

                // Get the full height including expanded state and settings
                double buttonTotalHeight = moduleButton.getCurrentHeight() + MODULE_SPACING;

                // Add the current module's height to the total
                currentY += buttonTotalHeight;
                totalHeight += buttonTotalHeight;
            }
        }

        contentHeight = totalHeight;

        // Calculate maximum scroll based on total content height
        // Add EXTRA_SCROLL_PADDING to ensure we can scroll to see the last item fully
        double maxScroll = Math.min(0, -(contentHeight - getSize().y));

        // Update scroll bounds
        scroll.setMaxScroll(0);
        scroll.setMinScroll(maxScroll);

        // Ensure scroll amount stays within bounds
        if (scroll.getScrollAmount() < maxScroll) {
            scroll.setScrollAmount(maxScroll);
        }
    }


    @Override
    public void render(DrawContext context, float mouseX, float mouseY, float delta) {
        scroll.updateScroll();
        updateContentHeight();

        // Begin scissor for the main container
        context.getMatrices().push();
        RenderUtil.beginScissor(
                getPosition().x,
                getPosition().y,
                getPosition().x + getSize().x,
                getPosition().y + getSize().y
        );

        // Remove the context.getMatrices().translate() and instead adjust each module's position directly
        double scrollAmount = scroll.getScrollAmount();

        for (AbstractComponent component : modules) {
            if (component instanceof ModuleButton moduleButton) {
                // Temporarily adjust the button's position for rendering
                Vec2d originalPos = moduleButton.getPosition();
                moduleButton.setPosition(new Vec2d(
                        originalPos.x,
                        originalPos.y + scrollAmount
                ));

                moduleButton.draw(context, mouseX, mouseY, delta);

                // Restore the original position
                moduleButton.setPosition(originalPos);
            }
        }

        RenderUtil.endScissor();
        context.getMatrices().pop();
    }

    @Override
    public void onScroll(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (isMouseOver(mouseX, mouseY)) {
            double multiplier = SCROLL_SPEED * (contentHeight / getSize().y);
            scroll.onScroll(verticalAmount, multiplier);
            updateContentHeight();
        }
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        double scrollAmount = scroll.getScrollAmount();

        for (int i = modules.size() - 1; i >= 0; i--) {
            AbstractComponent component = modules.get(i);
            if (component instanceof ModuleButton moduleButton) {
                // Use the actual rendered position for hit detection
                Vec2d renderedPos = new Vec2d(
                        moduleButton.getPosition().x,
                        moduleButton.getPosition().y + scrollAmount
                );

                double moduleTop = renderedPos.y;
                double moduleBottom = moduleTop + moduleButton.getCurrentHeight();

                if (mouseX >= renderedPos.x &&
                        mouseX <= renderedPos.x + moduleButton.getSize().x &&
                        mouseY >= moduleTop &&
                        mouseY <= moduleBottom) {

                    // Temporarily set the button's position for click handling
                    Vec2d originalPos = moduleButton.getPosition();
                    moduleButton.setPosition(renderedPos);

                    // Handle the click
                    moduleButton.mouseClicked(mouseX, mouseY, button);

                    // Restore original position
                    moduleButton.setPosition(originalPos);

                    updateContentHeight();
                    return; // Return after handling the click to prevent clicking through to other modules
                }
            }
        }
    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {
        double scrollAmount = scroll.getScrollAmount();

        for (AbstractComponent component : modules) {
            if (component instanceof ModuleButton moduleButton) {
                // Use the actual rendered position
                Vec2d renderedPos = new Vec2d(
                        moduleButton.getPosition().x,
                        moduleButton.getPosition().y + scrollAmount
                );

                // Temporarily set the button's position for release handling
                Vec2d originalPos = moduleButton.getPosition();
                moduleButton.setPosition(renderedPos);

                moduleButton.mouseReleased(mouseX, mouseY, button);

                // Restore original position
                moduleButton.setPosition(originalPos);
            }
        }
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

    public Scroll getScroll() {
        return scroll;
    }
}
