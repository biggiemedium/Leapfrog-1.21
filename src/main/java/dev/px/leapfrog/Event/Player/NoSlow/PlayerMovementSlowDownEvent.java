package dev.px.leapfrog.Event.Player.NoSlow;

import dev.px.leapfrog.Event.Event;
import net.minecraft.util.math.Vec3d;

public class PlayerMovementSlowDownEvent extends Event {

    private Vec3d multiplier;

    public PlayerMovementSlowDownEvent(Vec3d multiplier) {
        this.multiplier = multiplier;
    }

    public Vec3d getMultiplier() {
        return multiplier;
    }

    public void setMultiplier(Vec3d multiplier) {
        this.multiplier = multiplier;
    }
}
