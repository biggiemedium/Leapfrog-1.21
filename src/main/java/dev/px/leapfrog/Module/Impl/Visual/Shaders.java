package dev.px.leapfrog.Module. Impl. Visual;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Network.GameJoinEvent;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px. leapfrog.Event. Render.Entity.RenderCrystalEvent;
import dev.px.leapfrog.Event. Render.Entity.RenderEntityEvent;
import dev.px. leapfrog.Event. Render.Entity.RenderHandEvent;
import dev.px. leapfrog.Event. Render.Entity.RenderPlayerEvent;
import dev.px. leapfrog.Event. Render.RenderNametagEvent;
import dev.px. leapfrog.Event. Render. Shaders.RenderShaderEvent;
import dev.px.leapfrog. Leapfrog;
import dev. px.leapfrog.Manager. Visuals.ShaderManager;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting. Impl.*;
import dev.px.leapfrog. Util.Game. Entity.EntityUtil;
import dev.px.leapfrog.Util.Release. Beta;
import dev.px.leapfrog.mixin.Accessor. IMixinWorldRenderer;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.client.render. VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft. entity.LivingEntity;
import net. minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net. minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft. entity.projectile.thrown.ExperienceBottleEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.ladysnake.satin.api.managed.ManagedShaderEffect;

import java.awt.*;

/**
 * Renders shaders over entities, items, and more creating interesting effects
 * @see dev.px.leapfrog.mixin.Render.MixinWorldRenderer
 */
@Beta
@Module. ModuleInterface(name = "Shaders", type = Type.Visual, description = "Adds effects to items")
public class Shaders extends Module {

    // Entity filtering
    private final BooleanSetting items = new BooleanSetting("Items", this, true);
    private final BooleanSetting crystals = new BooleanSetting("Crystals", this, true);
    private final BooleanSetting players = new BooleanSetting("Players", this, true);
    private final BooleanSetting monsters = new BooleanSetting("Monsters", this, true);
    private final BooleanSetting animals = new BooleanSetting("Animals", this, true);
    private final BooleanSetting projectiles = new BooleanSetting("Projectiles", this, true);
    private final BooleanSetting hands = new BooleanSetting("Hands", this, true);
    private final BooleanSetting texture = new BooleanSetting("Texture", this, true);

    // Shader mode
    private final ModeSetting mode = new ModeSetting("Mode", this)
            .add(new SubMode("Outline"))
            .add(new SubMode("Gradient"))
            .add(new SubMode("Rainbow"))
            .setDefault("Outline");

    // Base settings
    private final NumberSetting lineWidth = new NumberSetting("Line Width", this, 1.5f, 0.1f, 10.0f, 0.1f);
    private final NumberSetting quality = new NumberSetting("Quality", this, 10.0f, 2.0f, 32.0f, 1);
    private final NumberSetting opacity = new NumberSetting("Opacity", this, 0.35f, 0.0f, 1.0f, 2);
    private final NumberSetting renderDistance = new NumberSetting("Render Distance", this, 50.0f, 10.0f, 200.0f, 0);

    private final BooleanSetting outline = new BooleanSetting("Outline", this, true);
    private final BooleanSetting glow = new BooleanSetting("Glow", this, false);
    private final NumberSetting glowRadius = new NumberSetting("Glow Radius", this, 1.0f, 0.1f, 3.0f, 1);

    // Gradient mode settings
    private final NumberSetting gradientFactor = new NumberSetting("Gradient Factor", this, 8.0f, 0.1f, 10.0f, 0.5f, () -> ! isGradientMode());
    private final NumberSetting gradientSpeed = new NumberSetting("Gradient Speed", this, 0.3f, 0.01f, 1f, 2, () -> !isGradientMode());

    // Rainbow mode settings
    private final NumberSetting rainbowSpeed = new NumberSetting("Rainbow Speed", this, 0.005f, 0.001f, 0.02f, 0.001f, () -> !isRainbowMode());

    // Color settings for entities
    private final ColorSetting playerColor = new ColorSetting("Player Color", this, new Color(200, 60, 60), () -> !players.getValue() || isRainbowMode());
    private final ColorSetting monsterColor = new ColorSetting("Monster Color", this, new Color(200, 60, 60), () -> !monsters.getValue() || isRainbowMode());
    private final ColorSetting animalColor = new ColorSetting("Animal Color", this, new Color(0, 200, 0), () -> !animals.getValue() || isRainbowMode());
    private final ColorSetting crystalColor = new ColorSetting("Crystal Color", this, new Color(200, 100, 200), () -> !crystals.getValue() || isRainbowMode());
    private final ColorSetting itemColor = new ColorSetting("Item Color", this, new Color(200, 100, 0), () -> !items.getValue() || isRainbowMode());
    private final ColorSetting projectileColor = new ColorSetting("Projectile Color", this, new Color(200, 100, 200), () -> !projectiles.getValue() || isRainbowMode());
    private final ColorSetting handsColor = new ColorSetting("Hands Color", this, new Color(0, 100, 255), () -> !hands.getValue() || isRainbowMode());

    private float shaderTime = 0.0f;
    private boolean ignoreEntityRender = false;

    @Subscribe
    public void onRenderShader(RenderShaderEvent event) {
        if (mc.player == null || isOffMode()) {
            return;
        }

        float lineThickness = Math.max(outline.getValue() ? 0.3f : 1.0f, lineWidth.getValue().floatValue());
        String currentMode = getModeName();

        switch (currentMode) {
            case "Outline" -> renderWithShader(event, ShaderType.DEFAULT, lineThickness);
            case "Gradient" -> renderWithShader(event, ShaderType.GRADIENT, lineThickness);
            case "Rainbow" -> renderWithShader(event, ShaderType.RAINBOW, lineThickness);
        }
    }

    @Subscribe
    public void renderHand(RenderHandEvent event) {
        if (mc.player == null || ! hands.getValue() || texture.getValue() || isOffMode()) {
            return;
        }

        float lineThickness = Math.max(outline.getValue() ? 0.3f : 1.0f, lineWidth.getValue().floatValue());
        String currentMode = getModeName();

        ShaderManager shaderManager = Leapfrog. SHADER;
        if (shaderManager == null) {
            return;
        }

        switch (currentMode) {
            case "Outline" -> applyHandShader(shaderManager, ShaderType.DEFAULT, lineThickness, event);
            case "Gradient" -> applyHandShader(shaderManager, ShaderType.GRADIENT, lineThickness, event);
            case "Rainbow" -> applyHandShader(shaderManager, ShaderType.RAINBOW, lineThickness, event);
        }
    }

    private void renderWithShader(RenderShaderEvent event, ShaderType shaderType, float lineThickness) {
        ShaderManager shaderManager = Leapfrog.SHADER;
        if (shaderManager == null) {
            return;
        }

        ManagedShaderEffect shaderEffect = getShaderEffect(shaderManager, shaderType);
        if (shaderEffect == null) {
            return;
        }

        shaderManager.applyShader(shaderEffect,
                () -> setupShader(shaderEffect, shaderType, lineThickness),
                () -> renderEntities(event. getTickDelta(), event.getMatrices(), shaderManager)
        );

        updateShaderTime(shaderType);
    }

    private void setupShader(ManagedShaderEffect shaderEffect, ShaderType shaderType, float lineThickness) {
        switch (shaderType) {
            case DEFAULT:
                // Required uniforms for outline shader
                shaderEffect.setUniformValue("sobel", 1);
                shaderEffect.setUniformValue("texelSize", 1.0f / mc.getWindow().getScaledWidth(), 1.0f / mc. getWindow().getScaledHeight());
                shaderEffect.setUniformValue("color", 1.0f, 1.0f, 1.0f, ((Number) opacity.getValue()).floatValue());
                shaderEffect.setUniformValue("samples", ((Number) quality.getValue()).intValue());
                shaderEffect. setUniformValue("steps", 4);
                shaderEffect. setUniformValue("dots", 0);
                shaderEffect.setUniformValue("dotRadius", 2);
                shaderEffect.setUniformValue("fastOutline", 1);

                if (outline.getValue()) {
                    shaderEffect.setUniformValue("radius", lineThickness);
                } else {
                    shaderEffect.setUniformValue("radius", 0.0f);
                }

                shaderEffect.setUniformValue("glow", glow.getValue() ? 1 : 0);
                shaderEffect.setUniformValue("glowRadius", ((Number) glowRadius.getValue()).floatValue());
                break;

            case GRADIENT:
                // Gradient shader uniforms
                shaderEffect.setUniformValue("alpha0", -1.0f);
                shaderEffect.setUniformValue("alpha1", ((Number) opacity.getValue()).floatValue());
                shaderEffect.setUniformValue("alpha2", ((Number) opacity.getValue()).floatValue());
                shaderEffect.setUniformValue("lineWidth", (int) lineThickness);
                shaderEffect. setUniformValue("quality", ((Number) quality.getValue()).intValue());
                shaderEffect.setUniformValue("oct", 4);
                shaderEffect.setUniformValue("factor", ((Number) gradientFactor.getValue()).floatValue());
                shaderEffect.setUniformValue("moreGradient", 8.0f);
                shaderEffect.setUniformValue("resolution", (float) mc.getWindow().getScaledWidth(), (float) mc.getWindow().getScaledHeight());
                shaderEffect. setUniformValue("time", shaderTime);
                break;

            case RAINBOW:
                // Rainbow shader uniforms
                shaderEffect.setUniformValue("resolution", (float) mc.getWindow().getScaledWidth(), (float) mc.getWindow().getScaledHeight());
                shaderEffect.setUniformValue("texelSize", 1.0f / mc.getWindow().getScaledWidth(), 1.0f / mc.getWindow().getScaledHeight());
                shaderEffect.setUniformValue("color", 1.0f, 1.0f, 1.0f, ((Number) opacity.getValue()).floatValue());
                shaderEffect.setUniformValue("samples", ((Number) quality.getValue()).intValue());
                shaderEffect.setUniformValue("steps", 4);
                shaderEffect.setUniformValue("time", shaderTime);
                shaderEffect.setUniformValue("fastOutline", 1);

                if (outline.getValue()) {
                    shaderEffect.setUniformValue("radius", lineThickness);
                } else {
                    shaderEffect.setUniformValue("radius", 0.0f);
                }

                shaderEffect.setUniformValue("glow", glow.getValue() ? 1 : 0);
                shaderEffect.setUniformValue("glowRadius", ((Number) glowRadius.getValue()).floatValue());
                break;
        }

        shaderEffect.render(mc.getRenderTickCounter().getTickDelta(true));
    }

    private void applyHandShader(ShaderManager shaderManager, ShaderType shaderType, float lineThickness, RenderHandEvent event) {
        ManagedShaderEffect shaderEffect = getShaderEffect(shaderManager, shaderType);
        if (shaderEffect == null) {
            return;
        }

        shaderManager.applyShader(shaderEffect, () -> {
            Color handColor = handsColor.getValue();

            // Common uniforms for DEFAULT/outline shader
            if (shaderType == ShaderType.DEFAULT) {
                shaderEffect. setUniformValue("sobel", 0);
                shaderEffect.setUniformValue("texelSize", 1.0f / mc.getWindow().getScaledWidth(), 1.0f / mc.getWindow().getScaledHeight());
                shaderEffect.setUniformValue("color",
                        handColor.getRed() / 255.0f,
                        handColor.getGreen() / 255.0f,
                        handColor. getBlue() / 255.0f,
                        ((Number) opacity.getValue()).floatValue()
                );
                shaderEffect.setUniformValue("samples", ((Number) quality.getValue()).intValue());
                shaderEffect.setUniformValue("steps", 4);
                shaderEffect.setUniformValue("dots", 0);
                shaderEffect.setUniformValue("dotRadius", 2);
                shaderEffect.setUniformValue("fastOutline", 1);

                if (outline.getValue()) {
                    shaderEffect.setUniformValue("radius", lineThickness);
                } else {
                    shaderEffect.setUniformValue("radius", 0.0f);
                }

                shaderEffect.setUniformValue("glow", glow.getValue() ? 1 : 0);
                shaderEffect.setUniformValue("glowRadius", ((Number) glowRadius.getValue()).floatValue());
            }

            switch (shaderType) {
                case GRADIENT:
                    shaderEffect.setUniformValue("alpha0", -1.0f);
                    shaderEffect. setUniformValue("alpha1", ((Number) opacity.getValue()).floatValue());
                    shaderEffect.setUniformValue("alpha2", ((Number) opacity.getValue()).floatValue());
                    shaderEffect.setUniformValue("lineWidth", (int) lineThickness);
                    shaderEffect.setUniformValue("quality", ((Number) quality.getValue()).intValue());
                    shaderEffect.setUniformValue("oct", 4);
                    shaderEffect.setUniformValue("factor", ((Number) gradientFactor.getValue()).floatValue());
                    shaderEffect.setUniformValue("moreGradient", 8.0f);
                    shaderEffect.setUniformValue("resolution", (float) mc.getWindow().getScaledWidth(), (float) mc.getWindow().getScaledHeight());
                    shaderEffect.setUniformValue("time", shaderTime);
                    break;
                case RAINBOW:
                    // Rainbow hand shader uniforms
                    shaderEffect.setUniformValue("resolution", (float) mc.getWindow().getScaledWidth(), (float) mc.getWindow().getScaledHeight());
                    shaderEffect.setUniformValue("texelSize", 1.0f / mc.getWindow().getScaledWidth(), 1.0f / mc.getWindow().getScaledHeight());
                    shaderEffect.setUniformValue("color", 1.0f, 1.0f, 1.0f, ((Number) opacity.getValue()).floatValue());
                    shaderEffect.setUniformValue("samples", ((Number) quality.getValue()).intValue());
                    shaderEffect.setUniformValue("steps", 4);
                    shaderEffect.setUniformValue("time", shaderTime);
                    shaderEffect.setUniformValue("fastOutline", 1);

                    if (outline.getValue()) {
                        shaderEffect.setUniformValue("radius", lineThickness);
                    } else {
                        shaderEffect.setUniformValue("radius", 0.0f);
                    }

                    shaderEffect.setUniformValue("glow", glow.getValue() ? 1 : 0);
                    shaderEffect.setUniformValue("glowRadius", ((Number) glowRadius.getValue()).floatValue());
                    break;
            }

            // DO NOT CALL shaderEffect.render() here!
        }, () -> {
            ignoreEntityRender = true;
            // Hand rendering happens here
            ignoreEntityRender = false;
        });
    }

    private void renderEntities(float tickDelta, MatrixStack matrixStack, ShaderManager shaderManager) {
        matrixStack.push();
        ignoreEntityRender = true;

        double renderDistanceSq = ((Number) renderDistance.getValue()).doubleValue();
        renderDistanceSq *= renderDistanceSq;
        Vec3d playerPos = mc.player.getPos();
        Vec3d camera = mc.gameRenderer.getCamera().getPos();

        for (Entity entity : mc.world.getEntities()) {
            if (entity == mc.player) {
                continue;
            }

            if (! shouldRenderEntity(entity)) {
                continue;
            }

            if(! ((IMixinWorldRenderer) mc.worldRenderer).getFrustum().isVisible(entity. getBoundingBox())) {
                continue;
            }

            double distSq = playerPos.squaredDistanceTo(entity.getPos());
            if (distSq > renderDistanceSq) {
                continue;
            }

            try {
                Color color = getEntityColor(entity);
                if (color == null) {
                    continue;
                }

                double d = MathHelper.lerp(tickDelta, entity.lastRenderX, entity.getX());
                double e = MathHelper.lerp(tickDelta, entity.lastRenderY, entity.getY());
                double f = MathHelper.lerp(tickDelta, entity.lastRenderZ, entity.getZ());
                float yaw = MathHelper.lerp(tickDelta, entity.prevYaw, entity.getYaw());

                EntityRenderer<Entity> entityRenderer = (EntityRenderer<Entity>) mc.getEntityRenderDispatcher().getRenderer(entity);

                VertexConsumerProvider vertexConsumerProvider = shaderManager.createVertexConsumers(
                        mc.getBufferBuilders().getEntityVertexConsumers(),
                        color
                );

                int light = mc.getEntityRenderDispatcher().getLight(entity, tickDelta);
                Vec3d renderOffset = entityRenderer.getPositionOffset(entity, tickDelta);

                double x = (d - camera.x) + renderOffset.x;
                double y = (e - camera.y) + renderOffset.y;
                double z = (f - camera.z) + renderOffset.z;

                matrixStack.push(); // Only push for THIS entity
                matrixStack.translate(x, y, z);
                entityRenderer.render(entity, yaw, tickDelta, matrixStack, vertexConsumerProvider, light);
                matrixStack. pop(); // Pop immediately

            } catch (Exception e) {
                // Silent fail
            }
        }

        // Fake player entity code...
        // This forces the system to make a final render call that fixes it
        VertexConsumerProvider vertexConsumerProvider = shaderManager.createVertexConsumers(
                mc.getBufferBuilders().getEntityVertexConsumers(),
                new Color(0, 100, 255)
        );
        OtherClientPlayerEntity fakePlayerEntity = new OtherClientPlayerEntity(
                mc.world,
                new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "dummy")
        );
        fakePlayerEntity.setPosition(0.0, -100000000.0, 0.0);
        fakePlayerEntity.setId(Integer.MAX_VALUE);
        EntityRenderer<Entity> entityRenderer = (EntityRenderer<Entity>) mc.getEntityRenderDispatcher().getRenderer(fakePlayerEntity);
        matrixStack.push();
        matrixStack.translate(0.0, -100000000.0, 0.0);
        entityRenderer. render(fakePlayerEntity, fakePlayerEntity.getYaw(), tickDelta, matrixStack, vertexConsumerProvider, 0);
        matrixStack.pop();

        ignoreEntityRender = false;
        matrixStack.pop();
    }

    private boolean shouldRenderEntity(Entity entity) {

        if (entity instanceof PlayerEntity) {
            return players.getValue();
        }
        if (entity instanceof EndCrystalEntity) {
            return crystals.getValue();
        }
        if (entity instanceof ItemEntity) {
            return items. getValue();
        }
        if (entity instanceof ExperienceBottleEntity || entity instanceof EnderPearlEntity) {
            return projectiles.getValue();
        }
        if (EntityUtil.isMonster(entity)) {
            return monsters.getValue();
        }
        if (EntityUtil.isPassive(entity)) {
            return animals.getValue();
        }

        return false;
    }

    private Color getEntityColor(Entity entity) {
        if (entity instanceof PlayerEntity) {
            return playerColor.getValue();
        }
        if (entity instanceof EndCrystalEntity) {
            return crystalColor.getValue();
        }
        if (entity instanceof ItemEntity) {
            return itemColor.getValue();
        }
        if (entity instanceof ExperienceBottleEntity || entity instanceof EnderPearlEntity) {
            return projectileColor.getValue();
        }
        if (EntityUtil.isMonster(entity)) {
            return monsterColor.getValue();
        }
        if (EntityUtil.isPassive(entity)) {
            return animalColor.getValue();
        }

        return null;
    }

    private ManagedShaderEffect getShaderEffect(ShaderManager shaderManager, ShaderType shaderType) {
        return switch (shaderType) {
            case DEFAULT -> shaderManager.getFilledShaderEffect();
            case GRADIENT -> shaderManager.getGradientShaderEffect();
            case RAINBOW -> shaderManager.getRainbowShaderEffect();
        };
    }

    private void updateShaderTime(ShaderType shaderType) {
        switch (shaderType) {
            case GRADIENT:
                shaderTime += ((Number) gradientSpeed.getValue()).floatValue();
                break;
            case RAINBOW:
                shaderTime += ((Number) rainbowSpeed.getValue()).floatValue();
                break;
        }
    }

    @Subscribe
    public void onPlayerTick(PlayerTickEvent event) {
        ShaderManager shaderManager = Leapfrog.SHADER;
        if (shaderManager != null) {
            shaderManager.reloadShaders();
        }
    }

    @Subscribe
    public void onPlayerRender(RenderEntityEvent event) {
        if (mc.player == null || isOffMode()) {
            return;
        }

        if (! ignoreEntityRender && ! texture.getValue() && shouldRenderEntity(event.getEntity()) &&
                mc.player.squaredDistanceTo(event.getEntity()) <= renderDistance.getValue().floatValue() * renderDistance.getValue().floatValue()) {
            event.cancel();
        }
    }

    @Subscribe
    public void onCrystalRender(RenderCrystalEvent event) {
        if (mc.player == null || isOffMode()) {
            return;
        }

        if (!ignoreEntityRender && !texture.getValue() && crystals.getValue() &&
                mc.player.squaredDistanceTo(event.getEndCrystalEntity()) <= renderDistance.getValue().floatValue() * renderDistance.getValue().floatValue()) {
            event.cancel();
        }
    }

    @Subscribe
    public void onNameTagRender(RenderNametagEvent event) {
        if (mc.player == null || isOffMode()) {
            return;
        }

        if (ignoreEntityRender) {
            event.cancel();
        }
    }


    // Helper methods
    private String getModeName() {
        if (mode.getValue() != null) {
            return mode. getValue().getName();
        }
        return "Outline";
    }

    private boolean isOffMode() {
        return getModeName().equals("Off");
    }

    private boolean isGradientMode() {
        return getModeName().equals("Gradient");
    }

    private boolean isRainbowMode() {
        return getModeName().equals("Rainbow");
    }

    public boolean isIgnoringEntityRender() {
        return ignoreEntityRender;
    }

    private enum ShaderType {
        DEFAULT,
        GRADIENT,
        RAINBOW
    }
}