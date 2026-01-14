package dev.px.leapfrog.mixin.Accessor.Shader;

import net.minecraft.client.render.RenderLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(RenderLayer.MultiPhase.class)
public interface IMixinMultiPhase {

    @Invoker("getPhases")
    RenderLayer.MultiPhaseParameters hookGetPhases();

}
