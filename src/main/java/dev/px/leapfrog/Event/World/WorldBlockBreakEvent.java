package dev.px.leapfrog.Event.World;

import dev.px.leapfrog.Event.Event;
import net.minecraft.util.math.BlockPos;

public class WorldBlockBreakEvent extends Event {

    public BlockPos blockPosition;

    public WorldBlockBreakEvent(BlockPos block) {
        this.blockPosition = block;
    }

    public BlockPos getBlockPosition() {
        return blockPosition;
    }

    public void setBlockPosition(BlockPos blockPosition) {
        this.blockPosition = blockPosition;
    }
}
