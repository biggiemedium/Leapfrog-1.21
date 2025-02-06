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

    @Inject(method = "onKey", at = @At("HEAD")) // Don't cancel bc we have important shit to run unless we put it at tail but then that causes lag
    public void onKeyPress(long window, int key, int scancode, int action, int modifiers, CallbackInfo ci) {
        if(action == 1) {
            KeyPressEvent event = new KeyPressEvent(key);
            Leapfrog.EVENT_BUS.post(event);
        }
    }

}
