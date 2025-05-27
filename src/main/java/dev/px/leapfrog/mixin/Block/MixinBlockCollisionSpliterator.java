package dev.px.leapfrog.mixin.Block;

import dev.px.leapfrog.Event.World.WorldBlockAABBEvent;
import dev.px.leapfrog.Event.World.WorldBlockBreakEvent;
import dev.px.leapfrog.Event.World.WorldBlockCollisionEvent;
import dev.px.leapfrog.Leapfrog;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockCollisionSpliterator;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(BlockCollisionSpliterator.class)
public abstract class MixinBlockCollisionSpliterator {


    @Redirect(method = "computeNext", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/BlockView;getBlockState(Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/block/BlockState;"))
    public BlockState onCollision(BlockView instance, BlockPos blockPos) {

        WorldBlockAABBEvent event = new WorldBlockAABBEvent(instance.getBlockState(blockPos), blockPos);
        Leapfrog.EVENT_BUS.post(event);
        if(event.isCancelled()) {
            return event.state;
        }

        return instance.getBlockState(blockPos);
    }

    /**
     * @param instance
     * @param blockView
     * @param blockPos
     * @param shapeContext
     * @return
     */
    @Redirect(method = "computeNext", at = @At(value = "INVOKE", target = "Lnet/minecraft/" +
            "block/BlockState;getCollisionShape(Lnet/minecraft/world/BlockView;Lnet/minecraft/" +
            "util/math/BlockPos;Lnet/minecraft/block/ShapeContext;)Lnet/minecraft/util/shape/VoxelShape;"))
    private VoxelShape hookGetCollisionShape(BlockState instance, BlockView blockView, BlockPos blockPos, ShapeContext shapeContext) {
        VoxelShape voxelShape = instance.getCollisionShape(blockView, blockPos, shapeContext);
        if (blockView != MinecraftClient.getInstance().world) {
            return voxelShape;
        }
        WorldBlockCollisionEvent blockCollisionEvent = new WorldBlockCollisionEvent(voxelShape, shapeContext, blockPos);
        Leapfrog.EVENT_BUS.post(blockCollisionEvent);
        if (blockCollisionEvent.isCancelled()) {
            return blockCollisionEvent.getShape();
        }
        return voxelShape;
    }
}
