package dev.px.leapfrog.mixin.Render.Entity;

import dev.px.leapfrog.Event.Render.RenderArmEvent;
import dev.px.leapfrog.Leapfrog;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Arm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityRenderer.class)
public class MixinPlayerEntityRenderer {

    @Inject(method = "renderArm", at = @At("HEAD"))
    private void onRenderArm(MatrixStack matrices, VertexConsumerProvider vertexConsumers,
                             int light, AbstractClientPlayerEntity player,
                             ModelPart arm, ModelPart sleeve, CallbackInfo ci) {

        Arm armType = determineArmType(player, arm);
        RenderArmEvent event = new RenderArmEvent(armType, matrices);
        Leapfrog.EVENT_BUS.post(event);
    }

    private Arm determineArmType(AbstractClientPlayerEntity player, ModelPart arm) {
        PlayerEntityRenderer renderer = (PlayerEntityRenderer)(Object)this;
        PlayerEntityModel<AbstractClientPlayerEntity> model = (PlayerEntityModel<AbstractClientPlayerEntity>)renderer.getModel();

        if (arm == model.rightArm) {
            return Arm.RIGHT;
        } else {
            return Arm.LEFT;
        }
    }

}
