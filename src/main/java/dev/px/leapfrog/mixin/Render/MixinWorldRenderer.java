package dev.px.leapfrog.mixin.Render;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Impl.Visual.Shaders;
import dev.px.leapfrog.Util.Render.Shaders.API.ShaderEffect;
import net.minecraft.client.render.*;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
public class MixinWorldRenderer {

    /**
     * Applies shaders after world rendering
     */
    @Inject(method = "render", at = @At("TAIL"))
    private void afterRender(RenderTickCounter tickCounter, boolean renderBlockOutline,
                             Camera camera, GameRenderer gameRenderer,
                             LightmapTextureManager lightmapTextureManager,
                             Matrix4f matrix4f, Matrix4f matrix4f2, CallbackInfo ci) {

        Shaders shadersModule = (Shaders) Leapfrog.MODULE.getModuleByName(() -> "Shaders");
        if (shadersModule != null && shadersModule.isToggled()) {
            String selectedShader = shadersModule.getSelectedShader();
            ShaderEffect shader = Leapfrog.SHADER.getShaderByName(selectedShader);

            if (shader != null && shader.isLoaded()) {
                shadersModule.updateShaderSettings();
                Leapfrog.SHADER.applyShader(selectedShader, tickCounter.getTickDelta(false));
            }
        }
    }

}
