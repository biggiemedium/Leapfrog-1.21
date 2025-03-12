
package dev.px.leapfrog.UI.GUI.CSGOGUI.Containers;

import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.UI.Containers.Container;
import dev.px.leapfrog.UI.GUI.CSGOGUI.Display.DisplayHandler;
import dev.px.leapfrog.UI.GUI.CSGOGUI.Display.impl.ElementDisplayHandler;
import dev.px.leapfrog.UI.GUI.CSGOGUI.Display.impl.ModuleDisplayHandler;
import dev.px.leapfrog.UI.GUI.CSGOGUI.Display.impl.ThemeDisplayHandler;
import dev.px.leapfrog.Util.Interfaces.IComponent;
import dev.px.leapfrog.Util.Interfaces.IKey;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.gui.DrawContext;

import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class MainDisplayContainer extends Container implements IComponent, IKey {

    private DisplayHandler currentHandler;
    private final CategoryContainer categoryContainer;
    private final Map<String, DisplayHandler> displayHandlers;
    private boolean initialized;
    private Color backgroundColor;

    public MainDisplayContainer(Vec2d position, Vec2d size, CategoryContainer categoryContainer, Color backgroundColor) {
        super(position, size);
        this.categoryContainer = categoryContainer;
        this.displayHandlers = new HashMap<>();
        this.initialized = false;
        this.backgroundColor = backgroundColor;
    }

    public void initHandlers() {
        if (initialized) return;

        for (Type type : Type.values()) {
            DisplayHandler handler = new ModuleDisplayHandler(getPosition(), getSize(), type);
            displayHandlers.put(type.name(), handler);
        }

        displayHandlers.put("HUD", new ElementDisplayHandler(getPosition(), getSize()));
        displayHandlers.put("Theme", new ThemeDisplayHandler(getPosition(), getSize()));

        updateCurrentHandler();
        initialized = true;
    }

    private void updateCurrentHandler() {
        if (categoryContainer.selectedButton != null) {
            String category = categoryContainer.selectedButton.text;
            DisplayHandler newHandler = displayHandlers.get(category);

            if (newHandler != null && currentHandler != newHandler) {
                currentHandler = newHandler;
                currentHandler.setPosition(getPosition());
            }
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        if (!initialized) {
            initHandlers();
        }

        updateCurrentHandler();

        // Draw background
        RenderUtil.drawRoundedRectShader(
                context.getMatrices(),
                (float) getPosition().x,
                (float) getPosition().y,
                (float) getSize().x,
                (float) getSize().y,
                4f,
                255,
                this.backgroundColor
        );

        // Render current handler
        if (currentHandler != null) {
            context.getMatrices().push();
            RenderUtil.beginScissor(
                    getPosition().x,
                    getPosition().y,
                    getPosition().x + getSize().x,
                    getPosition().y + getSize().y
            );

            currentHandler.render(context, mouseX, mouseY, delta);

            RenderUtil.endScissor();
            context.getMatrices().pop();
        }
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (isMouseWithinBounds(mouseX, mouseY) && currentHandler != null) {
            currentHandler.mouseClicked(mouseX, mouseY, button);
        }
    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {
        if (currentHandler != null) {
            currentHandler.mouseReleased(mouseX, mouseY, button);
        }
    }

    public void onScroll(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (isMouseWithinBounds(mouseX, mouseY) && currentHandler != null) {
            currentHandler.onScroll(mouseX, mouseY, horizontalAmount, verticalAmount);
        }
    }

    @Override
    public void setPosition(Vec2d newPosition) {
        super.setPosition(newPosition);

        if (initialized && !displayHandlers.isEmpty()) {
            displayHandlers.values().forEach(handler ->
                    handler.setPosition(newPosition)
            );
        }
    }

    private boolean isMouseWithinBounds(double mouseX, double mouseY) {
        return mouseX >= getPosition().x && mouseX <= getPosition().x + getSize().x &&
                mouseY >= getPosition().y && mouseY <= getPosition().y + getSize().y;
    }

    @Override
    public void onPress(int keyCode, int scanCode, int modifiers) {
        if(currentHandler != null) {
            currentHandler.onPress(keyCode, scanCode, modifiers);
        }
    }
}