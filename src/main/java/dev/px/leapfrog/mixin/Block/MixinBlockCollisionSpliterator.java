package dev.px.leapfrog.mixin.Block;

import dev.px.leapfrog.Event.World.WorldBlockAABBEvent;
import dev.px.leapfrog.Leapfrog;
import net.minecraft.block.BlockState;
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

}
