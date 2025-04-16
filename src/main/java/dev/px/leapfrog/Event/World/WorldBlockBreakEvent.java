package dev.px.leapfrog.Event.World;

import dev.px.leapfrog.Event.Event;
import net.minecraft.util.math.BlockPos;

public class WorldBlockBreakEvent extends Event {

    public BlockPos block;

    public WorldBlockBreakEvent(BlockPos block) {
        this.block = block;
    }

    public BlockPos getBlock() {
        return block;
    }

    public void setBlock(BlockPos block) {
        this.block = block;
    }
}
