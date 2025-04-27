package dev.px.leapfrog.UI.Hud.Impl;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Manager.Game.Entity.TargetManager;
import dev.px.leapfrog.Setting.Impl.*;
import dev.px.leapfrog.UI.Hud.API.Anchor;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.UI.Hud.Impl.TargetHUD.*;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;

import java.text.DecimalFormat;

@Element.ElementInterface(name = "Target HUD", description = "Displays information about your current target", x = 400, y = 200, anchor = Anchor.CENTER)
public class TargetHudElement extends Element {

    private final ModeSetting mode = new ModeSetting("Mode", this)
            //.add(new SimpleTargetHUDElement("Simple", this))
            .add(new OrbitTargetHUDElement("Orbit", this))
            .add(new ImpactPlusTargetHUDElement("Impact+", this))
            .add(new AstralTargetHUDElement("Astral", this))
            .add(new NeonTargetHUDElement("Neon", this))
            .add(new SimpleModernTargetHUDElement("Modern", this))
            .setDefault("Simple");

    private final NumberSetting animationSpeed = new NumberSetting("Animation Speed", this, 300, 100, 1000, 0);
    public final BooleanSetting pulseOnDamage = new BooleanSetting("Pulse on Damage", this, true);

    private LivingEntity currentTarget = null;
    private LivingEntity lastTarget = null;
    private final Animation targetAnimation = new Animation(() -> animationSpeed.getValue().floatValue(), false, Easing.BOUNCE_OUT);
    private final Animation targetExitAnimation = new Animation(() -> animationSpeed.getValue().floatValue(), false, Easing.CUBIC_IN);
    private float lastHealth = 0;
    private float animatedHealth = 0;
    private float damageFlash = 0;
    private boolean isExiting = false;
    private final DecimalFormat df = new DecimalFormat("0.0");

    private float glowTimer = 0f;

    public TargetHudElement() {
        super();
        updateSize();
    }

    private void updateSize() {
        BaseTargetHUD currentMode = (BaseTargetHUD) mode.getValue();
        setSize(new Vec2d(currentMode.getWidth(), currentMode.getHeight()));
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

        // Get current active mode
        BaseTargetHUD activeMode = (BaseTargetHUD) mode.getValue();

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

        // Let the active mode render
        activeMode.render(matrices, x, y, width, height, (float)animFactor,
                currentTarget != null ? currentTarget : lastTarget,
                animatedHealth, damageFlash, glowTimer);

        matrices.pop();
    }

    private void updateTarget() {
        lastTarget = currentTarget;
        currentTarget = Leapfrog.TARGET.getCurrentTarget(TargetManager.SortingMethod.DISTANCE);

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
            }
        }

        // Check for health changes
        if (currentTarget != null) {
            float currentHealth = currentTarget.getHealth();

            if (currentHealth < lastHealth) {
                // Target took damage
                damageFlash = 1.0f;
            } else if (currentHealth > lastHealth) {
                // Target healed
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

    // Getter methods for the settings that subclasses might need
    public BooleanSetting getPulseOnDamage() {
        return pulseOnDamage;
    }

    public DecimalFormat getDecimalFormat() {
        return df;
    }
}