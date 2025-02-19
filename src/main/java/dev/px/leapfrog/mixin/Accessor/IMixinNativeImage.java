package dev.px.leapfrog.mixin.Accessor;

import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(NativeImage.class)
public interface IMixinNativeImage {
    @Accessor("pointer")
    long getPointer();
}
