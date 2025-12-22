package dev.px.leapfrog.mixin.GUI;

import dev.px.leapfrog.UI.Game.Menu.LeapFrogMenu;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.GridWidget;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Mixin(OptionsScreen.class)
public abstract class MixinOptionsScreen extends Screen {

    protected MixinOptionsScreen(Text title) {
        super(title);
    }

    @Inject(method = "init",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/widget/ThreePartsLayoutWidget;addBody(Lnet/minecraft/client/gui/widget/Widget;)Lnet/minecraft/client/gui/widget/Widget;",
                    shift = At.Shift.BEFORE),
            locals = LocalCapture.CAPTURE_FAILHARD)
    private void addLeapFrogButton(CallbackInfo ci,
                                   net.minecraft.client.gui.widget.DirectionalLayoutWidget directionalLayoutWidget,
                                   net.minecraft. client.gui.widget.DirectionalLayoutWidget directionalLayoutWidget2,
                                   GridWidget gridWidget,
                                   GridWidget. Adder adder) {
        adder.add(ButtonWidget.builder(Text.literal("LeapFrog Menu"), (button) -> {
            this.client.setScreen(new LeapFrogMenu(this));
        }).build());
    }

}
