package dev.px.leapfrog.mixin.GUI;

import net.minecraft.client.gui.screen.SplashOverlay;
import net.minecraft.util.math.ColorHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(SplashOverlay.class)
public class MixinSplashOverlay {

    @Shadow
    private static final int MOJANG_RED = ColorHelper.Argb.getArgb(255, 0, 0, 0);

}
