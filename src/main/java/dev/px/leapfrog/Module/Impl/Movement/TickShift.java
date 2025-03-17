package dev.px.leapfrog.Module.Impl.Movement;

import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.NumberSetting;

@Module.ModuleInterface(name = "Tick Shift", type = Type.Movement, description = "Saves then suddenly releases packets")
public class TickShift extends Module {

    public TickShift() {

    }

    private NumberSetting ticks = new NumberSetting("Max Ticks", this, 10, 1, 20, 0);

}
