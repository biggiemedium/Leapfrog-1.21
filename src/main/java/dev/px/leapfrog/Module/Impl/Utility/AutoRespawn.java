package dev.px.leapfrog.Module.Impl.Utility;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Render.RenderScreenEvent;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import net.minecraft.client.gui.screen.DeathScreen;

@Module.ModuleInterface(name = "Auto Respawn", type = Type.Utility, description = "Removes death screen")
public class AutoRespawn extends Module {

    public AutoRespawn() {

    }

    @Subscribe
    public void onDeath(RenderScreenEvent event) {
        if(isNullCheck()) return;
        if(event.getScreen() instanceof DeathScreen) {
            mc.player.requestRespawn();
            event.cancel();
        }
    }

}
