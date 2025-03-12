package dev.px.leapfrog.UI.Hud.Impl.TargetHUD;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ColorSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.UI.Hud.Impl.TargetHudElement;
import dev.px.leapfrog.Util.Render.Color.ColorUtil;
import dev.px.leapfrog.Util.Render.Font.FontUtil;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.joml.Matrix4f;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Orbit Target HUD - A vibrant, modern HUD with circular elements and colorful accents
 */
public class OrbitTargetHUDElement extends BaseTargetHUD {

    private static final float WIDTH = 180;
    private static final float HEIGHT = 65;
    private static final float BACKGROUND_OPACITY = 230;
    private static final float CORNER_RADIUS = 6;
    private static final float ORBIT_RADIUS = 22;

    private final ColorSetting primaryColor = new ColorSetting("Primary Color", this, new Color(65, 165, 245));
    private final ColorSetting secondaryColor = new ColorSetting("Secondary Color", this, new Color(245, 65, 155));
    private final BooleanSetting showArmor = new BooleanSetting("Show Armor", this, true);
    private final BooleanSetting showPing = new BooleanSetting("Show Ping", this, true);
    private final NumberSetting orbitSpeed = new NumberSetting("Orbit Speed", this, 1.0f, 0.2f, 3.0f, 0.1f);
    private final BooleanSetting showDecoration = new BooleanSetting("Decorative Elements", this, true);

    private float orbitAngle = 0;

    public OrbitTargetHUDElement(String name, TargetHudElement parent) {
        super(name, parent);
        HUDFont = FontUtil.regular16;
    }

    @Override
    public void render(MatrixStack matrices, float x, float y, float width, float height,
                       float animFactor, LivingEntity target,
                       float animatedHealth, float damageFlash, float glowTimer) {
        if (target == null) return;

        int alpha = (int) (BACKGROUND_OPACITY * animFactor);
        alpha = MathHelper.clamp(alpha, 0, 255);

        Color primaryCol = primaryColor.getValue();
        Color secondaryCol = secondaryColor.getValue();

        Color bgColor = new Color(20, 20, 25, alpha);
        RenderUtil.drawRectShader(matrices, x, y, width, height, CORNER_RADIUS, bgColor.getAlpha() / 255.0f, bgColor);

        if (showDecoration.getValue()) {
            renderDecorations(matrices, x, y, width, height, animFactor, glowTimer);
        }

        if (target instanceof PlayerEntity playerEntity) {
            DrawContext context = new DrawContext(mc, mc.getBufferBuilders().getEntityVertexConsumers());

            float health = target.getHealth();
            float maxHealth = target.getMaxHealth();
            float healthPercent = MathHelper.clamp(animatedHealth / maxHealth, 0, 1);

            float circleX = x + ORBIT_RADIUS + 8;
            float circleY = y + height / 2;

            renderHeadWithOrbit(matrices, context, playerEntity, circleX, circleY, healthPercent, animFactor, glowTimer);

            float infoStartX = circleX + ORBIT_RADIUS + 10;
            float infoY = y + 8;
            float infoWidth = width - (infoStartX - x) - 8;

            String playerName = playerEntity.getName().getString();
            float animGradient = (float)Math.sin(glowTimer * Math.PI) * 0.3f + 0.5f;
            Color nameColor = ColorUtil.interpolateColorC(
                    Color.WHITE,
                    ColorUtil.interpolateColorC(primaryCol, secondaryCol, animGradient),
                    0.3f
            );
            FontUtil.regular_bold18.drawString(matrices, playerName, infoStartX, infoY, nameColor.getRGB());

            if (showPing.getValue() && mc.getNetworkHandler() != null) {
                PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(playerEntity.getUuid());
                if (entry != null) {
                    int ping = entry.getLatency();
                    String pingText = ping + "ms";
                    float pingWidth = FontUtil.regular16.getStringWidth(pingText);

                    Color pingColor = getPingColor(ping, animFactor);
                    float pingX = x + width - pingWidth - 8;

                    FontUtil.regular16.drawString(matrices, pingText, pingX, infoY + 2, pingColor.getRGB());
                }
            }

            float healthBarY = infoY + FontUtil.regular_bold18.getFontHeight(playerName) + 3;
            float barHeight = 5;
            float barWidth = infoWidth * 0.85f; // Shorter health bar

            renderHealthBar(matrices, infoStartX, healthBarY, barWidth, barHeight, healthPercent, damageFlash, primaryCol, secondaryCol, animFactor, glowTimer);

            float healthTextY = healthBarY + barHeight + 2;
            String healthText = getParent().getDecimalFormat().format(health) + " HP";
            Color healthTextColor = getHealthColor(healthPercent, animFactor);
            FontUtil.regular16.drawString(matrices, healthText, infoStartX, healthTextY, healthTextColor.getRGB());

            float distance = mc.player.distanceTo(target);
            String distanceText = getParent().getDecimalFormat().format(distance) + "m";
            float distanceX = infoStartX + 70;
            FontUtil.regular16.drawString(matrices, distanceText, distanceX, healthTextY,
                    new Color(200, 200, 200, (int)(255 * animFactor)).getRGB());

            if (showArmor.getValue()) {
                renderArmorItems(matrices, context, playerEntity, x, y, width, height, animFactor, healthTextY);
            }

            if (getParent().getPulseOnDamage().getValue() && damageFlash > 0.1f) {
                int damageAlpha = (int)(100 * damageFlash * animFactor);
                damageAlpha = MathHelper.clamp(damageAlpha, 0, 255);
                Color flashColor = new Color(255, 60, 60, damageAlpha);

                RenderUtil.drawRectShader(matrices, x, y, width, height, CORNER_RADIUS,
                        damageFlash * 0.3f, flashColor, flashColor, flashColor, flashColor);
            }

            orbitAngle += 0.01f * orbitSpeed.getValue().floatValue();
            if (orbitAngle > 1.0f) orbitAngle -= 1.0f;
        }
    }

    private void renderDecorations(MatrixStack matrices, float x, float y, float width, float height,
                                   float animFactor, float glowTimer) {
        Color primaryCol = primaryColor.getValue();
        Color secondaryCol = secondaryColor.getValue();

        // Bottom accent line
        float accentAlpha = 0.8f;
        Color accentColor = ColorUtil.adjustColorAlpha(primaryCol, (int)(180 * accentAlpha * animFactor));
        Color accentColor2 = ColorUtil.adjustColorAlpha(secondaryCol, (int)(180 * accentAlpha * animFactor));

        RenderUtil.drawRectShader(matrices,
                x, y + height - 2, width, 2, 0,
                1.0f, accentColor2, accentColor, accentColor2, accentColor);

        // Left side accent
        float sideHeight = height * 0.6f;
        float sideY = y + (height - sideHeight) / 2;
        Color sideColor = ColorUtil.adjustColorAlpha(primaryCol, (int)(120 * animFactor));
        Color sideColor2 = ColorUtil.adjustColorAlpha(secondaryCol, (int)(120 * animFactor));

        RenderUtil.drawRectShader(matrices,
                x, sideY, 2, sideHeight, 0,
                1.0f, sideColor, sideColor, sideColor2, sideColor2);

        // Animated decorative dots
        int dotCount = 3;
        float dotSize = 2;
        float dotSpace = 5;
        float dotsStartX = x + width - (dotCount * (dotSize + dotSpace)) - 5;
        float dotsY = y + height - 6;

        for (int i = 0; i < dotCount; i++) {
            float dotX = dotsStartX + (dotSize + dotSpace) * i;
            float pulseFactor = (float)Math.sin(glowTimer * Math.PI * 2 + i * 0.8f);
            float dotAlpha = 0.5f + 0.5f * pulseFactor;

            float colorMix = (float)i / dotCount;
            Color dotColor = ColorUtil.interpolateColorC(primaryCol, secondaryCol, colorMix);
            dotColor = ColorUtil.adjustColorAlpha(dotColor, (int)(255 * dotAlpha * animFactor));

            RenderUtil.drawRectShader(matrices,
                    dotX, dotsY, dotSize, dotSize,
                    dotSize / 2, dotColor.getAlpha() / 255.0f, dotColor);
        }
    }

    private void renderHeadWithOrbit(MatrixStack matrices, DrawContext context, PlayerEntity player,
                                     float centerX, float centerY, float healthPercent,
                                     float animFactor, float glowTimer) {
        float headSize = ORBIT_RADIUS * 1.6f;
        float headX = centerX - headSize / 2;
        float headY = centerY - headSize / 2;

        // Draw orbit background circle
        Color bgColor = new Color(30, 30, 35, (int)(200 * animFactor));
        RenderUtil.drawCircleOutline(matrices, centerX, centerY, ORBIT_RADIUS + 3, 1.5f, bgColor);

        // Draw inner glow circle
        float pulseIntensity = 0.5f + 0.2f * (float)Math.sin(glowTimer * Math.PI * 2);
        Color innerGlowColor = ColorUtil.adjustColorAlpha(
                ColorUtil.interpolateColorC(primaryColor.getValue(), secondaryColor.getValue(), 0.5f),
                (int)(60 * pulseIntensity * animFactor)
        );
        RenderUtil.drawCircleOutline(matrices, centerX, centerY, ORBIT_RADIUS - 3, 4f, innerGlowColor);

        // Draw player head
        Identifier skinTexture = mc.getSkinProvider().getSkinTextures(player.getGameProfile()).texture();
        RenderSystem.setShaderColor(1f, 1f, 1f, animFactor);
        RenderSystem.setShaderTexture(0, skinTexture);

        context.drawTexture(skinTexture,
                (int)headX, (int)headY,
                (int)headSize, (int)headSize,
                8f, 8f, 8, 8, 64, 64);

        context.drawTexture(skinTexture,
                (int)headX, (int)headY,
                (int)headSize, (int)headSize,
                40f, 8f, 8, 8, 64, 64);

        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);

        // Draw orbiting health indicators
        renderHealthOrbit(matrices, centerX, centerY, healthPercent, animFactor, glowTimer);
    }

    private void renderHealthOrbit(MatrixStack matrices, float centerX, float centerY,
                                   float healthPercent, float animFactor, float glowTimer) {
        int totalOrbs = 16;
        int visibleOrbs = Math.max(1, (int)(healthPercent * totalOrbs));
        float orbitRadius = ORBIT_RADIUS + 3;

        Color healthColor = getHealthColor(healthPercent, animFactor);
        Color primaryCol = primaryColor.getValue();
        Color secondaryCol = secondaryColor.getValue();

        float pulseScale = 1.0f;
        if (healthPercent < 0.3f) {
            pulseScale = 0.8f + 0.4f * (float)Math.sin(glowTimer * Math.PI * 4);
        }

        for (int i = 0; i < totalOrbs; i++) {
            float angle = ((float)i / totalOrbs) + orbitAngle;
            angle = angle * (float)(2 * Math.PI);

            float orbX = centerX + (float)Math.cos(angle) * orbitRadius;
            float orbY = centerY + (float)Math.sin(angle) * orbitRadius;

            float orbSize = 2.5f;

            if (i < visibleOrbs) {
                float colorMix = (float)i / totalOrbs;
                Color orbColor;

                if (healthPercent < 0.3f) {
                    orbColor = ColorUtil.interpolateColorC(
                            healthColor,
                            new Color(255, 60, 60, healthColor.getAlpha()),
                            colorMix);
                } else {
                    orbColor = ColorUtil.interpolateColorC(
                            ColorUtil.interpolateColorC(primaryCol, healthColor, 0.7f),
                            ColorUtil.interpolateColorC(secondaryCol, healthColor, 0.3f),
                            colorMix);
                }

                if (i == visibleOrbs - 1) {
                    orbSize *= pulseScale;

                    Color glowColor = ColorUtil.adjustColorAlpha(orbColor, (int)(80 * animFactor));
                    RenderUtil.drawCircleOutline(matrices, orbX, orbY, orbSize + 1, 1f, glowColor);
                }

                RenderUtil.drawCircleOutline(matrices, orbX, orbY, orbSize, orbSize, orbColor);
            } else {
                Color orbColor = new Color(50, 50, 55, (int)(120 * animFactor));
                RenderUtil.drawCircleOutline(matrices, orbX, orbY, 1.5f, 0.5f, orbColor);
            }
        }
    }

    private void renderHealthBar(MatrixStack matrices, float x, float y, float width, float height,
                                 float healthPercent, float damageFlash, Color primaryColor, Color secondaryColor,
                                 float animFactor, float glowTimer) {
        float barRounding = height / 2; // Rounded corners

        Color bgColor = new Color(40, 40, 45, (int)(180 * animFactor));
        RenderUtil.drawRectShader(matrices, x, y, width, height, barRounding, bgColor.getAlpha() / 255.0f, bgColor);

        if (healthPercent > 0) {
            float fillWidth = width * healthPercent;

            Color healthColor = getHealthColor(healthPercent, animFactor);
            Color accentColor = ColorUtil.interpolateColorC(primaryColor, secondaryColor,
                    (float)(0.5f + 0.5f * Math.sin(glowTimer * Math.PI)));

            Color topLeft = healthColor;
            Color topRight = ColorUtil.interpolateColorC(healthColor, accentColor, 0.8f);
            Color bottomLeft = ColorUtil.interpolateColorC(healthColor, accentColor, 0.2f);
            Color bottomRight = accentColor;

            RenderUtil.drawRectShader(matrices, x, y, fillWidth, height, barRounding,
                    1.0f, topLeft, topRight, bottomLeft, bottomRight);

            float shineX = (float)(x + (fillWidth * 0.7f) + Math.sin(animFactor * Math.PI * 2) * (fillWidth * 0.2f));
            float shineWidth = fillWidth * 0.2f;

            if (shineWidth > 3) {
                Color shineColor1 = new Color(255, 255, 255, (int)(70 * animFactor));
                Color shineColor2 = new Color(255, 255, 255, 0);

                drawGradientRect(matrices, shineX - shineWidth/2, y,
                        shineX + shineWidth/2, y + height,
                        shineColor2.getRGB(), shineColor1.getRGB(), shineColor1.getRGB(), shineColor2.getRGB());
            }
        }
    }

    private void renderArmorItems(MatrixStack matrices, DrawContext context, PlayerEntity player,
                                  float x, float y, float width, float height, float animFactor, float topAlignY) {
        List<ItemStack> armorItems = new ArrayList<>();
        for (ItemStack stack : player.getInventory().armor) {
            if (!stack.isEmpty()) {
                armorItems.add(stack);
            }
        }
        Collections.reverse(armorItems);

        float itemSize = 16;
        float itemSpacing = 2;
        float totalWidth = armorItems.size() * (itemSize + itemSpacing) - itemSpacing;
        float startX = x + width - totalWidth - 8;
        float itemY = topAlignY;

        if (!armorItems.isEmpty()) {
            Color bgColor = new Color(20, 20, 25, (int)(100 * animFactor));
            RenderUtil.drawRectShader(matrices,
                    startX - 2, itemY - 2,
                    totalWidth + 4, itemSize + 4,
                    3, bgColor.getAlpha() / 255.0f, bgColor);
        }

        for (int i = 0; i < armorItems.size(); i++) {
            ItemStack itemStack = armorItems.get(i);
            float itemX = startX + i * (itemSize + itemSpacing);

            RenderSystem.enableDepthTest();
            RenderSystem.setShaderColor(1f, 1f, 1f, animFactor);
            context.drawItem(itemStack, (int)itemX, (int)itemY);

            if (itemStack.isDamageable() && itemStack.getDamage() > 0) {
                float durabilityPct = 1.0f - ((float)itemStack.getDamage() / (float)itemStack.getMaxDamage());

                Color startColor = new Color(255, 60, 60, (int)(180 * animFactor));
                Color midColor = new Color(255, 200, 40, (int)(180 * animFactor));
                Color endColor = new Color(60, 255, 60, (int)(180 * animFactor));

                Color durabilityColor;
                if (durabilityPct < 0.5f) {
                    durabilityColor = ColorUtil.interpolateColorC(startColor, midColor, durabilityPct * 2);
                } else {
                    durabilityColor = ColorUtil.interpolateColorC(midColor, endColor, (durabilityPct - 0.5f) * 2);
                }

                RenderUtil.drawRectShader(matrices,
                        itemX, itemY + itemSize - 2,
                        itemSize * durabilityPct, 2,
                        1.0f, durabilityColor.getAlpha() / 255.0f, durabilityColor);
            }

            RenderSystem.disableDepthTest();
        }
    }

    private void drawGradientRect(MatrixStack matrices, float x, float y, float right, float bottom,
                                  int c1, int c2, int c3, int c4) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);

        BufferBuilder bufferBuilder = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS,
                VertexFormats.POSITION_COLOR);
        Matrix4f matrix = matrices.peek().getPositionMatrix();

        bufferBuilder.vertex(matrix, x, bottom, 0).color(c3);
        bufferBuilder.vertex(matrix, right, bottom, 0).color(c4);
        bufferBuilder.vertex(matrix, right, y, 0).color(c2);
        bufferBuilder.vertex(matrix, x, y, 0).color(c1);

        BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
        RenderSystem.disableBlend();
    }

    private Color getHealthColor(float healthPercent, float animFactor) {
        int alpha = (int)(255 * animFactor);
        alpha = MathHelper.clamp(alpha, 0, 255);

        if (healthPercent <= 0.2f) {
            return new Color(255, 50, 50, alpha);
        } else if (healthPercent <= 0.5f) {
            return new Color(255, 200, 40, alpha);
        } else {
            return new Color(50, 255, 100, alpha);
        }
    }

    private Color getPingColor(int ping, float animFactor) {
        int alpha = (int)(255 * animFactor);
        alpha = MathHelper.clamp(alpha, 0, 255);

        if (ping > 200) {
            return new Color(255, 60, 60, alpha);
        } else if (ping > 100) {
            return new Color(255, 200, 40, alpha);
        } else {
            return new Color(60, 255, 100, alpha);
        }
    }

    @Override
    public float getWidth() {
        return WIDTH;
    }

    @Override
    public float getHeight() {
        return HEIGHT;
    }
}