package dev.px.leapfrog.mixin.GUI;

import dev.px.leapfrog.Event.Render.Screen.RenderDeathTextEvent;
import dev.px.leapfrog.Leapfrog;
import net.minecraft.client.gui.screen.DeathScreen;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DeathScreen.class)
public class MixinDeathScreen {
    @Shadow @Final @Mutable
    private Text message;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void afterInit(Text message, boolean isHardcore, CallbackInfo ci) {
        RenderDeathTextEvent event = new RenderDeathTextEvent(message);
        Leapfrog.EVENT_BUS.post(event);
        if(event.isCancelled()) {
            this.message = event.getText();
        }
    }

    @Inject(method = "init", at = @At("TAIL"), cancellable = true)
    public void onRenderDeathScreen(CallbackInfo ci) {

    }

}
