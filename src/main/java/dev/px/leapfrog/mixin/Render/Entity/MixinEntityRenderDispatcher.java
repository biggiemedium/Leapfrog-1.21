package dev.px.leapfrog.mixin.Render.Entity;

import dev.px.leapfrog.Event.Render.Shaders.RenderEntityOutlineEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Impl.Visual.Shaders;
import dev.px.leapfrog.Util.Global;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Dispatches entity outline events
 */
@Mixin(EntityRenderDispatcher.class)
public class MixinEntityRenderDispatcher implements Global {


}