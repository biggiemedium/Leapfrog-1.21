package dev.px.leapfrog.mixin.Input;

import dev.px.leapfrog.Event.Game.KeyPressEvent;
import dev.px.leapfrog.Leapfrog;
import net.minecraft.client.Keyboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Keyboard.class)
public class MixinKeyboard {

    /**
     * Injects at the head of the onKey method to capture all key events
     */
    @Inject(method = "onKey", at = @At("HEAD"))
    public void onKeyPress(long window, int key, int scancode, int action, int modifiers, CallbackInfo ci) {
        KeyPressEvent event = new KeyPressEvent(key, scancode, action, modifiers);
        Leapfrog.EVENT_BUS.post(event);
    }
}
