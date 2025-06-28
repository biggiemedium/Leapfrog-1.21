package dev.px.leapfrog.Module.Impl.Visual.esp;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Render.Render3DEvent;
import dev.px.leapfrog.Module.Impl.Visual.ESP;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Setting.Mode;
import dev.px.leapfrog.Util.Render.WorldRenderer.WorldRendererUtil;
import net.minecraft.entity.Entity;

public class BoxESP extends Mode<ESP> {
    /**
     * Constructs a new Mode with the given name and parent.
     *
     * @param name   The name of the mode.
     * @param parent The parent object or module associated with this mode.
     */
    public BoxESP(String name, ESP parent) {
        super(name, parent);
    }

    private final NumberSetting lineWidth = new NumberSetting("Box Line width", this, 2, 0.5, 3.5f, 1);

    @Subscribe
    public void onRender3D(Render3DEvent event) {
        if(isNullCheck()) return;

        for(Entity e : mc.world.getEntities()) {
            if(getParent().shouldRender(e)) {
                WorldRendererUtil.drawBoxOutline(event.getMatrixStack(), e.getBoundingBox(), getParent().getColorFor(e), this.lineWidth.getValue().floatValue(), true);
            }

        }

    }
}
