package dev.px.leapfrog.mixin.Entity;

import dev.px.leapfrog.Event.Event;
import dev.px.leapfrog.Event.Player.Movement.PlayerJumpEvent;
import dev.px.leapfrog.Event.Player.Movement.PlayerStrafeEvent;
import dev.px.leapfrog.Event.Player.Movement.PlayerTravelEvent;
import dev.px.leapfrog.Leapfrog;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static dev.px.leapfrog.Util.Global.mc;

@Mixin(PlayerEntity.class)
public abstract class MixinPlayerEntity extends LivingEntity {

    protected MixinPlayerEntity(EntityType<? extends LivingEntity> entityType, World world) {
        super(entityType, world);
    }

    @Shadow public abstract float getMovementSpeed();

    @Inject(method = "jump", at = @At("HEAD"), cancellable = true)
    public void onJump(CallbackInfo ci) {
        if ((Object) this != MinecraftClient.getInstance().player) {
            return;
        }
        PlayerJumpEvent event = new PlayerJumpEvent(Event.Stage.Pre);
        Leapfrog.EVENT_BUS.post(event);
        if(event.isCancelled()) {
            ci.cancel();
        }
    }

    @Inject(method = "jump", at = @At("RETURN"), cancellable = true)
    public void onJump2(CallbackInfo ci) {
        if ((Object) this != MinecraftClient.getInstance().player) {
            return;
        }
        PlayerJumpEvent event = new PlayerJumpEvent(Event.Stage.Post);
        Leapfrog.EVENT_BUS.post(event);
        if(event.isCancelled()) {
            ci.cancel();
        }
    }

    @Inject(method = "travel", at = @At("HEAD"), cancellable = true)
    public void onTravelPre(Vec3d movementInput, CallbackInfo ci) {
        if ((Object) this != MinecraftClient.getInstance().player) {
            return;
        }
        PlayerTravelEvent event = new PlayerTravelEvent(Event.Stage.Pre, movementInput);
        Leapfrog.EVENT_BUS.post(event);
        if(event.isCancelled()) {
            this.move(MovementType.SELF, getVelocity());
            ci.cancel();
        }
    }

    @Inject(method = "travel", at = @At("RETURN"), cancellable = true)
    public void onTravelPost(Vec3d movementInput, CallbackInfo ci) {
        if ((Object) this != MinecraftClient.getInstance().player) {
            return;
        }
        PlayerTravelEvent event = new PlayerTravelEvent(Event.Stage.Post, movementInput);
        Leapfrog.EVENT_BUS.post(event);
        if(event.isCancelled()) {
            ci.cancel();
        }
    }

    @Inject(method = "travel", at = @At("HEAD"), cancellable = true)
    private void onTravel(Vec3d movementInput, CallbackInfo ci) {
        if ((Object) this != MinecraftClient.getInstance().player) return;

        // Gather movement input and state (replace as needed)
        float forward = (float) movementInput.z;
        float strafe = (float) movementInput.x;
        float friction = this.isOnGround() ? 0.91F : 0.91F; // Adjust as needed
        float yaw = this.getYaw();

        // Fire your event for modules to modify values
        PlayerStrafeEvent strafeEvent = new PlayerStrafeEvent(forward, strafe, friction, yaw);
        Leapfrog.EVENT_BUS.post(strafeEvent);

        if (strafeEvent.isCancelled()) {
            Vec3d movement = calculateMovementVector(
                    strafeEvent.getStrafe(),
                    strafeEvent.getForward(),
                    strafeEvent.getFriction(),
                    strafeEvent.getYaw()
            );
            // Actually move the player using the new vanilla method!
            this.move(MovementType.SELF, movement);
            ci.cancel();
        }
    }

    /**
     * Based off 1.8.9 code but it should still function the same
     *
     * @param strafe
     * @param forward
     * @param friction
     * @param yaw
     * @return
     */
    private Vec3d calculateMovementVector(float strafe, float forward, float friction, float yaw) {
        float magnitude = strafe * strafe + forward * forward;
        if (magnitude < 1.0E-4F) return Vec3d.ZERO;

        magnitude = MathHelper.sqrt(magnitude);
        if (magnitude < 1.0F) magnitude = 1.0F;
        magnitude = friction / magnitude;
        strafe *= magnitude;
        forward *= magnitude;

        float radYaw = (float) Math.toRadians(yaw);
        float sin = MathHelper.sin(radYaw);
        float cos = MathHelper.cos(radYaw);

        double dx = strafe * cos - forward * sin;
        double dz = forward * cos + strafe * sin;

        return new Vec3d(dx, 0, dz); // Y is handled by jump logic elsewhere
    }

}
