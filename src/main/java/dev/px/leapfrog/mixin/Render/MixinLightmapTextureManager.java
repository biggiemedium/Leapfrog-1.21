package dev.px.leapfrog.mixin.Render;

import dev.px.leapfrog.Event.Game.GammaEvent;
import dev.px.leapfrog.Event.Render.RenderDarknessEvent;
import dev.px.leapfrog.Leapfrog;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.dimension.DimensionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Mixin targeting the LightmapTextureManager class to intercept lighting calculations.
 * This implementation uses targeted method head injections to modify lighting behavior
 * without replacing the entire calculation logic.
 */
@Mixin(LightmapTextureManager.class)
public class MixinLightmapTextureManager {

    /**
     * Intercepts the calculation of darkness effects in the game.
     * Creates and posts a RenderDarknessEvent to the event bus and if cancelled,
     * replaces the original darkness factor with the value from the event.
     *
     * @param delta Time since last frame in partial ticks
     * @param cir Callback object that can be used to set the return value
     */
    @Inject(method = "getDarknessFactor", at = @At("HEAD"), cancellable = true)
    public void onRenderDarkness(float delta, CallbackInfoReturnable<Float> cir) {
        RenderDarknessEvent event = new RenderDarknessEvent();
        Leapfrog.EVENT_BUS.post(event);

        if(event.isCancelled()) {
            cir.setReturnValue(event.getDarkness());
        }
    }

    /**
     * Intercepts the calculation of brightness in the lightmap texture.
     * Creates and posts a GammaEvent with the current light level.
     * When cancelled, recalculates brightness using the formula from vanilla
     * but takes maximum between vanilla calculation and custom gamma value.
     *
     * @param type The dimension type which affects ambient lighting
     * @param lightLevel The current light level (0-15)
     * @param cir Callback object that can be used to set the return value
     */
    @Inject(method = "getBrightness", at = @At("HEAD"), cancellable = true)
    private static void onGamma(DimensionType type, int lightLevel, CallbackInfoReturnable<Float> cir) {
        GammaEvent event = new GammaEvent(lightLevel);
        Leapfrog.EVENT_BUS.post(event);

        if (event.isCancelled()) {
            float f = (float)lightLevel / 15.0F;
            float g = f / (4.0F - 3.0F * f);
            cir.setReturnValue(Math.max(MathHelper.lerp(type.ambientLight(), g, 1.0F), event.getGamma()));
        }
    }

    @Inject(method = "update", at = @At(value = "INVOKE", target = "Lnet" +
            "/minecraft/client/texture/NativeImage;setColor(III)V"))
    public void hookGamma(float delta, CallbackInfo ci) {

    }

}
