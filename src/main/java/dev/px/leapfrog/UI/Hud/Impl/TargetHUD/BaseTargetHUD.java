package dev.px.leapfrog.UI.Hud.Impl.TargetHUD;

import dev.px.leapfrog.Setting.Mode;
import dev.px.leapfrog.UI.Hud.Impl.TargetHudElement;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Render.Color.ColorUtil;
import dev.px.leapfrog.Util.Render.Font.FontRenderer;
import dev.px.leapfrog.Util.Render.Font.FontUtil;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;

import java.awt.*;

public abstract class BaseTargetHUD extends Mode<TargetHudElement> implements Global {

    protected FontRenderer HUDFont = FontUtil.regular16;

    public BaseTargetHUD(String name, TargetHudElement parent) {
        super(name, parent);
    }

    /**
     * Render the target HUD
     * @param matrices The matrix stack
     * @param x X position
     * @param y Y position
     * @param width Width of the element
     * @param height Height of the element
     * @param animFactor Animation factor (0.0-1.0)
     * @param target The current target (or last target)
     * @param animatedHealth Animated health value
     * @param damageFlash Damage flash factor (0.0-1.0)
     * @param glowTimer Timer for pulsating effects
     */
    public abstract void render(MatrixStack matrices, float x, float y, float width, float height,
                                float animFactor, LivingEntity target,
                                float animatedHealth, float damageFlash, float glowTimer);

    /**
     * Get the width of this target HUD style
     */
    public abstract float getWidth();

    /**
     * Get the height of this target HUD style
     */
    public abstract float getHeight();

    /**
     * Interpolate between two colors based on a factor (0.0 to 1.0)
     */
    protected Color interpolateColor(Color color1, Color color2, float factor) {
        return ColorUtil.interpolateColorC(color1, color2, factor);
    }

    /**
     * Get a color with the specified alpha
     */
    protected Color withAlpha(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
    }
}