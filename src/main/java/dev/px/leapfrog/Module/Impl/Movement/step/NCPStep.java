package dev.px.leapfrog.Module.Impl.Movement.step;

import dev.px.leapfrog.Module.Impl.Movement.Step;
import dev.px.leapfrog.Setting.Mode;

public class NCPStep extends Mode<Step> {
    /**
     * Constructs a new Mode with the given name and parent.
     *
     * @param name   The name of the mode.
     * @param parent The parent object or module associated with this mode.
     */
    public NCPStep(String name, Step parent) {
        super(name, parent);
    }

    @Override
    public void onDisable() {
        //mc.player.getStepHeight();
    }
}
