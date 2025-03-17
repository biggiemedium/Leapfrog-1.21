package dev.px.leapfrog.Module.Impl.Combat;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Event.World.WorldChangeEvent;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;

@Module.ModuleInterface(name = "Kill Aura", type = Type.Combat, description = "Attacks targets with sword or axe")
public class KillAura extends Module {

    public KillAura() {

    }


    private BooleanSetting smartToggle = new BooleanSetting("Smart Toggle", this, true);

    @Subscribe
    public void onTick(PlayerTickEvent event) {
        switch (event.getStage()) {
            case Pre -> {

            }

            case Post -> {

            }
        }
    }


    @Subscribe
    public void onWorldChange(WorldChangeEvent event) {
        if(this.smartToggle.getValue()) {
            this.toggle();
        }
    }
}
