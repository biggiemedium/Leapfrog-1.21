package dev.px.leapfrog.Module.Impl.Movement.step;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Player.Movement.PlayerMotionEvent;
import dev.px.leapfrog.Event.Player.Movement.PlayerStepEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Impl.Movement.Step;
import dev.px.leapfrog.Setting.Mode;
import dev.px.leapfrog.Util.Game.Entity.PlayerUtil;

public class NormalStep extends Mode<Step> {
    /**
     * Constructs a new Mode with the given name and parent.
     *
     * @param name   The name of the mode.
     * @param parent The parent object or module associated with this mode.
     */
    public NormalStep(String name, Step parent) {
        super(name, parent);
    }

    @Subscribe
    public void onPlayerStep(PlayerStepEvent event) {
        if (mc.player != null && mc.player.isOnGround() && mc.player.horizontalCollision) {
            event.setStep(1.0F);
            event.cancel();
        }
    }

}
