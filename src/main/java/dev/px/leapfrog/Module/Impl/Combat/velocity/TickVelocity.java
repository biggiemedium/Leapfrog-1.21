package dev.px.leapfrog.Module.Impl.Combat.velocity;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Module.Impl.Combat.Velocity;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Setting.Mode;
import dev.px.leapfrog.Util.Math.MovementUtil;

public class TickVelocity extends Mode<Velocity> {

    private final NumberSetting tickVelocity = new NumberSetting("Tick Velocity", this, 1, 1, 6, 1);


    /**
     * Constructs a new Mode with the given name and parent.
     *
     * @param name   The name of the mode.
     * @param parent The parent object or module associated with this mode.
     */
    public TickVelocity(String name, Velocity parent) {
        super(name, parent);
    }

    @Subscribe
    public void onTick(PlayerTickEvent event) {
        if(mc.player == null) return;

        if (mc.player.hurtTime == 10 - tickVelocity.getValue().intValue()) {
            MovementUtil.stopAllMovement();
        }
    }
}
