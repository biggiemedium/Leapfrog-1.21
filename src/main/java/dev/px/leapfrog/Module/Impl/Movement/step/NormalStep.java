package dev.px.leapfrog.Module.Impl.Movement.step;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Player.Movement.PlayerMotionEvent;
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
    public void onMotion(PlayerMotionEvent event) {
     //   if (mc.player.isOnGround() && !PlayerUtil.inLiquid()) {
     //       mc.player.stepHeight = this.height.getValue().floatValue();
     //   } else {
     //       mc.thePlayer.stepHeight = 0.6F;
     //   }
    }
}
