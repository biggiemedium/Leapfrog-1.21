package dev.px.leapfrog.Module.Impl.Movement.flight;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Event;
import dev.px.leapfrog.Event.Player.Movement.PlayerMotionEvent;
import dev.px.leapfrog.Event.Player.Movement.PlayerStrafeEvent;
import dev.px.leapfrog.Event.Player.Movement.PlayerTravelEvent;
import dev.px.leapfrog.Event.Player.Movement.PlayerUpdateVelocityEvent;
import dev.px.leapfrog.Module.Impl.Movement.Flight;
import dev.px.leapfrog.Setting.Mode;
import dev.px.leapfrog.Util.Math.MovementUtil;
import org.apache.commons.lang3.RandomUtils;

public class OldNCPFlight extends Mode<Flight> {
    /**
     * Constructs a new Mode with the given name and parent.
     *
     * @param name   The name of the mode.
     * @param parent The parent object or module associated with this mode.
     */
    public OldNCPFlight(String name, Flight parent) {
        super(name, parent);
    }

    @Subscribe
    public void onMotion(PlayerMotionEvent event) {
        if(isNullCheck()) return;
        if(event.getStage() == Event.Stage.Pre) {
            event.setY(event.getY() + (mc.player.age % 2 == 0 ? RandomUtils.nextDouble(1E-10, 1E-5) : -RandomUtils.nextDouble(1E-10, 1E-5)));
            MovementUtil.setMotionY(0);
        }
    }

    @Subscribe
    public void onVelocity(PlayerUpdateVelocityEvent event) {
       // event.setSpeed(MoveUtil.getAllowedHorizontalDistance(), Math.random() / 2000);
        if(isNullCheck()) return;

        // Only modify if player is actually trying to move
        if (event.getMovementInput().lengthSquared() < 1.0E-7) {
            return;
        }

        double allowedDistance = MovementUtil.getAllowedHorizontalDistance();
        double motionMultiplier = Math.random() / 2000.0;

        event.setSpeed(allowedDistance, motionMultiplier);
        event.calculateVelocity();
    }
}
