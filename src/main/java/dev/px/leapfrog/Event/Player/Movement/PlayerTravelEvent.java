package dev.px.leapfrog.Event.Player.Movement;

import dev.px.leapfrog.Event.Event;
import net.minecraft.util.math.Vec3d;

/**
 * @see dev.px.leapfrog.mixin.Entity.MixinPlayerEntity
 */
public class PlayerTravelEvent extends Event {

    private Vec3d velocity;

    public PlayerTravelEvent(Stage stage, Vec3d velocity) {
        super(stage);
        this.velocity = velocity;
    }

    public Vec3d getVelocity() {
        return velocity;
    }

    public void setVelocity(Vec3d velocity) {
        this.velocity = velocity;
    }
}
