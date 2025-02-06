package dev.px.leapfrog.mixin.Render;

import dev.px.leapfrog.Event.Render.RenderExplosionEvent;
import dev.px.leapfrog.Event.Render.RenderFireworkEvent;
import dev.px.leapfrog.Leapfrog;
import net.fabricmc.fabric.api.client.particle.v1.ParticleRenderEvents;
import net.minecraft.client.particle.*;
import net.minecraft.particle.ParticleEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ParticleManager.class)
public class MixinParticleRenderer {

    @Inject(method = "addParticle(Lnet/minecraft/client/particle/Particle;)V", at = @At("HEAD"), cancellable = true)
    public void onRenderParticle(Particle particle, CallbackInfo ci) {
        if(particle instanceof ExplosionLargeParticle) {
            RenderExplosionEvent event = new RenderExplosionEvent();
            Leapfrog.EVENT_BUS.post(event);
            if(event.isCancelled()) {
                ci.cancel();
            }
        } else if (particle instanceof FireworksSparkParticle.FireworkParticle) {
            RenderFireworkEvent event = new RenderFireworkEvent();
            Leapfrog.EVENT_BUS.post(event);
            if(event.isCancelled()) {
                ci.cancel();
            }
        }

    }

}
