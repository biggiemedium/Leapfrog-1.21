package dev.px.leapfrog.Module.Impl.Combat;

import dev.px.leapfrog.Module.Impl.Combat.velocity.*;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Setting.Impl.ModeSetting;

@Module.ModuleInterface(name = "Velocity", type = Type.Combat)
public class Velocity extends Module {

    public Velocity() {

    }

    private ModeSetting mode = new ModeSetting("Mode", this)
            .add(new StandardVelocity("Standard", this))
            .add(new GrimVelocity("Grim", this))
            .add(new GrimThreeVelocity("Grim V3", this))
            .add(new BufferAbuseVelocity("Buffer Abuse", this))
            .add(new TickVelocity("Tick", this))
            .add(new GroundVelocity("Ground", this))
            .add(new LegitVelocity("Legit", this))
           // .add(new MMCVelocity("Mine Men", this))
            .setDefault("Standard");

    @Override
    public String getMetaData() {
        return this.mode.getValue().getName();
    }
}
