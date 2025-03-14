package dev.px.leapfrog.mixin.Render;

import dev.px.leapfrog.Event.Render.Render2DEvent;
import dev.px.leapfrog.Event.Render.RenderPotionOverlayEvent;
import dev.px.leapfrog.Leapfrog;
import it.unimi.dsi.fastutil.booleans.BooleanObjectImmutablePair;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class MixinInGameHud {

    @Shadow private int ticks;

    @Inject(at = @At(value = "HEAD"), method = "render")
    public void onRender2D(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        if(MinecraftClient.getInstance().player == null || MinecraftClient.getInstance().world == null) {
            return;
        }
        Render2DEvent event = new Render2DEvent(context, tickCounter.getTickDelta(false));
        Leapfrog.EVENT_BUS.post(event);
    }

    @Inject(method = "renderStatusEffectOverlay", at = @At("HEAD"), cancellable = true)
    public void onRenderStatusEffectHead(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        RenderPotionOverlayEvent event = new RenderPotionOverlayEvent();
        Leapfrog.EVENT_BUS.post(event);
        if(event.isCancelled()) {
            ci.cancel();
        }

    }
}
