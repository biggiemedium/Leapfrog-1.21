package dev.px.leapfrog.Module.Impl.Movement.speed;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Event;
import dev.px.leapfrog.Event.Player.Movement.PlayerMotionEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Impl.Movement.Speed;
import dev.px.leapfrog.Setting.Mode;
import dev.px.leapfrog.Util.Math.MovementUtil;
import net.minecraft.util.math.Vec3d;

public class MatrixSpeed extends Mode<Speed> {
    /**
     * Constructs a new Mode with the given name and parent.
     *
     * @param name   The name of the mode.
     * @param parent The parent object or module associated with this mode.
     */
    public MatrixSpeed(String name, Speed parent) {
        super(name, parent);
    }

    // Used to track if the player was moving on the last tick
    // Used to slow down when releasing keys
    private boolean lastTickMoving = false;

    @Subscribe
    public void onMotion(PlayerMotionEvent event) {
        if(isNullCheck()) return;

        if(event.getStage() == Event.Stage.Pre) {
            if (MovementUtil.isMoving()) {
                if (mc.player.isOnGround()) {
                    mc.player.jump();
                }

                if (mc.player.getVelocity().y > 0) {
                    mc.player.setVelocity(new Vec3d(
                            mc.player.getVelocity().x * 1.004,
                            mc.player.getVelocity().y,
                            mc.player.getVelocity().z * 1.004
                    ));

                }
            } else if (lastTickMoving) {
                mc.player.setVelocity(new Vec3d(
                        mc.player.getVelocity().x / 4,
                        mc.player.getVelocity().y,
                        mc.player.getVelocity().z / 4
                ));
            }

            Leapfrog.POSITION.setOmniSprinting(true);
        } else {
            lastTickMoving = MovementUtil.isMoving();
        }
    }
}
