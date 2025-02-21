package dev.px.leapfrog.UI.GUI.CSGOGUI.Components.Setting;

import dev.px.leapfrog.Setting.Setting;
import dev.px.leapfrog.UI.Containers.AbstractComponent;
import dev.px.leapfrog.Util.Interfaces.IScroll;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import net.minecraft.client.gui.DrawContext;

public abstract class SettingButton<T> extends AbstractComponent implements IScroll {

    public Setting<T> setting;

    public SettingButton(Vec2d position, Vec2d size, Setting<T> setting) {
        super(position, size);
        this.setting = setting;
    }

    @Override
    public void draw(DrawContext context, double mouseX, double mouseY, float delta) {

    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {

    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {

    }

    @Override
    public void onScroll(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {

    }

    @Override
    public void onPress(int keyCode, int scanCode, int modifiers) {

    }
}
