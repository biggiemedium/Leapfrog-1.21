package dev.px.leapfrog.Module.Impl.Movement.noslow;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Player.NoSlow.PlayerSlowDownEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Impl.Movement.NoSlow;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Setting.Mode;

public class PredictionNoSlow extends Mode<NoSlow> {
    /**
     * Constructs a new Mode with the given name and parent.
     *
     * @param name   The name of the mode.
     * @param parent The parent object or module associated with this mode.
     */
    public PredictionNoSlow(String name, NoSlow parent) {
        super(name, parent);
    }

    private final NumberSetting amount = new NumberSetting("Amount", this, 2, 2, 5, 1);

    @Subscribe
    public void onSlow(PlayerSlowDownEvent event) {
        if(isNullCheck()) return;

        if (Leapfrog.POSITION.getOnGroundTicks() % this.amount.getValue().intValue() != 0) {
            event.cancel();
        }
    }
}
