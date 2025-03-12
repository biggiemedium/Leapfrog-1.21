package dev.px.leapfrog.UI.Hud.Impl.TargetHUD;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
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
import java.util.List;

/**
 * Simple Modern Target HUD - A clean, minimal design focusing on readability with client accent colors
 */
public class SimpleModernTargetHUDElement extends BaseTargetHUD {

    private static final float WIDTH = 150;
    private static final float HEIGHT = 55;

    private final NumberSetting backgroundOpacity = new NumberSetting("Background Opacity", this, 180, 0, 255, 1);
    private final NumberSetting cornerRadius = new NumberSetting("Corner Radius", this, 3, 0, 10, 0.5f);
    private final BooleanSetting showArmor = new BooleanSetting("Show Armor", this, true);
    private final BooleanSetting showDistance = new BooleanSetting("Show Distance", this, true);
    private final BooleanSetting animateBar = new BooleanSetting("Animate Bar", this, true);

    public SimpleModernTargetHUDElement(String name, TargetHudElement parent) {
        super(name, parent);
        HUDFont = FontUtil.regular16;
    }

    @Override
    public void render(MatrixStack matrices, float x, float y, float width, float height,
                       float animFactor, LivingEntity target,
                       float animatedHealth, float damageFlash, float glowTimer) {
        if (target == null) return;

        int alpha = (int)(backgroundOpacity.getValue().intValue() * animFactor);
        alpha = MathHelper.clamp(alpha, 0, 255);

        float cornerRad = cornerRadius.getValue().floatValue();

        Color bgColor = new Color(20, 20, 25, alpha);
        RenderUtil.drawRoundedRectShader(matrices, x, y, width, height, cornerRad,
                bgColor.getAlpha() / 255.0f, bgColor);

        if (target instanceof PlayerEntity playerEntity) {
            DrawContext context = new DrawContext(mc, mc.getBufferBuilders().getEntityVertexConsumers());

            float headSize = 30;
            float headX = x + 5;
            float headY = y + (height - headSize) / 2;

            Color headBgColor = new Color(30, 30, 35, alpha);
            RenderUtil.drawRoundedRectShader(matrices, headX, headY, headSize, headSize,
                    2, headBgColor.getAlpha() / 255.0f, headBgColor);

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

            float infoX = headX + headSize + 8;
            float infoY = y + 8;

            String playerName = playerEntity.getName().getString();
            FontUtil.regular_bold18.drawString(matrices, playerName, infoX, infoY,
                    new Color(255, 255, 255, (int)(255 * animFactor)).getRGB());

            float health = target.getHealth();
            float maxHealth = target.getMaxHealth();
            float healthPercent = MathHelper.clamp(animatedHealth / maxHealth, 0, 1);

            float textY = infoY + FontUtil.regular_bold18.getFontHeight(playerName) + 2;
            String healthText = getParent().getDecimalFormat().format(health) + "/" +
                    getParent().getDecimalFormat().format(maxHealth) + " HP";

            FontUtil.regular16.drawString(matrices, healthText, infoX, textY,
                    new Color(220, 220, 220, (int)(255 * animFactor)).getRGB());

            if (showDistance.getValue()) {
                float distance = mc.player.distanceTo(target);
                String distanceText = getParent().getDecimalFormat().format(distance) + "m";
                float distanceWidth = FontUtil.regular16.getStringWidth(distanceText);

                float barWidth = width - (infoX - x) - 10;

                FontUtil.regular16.drawString(matrices, distanceText,
                        infoX + barWidth - distanceWidth, textY,
                        new Color(180, 180, 180, (int)(255 * animFactor)).getRGB());
            }

            float barY = y + height - 8;
            float barHeight = 3;
            float barWidth = width - 10;
            float barX = x + 5;

            Color barBgColor = new Color(40, 40, 45, alpha);
            RenderUtil.drawRoundedRectShader(matrices, barX, barY, barWidth, barHeight,
                    barHeight/2, barBgColor.getAlpha() / 255.0f, barBgColor);

            if (healthPercent > 0) {
                float fillWidth = barWidth * healthPercent;

                if (animateBar.getValue()) {
                    float animationOffset = (glowTimer * 2) % 1.0f;

                    Color color1 = ColorUtil.getClientColor(0, (int)(255 * animFactor));
                    Color color2 = ColorUtil.getClientColor(90, (int)(255 * animFactor));

                    drawGradientRect(matrices,
                            barX, barY,
                            barX + fillWidth, barY + barHeight,
                            color1.getRGB(), color2.getRGB());

                    if ((glowTimer % 1.0 < 0.5 && fillWidth > 10) || damageFlash > 0.1f) {
                        float shinePos = barX + (fillWidth * ((glowTimer * 2) % 1.0f));
                        float shineWidth = Math.min(20, fillWidth / 4);

                        Color shineColor1 = new Color(255, 255, 255, (int)(100 * animFactor));
                        Color shineColor2 = new Color(255, 255, 255, 0);

                        drawGradientRect(matrices,
                                Math.max(barX, shinePos - shineWidth), barY,
                                shinePos, barY + barHeight,
                                shineColor2.getRGB(), shineColor1.getRGB());

                        drawGradientRect(matrices,
                                shinePos, barY,
                                Math.min(barX + fillWidth, shinePos + shineWidth), barY + barHeight,
                                shineColor1.getRGB(), shineColor2.getRGB());
                    }
                } else {
                    Color color1 = ColorUtil.getClientColor(0, (int)(255 * animFactor));
                    RenderUtil.drawRoundedRectShader(matrices, barX, barY, fillWidth, barHeight,
                            barHeight/2, color1.getAlpha() / 255.0f, color1);
                }
            }

            if (showArmor.getValue()) {
                List<ItemStack> armorItems = new ArrayList<>();
                for (ItemStack stack : playerEntity.getInventory().armor) {
                    if (!stack.isEmpty()) {
                        armorItems.add(stack);
                    }
                }
                Collections.reverse(armorItems);

                float itemSize = 16;
                float itemY = y + height - itemSize - 13;
                float padding = 1;

                /* Position armor items on the right side */
                float startX = x + width - (itemSize + padding) * armorItems.size() - 5;

                for (int i = 0; i < armorItems.size(); i++) {
                    ItemStack itemStack = armorItems.get(i);
                    float itemX = startX + (itemSize + padding) * i;

                    Color itemBgColor = new Color(30, 30, 35, alpha);
                    RenderUtil.drawRect(matrices, itemX, itemY, itemX + itemSize, itemY + itemSize, itemBgColor.getRGB());

                    RenderSystem.enableDepthTest();
                    RenderSystem.setShaderColor(1f, 1f, 1f, animFactor);
                    context.drawItem(itemStack, (int)itemX, (int)itemY);
                    RenderSystem.disableDepthTest();

                    if (itemStack.isDamageable() && itemStack.getDamage() > 0) {
                        float durabilityPct = 1.0f - ((float)itemStack.getDamage() / (float)itemStack.getMaxDamage());
                        Color durabilityColor = getDurabilityColor(durabilityPct, animFactor);

                        RenderUtil.drawRect(matrices,
                                itemX, itemY + itemSize - 2,
                                itemX + itemSize * durabilityPct, itemY + itemSize,
                                durabilityColor.getRGB());
                    }
                }
            }

            if (getParent().getPulseOnDamage().getValue() && damageFlash > 0.1f) {
                int flashAlpha = (int)(80 * damageFlash * animFactor);
                Color flashColor = new Color(255, 0, 0, flashAlpha);

                RenderUtil.drawRoundedRectShader(matrices, x, y, width, height, cornerRad,
                        flashColor.getAlpha() / 255.0f, flashColor);
            }
        }
    }

    /**
     * Draws a horizontal gradient rectangle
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
     * Get color based on item durability
     */
    private Color getDurabilityColor(float durabilityPercent, float animFactor) {
        int alpha = (int)(230 * animFactor);
        alpha = MathHelper.clamp(alpha, 0, 255);

        if (durabilityPercent <= 0.2f) {
            return new Color(240, 80, 80, alpha);
        } else if (durabilityPercent <= 0.5f) {
            return new Color(240, 200, 80, alpha);
        } else {
            return new Color(80, 240, 80, alpha);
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