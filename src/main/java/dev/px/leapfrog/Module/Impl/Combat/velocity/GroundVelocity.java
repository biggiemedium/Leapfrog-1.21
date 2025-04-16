package dev.px.leapfrog.Module.Impl.Combat.velocity;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Event;
import dev.px.leapfrog.Event.Input.InputMoveEvent;
import dev.px.leapfrog.Event.Player.Movement.PlayerMotionEvent;
import dev.px.leapfrog.Module.Impl.Combat.Velocity;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Setting.Mode;

public class GroundVelocity extends Mode<Velocity> {

    private final NumberSetting delay = new NumberSetting("Delay", this, 1, 0, 20, 1);

    private int ticks;

    public GroundVelocity(String name, Velocity parent) {
        super(name, parent);
    }

    @Subscribe
    public void onMotionUpdate(PlayerMotionEvent event) {
        if(mc.player == null) return;
        if(event.getStage() == Event.Stage.Pre) {
            if (ticks == delay.getValue().intValue()) {
                mc.player.setOnGround(true);
            }
            ticks++;
        }
    }

    @Subscribe
    public void onInput(InputMoveEvent event) {
        if (ticks == delay.getValue().intValue() + 1) {
            event.cancel();
            event.setJump(false);
        }
    }

}
