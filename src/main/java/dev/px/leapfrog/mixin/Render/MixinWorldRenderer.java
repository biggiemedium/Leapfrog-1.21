package dev.px.leapfrog.mixin.Render;

import dev.px.leapfrog.Event.Render.Shaders.RenderShaderEvent;
import dev.px.leapfrog.Leapfrog;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Dispatches shader rendering events
 */
@Mixin(WorldRenderer.class)
public abstract class MixinWorldRenderer {


}