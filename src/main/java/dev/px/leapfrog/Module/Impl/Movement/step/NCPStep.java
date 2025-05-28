package dev.px.leapfrog.Module.Impl.Movement.step;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Event;
import dev.px.leapfrog.Event.Player.Movement.PlayerMotionEvent;
import dev.px.leapfrog.Event.Player.Movement.PlayerStepEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Impl.Movement.Step;
import dev.px.leapfrog.Setting.Mode;
import dev.px.leapfrog.Util.Math.MovementUtil;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class NCPStep extends Mode<Step> {
    /**
     * Constructs a new Mode with the given name and parent.
     *
     * @param name   The name of the mode.
     * @param parent The parent object or module associated with this mode.
     */
    public NCPStep(String name, Step parent) {
        super(name, parent);
    }

    private boolean step;

    @Override
    public void onEnable() {
        step = false;
    }

    @Override
    public void onDisable() {
        step = false;
    }

    /**
     * Handles step height modification when this mode is active
     * @param event the player step event containing current step height
     */
    @Subscribe
    public void onPlayerStep(PlayerStepEvent event) {
        if (mc.player != null && mc.player.isOnGround() && mc.player.horizontalCollision) {
            event.setStep(1.0F);
            event.cancel();
        }
    }

    /**
     * Handles the step motion logic for NCP bypass
     * @param event the player motion event
     */
    @Subscribe
    public void onPlayerMotion(PlayerMotionEvent event) {
        if (event.getStage() == Event.Stage.Pre && mc.player != null) {

            if (mc.player.isOnGround() && mc.player.horizontalCollision && !mc.player.hasStatusEffect(StatusEffects.JUMP_BOOST)) {
                mc.player.jump();
                MovementUtil.stop();
                step = true;
            }

            if (Leapfrog.POSITION.getOffGroundTicks() == 3 && step) {
                double newMotionY = predictedMotion(mc.player.getVelocity().y, 2);
                mc.player.setVelocity(mc.player.getVelocity().x, newMotionY, mc.player.getVelocity().z);
                this.strafe(0.221);
                step = false;
            }
        }
    }

    /**
     * Gets the players predicted jump motion the specified amount of ticks ahead
     * @param motion current motion value
     * @param ticks number of ticks to predict ahead
     * @return predicted motion value
     */
    public double predictedMotion(final double motion, final int ticks) {
        if (ticks == 0) return motion;
        double predicted = motion;

        for (int i = 0; i < ticks; i++) {
            predicted = (predicted - 0.08) * 0.98F;
        }

        return predicted;
    }

    private void strafe(final double speed) {
        if (!MovementUtil.isMoving()) {
            return;
        }

        final double yaw = direction();
        mc.player.setVelocity(new Vec3d(-MathHelper.sin((float) yaw) * speed, mc.player.getVelocity().y, MathHelper.cos((float) yaw) * speed));
    }

    /**
     * Gets the players' movement yaw
     */
    private double direction() {
        float rotationYaw = mc.player.getYaw();

        if (mc.player.forwardSpeed < 0) {
            rotationYaw += 180;
        }

        float forward = 1;

        if (mc.player.forwardSpeed < 0) {
            forward = -0.5F;
        } else if (mc.player.forwardSpeed > 0) {
            forward = 0.5F;
        }

        if (mc.player.sidewaysSpeed > 0) {
            rotationYaw -= 90 * forward;
        }

        if (mc.player.sidewaysSpeed < 0) {
            rotationYaw += 90 * forward;
        }

        return Math.toRadians(rotationYaw);
    }
}
