package dev.px.leapfrog.mixin.Entity;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.px.leapfrog.Event.Entity.BoatMoveEvent;
import dev.px.leapfrog.Event.Entity.BoatPaddleEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Impl.Movement.BoatFly;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BoatEntity.class)
public abstract class MixinBoatEntity {

    @Shadow public abstract void remove(Entity.RemovalReason reason);

    /**
     * Velocity = Velocity + (-gravity, 0, 0) + (decay_x, 1.0, decay_z)
     *
     * When cancelled: Full physics replacement
     * When not cancelled: Velocity override only, vanilla physics continue
     */
    @Inject(method = "updateVelocity", at = @At("HEAD"), cancellable = true)
    private void onUpdateVelocity(CallbackInfo ci) {
        BoatEntity boat = (BoatEntity) (Object) this;
        if (boat.getControllingPassenger() != MinecraftClient.getInstance().player) return;

        BoatMoveEvent event = new BoatMoveEvent(boat);
        Leapfrog.EVENT_BUS.post(event);

        if (event.isCancelled()) {
            // Apply physics ONLY cancelled
            Vec3d vel = event.getVelocity();

            /*
             * Custom Gravity
             * {@link BoatEntity#getGravity()}
             */
            vel = vel.add(0, -event.getGravity(), 0);

            /*
             * Decay: vel.xz *= decay (exponential reduction)
             * decay = 1.0 = no friction, decay = 0.95 = 5% velocity loss per tick
             * Y-axis preserved for precise vertical control
             */
            float decay = event.getVelocityDecay();
            vel = new Vec3d(vel.x * decay, vel.y, vel.z * decay);

            boat.setVelocity(vel);
            ci.cancel(); // Skip vanilla physics
        } else {
            // Just apply velocity change, keep vanilla physics
            boat.setVelocity(event.getVelocity());
        }
    }

    @ModifyExpressionValue(method = "updatePaddles", at = @At(value = "FIELD", target = "Lnet/minecraft/entity/vehicle/BoatEntity;pressingLeft:Z"))
    private boolean hookLeftPress(boolean original) {
        BoatEntity boatEntity = (BoatEntity) (Object) this;
        BoatPaddleEvent event = new BoatPaddleEvent(boatEntity, BoatPaddleEvent.PaddleSide.LEFT, original);
        Leapfrog.EVENT_BUS.post(event);
        return event.isPressing();
    }

    @ModifyExpressionValue(method = "updatePaddles", at = @At(value = "FIELD", target = "Lnet/minecraft/entity/vehicle/BoatEntity;pressingRight:Z"))
    private boolean hookRightPress(boolean original) {
        BoatEntity boatEntity = (BoatEntity) (Object) this;
        BoatPaddleEvent event = new BoatPaddleEvent(boatEntity, BoatPaddleEvent.PaddleSide.RIGHT, original);
        Leapfrog.EVENT_BUS.post(event);
        return event.isPressing();
    }

}
