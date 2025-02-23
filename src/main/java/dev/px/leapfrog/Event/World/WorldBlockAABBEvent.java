package dev.px.leapfrog.Event.World;

import dev.px.leapfrog.Event.Event;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.BlockView;

public class WorldBlockAABBEvent extends Event {

    private final BlockView world;
    private final Block block;
    private final BlockPos pos;
    private Box boundingBox;
    private final Box maskBoundingBox;

    public WorldBlockAABBEvent(BlockView world, Block block, BlockPos pos, Box boundingBox, Box maskBoundingBox) {
        this.world = world;
        this.block = block;
        this.pos = pos;
        this.boundingBox = boundingBox;
        this.maskBoundingBox = maskBoundingBox;
    }

    public BlockView getWorld() {
        return world;
    }

    public Block getBlock() {
        return block;
    }

    public BlockPos getPos() {
        return pos;
    }

    public Box getBoundingBox() {
        return boundingBox;
    }

    public void setBoundingBox(Box boundingBox) {
        this.boundingBox = boundingBox;
    }

    public Box getMaskBoundingBox() {
        return maskBoundingBox;
    }
}
