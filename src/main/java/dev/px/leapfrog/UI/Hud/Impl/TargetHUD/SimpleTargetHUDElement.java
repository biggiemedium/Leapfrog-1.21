package dev.px.leapfrog.UI.Hud.Impl.TargetHUD;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.UI.Hud.Impl.TargetHudElement;
import dev.px.leapfrog.Util.Render.Color.ColorUtil;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Simple target HUD that displays player information and equipment
 */
public class SimpleTargetHUDElement extends BaseTargetHUD {

    private static final float WIDTH = 150;
    private static final float HEIGHT = 40;

    private final NumberSetting backgroundOpacity = new NumberSetting("Background Opacity", this, 180, 0, 255, 1);
    private final NumberSetting cornerRadius = new NumberSetting("Corner Radius", this, 6, 0, 10, 0.5f);

    private final BooleanSetting showArmor = new BooleanSetting("Show Armor", this, true);
    private final BooleanSetting showHealthValue = new BooleanSetting("Show Health Value", this, true);

    public SimpleTargetHUDElement(String name, TargetHudElement parent) {
        super(name, parent);
    }

    @Override
    public void render(MatrixStack matrices, float x, float y, float width, float height,
                       float animFactor, LivingEntity target,
                       float animatedHealth, float damageFlash, float glowTimer) {
        if (target == null) return;

        int alpha = (int) (backgroundOpacity.getValue().intValue() * animFactor);
        float alphaF = alpha / 255.0f;

        RenderUtil.drawHUDElement(matrices, x, y, width, height, cornerRadius.getValue().floatValue(), alphaF);

        if (getParent().getPulseOnDamage().getValue() && damageFlash > 0.1f) {
            int damageAlpha = (int) (150 * damageFlash * animFactor);
            Color flashColor = new Color(255, 50, 50, damageAlpha);
            RenderUtil.drawRectShader(matrices, x, y, width, height, cornerRadius.getValue().floatValue(),
                    damageFlash * 0.3f, flashColor, flashColor, flashColor, flashColor);
        }

        float headSize = 24;
        float headX = x + 7;
        float headY = y + (height - headSize) / 2 - 2;

        if (target instanceof PlayerEntity playerEntity) {
            DrawContext context = new DrawContext(mc, mc.getBufferBuilders().getEntityVertexConsumers());
            Identifier skinTexture = mc.getSkinProvider().getSkinTextures(playerEntity.getGameProfile()).texture();

            RenderUtil.drawRectShader(matrices, headX, headY, headSize, headSize, 4f, alphaF,
                    new Color(40, 40, 40, alpha));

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
        }

        String targetName = target.getName().getString();
        float nameX = headX + headSize + 6;
        float nameY = y + 7;

        HUDFont.drawString(matrices, targetName, nameX, nameY, Color.WHITE.getRGB());

        float health = target.getHealth();
        float maxHealth = target.getMaxHealth();
        float animatedHealthPercent = Math.min(1.0f, animatedHealth / maxHealth);

        float healthBarX = nameX;
        float barHeight = 6;
        float healthBarY = y + height - barHeight - 10;
        float healthBarWidth = width - (nameX - x + 7);
        float healthBarRad = 3;

        if (showHealthValue.getValue()) {
            String healthText = getParent().getDecimalFormat().format(health) + " HP";
            float textWidth = HUDFont.getStringWidth(healthText);
            HUDFont.drawString(matrices, healthText,
                    x + width - textWidth - 7, nameY,
                    new Color(255, 255, 255, (int)(255 * animFactor)).getRGB());
        }

        if (showArmor.getValue() && target instanceof PlayerEntity player) {
            DrawContext context = new DrawContext(mc, mc.getBufferBuilders().getEntityVertexConsumers());

            List<ItemStack> armorItems = new ArrayList<>();
            for (ItemStack stack : player.getInventory().armor) {
                armorItems.add(stack);
            }
            Collections.reverse(armorItems);

            float itemSize = 14;
            float itemSpacing = 2;

            float textHeight = HUDFont.getFontHeight(targetName);
            float nameBottom = nameY + textHeight;
            float availableSpace = healthBarY - nameBottom - 4;
            float armorY = nameBottom + (availableSpace - itemSize) / 2;

            float xItemOffset = nameX;

            for (ItemStack itemStack : armorItems) {
                if (itemStack.isEmpty()) continue;

                RenderSystem.enableDepthTest();
                RenderSystem.setShaderColor(1f, 1f, 1f, animFactor);

                context.drawItem(itemStack, (int)xItemOffset, (int)armorY);
                context.drawItemInSlot(mc.textRenderer, itemStack, (int)xItemOffset, (int)armorY);

                RenderSystem.disableDepthTest();

                if (itemStack.isDamageable() && itemStack.getDamage() > 0) {
                    float durabilityPct = 1.0f - ((float)itemStack.getDamage() / (float)itemStack.getMaxDamage());
                    int durabilityColor = interpolateColor(
                            new Color(255, 0, 0, (int)(150 * animFactor)),
                            new Color(0, 255, 0, (int)(150 * animFactor)),
                            durabilityPct
                    ).getRGB();

                    RenderUtil.drawRect(matrices,
                            xItemOffset, armorY + itemSize - 1,
                            xItemOffset + itemSize * durabilityPct, armorY + itemSize,
                            durabilityColor);
                }

                xItemOffset += itemSize + itemSpacing;
            }
        }

        Color bgBarColor = new Color(40, 40, 40, alpha);
        RenderUtil.drawRectShader(matrices,
                healthBarX, healthBarY, healthBarWidth, barHeight,
                healthBarRad, alphaF, bgBarColor);

        float healthBarFilledWidth = healthBarWidth * animatedHealthPercent;

        if (healthBarFilledWidth > 0) {
            float minWidth = Math.max(healthBarFilledWidth, barHeight);

            Color[] clientColors = ColorUtil.getClientColorInterpolation();
            Color barColor = ColorUtil.adjustColorAlpha(clientColors[0], (int)(255 * animFactor));

            RenderUtil.drawRectShader(matrices,
                    healthBarX, healthBarY, minWidth, barHeight,
                    healthBarRad, alphaF, barColor);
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