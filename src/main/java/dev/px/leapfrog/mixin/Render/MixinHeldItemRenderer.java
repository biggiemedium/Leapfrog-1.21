package dev.px.leapfrog.mixin.Render;

import dev.px.leapfrog.Event.Render.RenderHandEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Impl.Visual.ViewModel;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mixin for HeldItemRenderer to handle custom hand rendering transformations
 */
@Mixin(HeldItemRenderer.class)
public class MixinHeldItemRenderer {

    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void onRenderFirstPersonItem(AbstractClientPlayerEntity player, float tickDelta, float pitch,
                                         Hand hand, float swingProgress, ItemStack item,
                                         float equipProgress, MatrixStack matrices,
                                         VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {
        boolean isPlayerActive = player.isUsingItem() && player.getActiveHand() == hand;

        RenderHandEvent event = new RenderHandEvent(hand, matrices, isPlayerActive);
        Leapfrog.EVENT_BUS.post(event);

        if (!event.isCancelled() && !isPlayerActive) {
            matrices.translate(event.getXOffset(), event.getYOffset(), event.getZOffset());

            float xRotation = hand == Hand.MAIN_HAND ? ViewModel.lastMainHandXRotation : ViewModel.lastOffHandXRotation;
            float yRotation = hand == Hand.MAIN_HAND ? ViewModel.lastMainHandYRotation : ViewModel.lastOffHandYRotation;
            float zRotation = event.getAngle();

            if (xRotation != 0 || yRotation != 0 || zRotation != 0) {
                matrices.translate(event.getRotationPointX(), event.getRotationPointY(), event.getRotationPointZ());

                if (xRotation != 0) {
                    matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(xRotation));
                }

                if (yRotation != 0) {
                    matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(yRotation));
                }

                if (zRotation != 0) {
                    matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(zRotation));
                }

                matrices.translate(-event.getRotationPointX(), -event.getRotationPointY(), -event.getRotationPointZ());
            }

            matrices.scale(event.getScaleX(), event.getScaleY(), event.getScaleZ());
        }
    }
}