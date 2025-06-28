package dev.px.leapfrog.Module.Impl.Movement.flight;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Event;
import dev.px.leapfrog.Event.Player.Movement.PlayerMotionEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Impl.Movement.Flight;
import dev.px.leapfrog.Setting.Mode;
import dev.px.leapfrog.Util.Math.MovementUtil;
import net.minecraft.util.math.Box;

public class NCPFlight extends Mode<Flight> {
    /**
     * Constructs a new Mode with the given name and parent.
     *
     * @param name   The name of the mode.
     * @param parent The parent object or module associated with this mode.
     */
    public NCPFlight(String name, Flight parent) {
        super(name, parent);
    }

    @Subscribe
    public void onWorldAABBEvent(PlayerMotionEvent event) {
        if(isNullCheck()) return;

        if(event.getStage() == Event.Stage.Pre) {
            Box box = mc.player.getBoundingBox().offset(0, 1, 0);

            if (mc.world.isBlockSpaceEmpty(mc.player, box)) {
                switch (Leapfrog.POSITION.getOffGroundTicks()) {
                    case 0:
                        mc.player.jump();
                        MovementUtil.strafe(9 - Math.random() / 100f);
                        break;

                    default:
//                    if (mc.thePlayer.fallDistance < 1) {
//                        MoveUtil.strafe(MoveUtil.speed() * 1.026);
//                        if (mc.thePlayer.fallDistance > 0) mc.thePlayer.motionY += 0.02;
//                    }
                        break;
                }
            }
        }
    }

    @Override
    public void onDisable() {
        MovementUtil.stop();
    }
}
