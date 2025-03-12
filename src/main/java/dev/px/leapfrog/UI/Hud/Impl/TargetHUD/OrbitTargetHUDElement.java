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
import org.joml.Vector2f;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Orbit Target HUD - A vibrant, modern HUD with circular elements and colorful accents
 */
public class OrbitTargetHUDElement extends BaseTargetHUD {

    private static final float WIDTH = 180;
    private static final float HEIGHT = 65;

    private final NumberSetting backgroundOpacity = new NumberSetting("Background Opacity", this, 160, 0, 255, 1);
    private final BooleanSetting showArmor = new BooleanSetting("Show Armor", this, true);
    private final BooleanSetting orbitAnimation = new BooleanSetting("Orbit Animation", this, true);
    private final NumberSetting orbitSpeed = new NumberSetting("Orbit Speed", this, 1.0, 0.1, 3.0, 0.1);
    private final ColorSetting primaryColor = new ColorSetting("Primary Color", this, new Color(85, 85, 255));
    private final ColorSetting secondaryColor = new ColorSetting("Secondary Color", this, new Color(255, 85, 255));

    private final List<BackgroundDot> backgroundDots = new ArrayList<>();
    private static final int BACKGROUND_DOT_COUNT = 8;
    private final Random random = new Random();

    public OrbitTargetHUDElement(String name, TargetHudElement parent) {
        super(name, parent);
        HUDFont = FontUtil.regular16;
        initBackgroundDots();
    }

    /**
     * Initialize the background dots with random positions and velocities
     */
    private void initBackgroundDots() {
        for (int i = 0; i < BACKGROUND_DOT_COUNT; i++) {
            backgroundDots.add(new BackgroundDot());
        }
    }

    @Override
    public void render(MatrixStack matrices, float x, float y, float width, float height,
                       float animFactor, LivingEntity target,
                       float animatedHealth, float damageFlash, float glowTimer) {
        if (target == null) return;

        int alpha = (int) (backgroundOpacity.getValue().intValue() * animFactor);
        alpha = MathHelper.clamp(alpha, 0, 255);

        float centerX = x + width / 2;
        float centerY = y + height / 2;

        updateBackgroundDots(x, y, width, height, glowTimer);
        drawOrbitBackground(matrices, x, y, width, height, centerX, centerY, animFactor, glowTimer);
        drawBackgroundDots(matrices, x, y, width, height, animFactor);

        float headRadius = 16;
        float headSize = headRadius * 2;
        float headX = x + 28 - headRadius;
        float headY = centerY - headRadius;

        Color headBgColor = new Color(30, 30, 30, alpha);
        drawFilledCircle(matrices, x + 28, centerY, headRadius + 2, headBgColor);

        if (target instanceof PlayerEntity playerEntity) {
            DrawContext context = new DrawContext(mc, mc.getBufferBuilders().getEntityVertexConsumers());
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

            drawOrbits(matrices, x + 28, centerY, glowTimer, animFactor);

            String playerName = playerEntity.getName().getString();
            float nameX = x + 56;
            float nameY = y + 12;

            FontUtil.regular_bold18.drawString(matrices, playerName, nameX, nameY,
                    new Color(255, 255, 255, (int)(255 * animFactor)).getRGB());

            float health = target.getHealth();
            float maxHealth = target.getMaxHealth();
            float healthPercent = MathHelper.clamp(animatedHealth / maxHealth, 0, 1);

            float barX = nameX;
            float barY = nameY + FontUtil.regular_bold18.getFontHeight(playerName) + 4;
            float barWidth = width - 66;
            float barHeight = 5;

            String healthText = getParent().getDecimalFormat().format(health) + " HP";
            Color healthColor = getHealthColor(healthPercent, animFactor);

            float textY = barY + barHeight + 2;
            FontUtil.regular16.drawString(matrices, healthText, barX, textY,
                    healthColor.getRGB());

            float infoSpacing = 4;
            float infoY = textY + FontUtil.regular16.getFontHeight(healthText) + infoSpacing;

            Color barBgColor = new Color(40, 40, 40, alpha);
            RenderUtil.drawRoundedRectShader(matrices, barX, barY, barWidth, barHeight,
                    barHeight/2, barBgColor.getAlpha() / 255f, barBgColor);

            if (healthPercent > 0) {
                float fillWidth = barWidth * healthPercent;

                Color color1 = interpolateColors(primaryColor.getValue(), secondaryColor.getValue(),
                        (float)Math.sin(glowTimer * 2) * 0.5f + 0.5f, animFactor);
                Color color2 = interpolateColors(secondaryColor.getValue(), primaryColor.getValue(),
                        (float)Math.sin(glowTimer * 2) * 0.5f + 0.5f, animFactor);

                RenderUtil.drawRoundedRectShader(matrices, barX, barY, fillWidth, barHeight,
                        barHeight/2, color1.getAlpha() / 255f, color1, color2, color1, color2);

                if (glowTimer % 1.0 < 0.5 && fillWidth > 10) {
                    float shinePos = barX + (fillWidth * ((glowTimer * 2) % 1.0f));
                    float shineWidth = Math.min(20, fillWidth / 4);

                    Color shineColor1 = new Color(255, 255, 255, (int)(120 * animFactor));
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
                float itemY = y + height - itemSize - 6;
                float startX = x + 56;
                float padding = 2;

                for (int i = 0; i < armorItems.size(); i++) {
                    ItemStack itemStack = armorItems.get(i);
                    float itemX = startX + (itemSize + padding) * i;

                    drawFilledCircle(matrices, itemX + itemSize/2, itemY + itemSize/2, itemSize/2,
                            new Color(30, 30, 30, alpha));

                    RenderSystem.enableDepthTest();
                    RenderSystem.setShaderColor(1f, 1f, 1f, animFactor);

                    DrawContext context2 = new DrawContext(mc, mc.getBufferBuilders().getEntityVertexConsumers());
                    context2.drawItem(itemStack, (int)itemX, (int)itemY);

                    RenderSystem.disableDepthTest();

                    if (itemStack.isDamageable() && itemStack.getDamage() > 0) {
                        float durabilityPct = 1.0f - ((float)itemStack.getDamage() / (float)itemStack.getMaxDamage());
                        Color durabilityColor = ColorUtil.interpolateColorC(
                                new Color(255, 60, 60, (int)(200 * animFactor)),
                                new Color(60, 255, 60, (int)(200 * animFactor)),
                                durabilityPct);

                        float arcRadius = itemSize/2 + 1;
                        float arcStart = -90;
                        float arcEnd = arcStart + 360 * durabilityPct;

                        drawArc(matrices, itemX + itemSize/2, itemY + itemSize/2, arcRadius, arcStart, arcEnd, 2f, durabilityColor);
                    }
                }
            }

            if (getParent().getPulseOnDamage().getValue() && damageFlash > 0.1f) {
                float pulse = damageFlash * 0.3f;
                drawPulseEffect(matrices, x + 28, centerY, headRadius + 20 * pulse,
                        new Color(255, 60, 60, (int)(120 * damageFlash * animFactor)));
            }
        }
    }

    /**
     * Updates the background dots' positions
     */
    private void updateBackgroundDots(float x, float y, float width, float height, float glowTimer) {
        for (BackgroundDot dot : backgroundDots) {
            dot.update(x, y, width, height, glowTimer);
        }
    }

    /**
     * Draws the animated background dots
     */
    private void drawBackgroundDots(MatrixStack matrices, float x, float y, float width, float height, float animFactor) {
        for (BackgroundDot dot : backgroundDots) {
            Color dotColor = ColorUtil.interpolateColorC(
                    secondaryColor.getValue(),
                    primaryColor.getValue(),
                    dot.colorFactor);

            dotColor = new Color(
                    dotColor.getRed(),
                    dotColor.getGreen(),
                    dotColor.getBlue(),
                    (int)(dotColor.getAlpha() * dot.opacity * animFactor)
            );

            drawFilledCircle(matrices,
                    x + dot.position.x,
                    y + dot.position.y,
                    dot.size,
                    dotColor);
        }
    }

    /**
     * Draws the background elements with orbit effect
     */
    private void drawOrbitBackground(MatrixStack matrices, float x, float y, float width, float height,
                                     float centerX, float centerY, float animFactor, float glowTimer) {
        int alpha = (int)(backgroundOpacity.getValue().intValue() * animFactor);
        alpha = MathHelper.clamp(alpha, 0, 255);

        float cornerRadius = 12.0f;

        Color bgColor = new Color(20, 20, 25, alpha);
        Color bgColorDarker = new Color(15, 15, 20, alpha);

        RenderUtil.drawRoundedRectShader(matrices, x, y, width, height, cornerRadius,
                bgColor.getAlpha() / 255f, bgColor, bgColor, bgColorDarker, bgColorDarker);

        Color accentColor = ColorUtil.interpolateColorC(
                primaryColor.getValue(),
                secondaryColor.getValue(),
                (float)Math.sin(glowTimer * 1.5) * 0.5f + 0.5f
        );
        accentColor = new Color(accentColor.getRed(), accentColor.getGreen(), accentColor.getBlue(), alpha / 4);

        Color orbitColor = new Color(40, 40, 60, alpha);
        drawCircleOutline(matrices, x + 28, centerY, HEIGHT/2 - 22, 0.75f, orbitColor);
        drawCircleOutline(matrices, x + 28, centerY, HEIGHT/2 - 15, 0.75f, orbitColor);
        drawCircleOutline(matrices, x + 28, centerY, HEIGHT/2 - 8, 0.75f, orbitColor);

        if (orbitAnimation.getValue()) {
            float trailFactor = 0.4f;
            for (int i = 0; i < 8; i++) {
                float trailAlpha = trailFactor - (i * (trailFactor / 8));
                if (trailAlpha <= 0) continue;

                float trailAngle = (float) ((glowTimer * orbitSpeed.getValue().floatValue() * 0.7) * Math.PI * 2) - (i * 0.3f);
                float trailX = x + 28 + (float)Math.cos(trailAngle) * (HEIGHT/2 - 8);
                float trailY = centerY + (float)Math.sin(trailAngle) * (HEIGHT/2 - 8);
                float size = 2f - (i * 0.2f);

                Color trailColor = ColorUtil.adjustColorAlpha(
                        secondaryColor.getValue(),
                        (int)(alpha * trailAlpha)
                );
                drawFilledCircle(matrices, trailX, trailY, size, trailColor);
            }

            float glowSize = 1.5f + (float)Math.sin(glowTimer * 2) * 0.5f;
            Color glowColor = ColorUtil.adjustColorAlpha(accentColor, alpha / 3);
            drawFilledCircle(matrices, x + width - 12, centerY, glowSize * 2, glowColor);
            drawFilledCircle(matrices, x + 12, centerY, glowSize * 1.5f, glowColor);
            drawFilledCircle(matrices, centerX, y + 12, glowSize * 1.5f, glowColor);
            drawFilledCircle(matrices, centerX, y + height - 12, glowSize * 1.5f, glowColor);
        }
    }

    /**
     * Draws orbiting elements around the player head
     */
    private void drawOrbits(MatrixStack matrices, float centerX, float centerY, float glowTimer, float animFactor) {
        if (!orbitAnimation.getValue()) return;

        float speed = orbitSpeed.getValue().floatValue();

        float orbit1Angle = (float) ((glowTimer * speed * 0.7) * Math.PI * 2);
        float orbit2Angle = (float) (-(glowTimer * speed * 0.5) * Math.PI * 2);
        float orbit3Angle = (float) ((glowTimer * speed * 0.3) * Math.PI * 2);

        float orbit1Radius = 26;
        float orbit1X = centerX + (float)Math.cos(orbit1Angle) * orbit1Radius;
        float orbit1Y = centerY + (float)Math.sin(orbit1Angle) * orbit1Radius;
        drawOrbitNode(matrices, orbit1X, orbit1Y, 4f, primaryColor.getValue(), animFactor);

        float orbit2Radius = 32;
        float orbit2X = centerX + (float)Math.cos(orbit2Angle) * orbit2Radius;
        float orbit2Y = centerY + (float)Math.sin(orbit2Angle) * orbit2Radius;
        drawOrbitNode(matrices, orbit2X, orbit2Y, 3f, secondaryColor.getValue(), animFactor);

        float orbit3Radius = 38;
        float orbit3X = centerX + (float)Math.cos(orbit3Angle) * orbit3Radius;
        float orbit3Y = centerY + (float)Math.sin(orbit3Angle) * orbit3Radius;
        drawOrbitNode(matrices, orbit3X, orbit3Y, 2.5f,
                ColorUtil.interpolateColorC(primaryColor.getValue(), secondaryColor.getValue(), 0.5f),
                animFactor);
    }

    /**
     * Draws a single orbiting node
     */
    private void drawOrbitNode(MatrixStack matrices, float x, float y, float size, Color color, float animFactor) {
        Color nodeColor = ColorUtil.adjustColorAlpha(color, (int)(color.getAlpha() * animFactor));
        drawFilledCircle(matrices, x, y, size, nodeColor);

        Color glowColor = ColorUtil.adjustColorAlpha(color, (int)(color.getAlpha() * animFactor * 0.5f));
        drawFilledCircle(matrices, x, y, size * 1.5f, glowColor);
    }

    /**
     * Draws a pulse effect (expanding circle)
     */
    private void drawPulseEffect(MatrixStack matrices, float centerX, float centerY, float radius, Color color) {
        drawCircleOutline(matrices, centerX, centerY, radius, 2f, color);
    }

    /**
     * Draws a filled circle
     */
    private void drawFilledCircle(MatrixStack matrices, float x, float y, float radius, Color color) {
        int segments = Math.max(20, (int)(radius * 2));
        float angleStep = (float) (2 * Math.PI / segments);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);

        BufferBuilder bufferBuilder = Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLE_FAN,
                VertexFormats.POSITION_COLOR);
        Matrix4f matrix = matrices.peek().getPositionMatrix();

        bufferBuilder.vertex(matrix, x, y, 0).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());

        for (int i = 0; i <= segments; i++) {
            float angle = i * angleStep;
            float vertX = x + (float)Math.cos(angle) * radius;
            float vertY = y + (float)Math.sin(angle) * radius;
            bufferBuilder.vertex(matrix, vertX, vertY, 0)
                    .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
        }

        BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
        RenderSystem.disableBlend();
    }

    /**
     * Draws a circle outline
     */
    private void drawCircleOutline(MatrixStack matrices, float x, float y, float radius, float thickness, Color color) {
        int segments = Math.max(20, (int)(radius * 2));
        float angleStep = (float) (2 * Math.PI / segments);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);

        BufferBuilder bufferBuilder = Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLE_STRIP,
                VertexFormats.POSITION_COLOR);
        Matrix4f matrix = matrices.peek().getPositionMatrix();

        for (int i = 0; i <= segments; i++) {
            float angle = i * angleStep;
            float cos = (float)Math.cos(angle);
            float sin = (float)Math.sin(angle);

            float outerX = x + cos * (radius + thickness/2);
            float outerY = y + sin * (radius + thickness/2);
            float innerX = x + cos * (radius - thickness/2);
            float innerY = y + sin * (radius - thickness/2);

            bufferBuilder.vertex(matrix, outerX, outerY, 0)
                    .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
            bufferBuilder.vertex(matrix, innerX, innerY, 0)
                    .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
        }

        BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
        RenderSystem.disableBlend();
    }

    /**
     * Draws an arc (partial circle)
     */
    private void drawArc(MatrixStack matrices, float x, float y, float radius,
                         float startAngleDegrees, float endAngleDegrees, float thickness, Color color) {
        float startAngle = (float)Math.toRadians(startAngleDegrees);
        float endAngle = (float)Math.toRadians(endAngleDegrees);

        int segments = Math.max(1, (int)((endAngleDegrees - startAngleDegrees) / 5));
        float angleStep = (endAngle - startAngle) / segments;

        for (int i = 0; i < segments; i++) {
            float angle1 = startAngle + i * angleStep;
            float angle2 = startAngle + (i + 1) * angleStep;

            float x1 = x + (float)Math.cos(angle1) * radius;
            float y1 = y + (float)Math.sin(angle1) * radius;
            float x2 = x + (float)Math.cos(angle2) * radius;
            float y2 = y + (float)Math.sin(angle2) * radius;

            RenderUtil.drawLine(matrices, x1, y1, x2, y2, thickness, color.getRGB());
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
     * Get color based on health percentage
     */
    private Color getHealthColor(float healthPercent, float animFactor) {
        int alpha = (int)(255 * animFactor);
        alpha = MathHelper.clamp(alpha, 0, 255);

        if (healthPercent <= 0.2f) {
            return new Color(255, 60, 60, alpha);
        } else if (healthPercent <= 0.5f) {
            return new Color(255, 200, 40, alpha);
        } else {
            return new Color(60, 255, 100, alpha);
        }
    }

    /**
     * Get color based on ping value
     */
    private Color getPingColor(int ping, float animFactor) {
        int alpha = (int)(255 * animFactor);
        alpha = MathHelper.clamp(alpha, 0, 255);

        if (ping < 50) {
            return new Color(60, 255, 60, alpha);
        } else if (ping < 100) {
            return new Color(255, 255, 60, alpha);
        } else if (ping < 300) {
            return new Color(255, 160, 60, alpha);
        } else {
            return new Color(255, 60, 60, alpha);
        }
    }

    /**
     * Interpolate between colors with alpha adjustment
     */
    private Color interpolateColors(Color color1, Color color2, float factor, float alphaFactor) {
        Color interpolated = ColorUtil.interpolateColorC(color1, color2, factor);
        return new Color(
                interpolated.getRed(),
                interpolated.getGreen(),
                interpolated.getBlue(),
                (int)(interpolated.getAlpha() * alphaFactor)
        );
    }

    @Override
    public float getWidth() {
        return WIDTH;
    }

    @Override
    public float getHeight() {
        return HEIGHT;
    }

    /**
     * A class representing an animated background dot
     */
    private class BackgroundDot {
        private final Vector2f position;
        private final Vector2f velocity;
        private float size;
        private float opacity;
        private float colorFactor;
        private float angle;
        private float angularVelocity;

        public BackgroundDot() {
            this.position = new Vector2f(0, 0);
            this.velocity = new Vector2f(
                    random.nextFloat() * 0.6f - 0.3f,
                    random.nextFloat() * 0.6f - 0.3f
            );
            this.size = 1.5f + random.nextFloat() * 2.5f;
            this.opacity = 0.2f + random.nextFloat() * 0.6f;
            this.colorFactor = random.nextFloat();
            this.angle = random.nextFloat() * 360f;
            this.angularVelocity = (random.nextFloat() * 0.4f + 0.1f) * (random.nextBoolean() ? 1 : -1);

            resetPosition(0, 0, WIDTH, HEIGHT);
        }

        /**
         * Reset the position of this dot within the bounds
         */
        private void resetPosition(float x, float y, float width, float height) {
            position.x = x + random.nextFloat() * width;
            position.y = y + random.nextFloat() * height;
        }

        /**
         * Update the position and appearance of this dot
         */
        public void update(float x, float y, float width, float height, float glowTimer) {
            position.x += velocity.x;
            position.y += velocity.y;

            angle += angularVelocity;
            if (angle > 360) angle -= 360;
            if (angle < 0) angle += 360;

            float wobble = (float)Math.sin(angle * Math.PI / 180) * 0.5f;
            size = 1.5f + wobble;

            colorFactor = (colorFactor + 0.005f) % 1.0f;

            opacity = 0.2f + 0.6f * ((float)Math.sin(glowTimer * 1.5 + angle) * 0.5f + 0.5f);

            if (position.x < 0 || position.x > width) {
                velocity.x = -velocity.x;
            }

            if (position.y < 0 || position.y > height) {
                velocity.y = -velocity.y;
            }

            if (position.x < -20 || position.x > width + 20 ||
                    position.y < -20 || position.y > height + 20) {
                resetPosition(x, y, width, height);
            }
        }
    }
}