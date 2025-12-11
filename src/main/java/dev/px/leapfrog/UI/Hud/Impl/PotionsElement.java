package dev.px.leapfrog.UI. Hud. Impl;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event. Render.Screen.RenderPotionOverlayEvent;
import dev.px.leapfrog. Leapfrog;
import dev.px.leapfrog. Setting. Impl.*;
import dev.px.leapfrog.UI.Hud.API.DummyRenderer;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog. Util.Math.Vector. Immutable.Vec2d;
import dev.px.leapfrog.Util. Render.NanoVG.NanoVGRenderer;
import dev.px. leapfrog.Util. Render.RenderUtil;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation. Easing;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;

import java.awt. Color;
import java.util.*;

@Element. ElementInterface(
        name = "Potions",
        description = "Shows active potion effects",
        x = 5,
        y = 120
)
public class PotionsElement extends Element implements DummyRenderer {

    // Settings -> only keep potion-specific settings, backgrounds are handled globally
    private final BooleanSetting showIcons = new BooleanSetting("Show Icons", this, true);
    private final BooleanSetting showDuration = new BooleanSetting("Show Duration", this, true);
    private final BooleanSetting showAmplifier = new BooleanSetting("Show Amplifier", this, true);
    private final BooleanSetting colorizeBackground = new BooleanSetting("Colorize Background", this, false);
    private final NumberSetting spacing = new NumberSetting("Spacing", this, 2, 0, 10, 1);
    private final NumberSetting iconSize = new NumberSetting("Icon Size", this, 18, 12, 24, 1,
            () -> ! showIcons.getValue());
    private final NumberSetting animationSpeed = new NumberSetting("Animation Speed", this, 300, 100, 1000, 0);
    private final BooleanSetting hideIngameOverlay = new BooleanSetting("Hide Game overlay", this, true);

    private final Map<RegistryEntry<StatusEffect>, PotionEffectData> potionEffects = new HashMap<>();

    // Dummy data for preview
    private final List<DummyPotionEffect> dummyEffects = Arrays.asList(
            new DummyPotionEffect("Speed", 2, 145, new Color(124, 175, 198)),
            new DummyPotionEffect("Regeneration", 1, 89, new Color(205, 92, 171)),
            new DummyPotionEffect("Strength", 0, 234, new Color(147, 36, 36))
    );

    private int maxWidth = 100;
    private int totalHeight = 0;


    public PotionsElement() {
        super();
        updateSize();
    }


    private void updateActiveEffects() {
        if (mc.player == null) return;

        Set<RegistryEntry<StatusEffect>> currentEffects = new HashSet<>();

        for (StatusEffectInstance effect : mc.player.getStatusEffects()) {
            RegistryEntry<StatusEffect> type = effect.getEffectType();
            currentEffects.add(type);

            PotionEffectData data = potionEffects.computeIfAbsent(type,
                    k -> new PotionEffectData(type, effect,
                            new Animation(() -> animationSpeed.getValue().floatValue(), false, Easing.CUBIC_OUT)));

            data.update(effect);
        }

        potionEffects.entrySet().removeIf(entry -> {
            if (!currentEffects.contains(entry.getKey()) && !entry.getValue().animation.getState()
                    && entry.getValue().animation.getAnimationFactor() <= 0.01) {
                return true;
            } else if (! currentEffects.contains(entry. getKey()) && entry.getValue().animation.getState()) {
                entry.getValue().animation.setState(false);
                return false;
            }
            return false;
        });

        updateSize();
    }

    private void updateSize() {
        if (potionEffects.isEmpty()) {
            setSize(new Vec2d(100, 20));
            return;
        }

        maxWidth = 100;

        for (PotionEffectData effect : potionEffects. values()) {
            int effectWidth = 10;

            if (showIcons.getValue()) {
                effectWidth += iconSize.getValue().intValue() + 4;
            }

            String name = effect.getName();
            if (showAmplifier.getValue() && effect.getAmplifier() > 0) {
                name += " " + getRomanNumeral(effect.getAmplifier() + 1);
            }
            effectWidth += getTextWidth(name);

            if (showDuration.getValue()) {
                String duration = effect.getDurationString();
                effectWidth += getTextWidth(duration) + 5;
            }

            effectWidth += 10;

            maxWidth = Math.max(maxWidth, effectWidth);
        }

        int itemHeight = Math.max((int) getTextHeight("A"), showIcons.getValue() ?
                iconSize.getValue().intValue() : 0) + 6;

        int visibleEffects = 0;
        for (PotionEffectData effect : potionEffects. values()) {
            if (effect.animation.getAnimationFactor() > 0.01) {
                visibleEffects++;
            }
        }

        totalHeight = visibleEffects * itemHeight +
                (visibleEffects > 0 ? (visibleEffects - 1) * spacing.getValue().intValue() : 0);

        setSize(new Vec2d(maxWidth, Math.max(totalHeight, 20)));
    }

    private void updateDummySize() {
        maxWidth = 100;

        for (DummyPotionEffect effect : dummyEffects) {
            int effectWidth = 10;

            if (showIcons.getValue()) {
                effectWidth += iconSize.getValue().intValue() + 4;
            }

            String name = effect.name;
            if (showAmplifier.getValue() && effect.amplifier > 0) {
                name += " " + getRomanNumeral(effect.amplifier + 1);
            }
            effectWidth += getTextWidth(name);

            if (showDuration. getValue()) {
                String duration = formatDuration(effect. durationSeconds * 20);
                effectWidth += getTextWidth(duration) + 5;
            }

            effectWidth += 10;

            maxWidth = Math.max(maxWidth, effectWidth);
        }

        int itemHeight = Math.max((int) getTextHeight("A"), showIcons.getValue() ?
                iconSize.getValue().intValue() : 0) + 6;

        totalHeight = dummyEffects. size() * itemHeight +
                (dummyEffects.size() - 1) * spacing.getValue().intValue();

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
        int itemHeight = Math.max((int) getTextHeight("A"), showIcons.getValue() ?
                iconSize.getValue().intValue() : 0) + 6;

        List<PotionEffectData> sortedEffects = new ArrayList<>(potionEffects.values());
        sortedEffects.sort(Comparator.comparingInt(PotionEffectData:: getDuration));

        float currentY = y;

        for (PotionEffectData effect : sortedEffects) {
            double animFactor = effect.animation.getAnimationFactor();
            if (animFactor <= 0.01) continue;

            float animatedHeight = (float) (itemHeight * animFactor);
            float offsetY = (float) ((itemHeight - animatedHeight) / 2);

            // Background rendering - handle colorized vs global backgrounds
            if (colorizeBackground.getValue()) {
                renderColorizedPotionBackground(matrices, x, currentY + offsetY, width, animatedHeight,
                        effect.getStatusEffect(), (float) animFactor);
            } else {
                // Use the global background system directly
                renderBackground(matrices, x, currentY + offsetY, width, animatedHeight);
            }

            // Content rendering
            if (animFactor > 0.3) {
                renderPotionContent(matrices, effect, x, currentY + offsetY, width, animatedHeight, (float) animFactor);
            }

            currentY += animatedHeight + spacing.getValue().floatValue();
        }
    }

    /**
     * Renders colorized backgrounds that respect the global background type but use potion colors
     */
    private void renderColorizedPotionBackground(MatrixStack matrices, float x, float y, float width, float height,
                                                 RegistryEntry<StatusEffect> effectEntry, float animFactor) {
        BackgroundSettings backgroundSettings = BackgroundManager.getElementBackgroundSettings();

        if (! backgroundSettings.enabled) return;

        Color potionColor = getColorForPotion(effectEntry, (int)(backgroundSettings.alpha * animFactor));
        float alpha = (backgroundSettings.alpha * animFactor) / 255.0f;

        switch (backgroundSettings.type) {
            case NONE:
                break;

            case HUD_SHADER:
                // For HUD shader, we'll use the regular method since it doesn't support custom colors easily
                // You could extend RenderUtil.drawHUDElement to accept a color tint if needed
                RenderUtil.drawHUDElement(matrices, x, y, width, height, backgroundSettings.radius, alpha * 255f);
                break;

            case BLURRY:
                // Use the potion color instead of the default dark color for blurry backgrounds
                RenderUtil.drawRoundedBlur(matrices, x, y, width, height, backgroundSettings.radius,
                        potionColor, backgroundSettings.blurStrength, alpha);
                break;

            case GLASS:
                // For glass, use the custom glass renderer with potion color influence
                renderColorizedGlassBackground(matrices, x, y, width, height, backgroundSettings.radius,
                        alpha, backgroundSettings.blurStrength, potionColor);
                break;

            case OUTLINED:
                // For outlined, use potion color for the outline
                renderColorizedOutlinedBackground(matrices, x, y, width, height, backgroundSettings.radius,
                        alpha, backgroundSettings.outlineWidth, potionColor);
                break;
        }
    }

    /**
     * Dummy version for colorized backgrounds
     */
    private void renderColorizedDummyBackground(MatrixStack matrices, float x, float y, float width, float height,
                                                Color potionColor, float animFactor) {
        BackgroundSettings backgroundSettings = BackgroundManager.getElementBackgroundSettings();

        if (!backgroundSettings.enabled) return;

        float alpha = (backgroundSettings.alpha * animFactor) / 255.0f;

        switch (backgroundSettings.type) {
            case NONE:
                break;

            case HUD_SHADER:
                RenderUtil.drawHUDElement(matrices, x, y, width, height, backgroundSettings.radius, alpha * 255f);
                break;

            case BLURRY:
                RenderUtil. drawRoundedBlur(matrices, x, y, width, height, backgroundSettings.radius,
                        potionColor, backgroundSettings. blurStrength, alpha);
                break;

            case GLASS:
                renderColorizedGlassBackground(matrices, x, y, width, height, backgroundSettings. radius,
                        alpha, backgroundSettings.blurStrength, potionColor);
                break;

            case OUTLINED:
                renderColorizedOutlinedBackground(matrices, x, y, width, height, backgroundSettings.radius,
                        alpha, backgroundSettings.outlineWidth, potionColor);
                break;
        }
    }

    /**
     * Custom glass background with potion color tinting
     */
    private void renderColorizedGlassBackground(MatrixStack matrices, float x, float y, float width, float height,
                                                float radius, float alpha, float blurStrength, Color potionColor) {
        if (Leapfrog.NANOVG == null || !Leapfrog. NANOVG.isInitialized()) {
            return;
        }

        Leapfrog.NANOVG.saveState();

        try {
            long vg = Leapfrog.NANOVG.getContext();

            // Main glass background with potion color tint
            NanoVGRenderer. beginPath(vg);
            NanoVGRenderer.roundedRect(vg, x, y, width, height, radius);

            // Blend potion color with glass effect
            int r = (int)(potionColor.getRed() * 0.3f + 255 * 0.7f);
            int g = (int)(potionColor.getGreen() * 0.3f + 255 * 0.7f);
            int b = (int)(potionColor.getBlue() * 0.3f + 255 * 0.7f);

            Color tintedGlass = new Color(r, g, b, (int)(alpha * 0.15f * 255));
            NanoVGRenderer.setFillColor(vg, tintedGlass);
            NanoVGRenderer. fill(vg);

            // Add subtle border with potion color
            NanoVGRenderer.beginPath(vg);
            NanoVGRenderer.roundedRect(vg, x, y, width, height, radius);

            Color borderColor = new Color(potionColor.getRed(), potionColor.getGreen(), potionColor.getBlue(),
                    (int)(alpha * 0.4f * 255));
            NanoVGRenderer.setStrokeColor(vg, borderColor);
            NanoVGRenderer.setStrokeWidth(vg, 0.5f);
            NanoVGRenderer.stroke(vg);

        } finally {
            Leapfrog.NANOVG. restoreState();
        }
    }

    /**
     * Custom outlined background with potion color outline
     */
    private void renderColorizedOutlinedBackground(MatrixStack matrices, float x, float y, float width, float height,
                                                   float radius, float alpha, float outlineWidth, Color potionColor) {
        if (Leapfrog. NANOVG == null || ! Leapfrog.NANOVG.isInitialized()) {
            return;
        }

        Leapfrog. NANOVG.saveState();

        try {
            Color outlineColor = new Color(potionColor.getRed(), potionColor.getGreen(), potionColor.getBlue(),
                    (int)(alpha * 255));

            Leapfrog.NANOVG.drawRoundedRectOutline(
                    x, y, width, height, radius, outlineColor, outlineWidth
            );

            // Inner highlight with potion color
            if (outlineWidth > 1.0f) {
                Color innerHighlight = new Color(potionColor.getRed(), potionColor.getGreen(), potionColor.getBlue(),
                        (int)(alpha * 60));
                float inset = outlineWidth * 0.3f;

                Leapfrog. NANOVG.drawRoundedRectOutline(
                        x + inset, y + inset,
                        width - inset * 2, height - inset * 2,
                        Math.max(0, radius - inset),
                        innerHighlight, outlineWidth * 0.2f
                );
            }

        } finally {
            Leapfrog.NANOVG. restoreState();
        }
    }

    /**
     * Renders the content (icon, text, duration) for a potion effect
     */
    private void renderPotionContent(MatrixStack matrices, PotionEffectData effect, float x, float y,
                                     float width, float height, float animFactor) {
        float contentAlpha = animFactor * 255;
        float contentX = x + 4;

        // Render icon if enabled
        if (showIcons.getValue()) {
            float iconSizeVal = iconSize.getValue().floatValue();
            float iconY = y + (height - iconSizeVal) / 2;

            // Icon background
            int iconPadding = 1;
            RenderUtil.drawRect(
                    matrices,
                    contentX - iconPadding, iconY - iconPadding,
                    contentX + iconSizeVal + iconPadding, iconY + iconSizeVal + iconPadding,
                    new Color(0, 0, 0, (int) (contentAlpha * 0.3f)).getRGB()
            );

            // Render the potion effect icon - use registry key to get the correct path
            Identifier effectId = effect.getStatusEffect().getKey().get().getValue();
            Identifier iconTexture = Identifier. of(effectId.getNamespace(),
                    "textures/mob_effect/" + effectId.getPath() + ".png");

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

        // Render effect name with amplifier
        String name = effect.getName();
        if (showAmplifier. getValue() && effect.getAmplifier() > 0) {
            name += " " + getRomanNumeral(effect.getAmplifier() + 1);
        }

        float textY = y + (height - getTextHeight(name)) / 2;
        renderText(matrices, name, contentX, textY, new Color(255, 255, 255, (int) contentAlpha).getRGB());

        // Render duration if enabled
        if (showDuration.getValue()) {
            String duration = effect.getDurationString();
            float durationWidth = getTextWidth(duration);
            renderText(matrices, duration, x + width - durationWidth - 4, textY,
                    new Color(200, 200, 200, (int) contentAlpha).getRGB());
        }
    }

    /**
     * Renders dummy potion content (similar to renderPotionContent but for dummy data)
     */
    private void renderDummyPotionContent(MatrixStack matrices, DummyPotionEffect effect, float x, float y,
                                          float width, float height, float animFactor) {
        float contentAlpha = animFactor * 255;
        float contentX = x + 4;

        // Render icon if enabled
        if (showIcons.getValue()) {
            float iconSizeVal = iconSize.getValue().floatValue();
            float iconY = y + (height - iconSizeVal) / 2;

            // Icon background
            int iconPadding = 1;
            RenderUtil.drawRect(
                    matrices,
                    contentX - iconPadding, iconY - iconPadding,
                    contentX + iconSizeVal + iconPadding, iconY + iconSizeVal + iconPadding,
                    new Color(0, 0, 0, (int) (contentAlpha * 0.3f)).getRGB()
            );

            // Render the potion effect icon with color overlay
            String effectName = effect.name. toLowerCase().replace(" ", "_");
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

        // Render effect name with amplifier
        String name = effect.name;
        if (showAmplifier.getValue() && effect.amplifier > 0) {
            name += " " + getRomanNumeral(effect.amplifier + 1);
        }

        float textY = y + (height - getTextHeight(name)) / 2;
        renderText(matrices, name, contentX, textY, new Color(255, 255, 255, (int) contentAlpha).getRGB());

        // Render duration if enabled
        if (showDuration.getValue()) {
            String duration = formatDuration(effect.durationSeconds * 20);
            float durationWidth = getTextWidth(duration);
            renderText(matrices, duration, x + width - durationWidth - 4, textY,
                    new Color(200, 200, 200, (int) contentAlpha).getRGB());
        }
    }

    @Subscribe
    public void hideIngamePotionOverlay(RenderPotionOverlayEvent event) {
        if(hideIngameOverlay.getValue()) {
            event.cancel();
        }
    }

    /**
     * Get a color based on the potion effect type
     */
    private Color getColorForPotion(RegistryEntry<StatusEffect> effectEntry, int alpha) {
        StatusEffect effect = effectEntry.value();
        int color = effect.getColor();

        if (color == 0) color = 0x385DC6; // Default blue for effects without color

        int r = (color >> 16) & 0xFF;
        int g = (color >> 8) & 0xFF;
        int b = color & 0xFF;

        return new Color(r, g, b, alpha);
    }

    /**
     * Format duration string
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
        if (number >= 40) return number + "";

        String[] romanNumerals = {"", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X",
                "XI", "XII", "XIII", "XIV", "XV", "XVI", "XVII", "XVIII", "XIX", "XX",
                "XXI", "XXII", "XXIII", "XXIV", "XXV", "XXVI", "XXVII", "XXVIII", "XXIX", "XXX",
                "XXXI", "XXXII", "XXXIII", "XXXIV", "XXXV", "XXXVI", "XXXVII", "XXXVIII", "XXXIX"};

        return romanNumerals[number];
    }

    @Override
    public void renderDummy(MatrixStack matrices, double mouseX, double mouseY, float delta) {
        updateDummySize();

        float x = (float) getPosition().x;
        float y = (float) getPosition().y;
        float width = maxWidth;
        int itemHeight = Math.max((int) getTextHeight("A"), showIcons.getValue() ?
                iconSize.getValue().intValue() : 0) + 6;

        float currentY = y;
        float animFactor = 1.0f; // Fully visible in dummy mode

        for (DummyPotionEffect effect : dummyEffects) {
            float animatedHeight = itemHeight;

            // Background rendering
            if (colorizeBackground.getValue()) {
                Color potionColor = new Color(effect.color. getRed(), effect.color.getGreen(),
                        effect.color.getBlue(), 200);
                renderColorizedDummyBackground(matrices, x, currentY, width, animatedHeight, potionColor, animFactor);
            } else {
                renderBackground(matrices, x, currentY, width, animatedHeight);
            }

            // Content rendering
            renderDummyPotionContent(matrices, effect, x, currentY, width, animatedHeight, animFactor);

            currentY += animatedHeight + spacing. getValue().floatValue();
        }
    }

    /**
     * Dummy potion effect class for preview rendering
     */
    private static class DummyPotionEffect {
        public final String name;
        public final int amplifier;
        public final int durationSeconds;
        public final Color color;

        public DummyPotionEffect(String name, int amplifier, int durationSeconds, Color color) {
            this.name = name;
            this.amplifier = amplifier;
            this.durationSeconds = durationSeconds;
            this.color = color;
        }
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
            this.lastUpdateTime = System. currentTimeMillis();

            if (! animation.getState()) {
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