package dev.px.leapfrog.UI.GUI.CSGOGUI.Display.impl;

import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.UI.Containers.AbstractComponent;
import dev.px.leapfrog.UI.Containers.ComponentList;
import dev.px.leapfrog.UI.GUI.CSGOGUI.Display.DisplayHandler;
import dev.px.leapfrog.Util.Interfaces.IScroll;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import net.minecraft.client.gui.DrawContext;

public class SettingDisplayHandler extends DisplayHandler implements IScroll {

    private final Module module;
    private ComponentList<?> settings;

    public SettingDisplayHandler(Vec2d position, Vec2d size, Module module) {
        super(position, size);
        this.module = module;
        this.settings = new ComponentList<>();
        initSettings();
    }

    private void initSettings() {

    }

    @Override
    public void render(DrawContext context, float mouseX, float mouseY, float delta) {
        // Render settings components here
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        // Handle mouse clicks for settings components here
    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {
        // Handle mouse releases for settings components here
    }

    @Override
    public void onScroll(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        // Handle scrolling for settings components here
    }

    @Override
    public void setPosition(Vec2d position) {
        Vec2d offset = new Vec2d(
                position.x - getPosition().x,
                position.y - getPosition().y
        );

        super.setPosition(position);

        // Update all settings component positions
        for (AbstractComponent component : this.settings.getComponents()) {
            component.setPosition(new Vec2d(
                    component.getPosition().x + offset.x,
                    component.getPosition().y + offset.y
            ));
        }
    }
}
