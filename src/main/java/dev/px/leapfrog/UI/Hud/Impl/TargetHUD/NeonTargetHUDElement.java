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
 * Neon Target HUD - A cyberpunk-inspired HUD with neon glowing elements and digital aesthetics
 */
public class NeonTargetHUDElement extends BaseTargetHUD {

    private static final float WIDTH = 170;
    private static final float HEIGHT = 70;
    private static final float BORDER_THICKNESS = 1.5f;

    private final NumberSetting backgroundOpacity = new NumberSetting("Background Opacity", this, 180, 0, 255, 1);
    private final BooleanSetting showDistance = new BooleanSetting("Show Distance", this, true);
    private final BooleanSetting showPing = new BooleanSetting("Show Ping", this, true);
    private final BooleanSetting showArmor = new BooleanSetting("Show Armor", this, true);
    private final NumberSetting glowStrength = new NumberSetting("Glow Strength", this, 0.7, 0.1, 1.0, 0.1);
    private final BooleanSetting scanlines = new BooleanSetting("Scanlines", this, true);
    private final BooleanSetting digitalEffect = new BooleanSetting("Digital Effect", this, true);
    private final ColorSetting neonColor = new ColorSetting("Neon Color", this, new Color(0, 255, 240));
    private final ColorSetting accentColor = new ColorSetting("Accent Color", this, new Color(255, 0, 128));

    public NeonTargetHUDElement(String name, TargetHudElement parent) {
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

        drawBackground(matrices, x, y, width, height, alpha, glowTimer);

        if (scanlines.getValue()) {
            drawScanlines(matrices, x, y, width, height, animFactor, glowTimer);
        }

        if (target instanceof PlayerEntity playerEntity) {
            float healthBarX = x + 58;
            float healthBarY = y + 34;
            float healthBarHeight = 4;
            float healthBarWidth = width - healthBarX - 10;

            drawPlayerInfo(matrices, x, y, width, height, playerEntity, animFactor);

            float health = target.getHealth();
            float maxHealth = target.getMaxHealth();
            float healthPercent = MathHelper.clamp(animatedHealth / maxHealth, 0, 1);

            drawHealthBar(matrices, healthBarX, healthBarY, healthBarWidth, healthBarHeight,
                    healthPercent, animFactor, glowTimer, damageFlash);

            renderStatusInfo(matrices, x, y, width, height, playerEntity, healthBarY,
                    health, maxHealth, animFactor);

            if (showArmor.getValue()) {
                drawArmorItems(matrices, x, y, width, height, playerEntity, animFactor);
            }

            if (getParent().getPulseOnDamage().getValue() && damageFlash > 0.1f) {
                drawDamageEffect(matrices, x, y, width, height, damageFlash, animFactor);
            }

            if (digitalEffect.getValue()) {
                drawDigitalEffect(matrices, x, y, width, height, animFactor, glowTimer);
            }
        }

        drawNeonBorder(matrices, x, y, width, height, animFactor, glowTimer);
    }

    /**
     * Draw the main background of the HUD
     */
    private void drawBackground(MatrixStack matrices, float x, float y, float width, float height,
                                int alpha, float glowTimer) {
        float cornerRadius = 3.0f;

        Color darkBackground = new Color(10, 10, 15, alpha);
        RenderUtil.drawRoundedRectShader(matrices, x, y, width, height, cornerRadius,
                darkBackground.getAlpha() / 255f, darkBackground);

        Color glassOverlay = new Color(30, 30, 40, (int)(alpha * 0.6f));
        RenderUtil.drawRoundedRectShader(matrices, x + 2, y + 2, width - 4, height - 4, cornerRadius,
                glassOverlay.getAlpha() / 255f, glassOverlay);

        Color innerAccent = new Color(20, 20, 30, alpha);
        RenderUtil.drawRoundedRectShader(matrices, x + 54, y + 4, width - 58, height - 8, cornerRadius,
                innerAccent.getAlpha() / 255f, innerAccent);

        float pulseAlpha = (float) (0.4f + 0.3f * Math.sin(glowTimer * 2.5));
        Color gridColor = new Color(40, 40, 55, (int)(alpha * 0.15f));
        drawGrid(matrices, x + 54, y + 4, width - 58, height - 8, gridColor);
    }

    /**
     * Draw a grid pattern for the background
     */
    private void drawGrid(MatrixStack matrices, float x, float y, float width, float height, Color color) {
        float gridSpacing = 8;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);

        BufferBuilder bufferBuilder = Tessellator.getInstance().begin(VertexFormat.DrawMode.LINES,
                VertexFormats.POSITION_COLOR);
        Matrix4f matrix = matrices.peek().getPositionMatrix();

        for (float i = 0; i <= width; i += gridSpacing) {
            bufferBuilder.vertex(matrix, x + i, y, 0)
                    .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
            bufferBuilder.vertex(matrix, x + i, y + height, 0)
                    .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
        }

        for (float i = 0; i <= height; i += gridSpacing) {
            bufferBuilder.vertex(matrix, x, y + i, 0)
                    .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
            bufferBuilder.vertex(matrix, x + width, y + i, 0)
                    .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
        }

        BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
        RenderSystem.disableBlend();
    }

    /**
     * Draw player head and name
     */
    private void drawPlayerInfo(MatrixStack matrices, float x, float y, float width, float height,
                                PlayerEntity player, float animFactor) {
        float playerBoxSize = 46;
        float headSize = 32;
        float headX = x + (playerBoxSize - headSize) / 2;
        float headY = y + (playerBoxSize - headSize) / 2;

        Color headBackground = new Color(20, 20, 30, (int)(150 * animFactor));
        RenderUtil.drawRoundedRectShader(matrices, x + 4, y + 4, playerBoxSize, playerBoxSize, 2f,
                headBackground.getAlpha() / 255f, headBackground);

        float borderStrength = glowStrength.getValue().floatValue();
        Color borderColor = neonColor.getValue();
        borderColor = new Color(borderColor.getRed(), borderColor.getGreen(), borderColor.getBlue(),
                (int)(200 * animFactor * borderStrength));

        drawRectOutline(matrices, x + 4, y + 4, playerBoxSize, playerBoxSize, 1f, borderColor);

        DrawContext context = new DrawContext(mc, mc.getBufferBuilders().getEntityVertexConsumers());
        Identifier skinTexture = mc.getSkinProvider().getSkinTextures(player.getGameProfile()).texture();

        RenderSystem.setShaderColor(1f, 1f, 1f, animFactor);
        RenderSystem.setShaderTexture(0, skinTexture);

        context.drawTexture(skinTexture, (int)headX, (int)headY, (int)headSize, (int)headSize,
                8f, 8f, 8, 8, 64, 64);
        context.drawTexture(skinTexture, (int)headX, (int)headY, (int)headSize, (int)headSize,
                40f, 8f, 8, 8, 64, 64);

        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);

        String playerName = player.getName().getString();
        float nameX = x + 58;
        float nameY = y + 12;

        Color nameGlow = neonColor.getValue();
        nameGlow = new Color(nameGlow.getRed(), nameGlow.getGreen(), nameGlow.getBlue(),
                (int)(100 * animFactor * borderStrength));

        drawTextWithNeonGlow(matrices, playerName, nameX, nameY,
                Color.WHITE, nameGlow, animFactor);
    }

    /**
     * Draw text with a neon glow effect
     */
    private void drawTextWithNeonGlow(MatrixStack matrices, String text, float x, float y,
                                      Color textColor, Color glowColor, float animFactor) {
        float blurStrength = glowStrength.getValue().floatValue();
        if (blurStrength > 0.1f) {
            float blurRadius = 1f;
            Color blurColor = new Color(glowColor.getRed(), glowColor.getGreen(), glowColor.getBlue(),
                    (int)(glowColor.getAlpha() * blurStrength));

            FontUtil.regular_bold18.drawString(matrices, text, x + 1, y, blurColor.getRGB());
            FontUtil.regular_bold18.drawString(matrices, text, x - 1, y, blurColor.getRGB());
            FontUtil.regular_bold18.drawString(matrices, text, x, y + 1, blurColor.getRGB());
            FontUtil.regular_bold18.drawString(matrices, text, x, y - 1, blurColor.getRGB());
        }

        textColor = new Color(textColor.getRed(), textColor.getGreen(), textColor.getBlue(),
                (int)(255 * animFactor));
        FontUtil.regular_bold18.drawString(matrices, text, x, y, textColor.getRGB());
    }

    /**
     * Draw health bar with neon effects
     */
    private void drawHealthBar(MatrixStack matrices, float x, float y, float width, float height,
                               float healthPercent, float animFactor, float glowTimer, float damageFlash) {
        Color bgColor = new Color(20, 20, 35, (int)(150 * animFactor));
        RenderUtil.drawRoundedRectShader(matrices, x, y, width, height, height / 2,
                bgColor.getAlpha() / 255f, bgColor);

        if (healthPercent > 0) {
            float fillWidth = width * healthPercent;

            Color healthBaseColor = getHealthColor(healthPercent, animFactor);
            Color healthEndColor = ColorUtil.interpolateColorC(healthBaseColor, accentColor.getValue(), 0.3f);
            healthEndColor = ColorUtil.adjustColorAlpha(healthEndColor, healthBaseColor.getAlpha());

            RenderUtil.drawRoundedRectShader(matrices, x, y, fillWidth, height, height / 2,
                    healthBaseColor.getAlpha() / 255f, healthBaseColor, healthEndColor,
                    healthBaseColor, healthEndColor);

            float pulseSpeed = damageFlash > 0.1f ? 8.0f : 2.5f;
            float pulseAlpha = (float) (0.6f + 0.4f * Math.sin(glowTimer * pulseSpeed));
            float glowOpacity = (damageFlash > 0.1f ? damageFlash : 1.0f) *
                    glowStrength.getValue().floatValue() * pulseAlpha;

            Color glowColor = ColorUtil.interpolateColorC(healthBaseColor, Color.WHITE, 0.7f);
            glowColor = new Color(glowColor.getRed(), glowColor.getGreen(), glowColor.getBlue(),
                    (int)(120 * animFactor * glowOpacity));

            RenderUtil.drawRoundedRectShader(matrices, x, y - 1, fillWidth, height + 2,
                    (height + 2) / 2, glowColor.getAlpha() / 255f, glowColor);

            if (damageFlash <= 0.1f && healthPercent > 0.1f) {
                float shinePos = x + (fillWidth * ((glowTimer * 0.7f) % 1.0f));
                float shineWidth = Math.min(15, fillWidth / 4);

                if (shinePos - shineWidth < x + fillWidth && shinePos + shineWidth > x) {
                    Color shineColor1 = new Color(255, 255, 255, 0);
                    Color shineColor2 = new Color(255, 255, 255, (int)(120 * animFactor));

                    drawGradientRect(matrices,
                            Math.max(x, shinePos - shineWidth), y,
                            Math.min(shinePos, x + fillWidth), y + height,
                            shineColor1.getRGB(), shineColor2.getRGB());

                    drawGradientRect(matrices,
                            Math.max(shinePos, x), y,
                            Math.min(shinePos + shineWidth, x + fillWidth), y + height,
                            shineColor2.getRGB(), shineColor1.getRGB());
                }
            }
        }
    }

    /**
     * Draw player status information (health, distance, ping)
     */
    private void renderStatusInfo(MatrixStack matrices, float x, float y, float width, float height,
                                  PlayerEntity player, float healthBarY, float health, float maxHealth,
                                  float animFactor) {
        String healthText = getParent().getDecimalFormat().format(health) + " HP";
        float textY = healthBarY + 8;
        float textX = x + 58;

        Color healthColor = health < maxHealth / 4 ?
                new Color(255, 60, 60, (int)(255 * animFactor)) :
                new Color(180, 180, 180, (int)(255 * animFactor));

        FontUtil.regular16.drawString(matrices, healthText, textX, textY, healthColor.getRGB());

        float infoSpacing = 14;
        float infoY = textY + infoSpacing;

        if (showDistance.getValue()) {
            float distance = mc.player.distanceTo(player);
            String distanceText = getParent().getDecimalFormat().format(distance) + "m";

            Color distanceColor = new Color(180, 180, 180, (int)(255 * animFactor));
            FontUtil.regular16.drawString(matrices, distanceText, textX, infoY, distanceColor.getRGB());

            infoY += infoSpacing;
        }

        if (showPing.getValue()) {
            PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(player.getUuid());
            if (entry != null) {
                int ping = entry.getLatency();
                String pingText = ping + "ms";

                Color pingColor = getPingColor(ping, animFactor);
                FontUtil.regular16.drawString(matrices, pingText, textX, infoY, pingColor.getRGB());
            }
        }
    }

    /**
     * Draw player armor items with durability indicators
     */
    private void drawArmorItems(MatrixStack matrices, float x, float y, float width, float height,
                                PlayerEntity player, float animFactor) {
        List<ItemStack> armorItems = new ArrayList<>();
        for (ItemStack stack : player.getInventory().armor) {
            if (!stack.isEmpty()) {
                armorItems.add(stack);
            }
        }
        Collections.reverse(armorItems);

        if (!armorItems.isEmpty()) {
            float itemSize = 16;
            float itemX = x + width - 20 - (armorItems.size() * (itemSize + 2));
            float itemY = y + height - itemSize - 6;

            RenderSystem.enableDepthTest();

            for (ItemStack itemStack : armorItems) {
                Color itemBg = new Color(30, 30, 40, (int)(180 * animFactor));
                RenderUtil.drawRoundedRectShader(matrices, itemX - 1, itemY - 1,
                        itemSize + 2, itemSize + 2, 2f, itemBg.getAlpha() / 255f, itemBg);

                RenderSystem.setShaderColor(1f, 1f, 1f, animFactor);

                DrawContext context = new DrawContext(mc, mc.getBufferBuilders().getEntityVertexConsumers());
                context.drawItem(itemStack, (int)itemX, (int)itemY);

                if (itemStack.isDamageable() && itemStack.getDamage() > 0) {
                    float durabilityPct = 1.0f - ((float)itemStack.getDamage() / (float)itemStack.getMaxDamage());
                    drawDurabilityBar(matrices, itemX, itemY + itemSize - 1, itemSize, 2, durabilityPct, animFactor);
                }

                itemX += itemSize + 4;
            }

            RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
            RenderSystem.disableDepthTest();
        }
    }

    /**
     * Draw an item's durability bar
     */
    private void drawDurabilityBar(MatrixStack matrices, float x, float y, float width, float height,
                                   float durabilityPct, float animFactor) {
        Color barBg = new Color(40, 40, 40, (int)(200 * animFactor));
        RenderUtil.drawRoundedRectShader(matrices, x, y, width, height,
                height / 2f, barBg.getAlpha() / 255f, barBg);

        Color durabilityColor = ColorUtil.interpolateColorC(
                new Color(255, 30, 30, (int)(220 * animFactor)),
                new Color(30, 255, 30, (int)(220 * animFactor)),
                durabilityPct
        );

        float fillWidth = width * durabilityPct;
        if (fillWidth > 0) {
            RenderUtil.drawRoundedRectShader(matrices, x, y, fillWidth, height,
                    height / 2f, durabilityColor.getAlpha() / 255f, durabilityColor);
        }
    }

    /**
     * Draw the neon border around the HUD
     */
    private void drawNeonBorder(MatrixStack matrices, float x, float y, float width, float height,
                                float animFactor, float glowTimer) {
        float borderStrength = glowStrength.getValue().floatValue();

        float pulseAlpha = (float) (0.6f + 0.4f * Math.sin(glowTimer * 2));
        Color borderColor = neonColor.getValue();
        borderColor = new Color(borderColor.getRed(), borderColor.getGreen(), borderColor.getBlue(),
                (int)(170 * animFactor * borderStrength * pulseAlpha));

        drawRectOutline(matrices, x, y, width, height, BORDER_THICKNESS, borderColor);

        Color cornerColor = ColorUtil.interpolateColorC(neonColor.getValue(), accentColor.getValue(),
                (float) (0.5f + 0.5f * Math.sin(glowTimer * 1.5)));
        cornerColor = new Color(cornerColor.getRed(), cornerColor.getGreen(), cornerColor.getBlue(),
                (int)(200 * animFactor * borderStrength));

        float cornerSize = 6;
        float cornerThickness = BORDER_THICKNESS * 1.5f;

        drawCorner(matrices, x, y, cornerSize, cornerThickness, cornerColor, 0);
        drawCorner(matrices, x + width, y, cornerSize, cornerThickness, cornerColor, 1);
        drawCorner(matrices, x + width, y + height, cornerSize, cornerThickness, cornerColor, 2);
        drawCorner(matrices, x, y + height, cornerSize, cornerThickness, cornerColor, 3);
    }

    /**
     * Draw a single corner of the neon border
     */
    private void drawCorner(MatrixStack matrices, float x, float y, float size, float thickness,
                            Color color, int corner) {
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);

        BufferBuilder bufferBuilder = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS,
                VertexFormats.POSITION_COLOR);

        float x1, y1, x2, y2, x3, y3, x4, y4;

        switch (corner) {
            case 0: // Top left
                x1 = x;
                y1 = y;
                x2 = x + size;
                y2 = y;
                x3 = x + size;
                y3 = y + thickness;
                x4 = x;
                y4 = y + thickness;
                addQuad(bufferBuilder, matrix, x1, y1, x2, y2, x3, y3, x4, y4, color);

                x1 = x;
                y1 = y;
                x2 = x + thickness;
                y2 = y;
                x3 = x + thickness;
                y3 = y + size;
                x4 = x;
                y4 = y + size;
                addQuad(bufferBuilder, matrix, x1, y1, x2, y2, x3, y3, x4, y4, color);
                break;

            case 1: // Top right
                x1 = x;
                y1 = y;
                x2 = x;
                y2 = y + thickness;
                x3 = x - size;
                y3 = y + thickness;
                x4 = x - size;
                y4 = y;
                addQuad(bufferBuilder, matrix, x1, y1, x2, y2, x3, y3, x4, y4, color);

                x1 = x;
                y1 = y;
                x2 = x;
                y2 = y + size;
                x3 = x - thickness;
                y3 = y + size;
                x4 = x - thickness;
                y4 = y;
                addQuad(bufferBuilder, matrix, x1, y1, x2, y2, x3, y3, x4, y4, color);
                break;

            case 2: // Bottom right
                x1 = x;
                y1 = y;
                x2 = x - size;
                y2 = y;
                x3 = x - size;
                y3 = y - thickness;
                x4 = x;
                y4 = y - thickness;
                addQuad(bufferBuilder, matrix, x1, y1, x2, y2, x3, y3, x4, y4, color);

                x1 = x;
                y1 = y;
                x2 = x - thickness;
                y2 = y;
                x3 = x - thickness;
                y3 = y - size;
                x4 = x;
                y4 = y - size;
                addQuad(bufferBuilder, matrix, x1, y1, x2, y2, x3, y3, x4, y4, color);
                break;

            case 3: // Bottom left
                x1 = x;
                y1 = y;
                x2 = x + size;
                y2 = y;
                x3 = x + size;
                y3 = y - thickness;
                x4 = x;
                y4 = y - thickness;
                addQuad(bufferBuilder, matrix, x1, y1, x2, y2, x3, y3, x4, y4, color);

                x1 = x;
                y1 = y;
                x2 = x + thickness;
                y2 = y;
                x3 = x + thickness;
                y3 = y - size;
                x4 = x;
                y4 = y - size;
                addQuad(bufferBuilder, matrix, x1, y1, x2, y2, x3, y3, x4, y4, color);
                break;
        }

        BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
        RenderSystem.disableBlend();
    }

    /**
     * Draw a damage flash effect when player takes damage
     */
    private void drawDamageEffect(MatrixStack matrices, float x, float y, float width, float height,
                                  float damageFlash, float animFactor) {
        float cornerRadius = 3.0f;
        Color flashColor = new Color(255, 40, 40, (int)(70 * damageFlash * animFactor));

        RenderUtil.drawRoundedRectShader(matrices, x, y, width, height, cornerRadius,
                flashColor.getAlpha() / 255f, flashColor);

        float glowPulse = (float)(0.6f + 0.4f * Math.sin(damageFlash * 30));
        Color glowColor = new Color(255, 0, 0, (int)(100 * damageFlash * glowPulse * animFactor));

        drawRectOutline(matrices, x, y, width, height,
                BORDER_THICKNESS * (1f + damageFlash), glowColor);
    }

    /**
     * Draw scanlines effect
     */
    private void drawScanlines(MatrixStack matrices, float x, float y, float width, float height,
                               float animFactor, float glowTimer) {
        int scanInterval = 4;
        float scanOffset = (float) (glowTimer * 20) % scanInterval;
        int alpha = (int)(30 * animFactor);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);

        BufferBuilder bufferBuilder = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS,
                VertexFormats.POSITION_COLOR);
        Matrix4f matrix = matrices.peek().getPositionMatrix();

        for (float i = scanOffset; i < height; i += scanInterval) {
            float lineY = y + i;
            if (lineY >= y && lineY <= y + height) {
                bufferBuilder.vertex(matrix, x, lineY, 0)
                        .color(255, 255, 255, alpha);
                bufferBuilder.vertex(matrix, x + width, lineY, 0)
                        .color(255, 255, 255, alpha);
                bufferBuilder.vertex(matrix, x + width, lineY + 1, 0)
                        .color(255, 255, 255, alpha);
                bufferBuilder.vertex(matrix, x, lineY + 1, 0)
                        .color(255, 255, 255, alpha);
            }
        }

        BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
        RenderSystem.disableBlend();
    }

    /**
     * Draw digital glitch effect
     */
    private void drawDigitalEffect(MatrixStack matrices, float x, float y, float width, float height,
                                   float animFactor, float glowTimer) {
        int numGlitches = 5;
        float glitchHeight = 2;
        float glitchAlpha = (float)(0.3f + 0.2f * Math.sin(glowTimer * 5.7f));

        Color glitchColor = neonColor.getValue();
        glitchColor = new Color(glitchColor.getRed(), glitchColor.getGreen(), glitchColor.getBlue(),
                (int)(80 * animFactor * glitchAlpha));

        for (int i = 0; i < numGlitches; i++) {
            float seed = (glowTimer * 3.5f + i * 1.2f);
            float offsetY = (float)Math.sin(seed) * height / 2 + height / 2;
            float glitchWidth = (float)Math.cos(seed * 2.3f) * width / 2 + width / 2;
            float offsetX = (float)Math.sin(seed * 1.7f) * (width - glitchWidth) + x;

            if (offsetY > 0 && offsetY < height - glitchHeight) {
                RenderUtil.drawRect(matrices, offsetX, y + offsetY, offsetX + glitchWidth,
                        y + offsetY + glitchHeight, glitchColor.getRGB());
            }
        }
    }

    /**
     * Draw rectangle outline
     */
    private void drawRectOutline(MatrixStack matrices, float x, float y, float width, float height,
                                 float thickness, Color color) {
        RenderUtil.drawRect(matrices, x, y, x + width, y + thickness, color.getRGB());
        RenderUtil.drawRect(matrices, x, y + height - thickness, x + width, y + height, color.getRGB());
        RenderUtil.drawRect(matrices, x, y, x + thickness, y + height, color.getRGB());
        RenderUtil.drawRect(matrices, x + width - thickness, y, x + width, y + height, color.getRGB());
    }

    /**
     * Add a quad to a buffer builder
     */
    private void addQuad(BufferBuilder buffer, Matrix4f matrix,
                         float x1, float y1, float x2, float y2,
                         float x3, float y3, float x4, float y4, Color color) {
        buffer.vertex(matrix, x1, y1, 0)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
        buffer.vertex(matrix, x2, y2, 0)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
        buffer.vertex(matrix, x3, y3, 0)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
        buffer.vertex(matrix, x4, y4, 0)
                .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
    }

    /**
     * Draw a horizontal gradient rectangle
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
     * Get color based on health percentage
     */
    private Color getHealthColor(float healthPercent, float animFactor) {
        int alpha = (int)(255 * animFactor);

        if (healthPercent <= 0.2f) {
            return new Color(255, 40, 40, alpha);
        } else if (healthPercent <= 0.5f) {
            return ColorUtil.interpolateColorC(
                    new Color(255, 40, 40, alpha),
                    new Color(255, 215, 0, alpha),
                    (healthPercent - 0.2f) / 0.3f
            );
        } else {
            return ColorUtil.interpolateColorC(
                    new Color(255, 215, 0, alpha),
                    new Color(40, 255, 130, alpha),
                    (healthPercent - 0.5f) / 0.5f
            );
        }
    }

    /**
     * Get color based on ping value
     */
    private Color getPingColor(int ping, float animFactor) {
        int alpha = (int)(220 * animFactor);

        if (ping < 50) {
            return new Color(40, 255, 40, alpha);
        } else if (ping < 100) {
            return new Color(255, 215, 0, alpha);
        } else if (ping < 300) {
            return new Color(255, 160, 40, alpha);
        } else {
            return new Color(255, 40, 40, alpha);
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