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
        if (client.currentScreen != null) return;

        MatrixStack matrices = new MatrixStack();
        float tickDelta = tickCounter.getTickDelta(false);

        // Calculate scaled mouse coordinates
        int scaledWidth = client.getWindow().getScaledWidth();
        int scaledHeight = client.getWindow().getScaledHeight();
        double mouseX = client.mouse.getX() * scaledWidth / client.getWindow().getWidth();
        double mouseY = client.mouse.getY() * scaledHeight / client.getWindow().getHeight();

        Vec2d mousePos = new Vec2d(mouseX, mouseY);

        Render2DEvent event = new Render2DEvent(
                matrices,
                tickDelta,
                scaledWidth,
                scaledHeight,
                mousePos
        );

        Leapfrog.EVENT_BUS.post(event);
    }
}
