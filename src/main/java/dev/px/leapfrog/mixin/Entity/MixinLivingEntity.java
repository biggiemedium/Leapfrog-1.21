package dev.px.leapfrog.mixin.Entity;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.px.leapfrog.Event.Player.Movement.PlayerStepEvent;
import dev.px.leapfrog.Event.Player.PlayerRecastEvent;
import dev.px.leapfrog.Event.Player.PlayerWalkOnFluidEvent;
import dev.px.leapfrog.Leapfrog;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class MixinLivingEntity {

    @Shadow public abstract void remove(Entity.RemovalReason reason);

    @ModifyReturnValue(method = "canWalkOnFluid", at = @At("RETURN"))
    public boolean fluid(boolean original) {
        if ((Object) this != MinecraftClient.getInstance().player) return original;
        PlayerWalkOnFluidEvent event = new PlayerWalkOnFluidEvent();
        Leapfrog.EVENT_BUS.post(event);
        if(event.isCancelled()) {
            return true;
        }

        return original;
    }

    /**
     * Modifies the step height value through event system
     * @param original the original step height value
     * @return modified step height
     */
    @ModifyReturnValue(method = "getStepHeight", at = @At("RETURN"))
    private float onGetStepHeight(float original) {
        LivingEntity entity = (LivingEntity) (Object) this;

        if (entity instanceof PlayerEntity && entity == MinecraftClient.getInstance().player) {
            PlayerStepEvent event = new PlayerStepEvent(original);
            Leapfrog.EVENT_BUS.post(event);
            if(event.isCancelled()) {
                return event.getStep();
            }
        }

        return original;
    }

    @Unique
    private boolean previousElytra = false;

    @Inject(method = "isFallFlying", at = @At("TAIL"), cancellable = true)
    public void onFallFlying(CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this == MinecraftClient.getInstance().player) {
            boolean isFlying = cir.getReturnValue();

            if (previousElytra && !isFlying) {
                PlayerRecastEvent event = new PlayerRecastEvent((ClientPlayerEntity)(Object)this);
                Leapfrog.EVENT_BUS.post(event);

                if (event.isCancelled()) {
                    cir.setReturnValue(event.getOverrideFallFlying());
                }
            }

            previousElytra = isFlying;
        }
    }

}
