package dev.px.leapfrog.UI.Containers;

import dev.px.leapfrog.Setting.Setting;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import net.minecraft.client.gui.DrawContext;

public class SettingComponent<T, P extends AbstractComponent> extends AbstractComponent {

    private P parent;
    private Setting<T> setting;

    public SettingComponent(Vec2d position, Setting<T> setting, int width, int height, P parent) {
        super(position, width, height);
        this.setting = setting;
        this.parent = parent;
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

    public P getParent() {
        return parent;
    }

    public Setting<T> getSetting() {
        return setting;
    }
}
