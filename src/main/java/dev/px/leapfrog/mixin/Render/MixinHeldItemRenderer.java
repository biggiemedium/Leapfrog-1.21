package dev.px.leapfrog.mixin.Render;

import dev.px.leapfrog.Event.Render.Entity.RenderArmEvent;
import dev.px.leapfrog.Event.Render.Entity.RenderHandEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Impl.Visual.ViewModel;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mixin for HeldItemRenderer to handle custom hand rendering transformations
 */
@Mixin(HeldItemRenderer.class)
public class MixinHeldItemRenderer {

    @Shadow
    @Final
    private EntityRenderDispatcher entityRenderDispatcher;

    @Shadow
    @Final
    private MinecraftClient client;

    @Inject(method = "renderArmHoldingItem", at = @At("HEAD"), cancellable = true)
    public void onRenderArm(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, float equipProgress, float swingProgress, Arm arm, CallbackInfo ci) {
        PlayerEntityRenderer playerEntityRenderer = (PlayerEntityRenderer) entityRenderDispatcher.getRenderer(client.player);
        RenderArmEvent event = new RenderArmEvent(arm, matrices, vertexConsumers, light, equipProgress, swingProgress, playerEntityRenderer);
        Leapfrog.EVENT_BUS.post(event);
        if(event.isCancelled()) {
            ci.cancel();
        }
    }

    /**
     * Applies ViewModel transformations at the beginning of rendering each hand
     */
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void applyViewModelTransformations(AbstractClientPlayerEntity player, float tickDelta, float pitch,
                                               Hand hand, float swingProgress, ItemStack item,
                                               float equipProgress, MatrixStack matrices,
                                               VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {

        ViewModel viewModel = (ViewModel) Leapfrog.MODULE.getModule(ViewModel.class);
        if (viewModel == null || !viewModel.isToggled()) return;

        boolean isPlayerActive = player.isUsingItem() && player.getActiveHand() == hand;
        if (isPlayerActive) return;

        boolean isMainHand = hand == Hand.MAIN_HAND;

        /**
         * Post render hand event for compatibility
         */
        RenderHandEvent event = new RenderHandEvent(hand, matrices, isPlayerActive);
        Leapfrog.EVENT_BUS.post(event);

        if (event.isCancelled()) return;

        /**
         * Apply ViewModel transformations
         */
        float[] translation = viewModel.getTranslation(isMainHand);
        float[] rotation = viewModel.getRotation(isMainHand);
        float[] scale = viewModel.getScale(isMainHand);

        /**
         * Apply translation
         */
        matrices.translate(translation[0], translation[1], translation[2]);

        /**
         * Apply rotation in Y, X, Z order (like Sydney)
         */
        if (rotation[1] != 0) matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(rotation[1]));
        if (rotation[0] != 0) matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(rotation[0]));
        if (rotation[2] != 0) matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(rotation[2]));

        /**
         * Apply scale (using Sydney's formula to handle edge cases)
         */
        matrices.scale(
                1 - (1 - scale[0]),
                1 - (1 - scale[1]),
                1 - (1 - scale[2])
        );
    }

    /**
     * Modifies swing progress to apply custom swing speed multiplier
     */
    @ModifyVariable(method = "renderFirstPersonItem", at = @At("HEAD"), ordinal = 0)
    private float modifySwingProgress(float swingProgress) {
        ViewModel viewModel = (ViewModel) Leapfrog.MODULE.getModule(ViewModel.class);
        if (viewModel != null && viewModel.isToggled()) {
            return MathHelper.clamp(swingProgress * viewModel.getSwingSpeed(), 0.0f, 1.0f);
        }
        return swingProgress;
    }

    /**
     * Modifies swing rotation calculations to apply custom swing rotation multiplier
     */
    @Inject(method = "applySwingOffset", at = @At("HEAD"), cancellable = true)
    private void modifySwingRotation(MatrixStack matrices, Arm arm, float swingProgress, CallbackInfo ci) {
        ViewModel viewModel = (ViewModel) Leapfrog.MODULE.getModule(ViewModel.class);
        if (viewModel != null && viewModel.isToggled()) {
            float swingRotationMultiplier = viewModel.getSwingRotation();

            if (swingRotationMultiplier != 1.0f) {
                ci.cancel();

                int armMultiplier = arm == Arm.RIGHT ? 1 : -1;
                float sinSquared = MathHelper.sin(swingProgress * swingProgress * (float) Math.PI);
                float sinSqrt = MathHelper.sin(MathHelper.sqrt(swingProgress) * (float) Math.PI);

                /**
                 * Apply modified swing rotations
                 */
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float)armMultiplier * (45.0F + sinSquared * -20.0F) * swingRotationMultiplier));
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((float)armMultiplier * sinSqrt * -20.0F * swingRotationMultiplier));
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(sinSqrt * -80.0F * swingRotationMultiplier));
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float)armMultiplier * -45.0F * swingRotationMultiplier));
            }
        }
    }
}