package dev.px.leapfrog.UI.Hud.Impl;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Setting.Impl.*;
import dev.px.leapfrog.UI.Hud.API.Anchor;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.RenderUtil;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

import java.awt.Color;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

@Element.ElementInterface(name = "Target HUD", description = "Displays information about your current target", x = 400, y = 200, anchor = Anchor.CENTER)
public class TargetHudElement extends Element {

    // Settings
    private final ModeSetting displayMode = new ModeSetting("Display Mode", this)
            .add(new SubMode("Modern"))
            .add(new SubMode("Compact"))
            .setDefault("Modern");

    private final BooleanSetting showArmor = new BooleanSetting("Show Armor", this, true);
    private final BooleanSetting showHeldItems = new BooleanSetting("Show Held Items", this, true);
    private final BooleanSetting showDistance = new BooleanSetting("Show Distance", this, true);
    private final BooleanSetting showHealthValue = new BooleanSetting("Show Health Value", this, true);
    private final NumberSetting animationSpeed = new NumberSetting("Animation Speed", this, 300, 100, 1000, 0);
    private final NumberSetting backgroundOpacity = new NumberSetting("Background Opacity", this, 180, 0, 255, 1);
    private final NumberSetting cornerRadius = new NumberSetting("Corner Radius", this, 6, 0, 10, 0.5f);
    private final NumberSetting healthBarRadius = new NumberSetting("Health Bar Radius", this, 2, 0, 10, 0.5f);
    private final BooleanSetting useClientColors = new BooleanSetting("Use Client Colors", this, true);
    private final ColorSetting startColor = new ColorSetting("Start Color", this, new Color(255, 60, 60),
            () -> !useClientColors.getValue());
    private final ColorSetting endColor = new ColorSetting("End Color", this, new Color(60, 255, 60),
            () -> !useClientColors.getValue());
    private final ColorSetting textColor = new ColorSetting("Text Color", this, Color.WHITE);
    private final BooleanSetting pulseOnDamage = new BooleanSetting("Pulse on Damage", this, true);

    // Target tracking
    private LivingEntity currentTarget = null;
    private LivingEntity lastTarget = null;
    private final Animation targetAnimation = new Animation(() -> animationSpeed.getValue().floatValue(), false, Easing.BOUNCE_OUT);
    private final Animation targetExitAnimation = new Animation(() -> animationSpeed.getValue().floatValue(), false, Easing.CUBIC_IN);
    private final Animation healthAnimation = new Animation(() -> 200f, true, Easing.CUBIC_OUT);
    private float lastHealth = 0;
    private float animatedHealth = 0;
    private float damageFlash = 0;
    private long lastDamageTime = 0;
    private boolean isExiting = false;
    private final DecimalFormat df = new DecimalFormat("0.0");

    // For caching rendering calculations
    private final int modernWidth = 150;
    private final int modernHeight = 50;
    private final int compactWidth = 110;
    private final int compactHeight = 35;

    // For health bar glow effect
    private float glowTimer = 0f;

    public TargetHudElement() {
        super();
        updateSize();
    }

    private void updateSize() {
        if (displayMode.getValue().getName().equals("Modern")) {
            setSize(new Vec2d(modernWidth, modernHeight));
        } else {
            setSize(new Vec2d(compactWidth, compactHeight));
        }
    }

    @Override
    public void render(MatrixStack matrices, double mouseX, double mouseY, float delta) {
        if (mc.player == null) return;

        // Get target from TargetManager
        updateTarget();

        // Update animations
        updateAnimations(delta);
        glowTimer += delta * 0.01f;
        if (glowTimer > 1.0f) glowTimer -= 1.0f;

        // If we don't have a target and there's no active fade-out animation, don't render
        if (currentTarget == null && targetAnimation.getAnimationFactor() <= 0.01 && targetExitAnimation.getAnimationFactor() <= 0.01) return;

        // Update element size based on display mode
        updateSize();

        // Get position and size
        float x = (float) getPosition().x;
        float y = (float) getPosition().y;
        float width = (float) getSize().x;
        float height = (float) getSize().y;

        // Apply animation scaling - use either entrance or exit animation
        double animFactor = isExiting ? targetExitAnimation.getAnimationFactor() : targetAnimation.getAnimationFactor();

        // Apply scale and translation for pop-in/pop-out effect
        matrices.push();

        // Scale from center
        float centerX = x + width / 2;
        float centerY = y + height / 2;

        // Calculate scale factor (0.8 to 1.0)
        float scaleFactor = 0.8f + 0.2f * (float)animFactor;

        // Translate to center, scale, then translate back
        matrices.translate(centerX, centerY, 0);
        matrices.scale(scaleFactor, scaleFactor, 1.0f);
        matrices.translate(-centerX, -centerY, 0);

        // Apply slight bounce effect
        float bounceOffset = isExiting ? 0 : (float)Math.sin(animFactor * Math.PI) * 2f;
        matrices.translate(0, -bounceOffset, 0);

        // Decide which render method to use based on display mode
        if (displayMode.getValue().getName().equals("Modern")) {
            renderModernHUD(matrices, x, y, width, height, (float)animFactor);
        } else {
            renderCompactHUD(matrices, x, y, width, height, (float)animFactor);
        }

        matrices.pop();
    }

    private void renderModernHUD(MatrixStack matrices, float x, float y, float width, float height, float animFactor) {
        LivingEntity target = currentTarget != null ? currentTarget : lastTarget;
        if (target == null) return;

        // Apply animation opacity
        int alpha = (int) (backgroundOpacity.getValue().intValue() * animFactor);
        float alphaF = alpha / 255.0f;

        // Draw background with dark color
        Color bgColor = new Color(20, 20, 20, alpha);
        RenderUtil.drawHUDElement(matrices, x, y, width, height, cornerRadius.getValue().floatValue(), alphaF);

        // If damage flash is active, blend in a red overlay
        if (pulseOnDamage.getValue() && damageFlash > 0.1f) {
            int damageAlpha = (int) (150 * damageFlash * animFactor);
            Color flashColor = new Color(255, 50, 50, damageAlpha);

            RenderUtil.drawRectShader(matrices, x, y, width, height, cornerRadius.getValue().floatValue(), damageFlash * 0.3f,
                    flashColor, flashColor, flashColor, flashColor);
        }

        // Draw player head with actual player texture
        float headSize = 30;
        float headX = x + 7;
        float headY = y + (height - headSize) / 2;

        if (target instanceof PlayerEntity playerEntity) {
            // Draw actual player skin head
            DrawContext context = new DrawContext(mc, mc.getBufferBuilders().getEntityVertexConsumers());

            // Get player skin texture
            Identifier skinTexture = mc.getSkinProvider().getSkinTextures(playerEntity.getGameProfile()).texture();

            // Draw player head background
            RenderUtil.drawRectShader(matrices, headX, headY, headSize, headSize, 4f, alphaF,
                    new Color(40, 40, 40, alpha));

            // Apply opacity for animated fade
            RenderSystem.setShaderColor(1f, 1f, 1f, animFactor);

            // Draw player head face
            RenderSystem.setShaderTexture(0, skinTexture);
            context.drawTexture(skinTexture,
                    (int)headX, (int)headY, // position
                    (int)headSize, (int)headSize, // size
                    8f, 8f, // source position in texture (face region)
                    8, 8, // source size in texture
                    64, 64); // texture dimensions

            // Draw player head overlay (second skin layer)
            context.drawTexture(skinTexture,
                    (int)headX, (int)headY, // position
                    (int)headSize, (int)headSize, // size
                    40f, 8f, // source position in texture (overlay region)
                    8, 8, // source size in texture
                    64, 64); // texture dimensions

            // Reset shader color
            RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        }

        // Draw entity name
        String targetName = target.getName().getString();
        float nameX = headX + headSize + 6;
        float nameY = y + 7;
        int nameColor = textColor.getValue().getRGB();

        HUDFont.drawString(matrices, targetName, nameX, nameY,
                new Color(nameColor).getRGB());

        // Calculate health values
        float health = target.getHealth();
        float maxHealth = target.getMaxHealth();
        float healthPercent = Math.min(1.0f, health / maxHealth);
        float animatedHealthPercent = Math.min(1.0f, animatedHealth / maxHealth);

        // Draw health info text
        float infoY = nameY + HUDFont.getFontHeight(targetName) + 2;

        if (showHealthValue.getValue()) {
            String healthText = df.format(health) + " HP";
            HUDFont.drawString(matrices, healthText, nameX, infoY,
                    new Color(255, 255, 255, (int)(255 * animFactor)).getRGB());
        }

        if (showDistance.getValue()) {
            String distanceText = df.format(mc.player.distanceTo(target)) + "m";
            float textWidth = HUDFont.getStringWidth(distanceText);
            HUDFont.drawString(matrices, distanceText,
                    x + width - textWidth - 7, infoY,
                    new Color(200, 200, 200, (int)(200 * animFactor)).getRGB());
        }

        // Draw health bar at the bottom
        float healthBarX = nameX;
        float healthBarY = y + height - 12;
        float healthBarWidth = width - (headX + headSize + 13);
        float healthBarHeight = 5;
        float healthBarRad = healthBarRadius.getValue().floatValue();

        // Draw health bar background
        Color bgBarColor = new Color(40, 40, 40, alpha);
        RenderUtil.drawRectShader(matrices,
                healthBarX, healthBarY, healthBarWidth, healthBarHeight,
                healthBarRad, alphaF, bgBarColor);

        // Calculate animated health bar width
        float healthBarFilledWidth = healthBarWidth * animatedHealthPercent;

        // Draw health bar filled part with gradient
        if (healthBarFilledWidth > 0) {
            // For very small health, ensure we still show something
            float minWidth = Math.max(healthBarFilledWidth, healthBarHeight);

            // Apply color interpolation based on health percentage
            Color startColor = new Color(255, 60, 60, (int)(255 * animFactor));
            Color endColor = new Color(60, 255, 60, (int)(255 * animFactor));
            Color currentColor = interpolateColor(startColor, endColor, animatedHealthPercent);

            // Draw the filled health bar
            RenderUtil.drawRectShader(matrices,
                    healthBarX, healthBarY, minWidth, healthBarHeight,
                    healthBarRad, alphaF, currentColor);

            // Apply pulsating glow effect
            float glowIntensity = (float)(0.5f + 0.5f * Math.sin(glowTimer * Math.PI * 2));
            float glow = 0.1f + glowIntensity * 0.1f;

            RenderUtil.drawOutlinedHUDElement(matrices,
                    healthBarX, healthBarY, minWidth, healthBarHeight,
                    healthBarRad, glow, alphaF, 1.0f,
                    currentColor, currentColor, currentColor, currentColor);
        }

        // Draw armor and held items
        if (showArmor.getValue() || showHeldItems.getValue()) {
            DrawContext context = new DrawContext(mc, mc.getBufferBuilders().getEntityVertexConsumers());
            float itemSize = 16;
            float itemSpacing = 2;
            float itemsY = healthBarY - itemSize - 2;
            float itemsStartX = healthBarX;

            List<ItemStack> itemsToRender = new ArrayList<>();

            if (showHeldItems.getValue()) {
                if (!target.getMainHandStack().isEmpty()) {
                    itemsToRender.add(target.getMainHandStack());
                }
                if (!target.getOffHandStack().isEmpty()) {
                    itemsToRender.add(target.getOffHandStack());
                }
            }

            if (showArmor.getValue() && target instanceof PlayerEntity player) {
                for (int i = 3; i >= 0; i--) {
                    ItemStack armorStack = player.getInventory().getArmorStack(i);
                    if (!armorStack.isEmpty()) {
                        itemsToRender.add(armorStack);
                    }
                }
            }

            // Draw items
            float itemX = itemsStartX;
            for (ItemStack stack : itemsToRender) {
                if (itemX + itemSize > x + width - 7) break; // Prevent overflow

                RenderSystem.enableDepthTest();
                matrices.push();
                matrices.translate(itemX, itemsY, 100);
                matrices.scale(1.0f, 1.0f, 1.0f);
                RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, animFactor);
                context.drawItem(stack, 0, 0);
                matrices.pop();
                RenderSystem.disableDepthTest();

                // Draw durability bar if item has durability
                if (stack.isDamageable() && stack.getDamage() > 0) {
                    float durabilityPct = 1.0f - ((float)stack.getDamage() / (float)stack.getMaxDamage());
                    int durabilityColor = interpolateColor(
                            new Color(255, 0, 0, 150),
                            new Color(0, 255, 0, 150),
                            durabilityPct
                    ).getRGB();

                    RenderUtil.drawRect(matrices,
                            itemX, itemsY + itemSize - 1,
                            itemX + itemSize * durabilityPct, itemsY + itemSize,
                            durabilityColor);
                }

                itemX += itemSize + itemSpacing;
            }
        }
    }

    private void renderCompactHUD(MatrixStack matrices, float x, float y, float width, float height, float animFactor) {
        LivingEntity target = currentTarget != null ? currentTarget : lastTarget;
        if (target == null) return;

        // Apply animation opacity
        int alpha = (int) (backgroundOpacity.getValue().intValue() * animFactor);
        float alphaF = alpha / 255.0f;

        // Draw background with HUD shader
        RenderUtil.drawHUDElement(matrices, x, y, width, height, cornerRadius.getValue().floatValue(), alphaF);

        // If damage flash is active, blend in a red overlay
        if (pulseOnDamage.getValue() && damageFlash > 0.1f) {
            int damageAlpha = (int) (150 * damageFlash * animFactor);
            Color flashColor = new Color(255, 50, 50, damageAlpha);

            RenderUtil.drawRectShader(matrices, x, y, width, height, cornerRadius.getValue().floatValue(), damageFlash * 0.3f,
                    flashColor, flashColor, flashColor, flashColor);
        }

        // Draw player name
        String targetName = target.getName().getString();
        float nameX = x + 6;
        float nameY = y + 4;
        int nameColor = useClientColors.getValue() ?
                Leapfrog.COLOR.getClientColor().getMainColor().getRGB() : textColor.getValue().getRGB();

        HUDFont.drawString(matrices, targetName, nameX, nameY, nameColor);

        // Calculate health values
        float health = target.getHealth();
        float maxHealth = target.getMaxHealth();
        float healthPercent = Math.min(1.0f, health / maxHealth);
        float animatedHealthPercent = Math.min(1.0f, animatedHealth / maxHealth);

        // Draw health bar with rounded corners
        float barX = nameX;
        float barY = nameY + HUDFont.getFontHeight(targetName) + 2;
        float barWidth = width - 12;
        float barHeight = 4;
        float barRadius = healthBarRadius.getValue().floatValue();

        // Draw health bar background
        Color bgBarColor = new Color(40, 40, 40, alpha);
        RenderUtil.drawRectShader(matrices,
                barX, barY, barWidth, barHeight,
                barRadius, alphaF, bgBarColor, bgBarColor, bgBarColor, bgBarColor);

        // Calculate animated health bar width
        float filledWidth = barWidth * animatedHealthPercent;

        // Apply color interpolation based on health percentage
        Color currentStartColor, currentEndColor;

        if (useClientColors.getValue()) {
            Color clientColor = Leapfrog.COLOR.getClientColor().getMainColor();
            currentStartColor = new Color(clientColor.getRed(), clientColor.getGreen(), clientColor.getBlue(), (int)(255 * animFactor));
            currentEndColor = new Color(
                    Math.min(255, (int)(clientColor.getRed() * 1.2f)),
                    Math.min(255, (int)(clientColor.getGreen() * 1.2f)),
                    Math.min(255, (int)(clientColor.getBlue() * 1.2f)),
                    (int)(255 * animFactor)
            );
        } else {
            currentStartColor = interpolateColor(
                    new Color(255, 60, 60, (int)(255 * animFactor)),
                    new Color(60, 255, 60, (int)(255 * animFactor)),
                    animatedHealthPercent);
            currentEndColor = interpolateColor(
                    new Color(255, 100, 100, (int)(255 * animFactor)),
                    new Color(100, 255, 100, (int)(255 * animFactor)),
                    animatedHealthPercent);
        }

        // Ensure a minimum width when health is low but not zero
        if (animatedHealthPercent > 0 && filledWidth < 3) {
            filledWidth = 3;
        }

        if (filledWidth > 0) {
            // Draw the filled health bar with gradient
            RenderUtil.drawRectShader(matrices,
                    barX, barY, filledWidth, barHeight,
                    barRadius, alphaF,
                    currentStartColor, currentEndColor, currentEndColor, currentStartColor);

            // Apply pulsating glow effect as outline
            float glowIntensity = (float) (0.5f + 0.5f * Math.sin(glowTimer * Math.PI * 2));
            float glow = 0.1f + glowIntensity * 0.1f;

            RenderUtil.drawOutlinedHUDElement(matrices,
                    barX, barY, filledWidth, barHeight,
                    barRadius, glow, alphaF, 1f,
                    currentStartColor, currentEndColor, currentEndColor, currentStartColor);
        }

        // Draw health text and distance (if enabled)
        float infoY = barY + barHeight + 3;

        if (showHealthValue.getValue()) {
            String healthText = df.format(health) + " HP";

            if (showDistance.getValue()) {
                String distanceText = df.format(mc.player.distanceTo(target)) + "m";
                HUDFont.drawString(matrices, distanceText, barX, infoY,
                        new Color(200, 200, 200, (int)(200 * animFactor)).getRGB());
                HUDFont.drawString(matrices, healthText, barX + barWidth - HUDFont.getStringWidth(healthText),
                        infoY, new Color(255, 255, 255, (int)(255 * animFactor)).getRGB());
            } else {
                // Center health text if distance is not shown
                HUDFont.drawString(matrices, healthText, barX + (barWidth - HUDFont.getStringWidth(healthText)) / 2,
                        infoY, new Color(255, 255, 255, (int)(255 * animFactor)).getRGB());
            }
        } else if (showDistance.getValue()) {
            String distanceText = df.format(mc.player.distanceTo(target)) + "m";
            HUDFont.drawString(matrices, distanceText, barX + (barWidth - HUDFont.getStringWidth(distanceText)) / 2,
                    infoY, new Color(200, 200, 200, (int)(200 * animFactor)).getRGB());
        }

        // Show held item in compact mode (main hand only)
        if (showHeldItems.getValue() && !target.getMainHandStack().isEmpty()) {
            float itemX = barX + barWidth - 10;
            float itemY = nameY - 1;

            DrawContext context = new DrawContext(mc, mc.getBufferBuilders().getEntityVertexConsumers());
            // Apply opacity
            RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, animFactor);

            // Draw item at half size
            matrices.push();
            matrices.translate(itemX, itemY, 0);
            matrices.scale(0.5f, 0.5f, 0.5f);
            context.drawItem(target.getMainHandStack(), 0, 0);
            matrices.pop();

            RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
        }
    }

    private void updateTarget() {
        lastTarget = currentTarget;
        currentTarget = Leapfrog.TARGET.getCurrentTarget();

        if (currentTarget != lastTarget) {
            if (currentTarget == null) {
                // Target lost, start fade out animation
                targetAnimation.setState(false);
                targetExitAnimation.setState(true);
                isExiting = true;
            } else {
                // New target, start fade in animation
                targetAnimation.setState(true);
                targetExitAnimation.setState(false);
                isExiting = false;
                // Initialize health tracking
                lastHealth = currentTarget.getHealth();
                animatedHealth = lastHealth;
                healthAnimation.setState(true);
            }
        }

        // Check for health changes
        if (currentTarget != null) {
            float currentHealth = currentTarget.getHealth();

            if (currentHealth < lastHealth) {
                // Target took damage
                damageFlash = 1.0f;
                lastDamageTime = System.currentTimeMillis();
                healthAnimation.setState(true);
            } else if (currentHealth > lastHealth) {
                // Target healed
                healthAnimation.setState(true);
            }

            // Update health animation target
            if (Math.abs(currentHealth - animatedHealth) > 0.1f) {
                healthAnimation.setState(true);
            }

            lastHealth = currentHealth;
        }
    }

    private void updateAnimations(float delta) {
        // Update damage flash animation
        if (damageFlash > 0) {
            damageFlash = Math.max(0, damageFlash - delta * 0.05f); // Fade out over 20 frames
        }

        // Update health animation
        if (currentTarget != null) {
            // Smoothly animate to current health
            float targetHealth = currentTarget.getHealth();
            float diff = targetHealth - animatedHealth;

            // Only animate if there's a significant difference
            if (Math.abs(diff) > 0.1f) {
                // Speed depends on whether health is increasing or decreasing
                float speed = diff > 0 ? 0.05f : 0.1f; // Faster animation when losing health
                animatedHealth += diff * Math.min(1.0f, delta * speed);

                // Prevent overshooting
                if ((diff > 0 && animatedHealth > targetHealth) ||
                        (diff < 0 && animatedHealth < targetHealth)) {
                    animatedHealth = targetHealth;
                }
            }
        }
    }

    /**
     * Interpolate between two colors based on a factor (0.0 to 1.0)
     */
    private Color interpolateColor(Color color1, Color color2, float factor) {
        factor = MathHelper.clamp(factor, 0.0f, 1.0f);
        float invFactor = 1.0f - factor;

        int r = (int)(color1.getRed() * invFactor + color2.getRed() * factor);
        int g = (int)(color1.getGreen() * invFactor + color2.getGreen() * factor);
        int b = (int)(color1.getBlue() * invFactor + color2.getBlue() * factor);
        int a = (int)(color1.getAlpha() * invFactor + color2.getAlpha() * factor);

        return new Color(r, g, b, a);
    }
}