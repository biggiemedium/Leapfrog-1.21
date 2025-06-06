package dev.px.leapfrog.Event.World;

import dev.px.leapfrog.Event.Event;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public class WorldAttackBlockEvent extends Event {

    private BlockPos pos;
    private Direction direction;

    public WorldAttackBlockEvent(BlockPos pos, Direction direction) {
        this.pos = pos;
        this.direction = direction;
    }

    public BlockPos getPos() {
        return pos;
    }

    public void setPos(BlockPos pos) {
        this.pos = pos;
    }

    public Direction getDirection() {
        return direction;
    }

    public void setDirection(Direction direction) {
        this.direction = direction;
    }
}
