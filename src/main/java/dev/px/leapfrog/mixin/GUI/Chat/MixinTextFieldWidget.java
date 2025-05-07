package dev.px.leapfrog.mixin.GUI.Chat;

import dev.px.leapfrog.Leapfrog;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ButtonTextures;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TextFieldWidget.class)
public class MixinTextFieldWidget {

    @Shadow @Final private static ButtonTextures TEXTURES;

    /**
     * Detects when our command prefix is typed
     */
    @Inject(method = "write", at = @At("RETURN"))
    private void onWrite(String text, CallbackInfo ci) {
        String prefix = Leapfrog.COMMAND.getPrefix();

        // If this is our prefix character, trigger a refresh via a small cursor movement
        if (text.equals(prefix)) {
            TextFieldWidget self = (TextFieldWidget)(Object)this;

            // Only modify text fields that have our prefix (likely chat)
            if (self.getText().equals(prefix)) {
                // Force suggestions to refresh
                int cursor = self.getCursor();
                self.setSelectionStart(0);
                self.setSelectionStart(cursor);
            }
        }
    }
    
}
