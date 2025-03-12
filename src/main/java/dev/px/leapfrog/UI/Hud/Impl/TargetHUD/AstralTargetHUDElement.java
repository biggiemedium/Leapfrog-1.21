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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Astral Target HUD - A modern, elegant HUD with circular indicators
 * and smooth animations.
 */
public class AstralTargetHUDElement extends BaseTargetHUD {

    private static final float WIDTH = 160;
    private static final float HEIGHT = 60;
    private static final float CIRCLE_RADIUS = 20;

    private final NumberSetting backgroundOpacity = new NumberSetting("Background Opacity", this, 160, 0, 255, 1);
    private final NumberSetting cornerRadius = new NumberSetting("Corner Radius", this, 8, 0, 15, 0.5f);
    private final BooleanSetting showArmor = new BooleanSetting("Show Armor", this, true);
    private final BooleanSetting showDistance = new BooleanSetting("Show Distance", this, true);
    private final BooleanSetting glowEffect = new BooleanSetting("Glow Effect", this, true);
    private final ColorSetting accentColor = new ColorSetting("Accent Color", this, new Color(0, 170, 255));

    private final Map<String, List<Float>> damageHistory = new HashMap<>();

    public AstralTargetHUDElement(String name, TargetHudElement parent) {
        super(name, parent);
        HUDFont = FontUtil.regular16;
    }

    @Override
    public void render(MatrixStack matrices, float x, float y, float width, float height,
                       float animFactor, LivingEntity target,
                       float animatedHealth, float damageFlash, float glowTimer) {
        if (target == null) return;

        int alpha = (int) (backgroundOpacity.getValue().intValue() * animFactor);
        alpha = MathHelper.clamp(alpha, 0, 255);

        float cornerRad = cornerRadius.getValue().floatValue();

        Color mainBg = new Color(15, 15, 17, alpha);
        RenderUtil.drawRoundedRectShader(matrices, x, y, width, height, cornerRad, mainBg.getAlpha() / 255.0f, mainBg);

        if (target instanceof PlayerEntity playerEntity) {
            DrawContext context = new DrawContext(mc, mc.getBufferBuilders().getEntityVertexConsumers());

            float circleX = x + CIRCLE_RADIUS + 10;
            float circleY = y + height / 2;

            float headSize = CIRCLE_RADIUS * 1.4f;
            float headX = circleX - headSize / 2;
            float headY = circleY - headSize / 2;

            Color headBgColor = new Color(25, 25, 28, alpha);
            drawCircle(matrices, circleX, circleY, CIRCLE_RADIUS, headBgColor);

            Identifier skinTexture = mc.getSkinProvider().getSkinTextures(playerEntity.getGameProfile()).texture();
            RenderSystem.setShaderColor(1f, 1f, 1f, animFactor);
            RenderSystem.setShaderTexture(0, skinTexture);

            context.drawTexture(skinTexture,
                    (int)headX, (int)headY,
                    (int)headSize, (int)headSize,
                    8f, 8f,
                    8, 8,
                    64, 64);

            context.drawTexture(skinTexture,
                    (int)headX, (int)headY,
                    (int)headSize, (int)headSize,
                    40f, 8f,
                    8, 8,
                    64, 64);

            RenderSystem.setShaderColor(1f, 1f, 1f, 1f);

            float health = target.getHealth();
            float maxHealth = target.getMaxHealth();
            float healthPercent = MathHelper.clamp(animatedHealth / maxHealth, 0, 1);

            updateDamageHistory(playerEntity.getName().getString(), health);

            drawHealthCircle(matrices, circleX, circleY, CIRCLE_RADIUS, healthPercent, damageFlash, glowTimer, animFactor);

            float infoX = circleX + CIRCLE_RADIUS + 10;
            float infoY = y + 8;

            String playerName = playerEntity.getName().getString();
            FontUtil.regular_bold18.drawString(matrices,
                    playerName, infoX, infoY,
                    Color.WHITE.getRGB());

            float healthTextY = infoY + FontUtil.regular_bold18.getFontHeight(playerName) + 1;
            String healthText = getParent().getDecimalFormat().format(health) + " HP";

            Color healthColor = getHealthColor(healthPercent, animFactor);
            FontUtil.regular16.drawString(matrices, healthText, infoX, healthTextY, healthColor.getRGB());

            float barY = healthTextY + FontUtil.regular16.getFontHeight(healthText) + 2;
            float barHeight = 4;
            float barWidth = (width - (infoX - x) - 10) * 0.85f;
            float barRounding = 2.0f;

            Color barBgColor = new Color(40, 40, 40, (int)(180 * animFactor));
            RenderUtil.drawRoundedRectShader(matrices, infoX, barY, barWidth, barHeight, barRounding, barBgColor.getAlpha() / 255.0f, barBgColor);

            if (healthPercent > 0) {
                float fillWidth = barWidth * healthPercent;
                Color barColor = healthColor;
                RenderUtil.drawRoundedRectShader(matrices, infoX, barY, fillWidth, barHeight, barRounding, barColor.getAlpha() / 255.0f, barColor);

                float shineWidth = Math.min(fillWidth, 15);
                if (shineWidth > 5) {
                    float shineAlpha = (float)(0.2f + 0.1f * Math.sin(glowTimer * Math.PI * 2));
                    Color shineColor1 = new Color(255, 255, 255, (int)(120 * shineAlpha * animFactor));
                    Color shineColor2 = new Color(255, 255, 255, 0);
                    drawGradientRect(matrices, infoX, barY, infoX + shineWidth, barY + barHeight,
                            shineColor1.getRGB(), shineColor2.getRGB());
                }
            }

            if (showDistance.getValue()) {
                float distanceY = barY + barHeight + 3;
                float distance = mc.player.distanceTo(target);
                String distanceText = "Distance: " + getParent().getDecimalFormat().format(distance) + "m";

                FontUtil.regular16.drawString(matrices, distanceText, infoX, distanceY,
                        new Color(200, 200, 200, (int)(255 * animFactor)).getRGB());
            }

            if (showArmor.getValue()) {
                float armorStartY = y + height - 52;
                float armorEndY = y + height - 6;
                float itemSize = 14;
                float itemSpacing = 1;
                float availableHeight = armorEndY - armorStartY;

                List<ItemStack> armorItems = new ArrayList<>();
                for (ItemStack stack : playerEntity.getInventory().armor) {
                    if (!stack.isEmpty()) {
                        armorItems.add(stack);
                    }
                }
                Collections.reverse(armorItems);

                int validArmorCount = armorItems.size();
                float totalArmorHeight = validArmorCount * itemSize + (validArmorCount - 1) * itemSpacing;
                float armorX = x + width - 18;
                float currentY = armorStartY + (availableHeight - totalArmorHeight) / 2;

                for (ItemStack itemStack : armorItems) {
                    RenderSystem.enableDepthTest();
                    RenderSystem.setShaderColor(1f, 1f, 1f, animFactor);
                    context.drawItem(itemStack, (int)armorX, (int)currentY);

                    if (itemStack.isDamageable() && itemStack.getDamage() > 0) {
                        float durabilityPct = 1.0f - ((float)itemStack.getDamage() / (float)itemStack.getMaxDamage());
                        int durabilityAlpha = (int)(180 * animFactor);
                        durabilityAlpha = MathHelper.clamp(durabilityAlpha, 0, 255);

                        Color durabilityColor = ColorUtil.interpolateColorC(
                                new Color(255, 60, 60, durabilityAlpha),
                                new Color(60, 255, 60, durabilityAlpha),
                                durabilityPct);

                        RenderUtil.drawRect(matrices,
                                armorX, currentY + itemSize - 2,
                                armorX + itemSize * durabilityPct, currentY + itemSize,
                                durabilityColor.getRGB());
                    }

                    RenderSystem.disableDepthTest();
                    currentY += itemSize + itemSpacing;
                }
            }

            if (getParent().getPulseOnDamage().getValue() && damageFlash > 0.1f) {
                int damageAlpha = (int)(120 * damageFlash * animFactor);
                damageAlpha = MathHelper.clamp(damageAlpha, 0, 255);
                Color flashColor = new Color(255, 60, 60, damageAlpha);

                RenderUtil.drawRoundedRectShader(matrices, x, y, width, height, cornerRad,
                        damageFlash * 0.3f, flashColor, flashColor, flashColor, flashColor);
            }
        }
    }

    /**
     * Draws a gradient rectangle horizontally
     */
    private void drawGradientRect(MatrixStack matrices, float x, float y, float right, float bottom,
                                  int startColor, int endColor) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);

        BufferBuilder bufferBuilder = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS,
                VertexFormats.POSITION_COLOR);
        Matrix4f matrix = matrices.peek().getPositionMatrix();

        bufferBuilder.vertex(matrix, x, bottom, 0).color(startColor);
        bufferBuilder.vertex(matrix, right, bottom, 0).color(endColor);
        bufferBuilder.vertex(matrix, right, y, 0).color(endColor);
        bufferBuilder.vertex(matrix, x, y, 0).color(startColor);

        BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
        RenderSystem.disableBlend();
    }

    /**
     * Draws a filled circle
     */
    private void drawCircle(MatrixStack matrices, float x, float y, float radius, Color color) {
        for (float i = 0; i < radius; i += 0.5f) {
            RenderUtil.drawCircleOutline(matrices, x, y, i, 0.5f, color);
        }
    }

    /**
     * Draws circular health indicator around player head
     */
    private void drawHealthCircle(MatrixStack matrices, float x, float y, float radius,
                                  float healthPercent, float damageFlash, float glowTimer, float animFactor) {
        float healthThickness = 2.0f;

        Color healthColor = getHealthColor(healthPercent, animFactor);
        Color accentCol = accentColor.getValue();
        accentCol = ColorUtil.adjustColorAlpha(accentCol, healthColor.getAlpha());

        if (healthPercent < 0.3f) {
            float pulse = (float)(0.7f + 0.3f * Math.sin(glowTimer * Math.PI * 4));
            healthColor = adjustBrightness(healthColor, pulse);
            accentCol = adjustBrightness(accentCol, pulse);
        }

        int segments = 36;
        float segmentAngle = 360f / segments;
        float gapAngle = 2f;
        float actualSegmentAngle = segmentAngle - gapAngle;

        int segmentsToRender = (int)(healthPercent * segments);

        for (int i = 0; i < segmentsToRender; i++) {
            float startAngle = i * segmentAngle;
            float endAngle = startAngle + actualSegmentAngle;

            Color segmentColor = ColorUtil.interpolateColorC(
                    healthColor,
                    accentCol,
                    (float)i / segments
            );

            drawArcSegment(matrices, x, y, radius + 2, startAngle, endAngle, healthThickness, segmentColor);
        }

        if (glowEffect.getValue() && healthPercent > 0.05f) {
            float glowAlpha = (float)(0.3f + 0.2f * Math.sin(glowTimer * Math.PI * 2));
            glowAlpha *= animFactor;

            Color glowColor = ColorUtil.adjustColorAlpha(healthColor, (int)(120 * glowAlpha));

            for (int i = 0; i < segmentsToRender; i++) {
                float startAngle = i * segmentAngle;
                float endAngle = startAngle + actualSegmentAngle;

                drawArcSegment(matrices, x, y, radius + 2, startAngle, endAngle, healthThickness + 1.0f, glowColor);
            }
        }
    }

    /**
     * Draws an arc segment using lines (approximation)
     */
    private void drawArcSegment(MatrixStack matrices, float cx, float cy, float radius,
                                float startDegrees, float endDegrees, float thickness, Color color) {
        float startAngle = (float) Math.toRadians(startDegrees);
        float endAngle = (float) Math.toRadians(endDegrees);

        int segments = Math.max(1, (int)((endDegrees - startDegrees) / 5));
        float angleStep = (endAngle - startAngle) / segments;

        for (int i = 0; i < segments; i++) {
            float angle1 = startAngle + i * angleStep;
            float angle2 = startAngle + (i + 1) * angleStep;

            float x1 = cx + (float) Math.cos(angle1) * radius;
            float y1 = cy + (float) Math.sin(angle1) * radius;
            float x2 = cx + (float) Math.cos(angle2) * radius;
            float y2 = cy + (float) Math.sin(angle2) * radius;

            RenderUtil.drawLine(matrices, x1, y1, x2, y2, thickness, color.getRGB());
        }
    }

    /**
     * Updates damage history for the specified player
     */
    private void updateDamageHistory(String playerName, float currentHealth) {
        if (!damageHistory.containsKey(playerName)) {
            damageHistory.put(playerName, new ArrayList<>());
        }

        List<Float> history = damageHistory.get(playerName);
        history.add(currentHealth);

        while (history.size() > 20) {
            history.remove(0);
        }
    }

    /**
     * Get color based on health percentage
     */
    private Color getHealthColor(float healthPercent, float animFactor) {
        int alpha = (int)(255 * animFactor);
        alpha = MathHelper.clamp(alpha, 0, 255);

        if (healthPercent <= 0.2f) {
            return new Color(255, 50, 50, alpha);
        } else if (healthPercent <= 0.5f) {
            return new Color(255, 200, 40, alpha);
        } else {
            return new Color(40, 255, 100, alpha);
        }
    }

    /**
     * Adjusts brightness of a color by a factor
     */
    private Color adjustBrightness(Color color, float factor) {
        float[] hsb = Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), null);
        hsb[2] = MathHelper.clamp(hsb[2] * factor, 0, 1);
        int rgb = Color.HSBtoRGB(hsb[0], hsb[1], hsb[2]);
        return new Color((rgb & 0xFFFFFF) | (color.getAlpha() << 24), true);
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