package dev.px.leapfrog.mixin.Entity;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.px.leapfrog.Event.Entity.Camera.EntityCameraPositionEvent;
import dev.px.leapfrog.Event.Entity.Camera.EntityCameraRotationEvent;
import dev.px.leapfrog.Event.Entity.EntityTargetMarginEvent;
import dev.px.leapfrog.Event.Player.Movement.PlayerMoveEvent;
import dev.px.leapfrog.Event.Player.Movement.PlayerStrafeEvent;
import dev.px.leapfrog.Event.Player.NoSlow.PlayerMovementSlowDownEvent;
import dev.px.leapfrog.Event.Player.Movement.PlayerUpdateVelocityEvent;
import dev.px.leapfrog.Leapfrog;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class MixinEntity {

    /**
     * @param movementInput
     * @param speed
     * @param yaw
     * @return
     */
    @Shadow
    private static Vec3d movementInputToVelocity(Vec3d movementInput, float speed, float yaw) {
        return null;
    }


    @Shadow protected Vec3d movementMultiplier;

    @Inject(method = "move", at = @At("HEAD"))
    public void onMove(MovementType movementType, Vec3d movement, CallbackInfo ci) {
        if ((Object) this == MinecraftClient.getInstance().player) {
            Leapfrog.EVENT_BUS.post(new PlayerMoveEvent(movementType, movement));
        }
    }

    @Inject(method = "slowMovement", at = @At("HEAD"), cancellable = true)
    public void onSlow(BlockState state, Vec3d multiplier, CallbackInfo ci) {
        if ((Object) this == MinecraftClient.getInstance().player) {
            PlayerMovementSlowDownEvent event = new PlayerMovementSlowDownEvent(multiplier);
            Leapfrog.EVENT_BUS.post(event);
            if(event.isCancelled()) {
                ci.cancel();
                this.movementMultiplier = multiplier;
            }
        }
    }

    /**
     * @param speed
     * @param movementInput
     * @param ci
     */
    @Inject(method = "updateVelocity", at = @At("HEAD"), cancellable = true)
    public void hookUpdateVelocity(float speed, Vec3d movementInput, CallbackInfo ci) {
        if ((Object) this == MinecraftClient.getInstance().player) {
            PlayerUpdateVelocityEvent event = new PlayerUpdateVelocityEvent(
                    movementInput,
                    speed,
                    MinecraftClient.getInstance().player.getYaw()
            );

            Leapfrog.EVENT_BUS.post(event);

            if (event.isCancelled()) {
                ci.cancel();

                // Apply custom velocity if the event modified it
                if (event.hasCustomVelocity()) {
                    Vec3d customVelocity = event.calculateVelocity();
                    MinecraftClient.getInstance().player.setVelocity(
                            MinecraftClient.getInstance().player.getVelocity().add(customVelocity)
                    );
                }
            }
        }
    }

    @ModifyReturnValue(method = "getTargetingMargin", at = @At(value = "RETURN"))
    public float hookTargetMargin(float original) {
        if((Object) this instanceof PlayerEntity) {
            EntityTargetMarginEvent event = new EntityTargetMarginEvent(original);
            Leapfrog.EVENT_BUS.post(event);
            if (event.isCancelled()) {
                return event.getExpansionAmount();
            } else {
                return original;
            }
        }
        return original;
    }

    @Inject(method = "getCameraPosVec", at = @At("RETURN"), cancellable = true)
    public void hookCameraPositionVec(float tickDelta, CallbackInfoReturnable<Vec3d> cir) {
        EntityCameraPositionEvent event = new EntityCameraPositionEvent(cir.getReturnValue(), (Entity) (Object) this, tickDelta);
        Leapfrog.EVENT_BUS.post(event);
        cir.setReturnValue(event.getPosition());
    }

    @Inject(method = "getRotationVec", at = @At("RETURN"), cancellable = true)
    public void hookGetCameraPosVec(final float tickDelta, final CallbackInfoReturnable<Vec3d> info) {
        EntityCameraRotationEvent event = new EntityCameraRotationEvent(
                tickDelta, (Entity) (Object) this, info.getReturnValue());
        Leapfrog.EVENT_BUS.post(event);
        info.setReturnValue(event.getPosition());
    }
}
