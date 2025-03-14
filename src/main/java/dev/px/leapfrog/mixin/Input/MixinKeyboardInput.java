package dev.px.leapfrog.mixin.Input;

import dev.px.leapfrog.Event.Input.InputMoveEvent;
import dev.px.leapfrog.Leapfrog;
import net.minecraft.client.input.KeyboardInput;
import net.minecraft.client.option.GameOptions;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mixin for handling keyboard input processing
 */
@Mixin(KeyboardInput.class)
public abstract class MixinKeyboardInput extends MixinInput {

    @Shadow @Final private GameOptions settings;

    /**
     * Injects at the head of the tick method to replace default behavior
     * @param slowDown Whether movement should be slowed down
     * @param slowDownFactor Factor by which to slow movement
     * @param ci Callback info to cancel original method
     */
    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    public void newTickMethod(boolean slowDown, float slowDownFactor, CallbackInfo ci) {
        ci.cancel();

        // Set base input values from keys
        this.pressingForward = this.settings.forwardKey.isPressed();
        this.pressingBack = this.settings.backKey.isPressed();
        this.pressingLeft = this.settings.leftKey.isPressed();
        this.pressingRight = this.settings.rightKey.isPressed();
        this.movementForward = getMovementMultiplier2(this.pressingForward, this.pressingBack);
        this.movementSideways = getMovementMultiplier2(this.pressingLeft, this.pressingRight);
        this.jumping = this.settings.jumpKey.isPressed();
        this.sneaking = this.settings.sneakKey.isPressed();

        // Create and post the input event
        InputMoveEvent event = new InputMoveEvent(movementForward, movementSideways, jumping, sneaking, 0.3D);
        Leapfrog.EVENT_BUS.post(event);

        // Always apply the values from the event, whether cancelled or not
        this.movementForward = event.getForward();
        this.movementSideways = event.getStrafe();
        this.jumping = event.isJump(); // This is the critical line for jump functionality
        this.sneaking = event.isSneak();

        // Apply slowdown with appropriate multiplier
        if (slowDown) {
            double multiplier = event.isCancelled() ? event.getSneakSlowDownMultiplier() : slowDownFactor;
            this.movementSideways *= multiplier;
            this.movementForward *= multiplier;
        }
    }

    /**
     * Calculates movement multiplier based on key presses
     * @param positive Whether positive direction key is pressed
     * @param negative Whether negative direction key is pressed
     * @return Movement multiplier (-1, 0, or 1)
     */
    private static float getMovementMultiplier2(boolean positive, boolean negative) {
        if (positive == negative) {
            return 0.0F;
        } else {
            return positive ? 1.0F : -1.0F;
        }
    }
}