package dev.px.leapfrog.Module.Impl.Movement.scaffold;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Player.Movement.PlayerMotionEvent;
import dev.px.leapfrog.Event.Player.Movement.PlayerMoveEvent;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Module.Impl.Movement.Scaffold;
import dev.px.leapfrog.Setting.Mode;

public class GodBridge extends Mode<Scaffold> {
    /**
     * Constructs a new Mode with the given name and parent.
     *
     * @param name   The name of the mode.
     * @param parent The parent object or module associated with this mode.
     */
    public GodBridge(String name, Scaffold parent) {
        super(name, parent);
    }

    @Override
    public void onEnable() {
        super.onEnable();
    }

    @Override
    public void onDisable() {
        super.onDisable();
    }

    @Subscribe
    public void onMotion(PlayerMotionEvent event) {

        switch (event.getStage()) {
            case Pre -> {

            }

            case Post -> {

            }
        }

    }

    @Subscribe
    public void onMove(PlayerMoveEvent event) {

    }

    private float adjustYawToNearest45(float yaw) {
        return Math.round(yaw / 45.0f) * 45.0f;
    }
}
