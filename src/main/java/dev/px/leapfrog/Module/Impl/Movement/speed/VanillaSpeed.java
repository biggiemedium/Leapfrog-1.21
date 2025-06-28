package dev.px.leapfrog.Module.Impl.Movement.speed;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Player.Movement.PlayerUpdateVelocityEvent;
import dev.px.leapfrog.Module.Impl.Movement.Speed;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Setting.Mode;
import dev.px.leapfrog.Util.Math.MovementUtil;

public class VanillaSpeed extends Mode<Speed> {
    /**
     * Constructs a new Mode with the given name and parent.
     *
     * @param name   The name of the mode.
     * @param parent The parent object or module associated with this mode.
     */
    public VanillaSpeed(String name, Speed parent) {
        super(name, parent);
    }

    private final BooleanSetting hurtBoost = new BooleanSetting("Hurt Boost", this, false);
    private final NumberSetting boostSpeed = new NumberSetting("Boost Speed", this, 1, 0.1, 9.5, 0.1);


    @Subscribe
    public void onStrafe(PlayerUpdateVelocityEvent event) {
        if (!MovementUtil.isMoving()) {
            MovementUtil.stop();
            return;
        }

        if (mc.player.isOnGround()) {
            mc.player.jump();
        }

        if (hurtBoost.getValue() && mc.player.hurtTime == 9) {
            MovementUtil.strafe(boostSpeed.getValue().doubleValue());
        }

        MovementUtil.strafe();
    }
}
