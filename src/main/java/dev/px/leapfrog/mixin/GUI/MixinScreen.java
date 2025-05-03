package dev.px.leapfrog.mixin.GUI;

import dev.px.leapfrog.Leapfrog;
import net.minecraft.client.gui.CubeMapRenderer;
import net.minecraft.client.gui.RotatingCubeMapRenderer;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.File;
import java.util.Random;

@Mixin(Screen.class)
public class MixinScreen {

    @Shadow
    @Final
    @Mutable
    protected static CubeMapRenderer PANORAMA_RENDERER;

    @Shadow
    @Final
    @Mutable
    protected static RotatingCubeMapRenderer ROTATING_PANORAMA_RENDERER;

    @Shadow public int height;

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void modifyCubeMapRenderer(CallbackInfo ci) {
        Identifier panoramaResource  = Identifier.of("leapfrog", "textures/oldpanorama/" + "panorama"); // 2b2t splashscreen: textures/spawnpanorama/
        if (!panoramaResource.getPath().isEmpty()) {
            PANORAMA_RENDERER = new CubeMapRenderer(panoramaResource);
            ROTATING_PANORAMA_RENDERER = new RotatingCubeMapRenderer(PANORAMA_RENDERER);
            Leapfrog.LOGGER.info("Custom panorama loaded: " + panoramaResource);
        } else {
            Leapfrog.LOGGER.error("Failed to load custom panorama. Resource not found: " + new File(panoramaResource.getPath()).getAbsolutePath());
        }
    }


}
