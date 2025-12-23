package dev.px.leapfrog.mixin.Sound;

import dev.px.leapfrog.Event.Sound.SoundEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Impl.Utility.AntiSound;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundSystem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SoundSystem.class)
public class MixinSoundSystem {

    @Inject(
            method = "play(Lnet/minecraft/client/sound/SoundInstance;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void hookOnPlaySound(SoundInstance sound, CallbackInfo ci) {
        SoundEvent event = new SoundEvent(sound);
        Leapfrog.EVENT_BUS.post(event);

        if (event.isCancelled()) {
            ci.cancel();
        }
    }

}
