package dev.px.leapfrog.mixin.Input;

import dev.px.leapfrog.Event.Network.Packet.PacketSneakEvent;
import dev.px.leapfrog.Event.World.WorldAttackBlockEvent;
import dev.px.leapfrog.Event.World.WorldBlockBreakEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.Game.Entity.EntityUtil;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.checkerframework.checker.units.qual.A;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientPlayerInteractionManager.class)
public abstract class MixinClientPlayerInteractionManager {

    @Shadow public abstract ActionResult interactBlock(ClientPlayerEntity player, Hand hand, BlockHitResult hitResult);

    @Inject(method = "breakBlock", at = @At("HEAD"), cancellable = true)
    public void onBlockBreak(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        WorldBlockBreakEvent event = new WorldBlockBreakEvent(pos);
        Leapfrog.EVENT_BUS.post(event);
        if(event.isCancelled()) {
            cir.setReturnValue(false);
            cir.cancel();
        }
    }

    @Inject(method = "attackEntity", at = @At("HEAD"), cancellable = true)
    public void keepDevsSafe(PlayerEntity player, Entity target, CallbackInfo ci) {
        if(target instanceof PlayerEntity p) {
            if(EntityUtil.isDev(p)) { // shit on -> can't attack a dev
                ci.cancel();
            }
        }
    }

    @Redirect(
            method = "interactBlockInternal",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/network/ClientPlayerEntity;getStackInHand(Lnet/minecraft/util/Hand;)Lnet/minecraft/item/ItemStack;"))
    private ItemStack hookRedirectInteractBlockInternal$getStackInHand(ClientPlayerEntity instance, Hand hand) {
        if (hand.equals(Hand.OFF_HAND))
        {
            return instance.getStackInHand(hand);
        }
        return Leapfrog.INVENTORY.isDesynced() ? Leapfrog.INVENTORY.getServerItem() : instance.getStackInHand(Hand.MAIN_HAND);
    }

    @Redirect(
            method = "interactBlockInternal",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/item/ItemStack;isEmpty()Z",
                    ordinal = 0))
    private boolean hookRedirectInteractBlockInternal$getMainHandStack(ItemStack instance) {
        return Leapfrog.INVENTORY.isDesynced() ? Leapfrog.INVENTORY.getServerItem().isEmpty() : instance.isEmpty();
    }


    @Inject(method = "attackBlock", at = @At("HEAD"), cancellable = true)
    public void onBlockAttack(BlockPos pos, Direction direction, CallbackInfoReturnable<Boolean> cir) {
        WorldAttackBlockEvent event = new WorldAttackBlockEvent(pos, direction);
        Leapfrog.EVENT_BUS.post(event);
        if(event.isCancelled()) {
            cir.cancel();
        }
    }

    @Redirect(method = "interactBlockInternal", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/ClientPlayerEntity;shouldCancelInteraction()Z"))
    private boolean hookRedirectInteractBlockInternal$shouldCancelInteraction(ClientPlayerEntity player) {
        PacketSneakEvent packetSneakingEvent = new PacketSneakEvent();
        Leapfrog.EVENT_BUS.post(packetSneakingEvent);
        return player.isSneaking() || packetSneakingEvent.isCancelled();
    }

}
