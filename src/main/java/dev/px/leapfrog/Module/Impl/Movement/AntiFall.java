package dev.px.leapfrog.Module.Impl.Movement;

import dev.px.leapfrog.Module.Impl.Movement.antifall.*;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Setting.Impl.SubMode;

/**
 * NoFall module prevents fall damage through various methods
 */
@Module.ModuleInterface(name = "NoFall", type = Type.Movement)
public class AntiFall extends Module {
    /**
     * Mode selection for NoFall
     */
    public final ModeSetting mode = new ModeSetting("Mode", this)
            .add(new RubberbandAntiFall("Rubberband", this))
            .add(new VanillaAntiFall("Vanilla", this))
            .add(new GrimAntiFall("Grim Old", this))
            .setDefault("Rubberband");


    public boolean isFalling() {
        return mc.player.fallDistance > mc.player.getSafeFallDistance() && !mc.player.isOnGround() && !mc.player.isFallFlying();
    }
}