package dev.px.leapfrog.Event.World;

import dev.px.leapfrog.Event.Event;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;

public class WorldCobWebCollisionEvent extends Event {

    private BlockPos pos;

    public WorldCobWebCollisionEvent(BlockPos pos) {
        this.pos = pos;
    }

    public BlockPos getPos() {
        return pos;
    }

    public void setPos(BlockPos pos) {
        this.pos = pos;
    }
}
