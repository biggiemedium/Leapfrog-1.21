package dev.px.leapfrog.mixin.Block;

import dev.px.leapfrog.Event.Entity.EntityCancelPortalEvent;
import dev.px.leapfrog.Leapfrog;
import net.minecraft.block.BlockState;
import net.minecraft.block.NetherPortalBlock;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.dimension.NetherPortal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NetherPortalBlock.class)
public class MixinNeitherPortalBlock {

    @Inject(method = "onEntityCollision", at = @At("HEAD"), cancellable = true)
    public void onPortalPackets(BlockState state, World world, BlockPos pos, Entity entity, CallbackInfo ci) {
        EntityCancelPortalEvent event = new EntityCancelPortalEvent(entity);
        Leapfrog.EVENT_BUS.post(event);
        if(event.isCancelled()) {
            ci.cancel();
        }
    }

}
