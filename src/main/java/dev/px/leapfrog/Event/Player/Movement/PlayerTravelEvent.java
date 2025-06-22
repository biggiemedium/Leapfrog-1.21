package dev.px.leapfrog.Event.Player.Movement;

import dev.px.leapfrog.Event.Event;
import net.minecraft.util.math.Vec3d;

/**
 * Fired during {@link net.minecraft.entity.player.PlayerEntity#travel(Vec3d)},
 * which handles all types of player movement input — including walking, swimming, flying, and more.
 *
 * This event gives you access to the input movement vector used during the player’s travel logic.
 *
 * It's not specific to Elytra, but depending on player state (e.g. flying or swimming), the logic will branch accordingly.
 *
 * - Posted from {@link dev.px.leapfrog.mixin.Entity.MixinPlayerEntity#onTravelPre} and {@link dev.px.leapfrog.mixin.Entity.MixinPlayerEntity#onTravelPost}
 * - Can be used to track, override, or cancel travel-related movement
 * - Cancelling the event skips vanilla travel logic entirely
 *
 * Use {@link #getStage()} to determine whether the event is fired before or after travel logic.
 *
 * @see PlayerJumpEvent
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
