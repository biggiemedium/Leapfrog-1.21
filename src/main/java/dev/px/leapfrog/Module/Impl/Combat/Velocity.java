package dev.px.leapfrog.Module.Impl.Combat;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Player.PlayerMotionEvent;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Setting.Setting;

@Module.ModuleInterface(name = "Velocity", type = Type.Combat)
public class Velocity extends Module {

    public Velocity() {

    }



    @Subscribe
    public void onMotionEvent(PlayerMotionEvent event) {

        switch (event.getStage()) {
            case Pre -> {

            }
        }
    }


    private enum Mode {
        Sneak,
        Packet
    }

}
