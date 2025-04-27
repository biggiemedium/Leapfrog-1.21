package dev.px.leapfrog.Module.Impl.Movement;

import dev.px.leapfrog.Module.Impl.Movement.jesus.GrimJesus;
import dev.px.leapfrog.Module.Impl.Movement.jesus.KharuJesus;
import dev.px.leapfrog.Module.Impl.Movement.jesus.NCPJesus;
import dev.px.leapfrog.Module.Impl.Movement.jesus.VanillaJesus;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.ModeSetting;

@Module.ModuleInterface(name = "Jesus", type = Type.Movement, description = "Allows you to walk on water")
public class Jesus extends Module {

    public Jesus() {

    }

    private ModeSetting mode = new ModeSetting("Mode", this)
            .add(new VanillaJesus("Vanilla", this))
            .add(new NCPJesus("NCP", this))
            .add(new KharuJesus("Kharu", this))
          //  .add(new GrimJesus("Grim", this)) // doesn't work. Using the wall collision is patched or something
            .setDefault("NCP");

    @Override
    protected void onEnable() {
        super.onEnable();
    }

    @Override
    protected void onDisable() {
        super.onDisable();
    }
}
