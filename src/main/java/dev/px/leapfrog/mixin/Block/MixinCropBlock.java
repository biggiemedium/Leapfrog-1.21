package dev.px.leapfrog.mixin.Block;

import dev.px.leapfrog.Event.World.WorldCropBlockCollision;
import dev.px.leapfrog.Leapfrog;
import net.minecraft.block.BlockState;
import net.minecraft.block.CropBlock;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CropBlock.class)
public class MixinCropBlock {

    @Inject(method = "onEntityCollision", at = @At("HEAD"), cancellable = true)
    public void onCollision(BlockState state, World world, BlockPos pos, Entity entity, CallbackInfo ci) {
        WorldCropBlockCollision event = new WorldCropBlockCollision();
        Leapfrog.EVENT_BUS.post(event);
        if(event.isCancelled()) {
            ci.cancel();
        }
    }

}
