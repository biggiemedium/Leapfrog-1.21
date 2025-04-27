package dev.px.leapfrog.Module.Impl.Visual;

import com.google.common.eventbus.Subscribe;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.px.leapfrog.Event.Render.Render3DEvent;
import dev.px.leapfrog.Event.Render.RenderArmEvent;
import dev.px.leapfrog.Event.Render.RenderEntityEvent;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ColorSetting;
import dev.px.leapfrog.mixin.Accessor.IMixinPlayerEntityRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerModelPart;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.UseAction;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

import java.awt.*;
import java.util.Iterator;
import java.util.Objects;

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
@Module.ModuleInterface(name = "Chams", type = Type.Visual, description = "")
public class Chams extends Module {

    private final BooleanSetting arm = new BooleanSetting("Arm", this, true);
    private final BooleanSetting self = new BooleanSetting("Self", this, true);

    private final BooleanSetting players = new BooleanSetting("Players", this, true);
    private final BooleanSetting mobs = new BooleanSetting("Mobs", this, true);
    private final BooleanSetting passives = new BooleanSetting("Passives", this, true);

    private ColorSetting color = new ColorSetting("Color", this, new Color(178, 140, 248, 116));


    public Chams() {

    }

    /**
     * @see LivingEntityRenderer#render(LivingEntity, float, float, MatrixStack, VertexConsumerProvider, int)
     * @param event
     */
    @Subscribe
    public void onRender(RenderEntityEvent event) {
        if(event.getEntity() instanceof PlayerEntity player && !players.getValue()) {
            if(player == mc.player && !self.getValue()) {
                return;
            }
            return;
        }
        if(event.getEntity() instanceof MobEntity && !mobs.getValue()) {
            return;
        }
        if(event.getEntity() instanceof PassiveEntity && !passives.getValue()) {
            return;
        }

        // blend for transparency
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        // Set shader that only uses vertex positions — no texture or color
        RenderSystem.setShader(GameRenderer::getPositionProgram);
        RenderSystem.lineWidth(2.0f);
        // Begin drawing quads (4-vertex shapes), and specify the format (just positions in 3D space)
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder vertexConsumer = tessellator.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION);

        // Actually start the rendering here
        event.getMatrixStack().push();
        event.getModel().handSwingProgress = event.getEntity().getHandSwingProgress(event.getG());
        event.getModel().riding = event.getEntity().hasVehicle();
        event.getModel().child = event.getEntity().isBaby();
        float h = MathHelper.lerpAngleDegrees(event.getG(), event.getEntity().prevBodyYaw, event.getEntity().bodyYaw);
        float j = MathHelper.lerpAngleDegrees(event.getG(), event.getEntity().prevHeadYaw, event.getEntity().headYaw);
        float k = j - h;
        float l;

        if (event.getEntity().hasVehicle()) {
            Entity var11 = event.getEntity().getVehicle();
            if (var11 instanceof LivingEntity) {
                LivingEntity livingEntity2 = (LivingEntity)var11;
                h = MathHelper.lerpAngleDegrees(event.getG(), livingEntity2.prevBodyYaw, livingEntity2.bodyYaw);
                k = j - h;
                l = MathHelper.wrapDegrees(k);
                if (l < -85.0F) {
                    l = -85.0F;
                }

                if (l >= 85.0F) {
                    l = 85.0F;
                }

                h = j - l;
                if (l * l > 2500.0F) {
                    h += l * 0.2F;
                }

                k = j - h;
            }
        }

        float m = MathHelper.lerp(event.getG(), event.getEntity().prevPitch, event.getEntity().getPitch());
        if (LivingEntityRenderer.shouldFlipUpsideDown(event.getEntity())) {
            m *= -1.0F;
            k *= -1.0F;
        }

        k = MathHelper.wrapDegrees(k);
        float n;
        if (event.getEntity().isInPose(EntityPose.SLEEPING)) {
            Direction direction = event.getEntity().getSleepingDirection();
            if (direction != null) {
                n = event.getEntity().getEyeHeight(EntityPose.STANDING) - 0.1F;
                event.getMatrixStack().translate((float)(-direction.getOffsetX()) * n, 0.0F, (float)(-direction.getOffsetZ()) * n);
            }
        }

        l = event.getEntity().getScale();
        event.getMatrixStack().scale(l, l, l);
        /**
         * @link LivingEntityRenderer#getAnimationProgress(LivingEntity, float)
         */
        n = event.getEntity().age + event.getG();
        this.setupTransforms(event.getEntity(), event.getMatrixStack(), n, h, event.getG(), l);

        event.getMatrixStack().scale(-1.0F, -1.0F, 1.0F);

        /**
         * @link LivingEntityRenderer#scale(LivingEntity, MatrixStack, float) 
         * 
         * I actually have no clue what the values are im just guessing here
         * 
         * Never mind found it
         *
         * @see PlayerEntityRenderer#scale(AbstractClientPlayerEntity, MatrixStack, float) 
         */
        event.getMatrixStack().scale(0.9375f, 0.9375f, 0.9375f);

        event.getMatrixStack().translate(0.0F, -1.501F, 0.0F);

        float o = 0.0F;
        float p = 0.0F;
        if (!event.getEntity().hasVehicle() && event.getEntity().isAlive()) {
            o = event.getEntity().limbAnimator.getSpeed(event.getG());
            p = event.getEntity().limbAnimator.getPos(event.getG());
            if (event.getEntity().isBaby()) {
                p *= 3.0F;
            }

            if (o > 1.0F) {
                o = 1.0F;
            }
        }

        event.getModel().animateModel(event.getEntity(), p, o, event.getG());
        event.getModel().setAngles(event.getEntity(), p, o, n, k, m);
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        boolean bl = !event.getEntity().isInvisible();
        boolean bl2 = !bl && !event.getEntity().isInvisibleTo(minecraftClient.player);
        boolean bl3 = minecraftClient.hasOutline(event.getEntity());
       // RenderLayer renderLayer = LivingEntityRenderer.getRenderLayer(event.getLayer(), bl, bl2, bl3);
       // if (renderLayer != null) {
       //     VertexConsumer vertexConsumer = vertexConsumerProvider.getBuffer(renderLayer);
       //     int q = LivingEntityRenderer.getOverlay(event.getEntity(), this.getAnimationCounter(livingEntity, g));
       //     event.getModel().render(matrixStack, vertexConsumer, i, q, bl2 ? 654311423 : -1);
       // }

        // this is where we put our tweaks in
        event.getModel().render(event.getMatrixStack(), vertexConsumer, event.getI(), (int) p, 1);

        BuiltBuffer builtBuffer = vertexConsumer.end();
        BufferRenderer.drawWithGlobalProgram(builtBuffer);

        // cleanup
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
        RenderSystem.disableBlend();
        RenderSystem.enableCull();

        // back to normal
        if (!event.getEntity().isSpectator()) {
            for(Object feature : event.getFeatures()) {
                ((FeatureRenderer) feature).render(event.getMatrixStack(), event.getVertexConsumerProvider(), event.getI(),
                        event.getEntity(), o, n, event.getG(), l, k, m);
            }
        }


        event.getMatrixStack().pop();
        event.cancel();
    }

    /**
     * Using source from
     * @link net.minecraft.client.render.item.HeldItemRenderer#renderArmHoldingItem(MatrixStack, VertexConsumerProvider, int, float, float, Arm)
     *
     * @param event
     */
    @Subscribe
    public void onRenderArm(RenderArmEvent event) {
        if(arm.getValue()) {

            // blend for transparency
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            // Set shader that only uses vertex positions — no texture or color
            RenderSystem.setShader(GameRenderer::getPositionProgram);
            RenderSystem.lineWidth(2.0f);

            // Begin drawing quads (4-vertex shapes), and specify the format (just positions in 3D space)
            Tessellator tessellator = Tessellator.getInstance();
            BufferBuilder vertexConsumer = tessellator.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION);

            // Actually start the rendering here
            event.getMatrices().push();

            Color color = this.color.getValue();
            RenderSystem.setShaderColor(color.getRed() / 255.0f, color.getGreen() / 255.0f, color.getBlue() / 255.0f,
                    MathHelper.clamp((color.getAlpha() + 40.0f) / 255.0f, 0.0f, 1.0f));


            // Minecraft Code rework
            /**
             * @link net.minecraft.client.render.item.HeldItemRenderer#renderArmHoldingItem(MatrixStack, VertexConsumerProvider, int, float, float, Arm)
             */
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
            event.getMatrices().translate(f * -1.0F, 3.6F, 3.5F);
            event.getMatrices().multiply(RotationAxis.POSITIVE_Z.rotationDegrees(f * 120.0F));
            event.getMatrices().multiply(RotationAxis.POSITIVE_X.rotationDegrees(200.0F));
            event.getMatrices().multiply(RotationAxis.POSITIVE_Y.rotationDegrees(f * -135.0F));
            event.getMatrices().translate(f * 5.6F, 0.0F, 0.0F);

            /**
             * @see PlayerEntityRenderer#renderArm(MatrixStack, VertexConsumerProvider, int, AbstractClientPlayerEntity, ModelPart, ModelPart)
             */
            ((IMixinPlayerEntityRenderer) event.getPlayerEntityRenderer()).setModelPose(mc.player);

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

            // close
            BuiltBuffer builtBuffer = vertexConsumer.end();
            BufferRenderer.drawWithGlobalProgram(builtBuffer);

            RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
            RenderSystem.disableBlend();
            event.getMatrices().pop();

            event.cancel();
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
