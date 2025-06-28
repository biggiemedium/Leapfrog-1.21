package dev.px.leapfrog.Module.Impl.Movement;

import dev.px.leapfrog.Module.Impl.Movement.wallclimb.*;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.ModeSetting;

@Module.ModuleInterface(name = "Wall Climb", type = Type.Movement, description = "Lets you climb up walls")
public class WallClimb extends Module {

    public WallClimb() {}

    private ModeSetting mode = new ModeSetting("Mode", this)
            .add(new WatchdogWallClimb("Watch Dog", this))
            .add(new MMCWallClimb("MMC", this))
            .add(new KauriWallClimb("Kauri", this))
            .add(new VerusWallClimb("Verus", this))
            .add(new VulcanWallClimb("Vulcan", this))
            .setDefault("Watch Dog");

}
