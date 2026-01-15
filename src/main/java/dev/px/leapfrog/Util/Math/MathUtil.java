package dev.px.leapfrog.Util.Math;

import dev.px.leapfrog.Util.Global;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class MathUtil implements Global {

    public static Double interpolate(double oldValue, double newValue, double interpolationValue) {
        return (oldValue + (newValue - oldValue) * interpolationValue);
    }

    public static float interpolateFloat(float oldValue, float newValue, double interpolationValue){
        return interpolate(oldValue, newValue, (float) interpolationValue).floatValue();
    }

    public static int interpolateInt(int oldValue, int newValue, double interpolationValue){
        return interpolate(oldValue, newValue, (float) interpolationValue).intValue();
    }

    /**
     * @param entity
     * @param tickDelta
     * @return
     */
    public static Vec3d getInterpolatedEntityPosition(Entity entity, float tickDelta) {
        return new Vec3d(entity.prevX + ((entity.getX() - entity.prevX) * tickDelta),
                entity.prevY + ((entity.getY() - entity.prevY) * tickDelta),
                entity.prevZ + ((entity.getZ() - entity.prevZ) * tickDelta));
    }

    public static float[] getRotationsTo(Vec3d src, Vec3d dest) {
        float yaw = (float) (Math.toDegrees(Math.atan2(dest.subtract(src).z,
                dest.subtract(src).x)) - 90);
        float pitch = (float) Math.toDegrees(-Math.atan2(dest.subtract(src).y,
                Math.hypot(dest.subtract(src).x, dest.subtract(src).z)));
        return new float[]
                {
                        MathHelper.wrapDegrees(yaw),
                        MathHelper.wrapDegrees(pitch)
                };
    }

    /**
     * @param entity
     * @return
     */
    public static Box getInterpolatedEntityBox(Entity entity){
        Box box = entity.getBoundingBox();
        Box prevBox = entity.getBoundingBox().offset( entity.prevX - entity.getX(), entity.prevY - entity.getY(), entity.prevZ - entity.getZ());

        return getInterpolatedBox(prevBox, box);
    }

    /**
     * @param prevBox
     * @param box
     * @return
     */
    public static Box getInterpolatedBox(Box prevBox, Box box) {

        double delta = mc.isPaused() ? 1f : mc.getRenderTickCounter().getTickDelta(false);

        return new Box(interpolate(prevBox.minX, box.minX, delta),
                interpolate(prevBox.minY, box.minY, delta),
                interpolate(prevBox.minZ, box.minZ, delta),
                interpolate(prevBox.maxX, box.maxX, delta),
                interpolate(prevBox.maxY, box.maxY, delta),
                interpolate(prevBox.maxZ, box.maxZ, delta));
    }

    /**
     * Clamps a value between a minimum and maximum value.
     *
     * @param value The value to clamp
     * @param min The minimum allowed value
     * @param max The maximum allowed value
     * @return The clamped value between min and max
     */
    public static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }


    /**
     * Clamps a value between a minimum and maximum value.
     *
     * @param value The value to clamp
     * @param min The minimum allowed value
     * @param max The maximum allowed value
     * @return The clamped value between min and max
     */
    public static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    /**
     * Returns a {@link List} of all the {@link BlockPos} positions in the
     * given {@link Box} that match the player position level
     *
     * @param box
     * @param pos The player position
     * @return
     */
    public static List<BlockPos> getAllInBox(Box box, BlockPos pos) {
        final List<BlockPos> intersections = new ArrayList<>();
        for (int x = (int) Math.floor(box.minX); x < Math.ceil(box.maxX); x++) {
            for (int z = (int) Math.floor(box.minZ); z < Math.ceil(box.maxZ); z++) {
                intersections.add(new BlockPos(x, pos.getY(), z));
            }
        }
        return intersections;
    }

    public static List<BlockPos> getAllInBox(Box box) {
        final List<BlockPos> intersections = new ArrayList<>();
        for (int x = (int) Math.floor(box.minX); x < Math.ceil(box.maxX); x++) {
            for (int y = (int) Math.floor(box.minY); y < Math.ceil(box.maxY); y++) {
                for (int z = (int) Math.floor(box.minZ); z < Math.ceil(box.maxZ); z++) {
                    intersections.add(new BlockPos(x, y, z));
                }
            }
        }
        return intersections;
    }

    public static BlockPos getClientRoundedPosition(final double x, final double y, final double z) {
        final int flooredX = MathHelper.floor(x);
        final int flooredY = (int) Math.round(y);
        final int flooredZ = MathHelper.floor(z);
        return new BlockPos(flooredX, flooredY, flooredZ);
    }

    public static double squared(double value) {
        return value * value;
    }

    public static double cubed(double value) {
        return value * value * value;
    }

    /**
     * Method which returns a double between two input numbers
     *
     * @param min minimal number
     * @param max maximal number
     * @return random between both numbers
     */
    public static double getRandom(double min, double max) {
        if (min == max) {
            return min;
        } else if (min > max) {
            final double d = min;
            min = max;
            max = d;
        }
        return ThreadLocalRandom.current().nextDouble(min, max);
    }
}
