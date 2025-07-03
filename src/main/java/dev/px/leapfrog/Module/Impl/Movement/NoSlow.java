package dev.px.leapfrog.Module.Impl.Movement;

import dev.px.leapfrog.Module.Impl.Movement.noslow.GrimNoSlow;
import dev.px.leapfrog.Module.Impl.Movement.noslow.NCPNoSlow;
import dev.px.leapfrog.Module.Impl.Movement.noslow.PredictionNoSlow;
import dev.px.leapfrog.Module.Impl.Movement.noslow.SimpleNoSlow;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Setting.Impl.ModeSetting;

@Module.ModuleInterface(name = "No Slow", type = Type.Movement)
public class NoSlow extends Module {

    public NoSlow() {

    }

    private ModeSetting mode = new ModeSetting("Mode", this)
        .add(new SimpleNoSlow("Simple", this))
            .add(new GrimNoSlow("Grim Slot", this))
            .add(new NCPNoSlow("NCP", this))
            .add(new PredictionNoSlow("Prediction", this))
            .setDefault("Simple");

    @Override
    protected void onEnable() {
        super.onEnable();
    }

    @Override
    protected void onDisable() {
        super.onDisable();
    }

}
