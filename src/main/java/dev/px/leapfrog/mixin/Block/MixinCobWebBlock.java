package dev.px.leapfrog.mixin.Block;

import dev.px.leapfrog.Event.World.WorldCobWebCollisionEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.Global;
import net.minecraft.block.BlockState;
import net.minecraft.block.CobwebBlock;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CobwebBlock.class)
public class MixinCobWebBlock {

    @Inject(method = "onEntityCollision", at = @At("HEAD"), cancellable = true)
    public void onHookEntityCollison(BlockState state, World world, BlockPos pos, Entity entity, CallbackInfo ci) {
        if(entity == Global.mc.player) {
            WorldCobWebCollisionEvent event = new WorldCobWebCollisionEvent(pos);
            Leapfrog.EVENT_BUS.post(event);
            if (event.isCancelled()) {
                ci.cancel();
            }
        }
    }

}
