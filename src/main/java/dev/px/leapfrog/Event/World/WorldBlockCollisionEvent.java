package dev.px.leapfrog.Event.World;

import dev.px.leapfrog.Event.Event;
import net.minecraft.block.ShapeContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;

public class WorldBlockCollisionEvent extends Event {

    public VoxelShape shape;
    public ShapeContext shapeContext;
    public BlockPos pos;

    public WorldBlockCollisionEvent(VoxelShape shape, ShapeContext state, BlockPos pos) {
        this.shape = shape;
        this.shapeContext = state;
        this.pos = pos;
    }

    public ShapeContext getShapeContext() {
        return shapeContext;
    }

    public void setShapeContext(ShapeContext shapeContext) {
        this.shapeContext = shapeContext;
    }

    public BlockPos getPos() {
        return pos;
    }

    public void setPos(BlockPos pos) {
        this.pos = pos;
    }

    public VoxelShape getShape() {
        return shape;
    }

    public void setShape(VoxelShape shape) {
        this.shape = shape;
    }
}
