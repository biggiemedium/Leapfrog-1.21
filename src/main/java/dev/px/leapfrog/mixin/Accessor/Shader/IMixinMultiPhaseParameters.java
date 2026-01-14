package dev.px.leapfrog.mixin.Accessor.Shader;

import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderPhase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * @author Shoreline Client
 */
@Mixin(RenderLayer.MultiPhaseParameters.class)
public interface IMixinMultiPhaseParameters {

    @Accessor("outlineMode")
    RenderLayer.OutlineMode hookGetOutlineMode();

    @Accessor("texture")
    RenderPhase.TextureBase hookGetTexture();

}
