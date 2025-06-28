package dev.px.leapfrog.Module.Impl.Movement.speed;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Event;
import dev.px.leapfrog.Event.Player.Movement.PlayerMotionEvent;
import dev.px.leapfrog.Event.Player.Movement.PlayerStrafeEvent;
import dev.px.leapfrog.Event.Player.Movement.PlayerUpdateVelocityEvent;
import dev.px.leapfrog.Module.Impl.Movement.Speed;
import dev.px.leapfrog.Setting.Mode;
import dev.px.leapfrog.Util.Math.MovementUtil;

public class MMCSpeed extends Mode<Speed> {
    /**
     * Constructs a new Mode with the given name and parent.
     *
     * @param name   The name of the mode.
     * @param parent The parent object or module associated with this mode.
     */
    public MMCSpeed(String name, Speed parent) {
        super(name, parent);
    }

    @Subscribe
    public void onStrafe(PlayerUpdateVelocityEvent event) {
        if(isNullCheck()) return;
        if (mc.player.hurtTime <= 6) {
            MovementUtil.strafe();
        }
    }

    @Subscribe
    public void onMotion(PlayerMotionEvent event) {
        if(isNullCheck()) return;
        if(event.getStage() != Event.Stage.Pre) return;

        if (mc.player.isOnGround()) {
            mc.player.jump();
        }
    }
}
