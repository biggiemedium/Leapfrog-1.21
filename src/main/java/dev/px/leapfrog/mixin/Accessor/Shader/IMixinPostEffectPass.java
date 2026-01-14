package dev.px.leapfrog.mixin.Accessor.Shader;

import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.PostEffectPass;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * @author Shoreline Client
 */
@Mixin(PostEffectPass.class)
public interface IMixinPostEffectPass {
    @Mutable
    @Accessor("input")
    void hookSetInput(Framebuffer framebuffer);

    @Mutable
    @Accessor("output")
    void hookSetOutput(Framebuffer framebuffer);
}
