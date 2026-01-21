package dev.px.leapfrog.Module.Impl.Visual;

import com.google.common.eventbus.Subscribe;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.px.leapfrog.Event.Render.Entity.RenderArmEvent;
import dev.px.leapfrog.Event.Render.Entity.RenderCrystalEvent;
import dev.px.leapfrog.Event.Render.Entity.RenderEntityEvent;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.SubType;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.*;
import dev.px.leapfrog.Util.Render.Color.ColorUtil;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.EndCrystalEntityRenderer;
import net.minecraft.client.render.entity.EnderDragonEntityRenderer;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.FishEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.passive.SquidEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerModelPart;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.UseAction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Quaternionf;

import java.awt.*;

/**
 * Chams module enhances entity rendering to provide visual effects such as
 * x-ray vision through walls, color overlays, or other visual manipulations.
 * <p>
 * This implementation replicates critical rendering methods from Minecraft's
 * rendering pipeline to intercept and modify the entity rendering process.
 *
 * @link net.minecraft.client.render.entity.LivingEntityRenderer#render(LivingEntity, float, float, MatrixStack, VertexConsumerProvider, int)
 *      The original render method we're intercepting with our event
 * @link net.minecraft.client.render.entity.LivingEntityRenderer#setupTransforms(LivingEntity, MatrixStack, float, float, float, float)
 *      Protected method responsible for entity transformations in the rendering pipeline
 */
@Module.ModuleInterface(name = "Chams", type = Type.Visual, subType = SubType.ESP, description = "Changes shaders of entities")
public class Chams extends Module {

    private final BooleanSetting arm = new BooleanSetting("Arm", this, true);
    private final BooleanSetting self = new BooleanSetting("Self", this, true);

    // Mobs & Players
    private final BooleanSetting players = new BooleanSetting("Players", this, true);
    private final BooleanSetting mobs = new BooleanSetting("Mobs", this, false);
    private final BooleanSetting passives = new BooleanSetting("Passives", this, false);

    private final BooleanSetting crystals = new BooleanSetting("Crystals", this, true);

    private ModeSetting colorMode = new ModeSetting("Color Mode", this)
            .add(new SubMode("Client"))
            .add(new SubMode("Custom"))
            .setDefault("Custom");
    private NumberSetting clientAlpha = new NumberSetting("Client Alpha", this, 60, 1, 255, 1,
            () -> !colorMode.getValue().getName().equalsIgnoreCase("Client"));

    private ColorSetting color = new ColorSetting("Color", this, new Color(178, 140, 248, 60),
            () -> !colorMode.getValue().getName().equalsIgnoreCase("Custom"));

    private NumberSetting distance = new NumberSetting("Distance", this, 30, 0, 75, 0);


    /**
     * Uses a different blend function that can create a more glowy effect.
     * When enabled, uses SRC_ALPHA and ONE blend factors instead of the default.
     * @author ThunkderHack Recode
     */
    private BooleanSetting alternativeBlend = new BooleanSetting("Alternative Blend", this, true);
    /**
     * Toggles between textured and untextured rendering.
     * When enabled, renders plain colored shapes without entity textures.
     * @author ThunderHack Recode
     */
    private BooleanSetting simple = new BooleanSetting("No Skin Render", this, true);


    public Chams() {

    }

    private Color getColor() {
        if(this.colorMode.getValue().getName().equalsIgnoreCase("Client")) {
            return ColorUtil.getClientColor(90, this.clientAlpha.getValue().intValue());
        }

        return color.getValue();
    }

    /**
     * Intercepts entity rendering and applies custom chams effect.
     * Uses Tessellator for direct rendering to avoid recursion.
     *
     * @see LivingEntityRenderer#render(LivingEntity, float, float, MatrixStack, VertexConsumerProvider, int)
     * @param event
     */
    @Subscribe
    public void onRender(RenderEntityEvent event) {
        LivingEntity entity = event.getEntity();

        if(mc.player.distanceTo(event.getEntity()) > distance.getValue().intValue()) {
            return;
        }
        if (entity instanceof PlayerEntity player && !players.getValue()) {
            if (player == mc.player && !self.getValue()) {
                return;
            }
            return;
        }
        if (entity instanceof HostileEntity && !mobs.getValue()) {
            return;
        }
        if (entity instanceof PassiveEntity || entity instanceof SquidEntity || entity instanceof FishEntity && !passives.getValue()) {
            return;
        }
        if(entity instanceof ArmorStandEntity) {
            return;
        }

        RenderSystem.enableBlend();
        if (alternativeBlend.getValue()) {
            RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE);
        } else {
            RenderSystem.defaultBlendFunc();
        }
        RenderSystem.disableCull();
        //RenderSystem.disableDepthTest();

        BufferBuilder vertexConsumer;
        if (!simple.getValue()) {
            if (entity instanceof AbstractClientPlayerEntity player) {
                RenderSystem.setShaderTexture(0, player.getSkinTextures().texture());
                RenderSystem.setShader(GameRenderer::getPositionTexProgram);
                vertexConsumer = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE);
            } else {
                RenderSystem.setShader(GameRenderer::getPositionProgram);
                vertexConsumer = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION);
            }
        } else {
            RenderSystem.setShader(GameRenderer::getPositionProgram);
            vertexConsumer = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION);
        }

        Color color = this.getColor();
        RenderSystem.setShaderColor(color.getRed() / 255.0f, color.getGreen() / 255.0f,
                color.getBlue() / 255.0f, color.getAlpha() / 255.0f);

        // Actual rendering begins
        event.getMatrixStack().push();

        event.getModel().handSwingProgress = entity.getHandSwingProgress(event.getG());
        event.getModel().riding = entity.hasVehicle();
        event.getModel().child = entity.isBaby();

        float bodyYaw = MathHelper.lerpAngleDegrees(event.getG(), entity.prevBodyYaw, entity.bodyYaw);
        float headYaw = MathHelper.lerpAngleDegrees(event.getG(), entity.prevHeadYaw, entity.headYaw);
        float headYawDiff = headYaw - bodyYaw;

        if (entity.hasVehicle() && entity.getVehicle() instanceof LivingEntity livingVehicle) {
            bodyYaw = MathHelper.lerpAngleDegrees(event.getG(), livingVehicle.prevBodyYaw, livingVehicle.bodyYaw);
            headYawDiff = headYaw - bodyYaw;
            float wrappedYawDiff = MathHelper.wrapDegrees(headYawDiff);

            if (wrappedYawDiff < -85.0F) wrappedYawDiff = -85.0F;
            if (wrappedYawDiff >= 85.0F) wrappedYawDiff = 85.0F;

            bodyYaw = headYaw - wrappedYawDiff;
            if (wrappedYawDiff * wrappedYawDiff > 2500.0F) {
                bodyYaw += wrappedYawDiff * 0.2F;
            }

            headYawDiff = headYaw - bodyYaw;
        }

        float pitch = MathHelper.lerp(event.getG(), entity.prevPitch, entity.getPitch());
        if (LivingEntityRenderer.shouldFlipUpsideDown(entity)) {
            pitch *= -1.0F;
            headYawDiff *= -1.0F;
        }

        float animationProgress = entity.age + event.getG();

        /**
         * @see LivingEntityRenderer#setupTransforms(LivingEntity, MatrixStack, float, float, float, float) 
         */
        this.setupTransforms(entity, event.getMatrixStack(), animationProgress, bodyYaw, event.getG(), entity.getScale());

        //if (entity.isFrozen()) {
        //    bodyYaw += (float)(Math.cos(entity.age * 3.25) * Math.PI * 0.4000000059604645);
        //}

        //if (!entity.isInPose(EntityPose.SLEEPING)) {
        //    event.getMatrixStack().multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - bodyYaw));
        //}

        //if (entity.deathTime > 0) {
        //    float deathProgress = ((float)entity.deathTime + event.getG() - 1.0F) / 20.0F * 1.6F;
        //    deathProgress = MathHelper.sqrt(deathProgress);
        //    if (deathProgress > 1.0F) deathProgress = 1.0F;

        //    event.getMatrixStack().multiply(RotationAxis.POSITIVE_Z.rotationDegrees(deathProgress * 90.0F));
        //} else if (entity.isUsingRiptide()) {
        //    event.getMatrixStack().multiply(RotationAxis.POSITIVE_X.rotationDegrees(-90.0F - entity.getPitch()));
        //    event.getMatrixStack().multiply(RotationAxis.POSITIVE_Y.rotationDegrees(((float)entity.age + event.getG()) * -75.0F));
        //} else if (entity.isInPose(EntityPose.SLEEPING)) {
        //    Direction direction = entity.getSleepingDirection();
        //    float dirYaw = direction != null ? getYaw(direction) : bodyYaw;

        //    event.getMatrixStack().multiply(RotationAxis.POSITIVE_Y.rotationDegrees(dirYaw));
        //    event.getMatrixStack().multiply(RotationAxis.POSITIVE_Z.rotationDegrees(90.0F));
        //    event.getMatrixStack().multiply(RotationAxis.POSITIVE_Y.rotationDegrees(270.0F));
        //} else if (LivingEntityRenderer.shouldFlipUpsideDown(entity)) {
        //    event.getMatrixStack().translate(0.0F, entity.getHeight() + 0.1F, 0.0F);
        //    event.getMatrixStack().multiply(RotationAxis.POSITIVE_Z.rotationDegrees(180.0F));
        //}

        event.getMatrixStack().scale(-1.0F, -1.0F, 1.0F);

        if (entity instanceof PlayerEntity) {
            event.getMatrixStack().scale(0.9375F, 0.9375F, 0.9375F);
        }

        event.getMatrixStack().translate(0.0F, -1.501F, 0.0F);

        float limbSpeed = 0.0F;
        float limbDistance = 0.0F;
        if (!entity.hasVehicle() && entity.isAlive()) {
            limbSpeed = entity.limbAnimator.getSpeed(event.getG());
            limbDistance = entity.limbAnimator.getPos(event.getG());

            if (entity.isBaby()) {
                limbDistance *= 3.0F;
            }

            if (limbSpeed > 1.0F) {
                limbSpeed = 1.0F;
            }
        }

        event.getModel().animateModel(entity, limbDistance, limbSpeed, event.getG());
        event.getModel().setAngles(entity, limbDistance, limbSpeed, animationProgress, headYawDiff, pitch);

        /**
         * Render directly to our buffer to avoid recursion
         */
        int overlay = LivingEntityRenderer.getOverlay(entity, 0);
        event.getModel().render(event.getMatrixStack(), vertexConsumer, event.getI(), overlay);

        BuiltBuffer builtBuffer = vertexConsumer.endNullable();
        if (builtBuffer != null) {
            BufferRenderer.drawWithGlobalProgram(builtBuffer);
        }

        /**
         * Render feature layers (armor, held items) after our chams effect.
         * These use the standard rendering pipeline since we've already
         * intercepted the main entity rendering.
         */
        /*
        if (!entity.isSpectator()) {
            for(Object feature : event.getFeatures()) {
                ((FeatureRenderer) feature).render(event.getMatrixStack(), event.getVertexConsumerProvider(), event.getI(),
                        entity, limbDistance, animationProgress, event.getG(), entity.getScale(),
                        headYawDiff, pitch);
            }
        }
         */


        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
        RenderSystem.disableBlend();
        RenderSystem.enableCull();
        //RenderSystem.enableDepthTest();
        event.getMatrixStack().pop();

        event.cancel();
    }

    /**
     * Handles rendering of player arms in first-person view with the chams effect.
     * <p>
     * This method applies the same visual effect to the player's arms as seen in first-person
     * view. It replicates the arm positioning and animation logic from Minecraft's
     * HeldItemRenderer to ensure arms appear correctly while still applying our custom
     * visual effect.
     * <p>
     * This method needs to be implemented to handle:
     * - Proper arm model rendering (left/right arm)
     * - Animation for arm movement (swing, equip)
     * - Proper transformation and positioning
     *
     * @see net.minecraft.client.render.item.HeldItemRenderer#renderArmHoldingItem(MatrixStack, VertexConsumerProvider, int, float, float, Arm)
     * @param event The arm rendering event containing rendering context
     */
    @Subscribe
    public void onRenderArm(RenderArmEvent event) {
        if(isNullCheck()) return;

        if(arm.getValue()) {

            RenderSystem.enableBlend();
            if (alternativeBlend.getValue()) {
                RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE);
            } else {
                RenderSystem.defaultBlendFunc();
            }

            BufferBuilder vertexConsumer;
            RenderSystem.setShader(GameRenderer::getPositionProgram);
            RenderSystem.lineWidth(2.0f);

            vertexConsumer = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION);

            event.getMatrices().push();

            Color color = this.getColor();
            RenderSystem.setShaderColor(color.getRed() / 255.0f, color.getGreen() / 255.0f, color.getBlue() / 255.0f,
                    MathHelper.clamp((color.getAlpha() + 40.0f) / 255.0f, 0.0f, 1.0f));

            boolean bl = event.getArm() != Arm.LEFT;
            float f = bl ? 1.0F : -1.0F;
            float g = MathHelper.sqrt(event.getSwingProgress());
            float h = -0.3F * MathHelper.sin(g * 3.1415927F);
            float i = 0.4F * MathHelper.sin(g * 6.2831855F);
            float j = -0.4F * MathHelper.sin(event.getSwingProgress() * 3.1415927F);
            event.getMatrices().translate(f * (h + 0.64000005F), i + -0.6F + event.getEquipProgress() * -0.6F, j + -0.71999997F);
            event.getMatrices().multiply(RotationAxis.POSITIVE_Y.rotationDegrees(f * 45.0F));
            float k = MathHelper.sin(event.getSwingProgress() * event.getSwingProgress() * 3.1415927F);
            float l = MathHelper.sin(g * 3.1415927F);
            event.getMatrices().multiply(RotationAxis.POSITIVE_Y.rotationDegrees(f * l * 70.0F));
            event.getMatrices().multiply(RotationAxis.POSITIVE_Z.rotationDegrees(f * k * -20.0F));
            AbstractClientPlayerEntity abstractClientPlayerEntity = mc.player;
            event.getMatrices().translate(f * -1.0F, 3.6F, 3.5F);
            event.getMatrices().multiply(RotationAxis.POSITIVE_Z.rotationDegrees(f * 120.0F));
            event.getMatrices().multiply(RotationAxis.POSITIVE_X.rotationDegrees(200.0F));
            event.getMatrices().multiply(RotationAxis.POSITIVE_Y.rotationDegrees(f * -135.0F));
            event.getMatrices().translate(f * 5.6F, 0.0F, 0.0F);

            /**
             * @see PlayerEntityRenderer#renderArm(MatrixStack, VertexConsumerProvider, int, AbstractClientPlayerEntity, ModelPart, ModelPart)
             */
            this.setModelPose(mc.player, event);

            event.getPlayerEntityRenderer().getModel().handSwingProgress = 0.0f;
            event.getPlayerEntityRenderer().getModel().sneaking = false;
            event.getPlayerEntityRenderer().getModel().leaningPitch = 0.0f;
            event.getPlayerEntityRenderer().getModel().setAngles(mc.player, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f);

            /**
             * @link PlayerEntityRenderer#renderRightArm(MatrixStack, VertexConsumerProvider, int, AbstractClientPlayerEntity)
             * @link PlayerEntityRenderer#renderLeftArm(MatrixStack, VertexConsumerProvider, int, AbstractClientPlayerEntity)
             *
             * We are basically invoking render right and left arm but without the pose adjustments (handled above)
             */
            // OverlayTexture.DEFAULT_UV = 0 | V << 16
            if (event.getArm() == Arm.RIGHT) {
                event.getPlayerEntityRenderer().getModel().rightArm.pitch = 0.0F;
                event.getPlayerEntityRenderer().getModel().rightArm.render(event.getMatrices(), vertexConsumer, event.getLight(), OverlayTexture.DEFAULT_UV);
                event.getPlayerEntityRenderer().getModel().rightSleeve.pitch = 0.0F;
                event.getPlayerEntityRenderer().getModel().rightSleeve.render(event.getMatrices(), vertexConsumer, event.getLight(), OverlayTexture.DEFAULT_UV);
            } else {
                event.getPlayerEntityRenderer().getModel().leftArm.pitch = 0.0F;
                event.getPlayerEntityRenderer().getModel().leftArm.render(event.getMatrices(), vertexConsumer, event.getLight(), OverlayTexture.DEFAULT_UV);
                event.getPlayerEntityRenderer().getModel().leftSleeve.pitch = 0.0F;
                event.getPlayerEntityRenderer().getModel().leftSleeve.render(event.getMatrices(), vertexConsumer, event.getLight(), OverlayTexture.DEFAULT_UV);
            }

            BuiltBuffer builtBuffer = vertexConsumer.endNullable();
            if (builtBuffer != null) {
                BufferRenderer.drawWithGlobalProgram(builtBuffer);
            }

            RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
            RenderSystem.disableBlend();

            event.getMatrices().pop();
            event.cancel();
        }
    }

    /**
     * @see net.minecraft.client.render.entity.EndCrystalEntityRenderer#render(EndCrystalEntity, float, float, MatrixStack, VertexConsumerProvider, int)
     * @param event
     */
    @Subscribe
    public void onCrystalrender(RenderCrystalEvent event) {
        if(!crystals.getValue()) {
            return;
        }
        if(mc.player.distanceTo(event.getEndCrystalEntity()) > distance.getValue().intValue()) {
            return;
        }

        /**
         * @see EndCrystalEntityRenderer#SINE_45_DEGREES
         */
        float SINE_45_DEGREES = (float)Math.sin(0.7853981633974483);

        RenderSystem.enableBlend();
        if (alternativeBlend.getValue()) {
            RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE);
        } else {
            RenderSystem.defaultBlendFunc();
        }
        RenderSystem.disableCull();
        event.getMatrixStack().push();

        BufferBuilder vertexConsumer;
        RenderSystem.setShader(GameRenderer::getPositionProgram);
        RenderSystem.lineWidth(2.0f);

        vertexConsumer = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION);


        float h = EndCrystalEntityRenderer.getYOffset(event.getEndCrystalEntity(), event.getG());
        float j = ((float)event.getEndCrystalEntity().endCrystalAge + event.getG()) * 3.0F;

        event.getMatrixStack().push();
        Color color = this.getColor();
        RenderSystem.setShaderColor(color.getRed() / 255.0f, color.getGreen() / 255.0f,
                color.getBlue() / 255.0f, color.getAlpha() / 255.0f);

        event.getMatrixStack().scale(2.0F, 2.0F, 2.0F);
        event.getMatrixStack().translate(0.0F, -0.5F, 0.0F);
        int k = OverlayTexture.DEFAULT_UV;

        // idk if we need this but whatevere
        // if your going to the end its just a nice little detail
        if (event.getEndCrystalEntity().shouldShowBottom()) {
            event.getBottom().render(event.getMatrixStack(), vertexConsumer, event.getI(), k);
        }

        event.getMatrixStack().multiply(RotationAxis.POSITIVE_Y.rotationDegrees(j));
        event.getMatrixStack().translate(0.0F, 1.5F + h / 2.0F, 0.0F);
        event.getMatrixStack().multiply((new Quaternionf()).setAngleAxis(1.0471976F, SINE_45_DEGREES, 0.0F, SINE_45_DEGREES));
        event.getFrame().render(event.getMatrixStack(), vertexConsumer, event.getI(), k);
        float l = 0.875F;
        event.getMatrixStack().scale(0.875F, 0.875F, 0.875F);
        event.getMatrixStack().multiply((new Quaternionf()).setAngleAxis(1.0471976F, SINE_45_DEGREES, 0.0F, SINE_45_DEGREES));
        event.getMatrixStack().multiply(RotationAxis.POSITIVE_Y.rotationDegrees(j));
        event.getFrame().render(event.getMatrixStack(), vertexConsumer, event.getI(), k);
        event.getMatrixStack().scale(0.875F, 0.875F, 0.875F);
        event.getMatrixStack().multiply((new Quaternionf()).setAngleAxis(1.0471976F, SINE_45_DEGREES, 0.0F, SINE_45_DEGREES));
        event.getMatrixStack().multiply(RotationAxis.POSITIVE_Y.rotationDegrees(j));
        event.getCore().render(event.getMatrixStack(), vertexConsumer, event.getI(), k);
        event.getMatrixStack().pop();
        event.getMatrixStack().pop();
        // No beams. sorry whoever is fighting the ender dragon
        //BlockPos blockPos = event.getEndCrystalEntity().getBeamTarget();
        //if (blockPos != null) {
        //    float m = (float)blockPos.getX() + 0.5F;
        //    float n = (float)blockPos.getY() + 0.5F;
        //    float o = (float)blockPos.getZ() + 0.5F;
        //    float p = (float)((double)m - event.getEndCrystalEntity().getX());
        //    float q = (float)((double)n - event.getEndCrystalEntity().getY());
        //    float r = (float)((double)o - event.getEndCrystalEntity().getZ());
        //    event.getMatrixStack().translate(p, q, r);
        //    EnderDragonEntityRenderer.renderCrystalBeam(-p, -q + h, -r, event.getG(), event.getEndCrystalEntity().endCrystalAge, event.getMatrixStack(), vertexConsumer, event.getI());
        //}

        // Close
        BuiltBuffer builtBuffer = vertexConsumer.endNullable();
        if (builtBuffer != null) {
            BufferRenderer.drawWithGlobalProgram(builtBuffer);
        }

        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
        RenderSystem.disableBlend();
        RenderSystem.enableCull();

        event.cancel();
    }


    /**
     * @see PlayerEntityRenderer#setModelPose(AbstractClientPlayerEntity)
     * @param player
     * @param event
     */
    private void setModelPose(AbstractClientPlayerEntity player, RenderArmEvent event) {
        PlayerEntityModel<AbstractClientPlayerEntity> playerEntityModel = event.getPlayerEntityRenderer().getModel();
        if (player.isSpectator()) {
            playerEntityModel.setVisible(false);
            playerEntityModel.head.visible = true;
            playerEntityModel.hat.visible = true;
        } else {
            playerEntityModel.setVisible(true);
            playerEntityModel.hat.visible = player.isPartVisible(PlayerModelPart.HAT);
            playerEntityModel.jacket.visible = player.isPartVisible(PlayerModelPart.JACKET);
            playerEntityModel.leftPants.visible = player.isPartVisible(PlayerModelPart.LEFT_PANTS_LEG);
            playerEntityModel.rightPants.visible = player.isPartVisible(PlayerModelPart.RIGHT_PANTS_LEG);
            playerEntityModel.leftSleeve.visible = player.isPartVisible(PlayerModelPart.LEFT_SLEEVE);
            playerEntityModel.rightSleeve.visible = player.isPartVisible(PlayerModelPart.RIGHT_SLEEVE);
            playerEntityModel.sneaking = player.isInSneakingPose();
            BipedEntityModel.ArmPose armPose = getArmPose(player, Hand.MAIN_HAND);
            BipedEntityModel.ArmPose armPose2 = getArmPose(player, Hand.OFF_HAND);
            if (armPose.isTwoHanded()) {
                armPose2 = player.getOffHandStack().isEmpty() ? BipedEntityModel.ArmPose.EMPTY : BipedEntityModel.ArmPose.ITEM;
            }

            if (player.getMainArm() == Arm.RIGHT) {
                playerEntityModel.rightArmPose = armPose;
                playerEntityModel.leftArmPose = armPose2;
            } else {
                playerEntityModel.rightArmPose = armPose2;
                playerEntityModel.leftArmPose = armPose;
            }
        }

    }

    /**
     * @see PlayerEntityRenderer#getArmPose(AbstractClientPlayerEntity, Hand) 
     * @param player
     * @param hand
     * @return
     */
    private BipedEntityModel.ArmPose getArmPose(AbstractClientPlayerEntity player, Hand hand) {
        ItemStack itemStack = player.getStackInHand(hand);
        if (itemStack.isEmpty()) {
            return BipedEntityModel.ArmPose.EMPTY;
        } else {
            if (player.getActiveHand() == hand && player.getItemUseTimeLeft() > 0) {
                UseAction useAction = itemStack.getUseAction();
                if (useAction == UseAction.BLOCK) {
                    return BipedEntityModel.ArmPose.BLOCK;
                }

                if (useAction == UseAction.BOW) {
                    return BipedEntityModel.ArmPose.BOW_AND_ARROW;
                }

                if (useAction == UseAction.SPEAR) {
                    return BipedEntityModel.ArmPose.THROW_SPEAR;
                }

                if (useAction == UseAction.CROSSBOW && hand == player.getActiveHand()) {
                    return BipedEntityModel.ArmPose.CROSSBOW_CHARGE;
                }

                if (useAction == UseAction.SPYGLASS) {
                    return BipedEntityModel.ArmPose.SPYGLASS;
                }

                if (useAction == UseAction.TOOT_HORN) {
                    return BipedEntityModel.ArmPose.TOOT_HORN;
                }

                if (useAction == UseAction.BRUSH) {
                    return BipedEntityModel.ArmPose.BRUSH;
                }
            } else if (!player.handSwinging && itemStack.isOf(Items.CROSSBOW) && CrossbowItem.isCharged(itemStack)) {
                return BipedEntityModel.ArmPose.CROSSBOW_HOLD;
            }

            return BipedEntityModel.ArmPose.ITEM;
        }
    }

    /**
     * Replicates the entity transform setup from LivingEntityRenderer.
     * <p>
     * This method handles all the position and rotation transformations needed for
     * correctly rendering an entity in various states (sleeping, riding, death animation,
     * etc). We need this implementation to properly apply our visual effects while
     * maintaining correct entity positioning and orientation.
     *
     * @param entity The entity being rendered
     * @param matrices The transformation matrix stack
     * @param animationProgress Animation progress value (typically entity age + tickDelta)
     * @param bodyYaw The entity's interpolated body yaw angle
     * @param tickDelta Partial tick value for smooth animations
     * @param scale The entity's scale factor
     *
     * @link net.minecraft.client.render.entity.LivingEntityRenderer#setupTransforms(LivingEntity, MatrixStack, float, float, float, float)
     */
    protected void setupTransforms(LivingEntity entity, MatrixStack matrices, float animationProgress, float bodyYaw, float tickDelta, float scale) {
        if (entity.isFrozen()) {
            bodyYaw += (float)(Math.cos((double)entity.age * 3.25) * Math.PI * 0.4000000059604645);
        }

        if (!entity.isInPose(EntityPose.SLEEPING)) {
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - bodyYaw));
        }

        if (entity.deathTime > 0) {
            float f = ((float)entity.deathTime + tickDelta - 1.0F) / 20.0F * 1.6F;
            f = MathHelper.sqrt(f);
            if (f > 1.0F) {
                f = 1.0F;
            }

            /**
             * Applies rotation for death animation, requiring the angle calculation
             * from the original renderer.
             *
             * @see LivingEntityRenderer#getLyingAngle(LivingEntity)
             */
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(f * 90));

        } else if (entity.isUsingRiptide()) {
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-90.0F - entity.getPitch()));
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(((float)entity.age + tickDelta) * -75.0F));
        } else if (entity.isInPose(EntityPose.SLEEPING)) {
            Direction direction = entity.getSleepingDirection();
            /**
             * @see LivingEntityRenderer#getYaw(Direction)
             */
            float g = direction != null ? this.getYaw(direction) : bodyYaw;
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(g));
            /**
             * @see LivingEntityRenderer#getLyingAngle(LivingEntity)
             */
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(90));

            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(270.0F));
        } else if (LivingEntityRenderer.shouldFlipUpsideDown(entity)) {
            matrices.translate(0.0F, (entity.getHeight() + 0.1F) / scale, 0.0F);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(180.0F));
        }

    }

    /**
     * @link LivingEntityRenderer#getYaw(Direction)
     */
    private float getYaw(Direction direction) {
        switch (direction) {
            case SOUTH:
                return 90.0F;
            case WEST:
                return 0.0F;
            case NORTH:
                return 270.0F;
            case EAST:
                return 180.0F;
            default:
                return 0.0F;
        }
    }
}
