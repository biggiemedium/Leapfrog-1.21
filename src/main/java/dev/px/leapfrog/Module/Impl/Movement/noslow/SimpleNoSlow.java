package dev.px.leapfrog.Module.Impl.Movement.noslow;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Player.NoSlow.PlayerSlowDownEvent;
import dev.px.leapfrog.Module.Impl.Movement.NoSlow;
import dev.px.leapfrog.Setting.Mode;

public class SimpleNoSlow extends Mode<NoSlow> {
    /**
     * Constructs a new Mode with the given name and parent.
     *
     * @param name   The name of the mode.
     * @param parent The parent object or module associated with this mode.
     */
    public SimpleNoSlow(String name, NoSlow parent) {
        super(name, parent);
    }

    @Subscribe
    public void onSlowDown(PlayerSlowDownEvent event) {
        event.setMultiplier(1.0f, 1.0f);
        event.cancel();
    }

    @Override
    public void onEnable() {
        super.onEnable();
    }

    @Override
    public void onDisable() {
        super.onDisable();
    }
}
