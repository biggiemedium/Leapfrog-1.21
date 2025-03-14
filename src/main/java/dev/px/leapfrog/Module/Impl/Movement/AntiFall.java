package dev.px.leapfrog.Module.Impl.Movement;

import dev.px.leapfrog.Module.Impl.Movement.antifall.*;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Setting.Impl.SubMode;

/**
 * NoFall module prevents fall damage through various methods
 */
@Module.ModuleInterface(name = "NoFall", type = Type.Movement)
public class AntiFall extends Module {

    /**
     * Type of fall distance calculation
     */
    public final ModeSetting fallDistance = new ModeSetting("FallDistance", this)
            .add(new SubMode("Calculated"))
            .add(new SubMode("Custom"))
            .setDefault("Calculated");

    /**
     * Custom fall distance threshold
     */
    public final NumberSetting fallDistanceValue = new NumberSetting("FallDistanceValue", this, 10, 2, 100, 1);

    /**
     * Mode selection for NoFall
     */
    public final ModeSetting mode = new ModeSetting("Mode", this)
            .add(new RubberbandAntiFall("Rubberband", this))
            .add(new VanillaAntiFall("Vanilla", this))
            .add(new GrimAntiFall("Grim", this))
            .setDefault("Rubberband");

    /**
     * Checks if the player is currently at risk of taking fall damage
     * @param mode The NoFall mode to use for threshold calculation
     * @return true if player is falling and exceeds the threshold
     */
    public boolean isFalling(String mode) {
        if (mc.player == null) return false;

        if (mc.player.isFallFlying()) return false;

        if (mode.equals("Grim2b2t"))
            return mc.player.fallDistance > 3.0f;

        if (fallDistance.getValue().getName().equalsIgnoreCase("Custom")) {
            return mc.player.fallDistance > fallDistanceValue.getValue().doubleValue();
        } else {
            float calculatedDamage = ((mc.player.fallDistance - 3) / 2F) + 3.5F;
            return calculatedDamage > mc.player.getHealth() / 3f;
        }

    }
}