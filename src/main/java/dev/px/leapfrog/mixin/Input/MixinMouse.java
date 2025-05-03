package dev.px.leapfrog.mixin.Input;

import dev.px.leapfrog.Event.Input.InputMouseClickEvent;
import dev.px.leapfrog.Event.Input.InputMouseUpdateEvent;
import dev.px.leapfrog.Leapfrog;
import net.minecraft.client.Mouse;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
public class MixinMouse {

    /**
     * Captures mouse button clicks and posts an InputMouseClickEvent
     *
     * @param window The window handle
     * @param button The button that was pressed (0=left, 1=right, 2=middle)
     * @param action The action (1=press, 0=release)
     * @param mods Modifier keys
     * @param ci Callback info
     */
    @Inject(method = "onMouseButton", at = @At("HEAD"))
    private void onMouseButton(long window, int button, int action, int mods, CallbackInfo ci) {
        if (action == 1) { // Button press action
            Leapfrog.EVENT_BUS.post(new InputMouseClickEvent(button));
        }
    }

    @Redirect(method = "updateMouse", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/ClientPlayerEntity;changeLookDirection(DD)V"))
    public void onUpdate(ClientPlayerEntity instance, double deltaX, double deltaY) {
        InputMouseUpdateEvent event = new InputMouseUpdateEvent(instance, deltaX, deltaY);
        Leapfrog.EVENT_BUS.post(event);
        if (!event.isCancelled()) {
            instance.changeLookDirection(deltaX, deltaY);
        }
    }

}
