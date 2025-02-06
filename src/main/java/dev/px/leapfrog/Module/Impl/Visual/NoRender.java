package dev.px.leapfrog.Module.Impl.Visual;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Render.RenderExplosionEvent;
import dev.px.leapfrog.Event.Render.RenderFireEvent;
import dev.px.leapfrog.Event.Render.RenderFireworkEvent;
import dev.px.leapfrog.Event.Render.RenderHurtCamEvent;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Setting;

@Module.ModuleInterface(name = "No Render", type = Type.Visual)
public class NoRender extends Module {

    public NoRender() {

    }

    private BooleanSetting fire = new BooleanSetting("Fire", this, true);
    private BooleanSetting hurtCam = new BooleanSetting("Hurt Cam", this, true);
    private BooleanSetting explosions = new BooleanSetting("Explosions", this, true);
    private BooleanSetting fireworks = new BooleanSetting("Fireworks", this, false);

    @Subscribe
    public void onFireRender(RenderFireEvent event) {
        if(fire.getValue()) {
            event.cancel();
        }
    }

    @Subscribe
    public void onHurtCamRender(RenderHurtCamEvent event) {
        if(hurtCam.getValue()) {
            event.cancel();
        }
    }

    @Subscribe
    public void onExplosionRender(RenderExplosionEvent event) {
        if(explosions.getValue()) {
            event.cancel();
        }
    }

    @Subscribe
    public void onFireworkRender(RenderFireworkEvent event) {
        if(fireworks.getValue()) {
            event.cancel();
        }
    }

}
