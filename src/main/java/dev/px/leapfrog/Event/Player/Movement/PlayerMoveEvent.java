package dev.px.leapfrog.Event.Player.Movement;

import dev.px.leapfrog.Event.Event;
import net.minecraft.entity.MovementType;
import net.minecraft.util.math.Vec3d;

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
