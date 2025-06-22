package dev.px.leapfrog.Event.Player.Movement;

import dev.px.leapfrog.Event.Event;

/**
 * Fired when the player's step height is queried.
 *
 * This lets you override or modify how high the player can step up blocks
 * (e.g. vanilla 0.6f). Useful for things like step modules or spoofing movement.
 *
 * Posted from {@link dev.px.leapfrog.mixin.Entity.MixinLivingEntity#onGetStepHeight(float)}.
 *
 * Cancelling the event will return your custom {@link #getStep()} value instead of the default.
 *
 * @see net.minecraft.entity.LivingEntity#getStepHeight()
 */
public class PlayerStepEvent extends Event {

    private float step;

    public PlayerStepEvent(float step) {
        this.step = step;
    }

    public float getStep() {
        return step;
    }

    public void setStep(float step) {
        this.step = step;
    }
}

