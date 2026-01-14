package dev.px.leapfrog.mixin.Accessor.Shader;

import net.minecraft.client.render.RenderPhase;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.Optional;

@Mixin(RenderPhase.TextureBase.class)
public interface IMixinTextureBase {

    @Invoker("getId")
    Optional<Identifier> hookGetId();

}
