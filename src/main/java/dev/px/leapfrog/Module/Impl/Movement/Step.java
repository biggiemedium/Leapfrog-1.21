package dev.px.leapfrog.Module.Impl.Movement;

import dev.px.leapfrog.Module.Impl.Movement.step.NCPStep;
import dev.px.leapfrog.Module.Impl.Movement.step.NormalStep;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.ModeSetting;

@Module.ModuleInterface(name = "Step", type = Type.Movement, description = "Lets you walk up blocks")
public class Step extends Module {

    public Step() {

    }

    private ModeSetting mode = new ModeSetting("Mode", this)
            .add(new NormalStep("Normal", this))
            .add(new NCPStep("Old NCP", this))
            .setDefault("Normal");

}
