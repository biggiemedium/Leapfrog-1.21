package dev.px.leapfrog.Util.Math;

import dev.px.leapfrog.Event.Input.InputMoveEvent;
import dev.px.leapfrog.Util.Game.Entity.PlayerUtil;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class MovementUtil implements Global {

    /* THESE ARE FROM RISE CLIENT 1.8.9 MAY BE OUTDATED */
    public static final double WALK_SPEED = 0.221;
    public static final double BUNNY_SLOPE = 0.66;
    public static final double MOD_SPRINTING = 1.3F;
    public static final double MOD_SNEAK = 0.3F; /// {@link net.minecraft.entity.attribute.EntityAttributes#PLAYER_SNEAKING_SPEED}
    public static final double MOD_ICE = 2.5F;
    public static final double MOD_WEB = 0.105 / WALK_SPEED;
    public static final double JUMP_HEIGHT = 0.41999998688697815F; /// {@link net.minecraft.entity.attribute.EntityAttributes#GENERIC_JUMP_STRENGTH}
    public static final double BUNNY_FRICTION = 159.9F;
    public static final double Y_ON_GROUND_MIN = 0.00001;
    public static final double Y_ON_GROUND_MAX = 0.0626;

    public static final double AIR_FRICTION = 0.9800000190734863D;
    public static final double WATER_FRICTION = 0.800000011920929D;
    public static final double LAVA_FRICTION = 0.5D;
    public static final double MOD_SWIM = 0.115F / WALK_SPEED;
    public static final double[] MOD_DEPTH_STRIDER = {
            1.0F,
            0.1645F / MOD_SWIM / WALK_SPEED,
            0.1995F / MOD_SWIM / WALK_SPEED,
            1.0F / MOD_SWIM,
    };

    public static final double UNLOADED_CHUNK_MOTION = -0.09800000190735147;
    public static final double HEAD_HITTER_MOTION = -0.0784000015258789;


    public static void stopAllMovement() {
        mc.player.setVelocity(new Vec3d(0, 0, 0));
    }

    public static boolean isMoving() {
        return mc.player.forwardSpeed != 0 || mc.player.sidewaysSpeed != 0;
    }

    public static void stop() {
        mc.player.setVelocity(new Vec3d(0, mc.player.getVelocity().y, 0));
    }

    public static void multiplyMotion(double multiplier) {
        mc.player.setVelocity(new Vec3d(mc.player.getVelocity().getX() * multiplier, mc.player.getVelocity().getY(), mc.player.getVelocity().getZ() * multiplier));
    }

    public static void setMotionXZ(double x, double z) {
        mc.player.setVelocity(new Vec3d(x, mc.player.getVelocity().getY(), z));
    }

    public static void setMotionXZ(double x, double y, double z) {
        mc.player.setVelocity(new Vec3d(x, y, z));
    }

    public static void setMotionY(double y) {
        mc.player.setVelocity(new Vec3d(mc.player.getVelocity().x, y, mc.player.getVelocity().z));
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
     * Modifies a selected motion with jump boost
     *
     * @param motionY input motion
     * @return modified motion
     */
    public static double jumpBoostMotion(final double motionY) {
        if (mc.player.hasStatusEffect(StatusEffects.JUMP_BOOST)) {
            // Amplifier: 0 = Jump Boost I, 1 = Jump Boost II, etc.
            int level = mc.player.getStatusEffect(StatusEffects.JUMP_BOOST).getAmplifier();
            return motionY + (level + 1) * 0.1;   // vanilla formula
        }

        return motionY;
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

    /**
     * Basically calculates allowed horizontal distance just like NCP does
     *
     * @return allowed horizontal distance in one tick
     */
    public static double getAllowedHorizontalDistance() {
        double horizontalDistance;
        boolean useBaseModifiers = false;

        //if (mc.player.isInCobweb()) {
        //    horizontalDistance = MOD_WEB * WALK_SPEED;
        //} else
            if (mc.player.isInFluid()) {
            horizontalDistance = MOD_SWIM * WALK_SPEED;
            final int depthStriderLevel = depthStriderLevel();
            if (depthStriderLevel > 0) {
                horizontalDistance *= MOD_DEPTH_STRIDER[depthStriderLevel];
                useBaseModifiers = true;
            }
        } else if (mc.player.isSneaking()) {
            horizontalDistance = MOD_SNEAK * WALK_SPEED;
        } else {
            horizontalDistance = WALK_SPEED;
            useBaseModifiers = true;
        }

        if (useBaseModifiers) {
            if (canSprint(false)) {
                horizontalDistance *= MOD_SPRINTING;
            }

            //final Scaffold scaffold = Client.INSTANCE.getModuleManager().get(Scaffold.class);
            //if (mc.player.hasStatusEffect(StatusEffects.SPEED) &&
            //        mc.player.getStatusEffect(StatusEffects.SPEED).getDuration() > 0 &&
            //        !(scaffold.isEnabled() && scaffold.ignoreSpeed.getValue())) {
            //    horizontalDistance *= 1 + (0.2 * (mc.player.getStatusEffect(StatusEffects.SPEED).getAmplifier() + 1));
            //}

            if (mc.player.hasStatusEffect(StatusEffects.SLOWNESS)) {
                horizontalDistance = 0.29;
            }
        }

        final Block below = PlayerUtil.blockRelativeToPlayer(0, -1, 0);
        if (below == Blocks.ICE || below == Blocks.PACKED_ICE) {
            horizontalDistance *= 1.2;
        }

        return horizontalDistance;
    }
    /**
     *
     * Checks if the player is allowed to sprint
     *
     * @param legit should the player follow vanilla sprinting rules?
     * @return player able to sprint
     */
    public static boolean canSprint(final boolean legit) {
        return (legit ? mc.player.forwardSpeed >= 0.8F
                && !mc.player.horizontalCollision
                && (mc.player.getHungerManager().getFoodLevel() > 6 ) // || mc.player.capabilities.allowFlying
                && !mc.player.hasStatusEffect(StatusEffects.BLINDNESS)
                && !mc.player.isUsingItem()
                && !mc.player.isSneaking()
                : enoughMovementForSprinting());
    }

    /**
     * Checks if the player has enough movement input for sprinting
     *
     * @return movement input enough for sprinting
     */
    public static boolean enoughMovementForSprinting() {
        return Math.abs(mc.player.forwardSpeed) >= 0.8F || Math.abs(mc.player.sidewaysSpeed) >= 0.8F;
    }

    /**
     * Gets the players' depth strider modifier
     *
     * @return depth strider modifier
     */
    public static int depthStriderLevel() {
        return EnchantmentHelper.getEquipmentLevel(mc.world.getRegistryManager().get(RegistryKeys.ENCHANTMENT).getEntry(Enchantments.DEPTH_STRIDER).get(), mc.player);
    }
}
