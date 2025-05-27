package dev.px.leapfrog.Module.Impl.Movement;

import dev.px.leapfrog.Module.Impl.Movement.speed.GrimSpeed;
import dev.px.leapfrog.Module.Impl.Movement.speed.NCPSpeed;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Impl.SubMode;

@Module.ModuleInterface(name = "Speed", type = Type.Movement, description = "Increases player move speed")
public class Speed extends Module {

    private ModeSetting mode = new ModeSetting("Mode", this)
            .add(new GrimSpeed("Grim", this))
            //.add(new NCPSpeed("NCP", this)) // TODO
            .setDefault("Grim");


}
