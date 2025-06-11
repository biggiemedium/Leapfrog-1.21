package dev.px.leapfrog.mixin.GUI;

import dev.px.leapfrog.UI.Game.AccountLogin;
import dev.px.leapfrog.mixin.Accessor.GUI.IMixinScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MultiplayerScreen.class)
public class MixinMultiplayerScreen {

    private ButtonWidget accountLoginButton;

    /**
     * Injects into the init method to add our account login button
     * @param ci Callback info from the mixin injection
     */
    @Inject(method = "init", at = @At("TAIL"))
    private void onInit(CallbackInfo ci) {
        MultiplayerScreen screen = (MultiplayerScreen) (Object) this;

        this.accountLoginButton = ButtonWidget.builder(
                        Text.of("Account Login"),
                        button -> MinecraftClient.getInstance().setScreen(new AccountLogin())
                )
                .dimensions(10, 10, 100, 20)
                .build();

        ((IMixinScreen) screen).invokeAddDrawableChild(this.accountLoginButton);
    }

}
