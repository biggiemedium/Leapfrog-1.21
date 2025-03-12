package dev.px.leapfrog.mixin.Input;

import dev.px.leapfrog.Event.Input.InputMoveEvent;
import dev.px.leapfrog.Leapfrog;
import net.minecraft.client.input.KeyboardInput;
import net.minecraft.client.option.GameOptions;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(KeyboardInput.class)
public abstract class MixinKeyboardInput extends MixinInput {


    @Shadow @Final private GameOptions settings;

    public void tick(boolean slowDown, float slowDownFactor) {
        this.pressingForward = this.settings.forwardKey.isPressed();
        this.pressingBack = this.settings.backKey.isPressed();
        this.pressingLeft = this.settings.leftKey.isPressed();
        this.pressingRight = this.settings.rightKey.isPressed();
        this.movementForward = getMovementMultiplier2(this.pressingForward, this.pressingBack);
        this.movementSideways = getMovementMultiplier2(this.pressingLeft, this.pressingRight);
        this.jumping = this.settings.jumpKey.isPressed();
        this.sneaking = this.settings.sneakKey.isPressed();
        InputMoveEvent event = new InputMoveEvent(movementForward, movementSideways, jumping, sneaking, 0.3D);
        Leapfrog.EVENT_BUS.post(event);
        if(event.isCancelled()) {
            this.movementForward = event.getForward();
            this.movementSideways = event.getStrafe();
            this.jumping = event.isJump();
            this.sneaking = event.isSneak();


            if (slowDown) {
                this.movementSideways = (float) ((double) this.movementSideways * event.getSneakSlowDownMultiplier());
                this.movementForward = (float) ((double) this.movementForward * event.getSneakSlowDownMultiplier());
            }
            return;
        }

        if (slowDown) {
            this.movementSideways *= slowDownFactor;
            this.movementForward *= slowDownFactor;
        }

    }

    private static float getMovementMultiplier2(boolean positive, boolean negative) {
        if (positive == negative) {
            return 0.0F;
        } else {
            return positive ? 1.0F : -1.0F;
        }
    }
}
