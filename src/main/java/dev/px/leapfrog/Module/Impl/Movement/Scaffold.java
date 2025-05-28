package dev.px.leapfrog.Module.Impl.Movement;

import dev.px.leapfrog.Module.Impl.Movement.scaffold.GodBridge;
import dev.px.leapfrog.Module.Impl.Movement.scaffold.SpeedBridge;
import dev.px.leapfrog.Module.Module;

import dev.px.leapfrog.Module.api.BlockPlacementModule;
import dev.px.leapfrog.Module.api.RotationModule;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Impl.SubMode;
import dev.px.leapfrog.Util.Release.Beta;

@Beta
@Module.ModuleInterface(name = "Scaffold", type = Type.Movement, description = "Automatically places blocks for you")
public class Scaffold extends BlockPlacementModule {


    public Scaffold() {
        super(600);
    }


}
