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

    private final NumberSetting delay = new NumberSetting("Delay", this, 10, 1, 60, 0);
    private final BoundNumberSetting actionInterval = new BoundNumberSetting("Action Interval", this, 2, 4, 1, 10, 1);
    private final BoundNumberSetting actionDuration = new BoundNumberSetting("Action Duration", this, 200, 800, 100, 1500, 0);
    private final BooleanSetting jump = new BooleanSetting("Jump", this, true);
    private final BooleanSetting movement = new BooleanSetting("Movement", this, true);
    private final BooleanSetting sneak = new BooleanSetting("Sneak", this, true);


    private CountdownTimer inactivityTimer;
    private IntervalTimer actionTimer;
    private CountdownTimer actionDurationTimer;
    private boolean isPerformingAction = false;
    private final Random random = new Random();


    public AntiAFK() {
        inactivityTimer = new CountdownTimer(10000);
        actionTimer = new IntervalTimer(2000);
        actionDurationTimer = new CountdownTimer(500);
    }


    @Override
    public void onEnable() {
        resetTimers();
        isPerformingAction = false;
    }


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


    private void updateActionTimer() {
        long intervalMs = (long)(actionInterval.getRandomBetween().floatValue() * 1000);
        actionTimer = new IntervalTimer(intervalMs);
    }


    private void updateActionDuration() {
        actionDurationTimer = new CountdownTimer(actionDuration.getRandomBetween().longValue());
    }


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


    private void cancelCurrentAction() {
        isPerformingAction = false;

        mc.options.forwardKey.setPressed(false);
        mc.options.backKey.setPressed(false);
        mc.options.leftKey.setPressed(false);
        mc.options.rightKey.setPressed(false);
        mc.options.jumpKey.setPressed(false);
        mc.options.sneakKey.setPressed(false);
    }

    @Override
    public void onDisable() {
        if (isPerformingAction) {
            cancelCurrentAction();
        }
    }
}