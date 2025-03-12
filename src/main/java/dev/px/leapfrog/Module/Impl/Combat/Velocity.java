package dev.px.leapfrog.Module.Impl.Combat;

import dev.px.leapfrog.Module.Impl.Combat.velocity.BufferAbuseVelocity;
import dev.px.leapfrog.Module.Impl.Combat.velocity.StandardVelocity;
import dev.px.leapfrog.Module.Impl.Combat.velocity.TickVelocity;
import dev.px.leapfrog.Module.Impl.Combat.velocity.TransactionVelocity;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Setting.Impl.ModeSetting;

@Module.ModuleInterface(name = "Velocity", type = Type.Combat)
public class Velocity extends Module {

    public Velocity() {

    }

    private ModeSetting mode = new ModeSetting("Mode", this)
            .add(new StandardVelocity("Standard", this))
            .add(new BufferAbuseVelocity("Buffer Abuse", this))
            .add(new TickVelocity("Tick", this))
            //.add(new TransactionVelocity("Transaction Cancel", this)) // patched in 1.9+
            .setDefault("Standard");

}
