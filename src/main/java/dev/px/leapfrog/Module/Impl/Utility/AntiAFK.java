package dev.px.leapfrog.Module.Impl.Utility;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;

/**
 * AntiAFK module - Automatically performs movements to prevent being kicked for inactivity
 * Simulates player activity when no input is detected for a certain period
 */
@Module.ModuleInterface(name = "AntiAFK", type = Type.Utility, description = "Prevent server from kicking you for being AFK")
public class AntiAFK extends Module {

    /**
     * How many seconds of inactivity before anti-AFK activates
     */
    private final NumberSetting delay = new NumberSetting("Delay", this, 10, 1, 60, 1);

    /**
     * Toggle for jump simulation
     */
    private final BooleanSetting jump = new BooleanSetting("Jump", this, true);

    /**
     * Toggle for rotation simulation
     */
    private final BooleanSetting rotate = new BooleanSetting("Rotate", this, true);

    /**
     * Counter for ticks since last player input
     */
    private int lastInputTicks;

    /**
     * Handles player tick events to detect inactivity and simulate movement
     */
    @Subscribe
    public void onPlayerTick(PlayerTickEvent event) {
        if (mc.player == null) return;

        // Check for any player input to reset the counter
        if (mc.options.forwardKey.isPressed() ||
                mc.options.backKey.isPressed() ||
                mc.options.leftKey.isPressed() ||
                mc.options.rightKey.isPressed() ||
                mc.options.jumpKey.isPressed()) {
            lastInputTicks = 0;
        }

        lastInputTicks++;

        if (lastInputTicks < 20 * 10) return;
        if (mc.player.age % 5 == 0) {
            mc.options.rightKey.setPressed(false);
            mc.options.leftKey.setPressed(false);
            mc.options.jumpKey.setPressed(false);
        }

        if (mc.player.age % 20 == 0) {
            if (mc.player.age % 40 == 0) {
                mc.options.rightKey.setPressed(true);
            } else {
                mc.options.leftKey.setPressed(true);
            }
        }

        if (mc.player.age % 100 == 0) {
            mc.options.jumpKey.setPressed(true);
        }
    }

    /**
     * Resets key states when the module is disabled
     */
    @Override
    public void onDisable() {
        if (mc.player != null) {
            mc.options.rightKey.setPressed(false);
            mc.options.leftKey.setPressed(false);
            mc.options.jumpKey.setPressed(false);
        }
    }
}