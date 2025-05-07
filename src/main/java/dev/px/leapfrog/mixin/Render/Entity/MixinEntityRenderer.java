package dev.px.leapfrog.mixin.Render.Entity;

import dev.px.leapfrog.Event.Render.RenderNametagEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Impl.Visual.Shaders;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderer.class)
public class MixinEntityRenderer<T extends Entity> {

    @Inject(method = "renderLabelIfPresent", at = @At("HEAD"), cancellable = true)
    public void onRenderLabelIfPresent(T entity, Text text, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, float tickDelta, CallbackInfo ci) {
        RenderNametagEvent event = new RenderNametagEvent(entity);
        Leapfrog.EVENT_BUS.post(event);
        if(event.isCancelled()) {
            ci.cancel();
        }
    }

    /**
     * Marks entities for outline rendering when the shader is active
     */
    @Inject(method = "render", at = @At("HEAD"))
    private void onRenderEntity(T entity, float yaw, float tickDelta, MatrixStack matrices,
                                VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {

        Shaders shadersModule = (Shaders) Leapfrog.MODULE.getModuleByName(() -> "Shaders");
        if (shadersModule == null || !shadersModule.isToggled()) return;

        boolean shouldOutline = false;

        // Check if this entity should have an outline based on module settings
        if (entity instanceof ItemEntity && shadersModule.shouldApplyToItems()) {
            shouldOutline = true;
        } else if (entity instanceof EndCrystalEntity && shadersModule.shouldApplyToCrystals()) {
            shouldOutline = true;
        } else if (entity instanceof PlayerEntity && shadersModule.shouldApplyToPlayers()) {
            shouldOutline = true;
        }

        // Force outline rendering for this entity
        if (shouldOutline) {
            entity.setGlowing(true);
        }
    }

    /**
     * Reset glowing state after rendering
     */
    @Inject(method = "render", at = @At("RETURN"))
    private void afterRenderEntity(T entity, float yaw, float tickDelta, MatrixStack matrices,
                                   VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {

        Shaders shadersModule = (Shaders) Leapfrog.MODULE.getModuleByName(() -> "Shaders");
        if (shadersModule == null || !shadersModule.isToggled()) return;

        // Only reset if we might have set it
        if ((entity instanceof ItemEntity && shadersModule.shouldApplyToItems()) ||
                (entity instanceof EndCrystalEntity && shadersModule.shouldApplyToCrystals()) ||
                (entity instanceof PlayerEntity && shadersModule.shouldApplyToPlayers())) {

            entity.setGlowing(false);
        }
    }
}
