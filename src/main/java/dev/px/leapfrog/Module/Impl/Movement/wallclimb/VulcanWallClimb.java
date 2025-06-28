package dev.px.leapfrog.Module.Impl.Movement.wallclimb;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Event;
import dev.px.leapfrog.Event.Player.Movement.PlayerMotionEvent;
import dev.px.leapfrog.Module.Impl.Movement.WallClimb;
import dev.px.leapfrog.Setting.Mode;
import dev.px.leapfrog.Util.Math.MovementUtil;
import net.minecraft.util.math.MathHelper;

public class VulcanWallClimb extends Mode<WallClimb> {
    /**
     * Constructs a new Mode with the given name and parent.
     *
     * @param name   The name of the mode.
     * @param parent The parent object or module associated with this mode.
     */
    public VulcanWallClimb(String name, WallClimb parent) {
        super(name, parent);
    }

    @Subscribe
    public void onMotion(PlayerMotionEvent event) {
        if(event.getStage() == Event.Stage.Pre) {
            if (mc.player.horizontalCollision) {
                if (mc.player.age % 2 == 0) {
                    event.setOnGround(true);
                    MovementUtil.setMotionXYZ(mc.player.getVelocity().x, 0.42f, mc.player.getVelocity().z);
                }

                final double yaw = MovementUtil.direction();
                event.setX(event.getX() - -MathHelper.sin((float) yaw) * 0.1f);
                event.setZ(event.getZ() - MathHelper.cos((float) yaw) * 0.1f);
            }
        }
    }
}
