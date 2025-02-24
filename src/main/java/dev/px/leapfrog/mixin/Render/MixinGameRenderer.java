package dev.px.leapfrog.mixin.Render;

import dev.px.leapfrog.Event.Render.Render2DEvent;
import dev.px.leapfrog.Event.Render.RenderHurtCamEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class MixinGameRenderer {

    @Shadow
    @Final
    MinecraftClient client;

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
}
