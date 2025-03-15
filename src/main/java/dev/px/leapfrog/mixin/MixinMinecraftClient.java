package dev.px.leapfrog.mixin;

import dev.px.leapfrog.Event.Render.RenderScreenEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Manager.Visuals.NanoVGManager;
import dev.px.leapfrog.Util.Release.Release;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.SharedConstants;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.RunArgs;
import net.minecraft.client.gui.screen.Overlay;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.SplashOverlay;
import net.minecraft.client.resource.ResourceReloadLogger;
import net.minecraft.client.util.Window;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import org.checkerframework.checker.units.qual.A;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.nanovg.NanoVGGL2;
import org.lwjgl.nanovg.NanoVGGL3;
import org.lwjgl.opengl.GL;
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

    /**
     * Initialize NanoVG after the game window is created but before any rendering occurs
     */
    @Inject(method = "<init>", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/render/GameRenderer;preloadPrograms(Lnet/minecraft/resource/ResourceFactory;)V",
            shift = At.Shift.AFTER))
    private void initNanoVG(RunArgs args, CallbackInfo ci) {
        try {
            // Ensure OpenGL capabilities are set
            if (GL.getCapabilities() == null) {
                GL.createCapabilities();
            }

            // Only create the NanoVG manager if it doesn't exist
            if (Leapfrog.NANOVG == null) {
                Leapfrog.LOGGER.info("Creating and initializing NanoVG from MinecraftClient mixin hook");
                Leapfrog.NANOVG = new NanoVGManager();
            } else if (!Leapfrog.NANOVG.isInitialized()) {
                Leapfrog.LOGGER.info("Initializing existing NanoVG from MinecraftClient mixin hook");
                Leapfrog.NANOVG.initializeNanoVG();
            }
        } catch (Exception e) {
            Leapfrog.LOGGER.error("Failed to initialize NanoVG in mixin: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Inject(method = "onResolutionChanged", at = @At("TAIL"))
    private void onResolutionChanged(CallbackInfo ci) {
        if (Leapfrog.NANOVG != null && Leapfrog.NANOVG.isInitialized()) {
            Leapfrog.LOGGER.info("Window resolution changed, reinitializing NanoVG...");
            Leapfrog.NANOVG.shutdown();
            Leapfrog.NANOVG.initializeNanoVG();
        }
    }


    @Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
    public void onScreenUpdate(Screen screen, CallbackInfo ci) {
        RenderScreenEvent event = new RenderScreenEvent(screen);
        Leapfrog.EVENT_BUS.post(event);
        if(event.isCancelled()) {
            ci.cancel();
        }
    }

    @Inject(method = "getWindowTitle", at = @At("RETURN"), cancellable = true)
    public void setDisplay(CallbackInfoReturnable<String> cir) { // openGL 1.1 naming convention
        StringBuilder builder = new StringBuilder(Leapfrog.NAME);
        builder.append(" | v" + Leapfrog.VERSION);
        if(Leapfrog.RELEASE != Release.RELEASE) {
            builder.append(" " + (Leapfrog.RELEASE == Release.DEVELOPMENT ?  "- development" : "- beta"));
        }
        cir.setReturnValue(builder.toString());
    }

    @Inject(method = "close", at = @At("TAIL"), cancellable = true)
    public void saveConfigs(CallbackInfo ci) {
        Leapfrog.CONFIG.saveAll();
    }
    
}
