package dev.px.leapfrog.Module.Impl.Utility;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.BoundNumberSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.UI.GUI.CSGOGUI.Components.Setting.Impl.BetweenNumberSliderButton;
import dev.px.leapfrog.Util.Math.timer.Impl.CountdownTimer;
import dev.px.leapfrog.Util.Math.timer.Impl.IntervalTimer;

import java.util.Random;

/**
 * Automatically performs movements to prevent being kicked for inactivity
 * Simulates player activity when no input is detected for a certain period
 */
@Module.ModuleInterface(name = "AntiAFK", type = Type.Utility, description = "Prevent server from kicking you for being AFK")
public class AntiAFK extends Module {

    /**
     * How many seconds of inactivity before anti-AFK activates
     */
    private final NumberSetting delay = new NumberSetting("Delay", this, 10, 1, 60, 1);

    /**
     * Min-Max range for how often to perform movements (in seconds)
     */
    private final BoundNumberSetting actionInterval = new BoundNumberSetting("Action Interval", this, 2, 4, 1, 10, 1);

    /**
     * Min-Max range for how long each action lasts (in milliseconds)
     */
    private final BoundNumberSetting actionDuration = new BoundNumberSetting("Action Duration", this, 200, 800, 100, 1500, 100);

    /**
     * Toggle for jump simulation
     */
    private final BooleanSetting jump = new BooleanSetting("Jump", this, true);

    /**
     * Toggle for movement simulation
     */
    private final BooleanSetting movement = new BooleanSetting("Movement", this, true);

    /**
     * Toggle for sneak simulation
     */
    private final BooleanSetting sneak = new BooleanSetting("Sneak", this, true);

    /**
     * Timer to track inactivity
     */
    private CountdownTimer inactivityTimer;

    /**
     * Timer to control how often actions are performed
     */
    private IntervalTimer actionTimer;

    /**
     * Timer for how long to perform each action
     */
    private CountdownTimer actionDurationTimer;

    /**
     * Flag to indicate if the module is currently performing an automated action
     */
    private boolean isPerformingAction = false;

    /**
     * Random number generator for movements
     */
    private final Random random = new Random();

    /**
     * Constructor initializes timers
     */
    public AntiAFK() {
        inactivityTimer = new CountdownTimer(10000);
        actionTimer = new IntervalTimer(2000);
        actionDurationTimer = new CountdownTimer(500);
    }

    /**
     * Initialize timers when module is enabled
     */
    @Override
    public void onEnable() {
        resetTimers();
        isPerformingAction = false;
    }

    /**
     * Reset all timers
     */
    private void resetTimers() {
        long delayMs = (long)(delay.getValue().floatValue() * 1000);

        if (inactivityTimer == null) {
            inactivityTimer = new CountdownTimer(delayMs);
        } else {
            inactivityTimer.reset();
        }

        if (actionTimer == null) {
            long intervalMs = (long)(actionInterval.getRandomBetween().floatValue() * 1000);
            actionTimer = new IntervalTimer(intervalMs);
        } else {
            long intervalMs = (long)(actionInterval.getRandomBetween().floatValue() * 1000);
            actionTimer = new IntervalTimer(intervalMs);
        }

        if (actionDurationTimer == null) {
            actionDurationTimer = new CountdownTimer(actionDuration.getRandomBetween().longValue());
        } else {
            actionDurationTimer.reset();
        }
    }

    /**
     * Updates the action timer with a new random interval
     */
    private void updateActionTimer() {
        long intervalMs = (long)(actionInterval.getRandomBetween().floatValue() * 1000);
        actionTimer = new IntervalTimer(intervalMs);
    }

    /**
     * Updates the action duration timer with a new random duration
     */
    private void updateActionDuration() {
        actionDurationTimer = new CountdownTimer(actionDuration.getRandomBetween().longValue());
    }

    /**
     * Handles player tick events to detect inactivity and simulate movement
     */
    @Subscribe
    public void onPlayerTick(PlayerTickEvent event) {
        if (mc.player == null) return;

        if (inactivityTimer == null || actionTimer == null || actionDurationTimer == null) {
            resetTimers();
            return;
        }

        boolean playerHasInput = mc.options.forwardKey.isPressed() ||
                mc.options.backKey.isPressed() ||
                mc.options.leftKey.isPressed() ||
                mc.options.rightKey.isPressed() ||
                mc.options.jumpKey.isPressed() ||
                mc.options.attackKey.isPressed() ||
                mc.options.useKey.isPressed();

        if (playerHasInput) {
            inactivityTimer.reset();

            if (isPerformingAction) {
                cancelCurrentAction();
            }
            return;
        }

        if (isPerformingAction) {
            if (actionDurationTimer.finished()) {
                cancelCurrentAction();
                updateActionTimer();
            }
            return;
        }

        if (inactivityTimer.finished() && actionTimer.trigger()) {
            startRandomAction();
            updateActionDuration();
        }
    }

    /**
     * Starts a random action to prevent AFK detection
     */
    private void startRandomAction() {
        isPerformingAction = true;
        actionDurationTimer.reset();

        int actionType = random.nextInt(6);

        if (movement.getValue()) {
            switch (actionType) {
                case 0:
                    mc.options.forwardKey.setPressed(true);
                    break;
                case 1:
                    mc.options.backKey.setPressed(true);
                    break;
                case 2:
                    mc.options.leftKey.setPressed(true);
                    break;
                case 3:
                    mc.options.rightKey.setPressed(true);
                    break;
                case 4:
                    mc.options.forwardKey.setPressed(true);
                    mc.options.leftKey.setPressed(true);
                    break;
                case 5:
                    mc.options.forwardKey.setPressed(true);
                    mc.options.rightKey.setPressed(true);
                    break;
            }
        }

        if (jump.getValue() && random.nextInt(3) == 0) {
            mc.options.jumpKey.setPressed(true);
        }

        if (sneak.getValue() && random.nextInt(4) == 0) {
            mc.options.sneakKey.setPressed(true);
        }
    }

    /**
     * Cancels the current action being performed
     */
    private void cancelCurrentAction() {
        isPerformingAction = false;

        mc.options.forwardKey.setPressed(false);
        mc.options.backKey.setPressed(false);
        mc.options.leftKey.setPressed(false);
        mc.options.rightKey.setPressed(false);
        mc.options.jumpKey.setPressed(false);
        mc.options.sneakKey.setPressed(false);
    }

    /**
     * Resets key states when the module is disabled
     */
    @Override
    public void onDisable() {
        if (isPerformingAction) {
            cancelCurrentAction();
        }
    }
}