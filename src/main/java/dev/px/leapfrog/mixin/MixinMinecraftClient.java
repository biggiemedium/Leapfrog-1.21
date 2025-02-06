package dev.px.leapfrog.mixin;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.SharedConstants;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.RunArgs;
import net.minecraft.client.gui.screen.Overlay;
import net.minecraft.client.gui.screen.SplashOverlay;
import net.minecraft.client.resource.ResourceReloadLogger;
import net.minecraft.client.util.Window;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.io.File;
import java.util.Objects;

@Mixin(MinecraftClient.class)
public abstract class MixinMinecraftClient {

    @Shadow @Final private Window window;

   // @Shadow protected abstract void handleResourceReloadException(Throwable throwable, MinecraftClient.@Nullable LoadingContext loadingContext);

    @Shadow protected abstract void checkGameData();

   // @Shadow protected abstract void onFinishedLoading(MinecraftClient.LoadingContext loadingContext);

    @Shadow @Final private ResourceReloadLogger resourceReloadLogger;

    @Inject(method = "<init>", at = @At("TAIL"))
    public void start(RunArgs args, CallbackInfo ci) {
        Leapfrog.LEAPFROG.initClient();
    }


    @Inject(method = "getWindowTitle", at = @At("RETURN"), cancellable = true)
    public void setDisplay(CallbackInfoReturnable<String> cir) { // openGL 1.1 naming convention
        cir.setReturnValue("LeapFrog Client");
    }


    /*
    @Redirect(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screen/SplashOverlay;init(Lnet/minecraft/client/MinecraftClient;)V"))
    public void changeSplashInit(MinecraftClient client) {
        SplashScreen.init(client);
    }

    @Redirect(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/MinecraftClient;setOverlay(Lnet/minecraft/client/gui/screen/Overlay;)V"))
    public void setOverlay(MinecraftClient instance, Overlay overlay) {
        this.setOverlay(new SplashOverlay(this, resourceReload, (error) -> {
            Util.ifPresentOrElse(error, (throwable) -> {
                this.handleResourceReloadException(throwable, loadingContext);
            }, () -> {
                if (SharedConstants.isDevelopment) {
                    this.checkGameData();
                }

                this.resourceReloadLogger.finish();
                this.onFinishedLoading(loadingContext);
            });
        }, false));
    }

     */
}
