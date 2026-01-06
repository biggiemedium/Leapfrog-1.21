package dev.px.leapfrog.mixin.Block;

import dev.px.leapfrog.Event.World.WorldPlaceBlockEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Impl.Exploit.AntiGhostBlock;
import dev.px.leapfrog.Module.Module;
import net.minecraft.block.BlockState;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.util.ActionResult;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockItem.class)
public abstract class MixinBlockItem {

    @Shadow
    protected abstract @Nullable BlockState getPlacementState(ItemPlacementContext context);

    @Inject(method = "place(Lnet/minecraft/item/ItemPlacementContext;Lnet/minecraft/block/BlockState;)Z", at = @At("HEAD"), cancellable = true)
    private void hookOnPlace(ItemPlacementContext context, BlockState state, CallbackInfoReturnable<Boolean> info) {
        if (!context.getWorld().isClient()) return;

        WorldPlaceBlockEvent event = new WorldPlaceBlockEvent(context.getBlockPos(), state.getBlock());
        Leapfrog.EVENT_BUS.post(event);
        if(event.isCancelled()) {
            info.setReturnValue(true);
        }
    }

    /**
     * @author Meteor Client
     *
     * @param state
     * @param context
     * @return
     */
    @ModifyVariable(
            method = "place(Lnet/minecraft/item/ItemPlacementContext;)Lnet/minecraft/util/ActionResult;",
            ordinal = 1,
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/block/BlockState;isOf(Lnet/minecraft/block/Block;)Z"
            )
    )
    private BlockState modifyState(BlockState state, ItemPlacementContext context) {
        AntiGhostBlock noGhostBlocks = (AntiGhostBlock) Leapfrog.MODULE.getModule(AntiGhostBlock.class);

        if (noGhostBlocks.isToggled() && (noGhostBlocks.placing.getValue())) {
            return getPlacementState(context);
        }

        return state;
    }
}
