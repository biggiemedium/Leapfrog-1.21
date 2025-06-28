package dev.px.leapfrog.Module.Impl.Movement.wallclimb;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Player.Movement.PlayerMotionEvent;
import dev.px.leapfrog.Module.Impl.Movement.WallClimb;
import dev.px.leapfrog.Setting.Mode;
import dev.px.leapfrog.Util.Math.MovementUtil;

public class MMCWallClimb extends Mode<WallClimb> {
    /**
     * Constructs a new Mode with the given name and parent.
     *
     * @param name   The name of the mode.
     * @param parent The parent object or module associated with this mode.
     */
    public MMCWallClimb(String name, WallClimb parent) {
        super(name, parent);
    }

    private boolean hitHead;

    @Subscribe
    public void onMotion(PlayerMotionEvent event) {
        if (mc.player.horizontalCollision && !hitHead && mc.player.age % 3 == 0) {
            MovementUtil.setMotionXYZ(mc.player.getVelocity().x, 0.42f, mc.player.getVelocity().z);
        }

        if (mc.player.verticalCollision) {
            hitHead = !mc.player.isOnGround();
        }
    }
}
