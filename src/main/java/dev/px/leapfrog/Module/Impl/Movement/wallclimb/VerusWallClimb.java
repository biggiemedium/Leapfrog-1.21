package dev.px.leapfrog.Module.Impl.Movement.wallclimb;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Event;
import dev.px.leapfrog.Event.Player.Movement.PlayerMotionEvent;
import dev.px.leapfrog.Module.Impl.Movement.WallClimb;
import dev.px.leapfrog.Setting.Mode;

public class VerusWallClimb extends Mode<WallClimb> {
    /**
     * Constructs a new Mode with the given name and parent.
     *
     * @param name   The name of the mode.
     * @param parent The parent object or module associated with this mode.
     */
    public VerusWallClimb(String name, WallClimb parent) {
        super(name, parent);
    }


    @Subscribe
    public void onMotion(PlayerMotionEvent event) {
        if(event.getStage() == Event.Stage.Pre) {
            if (mc.player.horizontalCollision && mc.player.age % 2 == 0) {
                mc.player.jump();
            }
        }
    }
}
