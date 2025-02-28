package dev.px.leapfrog.UI.Hud.Impl;

import dev.px.leapfrog.Setting.Impl.*;
import dev.px.leapfrog.UI.Hud.API.Anchor;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.RenderUtil;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.awt.Color;
import java.util.*;

@Element.ElementInterface(name = "Potions", description = "Shows active potion effects", x = 5, y = 120, anchor = Anchor.TOP_RIGHT)
public class PotionsElement extends Element {

    // Settings
    private final BooleanSetting showIcons = new BooleanSetting("Show Icons", this, true);
    private final BooleanSetting showDuration = new BooleanSetting("Show Duration", this, true);
    private final BooleanSetting showAmplifier = new BooleanSetting("Show Amplifier", this, true);
    private final BooleanSetting colorizeBackground = new BooleanSetting("Colorize Background", this, true);
    private final NumberSetting backgroundOpacity = new NumberSetting("Background Opacity", this, 200, 0, 255, 0);
    private final NumberSetting spacing = new NumberSetting("Spacing", this, 2, 0, 10, 1);
    private final NumberSetting cornerRadius = new NumberSetting("Corner Radius", this, 4, 0, 10, 1f);
    private final NumberSetting iconSize = new NumberSetting("Icon Size", this, 18, 12, 24, 1,
            () -> showIcons.getValue());
    private final NumberSetting animationSpeed = new NumberSetting("Animation Speed", this, 300, 100, 1000, 0);

    // Potion effect tracking and animations
    private final Map<RegistryEntry<StatusEffect>, PotionEffectData> potionEffects = new HashMap<>();

    // Cached size for layout calculations
    private int maxWidth = 100;
    private int totalHeight = 0;

    public PotionsElement() {
        super();
        updateSize();
    }

    private void updateActiveEffects() {
        if (mc.player == null) return;

        Set<RegistryEntry<StatusEffect>> currentEffects = new HashSet<>();

        // Process current effects
        for (StatusEffectInstance effect : mc.player.getStatusEffects()) {
            RegistryEntry<StatusEffect> type = effect.getEffectType();
            currentEffects.add(type);

            // Add or update effect data
            PotionEffectData data = potionEffects.computeIfAbsent(type,
                    k -> new PotionEffectData(type, effect,
                            new Animation(() -> animationSpeed.getValue().floatValue(), false, Easing.CUBIC_OUT)));

            data.update(effect);
        }

        // Check for effects that have ended
        potionEffects.entrySet().removeIf(entry -> {
            if (!currentEffects.contains(entry.getKey()) && !entry.getValue().animation.getState()
                    && entry.getValue().animation.getAnimationFactor() <= 0.01) {
                return true; // Remove fully faded out effects
            } else if (!currentEffects.contains(entry.getKey()) && entry.getValue().animation.getState()) {
                // Start fade out animation
                entry.getValue().animation.setState(false);
                return false; // Keep animating out
            }
            return false;
        });

        updateSize();
    }

    private void updateSize() {
        if (potionEffects.isEmpty()) {
            setSize(new Vec2d(100, 20)); // Default size when no effects are active
            return;
        }

        // Calculate max width needed
        maxWidth = 100; // Minimum width

        for (PotionEffectData effect : potionEffects.values()) {
            // Calculate width based on text and settings
            int effectWidth = 10; // Base padding

            // Add icon width if enabled
            if (showIcons.getValue()) {
                effectWidth += iconSize.getValue().intValue() + 4; // Icon + padding
            }

            // Add name width
            String name = effect.getName();
            if (showAmplifier.getValue() && effect.getAmplifier() > 0) {
                name += " " + getRomanNumeral(effect.getAmplifier() + 1);
            }
            effectWidth += HUDFont.getStringWidth(name);

            // Add duration width if enabled
            if (showDuration.getValue()) {
                String duration = effect.getDurationString();
                effectWidth += HUDFont.getStringWidth(duration) + 5;
            }

            // Add padding
            effectWidth += 10;

            maxWidth = Math.max(maxWidth, effectWidth);
        }

        // Calculate total height
        int itemHeight = Math.max((int) HUDFont.getFontHeight("A"), showIcons.getValue() ?
                iconSize.getValue().intValue() : 0) + 6; // Text height or icon height + padding

        // Count visible effects (those with visible animation factor)
        int visibleEffects = 0;
        for (PotionEffectData effect : potionEffects.values()) {
            if (effect.animation.getAnimationFactor() > 0.01) {
                visibleEffects++;
            }
        }

        totalHeight = visibleEffects * itemHeight +
                (visibleEffects > 0 ? (visibleEffects - 1) * spacing.getValue().intValue() : 0);

        setSize(new Vec2d(maxWidth, Math.max(totalHeight, 20)));
    }

    @Override
    public void render(MatrixStack matrices, double mouseX, double mouseY, float delta) {
        if (mc.player == null) return;

        updateActiveEffects();

        if (potionEffects.isEmpty()) return;

        float x = (float) getPosition().x;
        float y = (float) getPosition().y;
        float width = maxWidth;
        int itemHeight = Math.max((int) HUDFont.getFontHeight("A"), showIcons.getValue() ?
                iconSize.getValue().intValue() : 0) + 6;

        // Sort potions by duration (shortest first)
        List<PotionEffectData> sortedEffects = new ArrayList<>(potionEffects.values());
        sortedEffects.sort(Comparator.comparingInt(PotionEffectData::getDuration));

        float currentY = y;

        // Draw each potion effect
        for (PotionEffectData effect : sortedEffects) {
            double animFactor = effect.animation.getAnimationFactor();
            if (animFactor <= 0.01) continue; // Skip fully invisible effects

            // Apply animation scaling to height
            float animatedHeight = (float) (itemHeight * animFactor);
            float offsetY = (float) ((itemHeight - animatedHeight) / 2);

            // Apply animation to opacity
            int alpha = (int) (backgroundOpacity.getValue().intValue() * animFactor);

            // Draw background with potion color if enabled
            Color bgColor = colorizeBackground.getValue() ?
                    getColorForPotion(effect.getStatusEffect(), alpha) :
                    new Color(30, 30, 30, alpha);

            // Draw background with RenderUtil
            RenderUtil.drawHUDElement(
                    matrices,
                    x, currentY + offsetY,
                    width, animatedHeight,
                    cornerRadius.getValue().floatValue(),
                    alpha / 255.0f
            );

            // Only draw content if animation is substantial
            if (animFactor > 0.3) {
                float contentAlpha = (float) (animFactor * 255);

                float contentX = x + 4;

                // Draw icon if enabled
                if (showIcons.getValue()) {
                    float iconSizeVal = iconSize.getValue().floatValue();
                    float iconY = currentY + offsetY + (animatedHeight - iconSizeVal) / 2;

                    // Draw icon background for better visibility
                    int iconPadding = 1;
                    RenderUtil.drawRect(
                            matrices,
                            contentX - iconPadding, iconY - iconPadding,
                            contentX + iconSizeVal + iconPadding, iconY + iconSizeVal + iconPadding,
                            new Color(0, 0, 0, (int) (contentAlpha * 0.3f)).getRGB()
                    );

                    // Draw the potion icon using RenderUtil
                    StatusEffect statusEffect = effect.getStatusEffect().value();
                    String effectName = statusEffect.getTranslationKey().replace("effect.minecraft.", "");
                    Identifier iconTexture = Identifier.of("textures/mob_effect/" + effectName + ".png");

                    RenderUtil.drawTexturedRect(
                            matrices,
                            iconTexture,
                            contentX,
                            iconY,
                            iconSizeVal,
                            iconSizeVal
                    );

                    contentX += iconSizeVal + 5;
                }

                // Prepare effect name
                String name = effect.getName();
                if (showAmplifier.getValue() && effect.getAmplifier() > 0) {
                    name += " " + getRomanNumeral(effect.getAmplifier() + 1);
                }

                // Calculate text y position (centered vertically)
                float textY = currentY + offsetY + (animatedHeight - HUDFont.getFontHeight(name)) / 2;

                // Draw effect name
                HUDFont.drawString(
                        matrices,
                        name,
                        contentX,
                        textY,
                        new Color(255, 255, 255, (int) contentAlpha).getRGB()
                );

                // Draw duration if enabled
                if (showDuration.getValue()) {
                    String duration = effect.getDurationString();
                    float durationWidth = HUDFont.getStringWidth(duration);

                    // Draw duration right-aligned
                    HUDFont.drawString(
                            matrices,
                            duration,
                            x + width - durationWidth - 4,
                            textY,
                            new Color(200, 200, 200, (int) contentAlpha).getRGB()
                    );
                }
            }

            // Move down for the next effect
            currentY += animatedHeight + spacing.getValue().floatValue();
        }
    }

    /**
     * Get a color based on the potion effect type
     */
    private Color getColorForPotion(RegistryEntry<StatusEffect> effectEntry, int alpha) {
        StatusEffect effect = effectEntry.value();
        int color = effect.getColor();

        // Make sure we have a valid color
        if (color == 0) color = 0x385DC6; // Default blue

        // Extract RGB components
        int r = (color >> 16) & 0xFF;
        int g = (color >> 8) & 0xFF;
        int b = color & 0xFF;

        // Create color with specified alpha
        return new Color(r, g, b, alpha);
    }

    /**
     * Format duration string manually since StatusEffectUtil.durationToString is not available
     */
    private String formatDuration(int ticks) {
        if (ticks <= 0) return "**:**";

        int seconds = ticks / 20;
        int minutes = seconds / 60;
        seconds %= 60;

        return String.format("%02d:%02d", minutes, seconds);
    }

    /**
     * Convert a number to Roman numeral (for potion amplifier)
     */
    private String getRomanNumeral(int number) {
        if (number <= 0) return "";
        if (number >= 40) return number + ""; // Fall back to regular number for very high values

        String[] romanNumerals = {"", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X",
                "XI", "XII", "XIII", "XIV", "XV", "XVI", "XVII", "XVIII", "XIX", "XX",
                "XXI", "XXII", "XXIII", "XXIV", "XXV", "XXVI", "XXVII", "XXVIII", "XXIX", "XXX",
                "XXXI", "XXXII", "XXXIII", "XXXIV", "XXXV", "XXXVI", "XXXVII", "XXXVIII", "XXXIX"};

        return romanNumerals[number];
    }

    /**
     * Class to track potion effect data and animation state
     */
    private class PotionEffectData {
        private final RegistryEntry<StatusEffect> statusEffect;
        private StatusEffectInstance effect;
        private final Animation animation;
        private long lastUpdateTime;

        public PotionEffectData(RegistryEntry<StatusEffect> statusEffect, StatusEffectInstance effect, Animation animation) {
            this.statusEffect = statusEffect;
            this.effect = effect;
            this.animation = animation;
            this.lastUpdateTime = System.currentTimeMillis();

            // Start fade-in animation
            animation.setState(true);
        }

        public void update(StatusEffectInstance newEffect) {
            this.effect = newEffect;
            this.lastUpdateTime = System.currentTimeMillis();

            if (!animation.getState()) {
                // Resurrect the animation if it was fading out
                animation.setState(true);
            }
        }

        public RegistryEntry<StatusEffect> getStatusEffect() {
            return statusEffect;
        }

        public int getDuration() {
            return effect.getDuration();
        }

        public int getAmplifier() {
            return effect.getAmplifier();
        }

        public String getName() {
            StatusEffect effectValue = statusEffect.value();
            return effectValue.getName().getString();
        }

        public String getDurationString() {
            return formatDuration(effect.getDuration());
        }
    }
}