package dev.px.leapfrog.mixin.Render;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.px.leapfrog.Event.Player.Reach.PlayerBlockReachEvent;
import dev.px.leapfrog.Event.Player.Reach.PlayerReachEvent;
import dev.px.leapfrog.Event.Render.Render3DEvent;
import dev.px.leapfrog.Event.Render.RenderBlockOutlineEvent;
import dev.px.leapfrog.Event.Render.RenderHurtCamEvent;
import dev.px.leapfrog.Event.Render.RenderNauseaEvent;
import dev.px.leapfrog.Leapfrog;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.resource.ResourceFactory;
import net.minecraft.util.math.RotationAxis;
import org.ladysnake.satin.impl.ReloadableShaderEffectManager;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class MixinGameRenderer {

    @Unique
    MinecraftClient mc = MinecraftClient.getInstance();

    @Shadow
    @Final
    MinecraftClient client;

    @Shadow @Final private Camera camera;

    @Inject(method = "tiltViewWhenHurt", at = @At("HEAD"), cancellable = true)
    public void onHurtCamRender(MatrixStack matrices, float tickDelta, CallbackInfo ci) {
        RenderHurtCamEvent event = new RenderHurtCamEvent();
        Leapfrog.EVENT_BUS.post(event);
        if(event.isCancelled()) {
            ci.cancel();
        }
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void onRender(RenderTickCounter tickCounter, boolean tick, CallbackInfo ci) {
    }

    @Inject(at = @At(value = "FIELD", target = "Lnet/minecraft/client/render/GameRenderer;renderHand:Z", opcode = Opcodes.GETFIELD, ordinal = 0), method = "renderWorld")
    public void hookWorldRender(RenderTickCounter tickCounter, CallbackInfo ci) {
        if(mc.player == null || mc.world == null) {
            return;
        }
        Camera camera = mc.gameRenderer.getCamera();
        MatrixStack matrixStack = new MatrixStack();
        RenderSystem.getModelViewStack().pushMatrix().mul(matrixStack.peek().getPositionMatrix());
        matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(camera.getPitch()));
        matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(camera.getYaw() + 180.0f));
        RenderSystem.applyModelViewMatrix();

        Render3DEvent event = new Render3DEvent(matrixStack, camera, tickCounter.getTickDelta(false));
        Leapfrog.EVENT_BUS.post(event);

        RenderSystem.getModelViewStack().popMatrix();
        RenderSystem.applyModelViewMatrix();
    }


    @Inject(method = "renderWorld", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/GameRenderer;renderHand(Lnet/minecraft/client/render/Camera;FLorg/joml/Matrix4f;)V", shift = At.Shift.AFTER))
    public void onRenderHand(RenderTickCounter tickCounter, CallbackInfo ci) {
        Leapfrog.SHADER.reloadShaders();
    }


    /**
     * Modifies the block interaction range value before it's passed to findCrosshairTarget
     */
    @ModifyVariable(
            method = "updateCrosshairTarget",
            at = @At(value = "STORE"),
            ordinal = 0
    )
    private double modifyBlockReachDistance(double originalReach) {
        if (this.client.player == null) return originalReach;

        PlayerBlockReachEvent event = new PlayerBlockReachEvent((float)originalReach);
        Leapfrog.EVENT_BUS.post(event);

        return event.isCancelled() ? event.getReach() : originalReach;
    }

    /**
     * Modifies the entity interaction range value before it's passed to findCrosshairTarget
     */
    @ModifyVariable(
            method = "updateCrosshairTarget",
            at = @At(value = "STORE"),
            ordinal = 1
    )
    private double modifyEntityReachDistance(double originalReach) {
        if (this.client.player == null) return originalReach;

        PlayerReachEvent event = new PlayerReachEvent((float)originalReach);
        Leapfrog.EVENT_BUS.post(event);

        return event.isCancelled() ? event.getReach() : originalReach;
    }

    /**
     * Modifies the shouldRenderBlockOutline method to allow cancellation via event
     */
    @Inject(method = "shouldRenderBlockOutline", at = @At("HEAD"), cancellable = true)
    public void onBlockOutlineRender(CallbackInfoReturnable<Boolean> cir) {
        RenderBlockOutlineEvent event = new RenderBlockOutlineEvent();
        Leapfrog.EVENT_BUS.post(event);
        if(event.isCancelled()) {
            cir.setReturnValue(false);
            cir.cancel();
        }
    }

    @Inject(method = "renderNausea", at = @At("HEAD"), cancellable = true)
    public void hookRenderNausea(DrawContext context, float distortionStrength, CallbackInfo ci) {
        RenderNauseaEvent event = new RenderNauseaEvent();
        Leapfrog.EVENT_BUS.post(event);
        if(event.isCancelled()) {
            ci.cancel();
        }
    }

// breakingg state
//    @Inject(method = "render", at = @At("HEAD"))
//    private void onRenderStart(RenderTickCounter tickCounter, boolean tick, CallbackInfo ci) {
//        if (Leapfrog.NANOVG != null && Leapfrog.NANOVG.isInitialized()) {
//            Leapfrog.NANOVG.beginRender();
//        }
//    }
//
//    @Inject(method = "render", at = @At("RETURN"))
//    private void onRenderEnd(RenderTickCounter tickCounter, boolean tick, CallbackInfo ci) {
//        if (Leapfrog.NANOVG != null && Leapfrog.NANOVG.isInitialized()) {
//            Leapfrog.NANOVG.endRender();
//        }
//    }
}

