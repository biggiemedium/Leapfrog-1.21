package dev.px.leapfrog.mixin;

import dev.px.leapfrog.Event.Event;
import dev.px.leapfrog.Event.Game.TickEvent;
import dev.px.leapfrog.Event.Render.RenderScreenEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Manager.Visuals.NanoVGManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.RunArgs;
import net.minecraft.client.gui.screen.Overlay;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.resource.ResourceReloadLogger;
import net.minecraft.client.util.Window;
import org.lwjgl.opengl.GL;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
public abstract class MixinMinecraftClient {

    @Shadow @Final private Window window;
    @Shadow private Overlay overlay;
    @Shadow protected abstract void checkGameData();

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

            // Initialize NanoVG fonts in FontManager after NanoVG is ready
            if (Leapfrog.FONT != null && !Leapfrog.FONT.areNanoVGFontsInitialized()) {
                Leapfrog.LOGGER.info("Initializing NanoVG fonts in FontManager");
                Leapfrog.FONT.initializeNanoVGFonts();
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

            // Reinitialize fonts after NanoVG reinit
            if (Leapfrog.FONT != null) {
                Leapfrog.FONT.shutdown();
                Leapfrog.FONT.initializeNanoVGFonts();
            }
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
        if(!Leapfrog.RELEASE.isRelease()) {
            builder.append(" " + (Leapfrog.RELEASE.isDevelopment() ?  "- development" : "- beta"));
        }
        cir.setReturnValue(builder.toString());
    }

    @Inject(method = "close", at = @At("TAIL"), cancellable = true)
    public void saveConfigs(CallbackInfo ci) {
        Leapfrog.CONFIG.saveAll();
    }

    @Inject(method = "tick", at = @At("HEAD"))
    public void onTickPre(CallbackInfo ci) {
        Leapfrog.EVENT_BUS.post(new TickEvent(Event.Stage.Pre));
    }

    @Inject(method = "tick", at = @At("TAIL"))
    public void onTickPost(CallbackInfo ci) {
        Leapfrog.EVENT_BUS.post(new TickEvent(Event.Stage.Post));
    }

    /* Broken for now

    @Redirect(method = "<init>", at = @At(value = "NEW",
            target = "(Lnet/minecraft/client/MinecraftClient;Lnet/minecraft/resource/ResourceReload;Ljava/util/function/Consumer;Z)Lnet/minecraft/client/gui/screen/SplashOverlay;"))
    private SplashOverlay createCustomSplashScreen(
            MinecraftClient client,
            ResourceReload resourceReload,
            Consumer<Optional<Throwable>> exceptionHandler,
            boolean reloading) {
        Leapfrog.LOGGER.info("Installing custom splash screen");
        return new SplashScreen(client, resourceReload, exceptionHandler, reloading);
    }
     */
}
