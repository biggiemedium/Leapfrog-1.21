package dev.px.leapfrog.UI.Hud.Impl.TargetHUD;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Setting.Impl.SubMode;
import dev.px.leapfrog.UI.Hud.Impl.TargetHudElement;
import dev.px.leapfrog.Util.Render.Color.ColorUtil;
import dev.px.leapfrog.Util.Render.Font.FontUtil;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ElytraItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Modern target HUD with enhanced player information display
 */
public class ImpactPlusTargetHUDElement extends BaseTargetHUD {

    private static final float WIDTH = 190;
    private static final float HEIGHT = 75;

    private final ModeSetting displayMode = new ModeSetting("Display Mode", this)
            .add(new SubMode("Head"))
            .add(new SubMode("Model"))
            .setDefault("Head");

    private final NumberSetting cornerRadius = new NumberSetting("Corner Radius", this, 6, 0, 10, 0.5f);

    private final BooleanSetting showArmor = new BooleanSetting("Show Armor", this, true);
    private final BooleanSetting showHealthValue = new BooleanSetting("Show Health Value", this, true);
    private final BooleanSetting showStatusMessage = new BooleanSetting("Show Status Message", this, true);
    private final BooleanSetting showTotemPops = new BooleanSetting("Show Totem Pops", this, true);

    private final Map<String, Integer> totemPops = new HashMap<>();

    public ImpactPlusTargetHUDElement(String name, TargetHudElement parent) {
        super(name, parent);
        HUDFont = FontUtil.regular16;
    }

    @Override
    public void render(MatrixStack matrices, float x, float y, float width, float height,
                       float animFactor, LivingEntity target,
                       float animatedHealth, float damageFlash, float glowTimer) {
        if (target == null) return;

        float boxRounding = cornerRadius.getValue().floatValue();

        // Draw a background rect with a slight offset
        Color backColor = new Color(30, 30, 30, (int)(180 * animFactor));
        RenderUtil.drawRoundedRectShader(matrices, x + 2, y + 2, width, height, boxRounding, backColor.getAlpha() / 255.0f, backColor);

        // Main background
        Color bgColor = new Color(15, 15, 15, (int)(220 * animFactor));
        RenderUtil.drawRoundedRectShader(matrices, x, y, width, height, boxRounding, bgColor.getAlpha() / 255.0f, bgColor);

        if (getParent().getPulseOnDamage().getValue() && damageFlash > 0.1f) {
            int damageAlpha = (int)(150 * damageFlash * animFactor);
            damageAlpha = Math.max(0, Math.min(255, damageAlpha));
            Color flashColor = new Color(255, 50, 50, damageAlpha);
            RenderUtil.drawRoundedRectShader(matrices, x, y, width, height, boxRounding,
                    damageFlash * 0.3f, flashColor, flashColor, flashColor, flashColor);
        }

        if (target instanceof PlayerEntity playerEntity) {
            DrawContext context = new DrawContext(mc, mc.getBufferBuilders().getEntityVertexConsumers());

            float headSize = 45;
            float headX = x + 10;
            float headY = y + (height - headSize) / 2;
            float infoX = headX + headSize + 10;
            float infoWidth = width - headSize - 20 - 24;
            float armorX = x + width - 22;

            boolean isHeadMode = displayMode.getValue().getName().equalsIgnoreCase("Head");
            if (isHeadMode) {
                Color headBgColor = new Color(25, 25, 25, (int)(200 * animFactor));
                RenderUtil.drawRoundedRectShader(matrices, headX, headY, headSize, headSize, 5.0f,
                        headBgColor.getAlpha() / 255.0f, headBgColor);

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
            } else {
                Color modelBgColor = new Color(25, 25, 25, (int)(200 * animFactor));
                RenderUtil.drawRoundedRectShader(matrices, headX, headY, headSize, headSize, 5.0f,
                        modelBgColor.getAlpha() / 255.0f, modelBgColor);

                renderEntityModel(context, playerEntity,
                        headX + headSize / 2,
                        headY + headSize - 5,
                        headSize / 1.5f, animFactor);
            }

            String targetName = target.getName().getString();
            float nameY = y + 12;
            FontUtil.regular_bold18.drawString(matrices, targetName, infoX, nameY, Color.WHITE.getRGB());

            float heldItemsX = infoX + FontUtil.regular_bold18.getStringWidth(targetName) + 8;
            float itemSize = 16;
            float itemSpacing = 2;

            ItemStack mainHandItem = playerEntity.getMainHandStack();
            if (!mainHandItem.isEmpty()) {
                RenderSystem.enableDepthTest();
                RenderSystem.setShaderColor(1f, 1f, 1f, animFactor);
                context.drawItem(mainHandItem, (int)heldItemsX, (int)(nameY - 2));
                RenderSystem.disableDepthTest();
                heldItemsX += itemSize + itemSpacing;
            }

            ItemStack offHandItem = playerEntity.getOffHandStack();
            if (!offHandItem.isEmpty()) {
                RenderSystem.enableDepthTest();
                RenderSystem.setShaderColor(1f, 1f, 1f, animFactor);
                context.drawItem(offHandItem, (int)heldItemsX, (int)(nameY - 2));
                RenderSystem.disableDepthTest();
            }

            float statusY = nameY + FontUtil.regular_bold18.getFontHeight(targetName) + 2;
            if (showStatusMessage.getValue()) {
                String statusMessage = getStatusMessage(playerEntity);
                Color statusColor;

                if ("THREAT!".equals(statusMessage)) {
                    statusColor = new Color(255, 70, 70);
                } else if ("WASP!".equals(statusMessage)) {
                    statusColor = new Color(255, 200, 60);
                } else {
                    statusColor = new Color(100, 255, 100);
                }

                int statusAlpha = (int)(255 * animFactor);
                statusAlpha = Math.max(0, Math.min(255, statusAlpha));
                FontUtil.regular16.drawString(matrices, statusMessage, infoX, statusY,
                        ColorUtil.adjustColorAlpha(statusColor, statusAlpha).getRGB());
            }

            float health = target.getHealth();
            float maxHealth = target.getMaxHealth();
            float healthPercent = Math.min(1.0f, animatedHealth / maxHealth);

            float healthTextY = statusY + FontUtil.regular16.getFontHeight("A") + 2;

            if (showHealthValue.getValue()) {
                String healthText = getParent().getDecimalFormat().format(health) + " HP";
                FontUtil.regular16.drawString(matrices, healthText, infoX, healthTextY, Color.WHITE.getRGB());
            }

            if (showTotemPops.getValue()) {
                int pops = getTotemPops(playerEntity.getName().getString());
                if (pops > 0) {
                    String popsText = "Pops: " + pops;
                    float popsWidth = FontUtil.regular16.getStringWidth(popsText);
                    float popsX = infoX + infoWidth - popsWidth;

                    ItemStack totemStack = new ItemStack(Items.TOTEM_OF_UNDYING);
                    RenderSystem.enableDepthTest();
                    RenderSystem.setShaderColor(1f, 1f, 1f, animFactor);
                    context.drawItem(totemStack, (int)(popsX - 18), (int)nameY);
                    RenderSystem.disableDepthTest();

                    int popsAlpha = (int)(255 * animFactor);
                    popsAlpha = Math.max(0, Math.min(255, popsAlpha));
                    FontUtil.regular16.drawString(matrices, popsText, popsX, nameY + 4,
                            new Color(255, 220, 150, popsAlpha).getRGB());
                }
            }

            if (showArmor.getValue()) {
                float armorStartY = y + (height - (16 * 4 + 2 * 3)) / 2;
                float itemSize2 = 16;
                float itemSpacing2 = 0.5f;

                List<ItemStack> armorItems = new ArrayList<>();
                for (ItemStack stack : playerEntity.getInventory().armor) {
                    armorItems.add(stack);
                }
                Collections.reverse(armorItems);

                float currentY = armorStartY;
                for (ItemStack itemStack : armorItems) {
                    if (itemStack.isEmpty()) continue;

                    RenderSystem.enableDepthTest();
                    RenderSystem.setShaderColor(1f, 1f, 1f, animFactor);
                    context.drawItem(itemStack, (int)armorX, (int)currentY);

                    if (itemStack.isDamageable() && itemStack.getDamage() > 0) {
                        float durabilityPct = 1.0f - ((float)itemStack.getDamage() / (float)itemStack.getMaxDamage());
                        int durabilityAlpha = (int)(150 * animFactor);
                        durabilityAlpha = Math.max(0, Math.min(255, durabilityAlpha));

                        int durabilityColor = interpolateColor(
                                new Color(255, 0, 0, durabilityAlpha),
                                new Color(0, 255, 0, durabilityAlpha),
                                durabilityPct
                        ).getRGB();

                        RenderUtil.drawRect(matrices,
                                armorX, currentY + itemSize2 - 1,
                                armorX + itemSize2 * durabilityPct, currentY + itemSize2,
                                durabilityColor);
                    }

                    RenderSystem.disableDepthTest();
                    currentY += itemSize2 + itemSpacing2;
                }
            }

            float barHeight = 6;
            float barY = y + height - barHeight - 8;
            float barX = infoX;
            float barWidth = infoWidth - 8;

            int shadowAlpha = (int)(120 * animFactor);
            shadowAlpha = Math.max(0, Math.min(255, shadowAlpha));
            Color shadowColor = new Color(0, 0, 0, shadowAlpha);
            RenderUtil.drawRoundedRectShader(matrices, barX + 1, barY + 1, barWidth, barHeight, 2, shadowColor.getAlpha() / 255.0f, shadowColor);

            int bgBarAlpha = (int)(200 * animFactor);
            bgBarAlpha = Math.max(0, Math.min(255, bgBarAlpha));
            Color bgBarColor = new Color(40, 40, 40, bgBarAlpha);
            RenderUtil.drawRoundedRectShader(matrices,
                    barX, barY, barWidth, barHeight,
                    2, bgBarColor.getAlpha() / 255.0f, bgBarColor);

            if (healthPercent > 0) {
                float filledWidth = Math.max(barWidth * healthPercent, 3);

                Color healthBarColor = new Color(0, 170, 255, (int)(200 * animFactor));
                // Use rounded rectangle for health bar
                RenderUtil.drawRoundedRectShader(matrices,
                        barX, barY, filledWidth, barHeight,
                        2, healthBarColor.getAlpha() / 255.0f, healthBarColor);

                float shineAlpha = 0.2f * (float)Math.sin(glowTimer * Math.PI * 2) + 0.1f;
                shineAlpha *= 255 * animFactor;
                shineAlpha = Math.max(0, Math.min(255, shineAlpha));

                if (filledWidth > 10) {
                    Color shineColorStart = new Color(255, 255, 255, (int)shineAlpha);
                    drawGradientRect(matrices, barX, barY,
                            Math.min(barX + filledWidth, barX + 15), barY + barHeight,
                            shineColorStart.getRGB(), new Color(255, 255, 255, 0).getRGB());
                }
            }
        }
    }

    /**
     * Renders a 3D entity model with nametag hidden and rotated slightly to the left
     */
    private void renderEntityModel(DrawContext context, PlayerEntity entity,
                                   float x, float y, float size, float alpha) {
        if (entity == null) return;

        float x1 = x - size;
        float y1 = y - size * 2;
        float x2 = x + size;
        float y2 = y + size;

        RenderSystem.setShaderColor(1f, 1f, 1f, alpha);

        // Store original entity state
        float oldYaw = entity.getYaw();
        float oldPitch = entity.getPitch();
        float oldBodyYaw = entity.bodyYaw;
        float oldPrevHeadYaw = entity.prevHeadYaw;
        float oldHeadYaw = entity.headYaw;
        boolean oldCustomNameVisible = entity.isCustomNameVisible();

        // Store the entity's original custom name if any
        Text originalCustomName = entity.getCustomName();

        // Completely remove the custom name during rendering
        entity.setCustomNameVisible(false);
        entity.setCustomName(null);

        context.enableScissor((int)x1, (int)y1, (int)x2, (int)y2);

        DiffuseLighting.method_34742();

        float rotationDegree = 25f;
        float mouseOffsetX = x - (float)(Math.cos(Math.toRadians(rotationDegree)) * 40);

        float g = (x1 + x2) / 2.0F;
        float h = (y1 + y2) / 2.0F;
        float i = (float)Math.atan((double)((g - mouseOffsetX) / 40.0F));
        float j = (float)Math.atan((double)((h - y) / 40.0F));

        Quaternionf quaternionf = (new Quaternionf()).rotateZ((float)Math.PI);
        Quaternionf quaternionf2 = (new Quaternionf()).rotateX(j * 20.0F * ((float)Math.PI / 180F));
        quaternionf.mul(quaternionf2);

        entity.bodyYaw = 180.0F + i * 20.0F;
        entity.setYaw(180.0F + i * 40.0F);
        entity.setPitch(-j * 20.0F);
        entity.headYaw = entity.getYaw();
        entity.prevHeadYaw = entity.getYaw();

        Vector3f vector3f = new Vector3f(0.0F, entity.getHeight() / 2.0F + 0.0625F, 0.0F);

        context.getMatrices().push();
        context.getMatrices().translate((double)g, (double)h, 50.0D);
        context.getMatrices().scale(size, size, -size);
        context.getMatrices().translate(vector3f.x, vector3f.y, vector3f.z);
        context.getMatrices().multiply(quaternionf);

        DiffuseLighting.method_34742();

        RenderSystem.runAsFancy(() -> {
            mc.getEntityRenderDispatcher().setRenderShadows(false);
            mc.getEntityRenderDispatcher().render(entity, 0, 0, 0, 0, 1.0F,
                    context.getMatrices(), context.getVertexConsumers(), 15728880);
            context.draw();
            mc.getEntityRenderDispatcher().setRenderShadows(true);
        });

        context.getMatrices().pop();

        // Restore entity state
        entity.setYaw(oldYaw);
        entity.setPitch(oldPitch);
        entity.bodyYaw = oldBodyYaw;
        entity.prevHeadYaw = oldPrevHeadYaw;
        entity.headYaw = oldHeadYaw;
        entity.setCustomNameVisible(oldCustomNameVisible);

        // Restore original custom name
        entity.setCustomName(originalCustomName);

        context.disableScissor();
        DiffuseLighting.enableGuiDepthLighting();
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
    }

    /**
     * Draw a gradient rectangle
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
     * Get the status message for a player based on their equipment
     */
    private String getStatusMessage(PlayerEntity player) {
        boolean hasArmor = false;
        boolean isWellEquipped = true;
        boolean hasElytra = false;

        for (ItemStack stack : player.getInventory().armor) {
            if (!stack.isEmpty()) {
                hasArmor = true;

                if (stack.getItem() instanceof ElytraItem) {
                    hasElytra = true;
                }
            } else {
                isWellEquipped = false;
            }
        }

        if (hasElytra) {
            return "WASP!";
        } else if (!hasArmor) {
            return "New Friend!";
        } else if (isWellEquipped) {
            return "THREAT!";
        } else {
            return "Target";
        }
    }

    /**
     * Get the number of totem pops for a player
     */
    private int getTotemPops(String playerName) {
        return totemPops.getOrDefault(playerName, 0);
    }

    /**
     * Record a totem pop for a player
     */
    public void incrementTotemPops(String playerName) {
        totemPops.put(playerName, getTotemPops(playerName) + 1);
    }

    /**
     * Reset totem pops for a player
     */
    public void resetTotemPops(String playerName) {
        totemPops.remove(playerName);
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