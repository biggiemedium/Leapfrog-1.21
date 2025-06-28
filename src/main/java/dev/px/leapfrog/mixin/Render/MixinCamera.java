package dev.px.leapfrog.mixin.Render;

import dev.px.leapfrog.Event.Render.Camera.RenderCameraDistanceEvent;
import dev.px.leapfrog.Event.Render.Camera.RenderCameraPositionEvent;
import dev.px.leapfrog.Event.Render.Camera.RenderCameraRotationEvent;
import dev.px.leapfrog.Leapfrog;
import net.minecraft.client.render.Camera;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class MixinCamera {

    @Shadow private float yaw;
    @Shadow private float pitch;
    @Shadow private final Quaternionf rotation = new Quaternionf();
    @Shadow @Final
    private Vector3f horizontalPlane;
    @Shadow @Final private Vector3f verticalPlane;
    @Shadow @Final private Vector3f diagonalPlane;
    @Shadow @Final private static Vector3f HORIZONTAL;
    @Shadow @Final private static Vector3f VERTICAL;
    @Shadow @Final private static Vector3f DIAGONAL;

    @Shadow protected abstract void setPos(Vec3d pos);

    @Shadow private float lastTickDelta;

    @Inject(method = "setRotation", at = @At("HEAD"), cancellable = true)
    public void onSetRotation(float yaw, float pitch, CallbackInfo ci) {
        RenderCameraRotationEvent event = new RenderCameraRotationEvent(yaw, pitch);
        Leapfrog.EVENT_BUS.post(event);

        if (event.isCancelled()) {
            this.yaw = event.getYaw();
            this.pitch = event.getPitch();

            // Manually perform rotation setup
            this.rotation.rotationYXZ(3.1415927F - this.yaw * 0.017453292F, -this.pitch * 0.017453292F, 0.0F);
            HORIZONTAL.rotate(this.rotation, this.horizontalPlane);
            VERTICAL.rotate(this.rotation, this.verticalPlane);
            DIAGONAL.rotate(this.rotation, this.diagonalPlane);

            ci.cancel();
        }
    }

    /**
     * Intercepts camera distance calculation to apply zoom animations
     */
    @ModifyVariable(method = "clipToSpace", at = @At("HEAD"), argsOnly = true)
    private float onClipToSpace(float distance) {
        RenderCameraDistanceEvent event = new RenderCameraDistanceEvent(distance);
        Leapfrog.EVENT_BUS.post(event);

        return event.isCancelled() ? event.getDistance() : distance;
    }

    @Redirect(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/Camera;setPos(DDD)V"))
    private void hookUpdatePosition(Camera instance, double x, double y, double z) {
        RenderCameraPositionEvent event = new RenderCameraPositionEvent(lastTickDelta, new Vec3d(x, y, z));
        Leapfrog.EVENT_BUS.post(event);
        setPos(event.getPosition());

    }
}
