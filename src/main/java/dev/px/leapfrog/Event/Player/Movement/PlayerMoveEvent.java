package dev.px.leapfrog.Event.Player.Movement;

import dev.px.leapfrog.Event.Event;
import net.minecraft.entity.MovementType;
import net.minecraft.util.math.Vec3d;

/**
 * Called when the player moves via {@code Entity#move(MovementType, Vec3d)}.
 *
 * This event gives you access to both the movement type (e.g., SELF, PLAYER, PISTON)
 * and the raw movement vector.
 *
 * Note: This doesn't replace the movement — it just notifies you. If you want to override or cancel motion,
 * hook into motion logic elsewhere or combine this with something like velocity packet interception.
 *
 * Posted in MixinEntity, only when the entity is the local player.
 */
public class PlayerMoveEvent extends Event {

    private MovementType moveType;
    private Vec3d movement;

    public PlayerMoveEvent(MovementType moveType, Vec3d movement) {
        this.moveType = moveType;
        this.movement = movement;
    }

    public MovementType getMoveType() {
        return moveType;
    }

    public void setMoveType(MovementType moveType) {
        this.moveType = moveType;
    }

    public Vec3d getMovement() {
        return movement;
    }

    public void setMovement(Vec3d movement) {
        this.movement = movement;
    }
}
