package dev.px.leapfrog.Module.Impl.Movement.flight;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Input.InputMoveEvent;
import dev.px.leapfrog.Event.Player.Movement.PlayerMotionEvent;
import dev.px.leapfrog.Event.Player.Movement.PlayerStrafeEvent;
import dev.px.leapfrog.Event.Player.Movement.PlayerUpdateVelocityEvent;
import dev.px.leapfrog.Module.Impl.Movement.Flight;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Setting.Mode;
import dev.px.leapfrog.Util.Math.MovementUtil;
import net.minecraft.util.math.Vec3d;

public class VanillaFlight extends Mode<Flight> {
    /**
     * Constructs a new Mode with the given name and parent.
     *
     * @param name   The name of the mode.
     * @param parent The parent object or module associated with this mode.
     */
    public VanillaFlight(String name, Flight parent) {
        super(name, parent);
    }

    private final NumberSetting speed = new NumberSetting("Speed", this, 1, 0.1, 7, 1);

    @Subscribe
    public void onStrafe(PlayerUpdateVelocityEvent event) {
        float speed = this.speed.getValue().floatValue();
        event.cancel();
        event.setMovementInput(new Vec3d(
                speed,
                0,
                speed));
        //event.setSpeed(speed);
    }

    @Subscribe
    public void onMotion(PlayerMotionEvent event) {
        mc.player.setVelocity(new Vec3d(
                mc.player.getVelocity().x,
                (float) 0 + ((mc.options.jumpKey.isPressed() ? speed.getValue().floatValue() : 0.0D) - (mc.options.sneakKey.isPressed() ? speed.getValue().floatValue() : 0.0D)),
                mc.player.getVelocity().z
        ));
    }

    @Subscribe
    public void onMove(InputMoveEvent event) {
        event.setSneak(false);
    }

    @Override
    public void onDisable() {
        MovementUtil.stop();
    }
}
