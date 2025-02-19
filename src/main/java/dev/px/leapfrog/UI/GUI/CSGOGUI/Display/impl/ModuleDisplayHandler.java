package dev.px.leapfrog.UI.GUI.CSGOGUI.Display.impl;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.UI.Containers.AbstractComponent;
import dev.px.leapfrog.UI.Containers.Scroll;
import dev.px.leapfrog.UI.GUI.CSGOGUI.Components.ModuleButton;
import dev.px.leapfrog.UI.GUI.CSGOGUI.Display.DisplayHandler;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import net.minecraft.client.gui.DrawContext;

import java.util.LinkedList;

public class ModuleDisplayHandler extends DisplayHandler {

    private static final float MODULE_HEIGHT = 20f;
    private static final float MODULE_SPACING = 5f;
    private static final float SCROLL_SPEED = 8f;

    private final Type moduleType;
    private final LinkedList<AbstractComponent> modules;
    private final Scroll scroll;
    private Module selectedModule;
    private double contentHeight;

    public ModuleDisplayHandler(Vec2d position, Vec2d size, Type moduleType) {
        super(position, size);
        this.moduleType = moduleType;
        this.modules = new LinkedList<>();
        this.scroll = new Scroll();
        initModules();
    }

    public void initModules() {
        modules.clear();
        double currentY = getPosition().y;

        for (Module module : Leapfrog.MODULE.getModuleByType(moduleType)) {
            ModuleButton button = new ModuleButton(
                    new Vec2d(getPosition().x, currentY),
                    new Vec2d(getSize().x, MODULE_HEIGHT),
                    module,
                    this
            );
            modules.add(button);
            currentY += MODULE_HEIGHT + MODULE_SPACING;
        }

        contentHeight = currentY - getPosition().y;
        scroll.setMaxScroll(Math.min(0, -(contentHeight - getSize().y)));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Push matrix for scroll transformation
        context.getMatrices().push();
        context.getMatrices().translate(0, scroll.getScrollAmount(), 0);

        // Render visible modules
        double scrolledY = getPosition().y - scroll.getScrollAmount();
        for (AbstractComponent component : modules) {
            // Only render if module is in view
            if (component.getPosition().y + MODULE_HEIGHT >= scrolledY &&
                    component.getPosition().y <= scrolledY + getSize().y) {
                component.draw(context, mouseX, mouseY - scroll.getScrollAmount(), delta);
            }
        }

        context.getMatrices().pop();
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        // Adjust mouse Y for scroll
        double adjustedY = mouseY - scroll.getScrollAmount();

        for (AbstractComponent component : modules) {
            if (mouseX >= component.getPosition().x &&
                    mouseX <= component.getPosition().x + component.getSize().x &&
                    adjustedY >= component.getPosition().y &&
                    adjustedY <= component.getPosition().y + component.getSize().y) {

                component.mouseClicked(mouseX, adjustedY, button);
                break;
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
    }

    public void setSelectedModule(Module module) {
        this.selectedModule = module;
    }

    public Module getSelectedModule() {
        return selectedModule;
    }

    public Type getModuleType() {
        return moduleType;
    }
}
