package dev.px.leapfrog.mixin.GUI;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.Thread.NetworkUtil;
import net.minecraft.SharedConstants;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.SplashTextRenderer;
import net.minecraft.client.gui.screen.TitleScreen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Random;
import java.util.concurrent.CompletableFuture;

@Mixin(TitleScreen.class)
public class MixinTitleScreen extends MixinScreen {

    @Shadow
    @Final
    @Mutable
    private SplashTextRenderer splashText;

    @Inject(method = "init", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/font/TextRenderer;getWidth(Lnet/minecraft/text/StringVisitable;)I", shift = At.Shift.AFTER))
    public void changeSplash(CallbackInfo ci) {
        if(Leapfrog.RELEASE.isDevelopment()) {
            splashText = new SplashTextRenderer("Development V " + Leapfrog.VERSION);
        } else if(Leapfrog.RELEASE.isRelease()) {
            Random r = new Random();
            int index = r.nextInt(Leapfrog.DISCORD.states().length);
            splashText = new SplashTextRenderer(Leapfrog.DISCORD.states()[index]);
        } else {
            splashText = new SplashTextRenderer("LeapFrog Client by PX!");
        }
    }

    @Redirect(method = "init", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screen/TitleScreen;addDrawableChild(Lnet/minecraft/client/gui/Element;)Lnet/minecraft/client/gui/Element;", ordinal = 4))
    public Element removeCopyRigiht(TitleScreen instance, Element element) {
        return element;
    }
    
    @Redirect(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/DrawContext;drawTextWithShadow(Lnet/minecraft/client/font/TextRenderer;Ljava/lang/String;III)I"))
    public int onTextRender(DrawContext instance, TextRenderer textRenderer, String text, int x, int y, int color) {

        String string = "Minecraft " + SharedConstants.getGameVersion().getName();
        return instance.drawText(MinecraftClient.getInstance().textRenderer, string, 2, this.height - 10, 16777215, true);
    }

}
