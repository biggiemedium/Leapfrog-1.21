package dev.px.leapfrog.mixin.Render;

import dev.px.leapfrog.Event.Render.Camera.RenderCameraPerspectiveEvent;
import dev.px.leapfrog.Event.Render.Shaders.RenderShaderEvent;
import dev.px.leapfrog.Leapfrog;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Dispatches shader rendering events
 */
@Mixin(WorldRenderer.class)
public abstract class MixinWorldRenderer {

    @Redirect(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/Camera;isThirdPerson()Z"))
    public boolean hookRender(Camera instance) {
        RenderCameraPerspectiveEvent event = new RenderCameraPerspectiveEvent(instance);
        Leapfrog.EVENT_BUS.post(event);

        if (event.isCancelled()) {
            return true;
        }
        return instance.isThirdPerson();
    }

}