package dev.px.leapfrog.Util.Math;

import dev.px.leapfrog.Event.Input.InputMoveEvent;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class MovementUtil implements Global {

    public static void stopAllMovement() {
        mc.player.setVelocity(new Vec3d(0, 0, 0));
    }

    public static boolean isMoving() {
        return mc.player.forwardSpeed != 0 || mc.player.sidewaysSpeed != 0;
    }

    public static void stop() {
        mc.player.setVelocity(new Vec3d(0, mc.player.getVelocity().y, 0));
    }

    public static void setMotionXYZ(double x, double z) {
        mc.player.setVelocity(new Vec3d(x, mc.player.getVelocity().getY(), z));

    }

    public static void setMotionXYZ(double x, double y, double z) {
        mc.player.setVelocity(new Vec3d(x, y, z));
    }

    /**
     * Gets the players' movement yaw
     */
    public static double direction() {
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

    /**
     * Gets the players' movement yaw
     */
    public static double direction(float rotationYaw, final double moveForward, final double moveStrafing) {
        if (moveForward < 0F) rotationYaw += 180F;

        float forward = 1F;

        if (moveForward < 0F) forward = -0.5F;
        else if (moveForward > 0F) forward = 0.5F;

        if (moveStrafing > 0F) rotationYaw -= 90F * forward;
        if (moveStrafing < 0F) rotationYaw += 90F * forward;

        return Math.toRadians(rotationYaw);
    }

    /**
     * Fixes the players movement for grim
     */
    public static void fixMovement(final InputMoveEvent event, final float yaw) {
        final float forward = event.getForward();
        final float strafe = event.getStrafe();

        final double angle = MathHelper.wrapDegrees(Math.toDegrees(direction(mc.player.getRotationClient().x, forward, strafe)));

        if (forward == 0 && strafe == 0) {
            return;
        }

        float closestForward = 0, closestStrafe = 0, closestDifference = Float.MAX_VALUE;

        for (float predictedForward = -1F; predictedForward <= 1F; predictedForward += 1F) {
            for (float predictedStrafe = -1F; predictedStrafe <= 1F; predictedStrafe += 1F) {
                if (predictedStrafe == 0 && predictedForward == 0) continue;

                final double predictedAngle = MathHelper.wrapDegrees(Math.toDegrees(direction(yaw, predictedForward, predictedStrafe)));
                final double difference = Math.abs(angle - predictedAngle);

                if (difference < closestDifference) {
                    closestDifference = (float) difference;
                    closestForward = predictedForward;
                    closestStrafe = predictedStrafe;
                }
            }
        }

        event.setForward(closestForward);
        event.setStrafe(closestStrafe);
    }

    /**
     * Makes the player strafe
     */
    public static void strafe() {
        strafe(speed());
    }

    /**
     * Makes the player strafe at the specified speed
     */
    public static void strafe(final double speed) {
        if (!isMoving()) {
            return;
        }

        final double yaw = direction();
        mc.player.setVelocity(new Vec3d(
                -MathHelper.sin((float) yaw) * speed,
                mc.player.getVelocity().y,
                MathHelper.cos((float) yaw) * speed
        ));
    }

    public static void strafe(final double speed, float yaw) {
        if (!isMoving()) {
            return;
        }

        yaw = (float) Math.toRadians(yaw);
        mc.player.setVelocity(new Vec3d(
                -MathHelper.sin((float) yaw) * speed,
                mc.player.getVelocity().y,
                MathHelper.cos((float) yaw) * speed
        ));
    }

    /**
     * Used to get the players speed
     */
    public static double speed() {
        return Math.hypot(mc.player.getVelocity().x, mc.player.getVelocity().z);
    }


    /**
     * @param speed
     * @return
     */
    public static Vec2d handleStrafeMotion(final float speed) {
        float forward = mc.player.input.movementForward;
        float strafe = mc.player.input.movementSideways;
        float yaw = mc.player.prevYaw + (mc.player.getYaw() - mc.player.prevYaw) * mc.getRenderTickCounter().getTickDelta(false);
        if (forward == 0.0f && strafe == 0.0f) {
            return Vec2d.of(0, 0);
        } else if (forward != 0.0f) {
            if (strafe >= 1.0f) {
                yaw += forward > 0.0f ? -45 : 45;
                strafe = 0.0f;
            } else if (strafe <= -1.0f) {
                yaw += forward > 0.0f ? 45 : -45;
                strafe = 0.0f;
            }
            if (forward > 0.0f) {
                forward = 1.0f;
            } else if (forward < 0.0f) {
                forward = -1.0f;
            }
        }
        float rx = (float) Math.cos(Math.toRadians(yaw));
        float rz = (float) -Math.sin(Math.toRadians(yaw));
        return new Vec2d((forward * speed * rz) + (strafe * speed * rx),
                (forward * speed * rx) - (strafe * speed * rz));
    }

}
