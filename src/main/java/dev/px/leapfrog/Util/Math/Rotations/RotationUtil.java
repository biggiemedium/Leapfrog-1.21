package dev.px.leapfrog.Util.Math.Rotations;


import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class RotationUtil {

    /**
     * Calculates the yaw and pitch required to face from one point in 3D space to another.
     *
     * <p>This method computes the horizontal (yaw) and vertical (pitch) rotation angles needed
     * to look from the source position toward the destination position in a Minecraft world.
     * It assumes the input vectors are world coordinates and does not add any randomness or interpolation.
     *
     * @param src  The source position (usually the entity's eye position).
     * @param dest The destination position to look at.
     * @return A float array where:
     *         index 0 is the yaw (horizontal angle),
     *         index 1 is the pitch (vertical angle).
     */
    public static float[] getRotationsTo(Vec3d src, Vec3d dest) {
        float yaw = (float) (Math.toDegrees(Math.atan2(dest.subtract(src).z,
                dest.subtract(src).x)) - 90);
        float pitch = (float) Math.toDegrees(-Math.atan2(dest.subtract(src).y,
                Math.hypot(dest.subtract(src).x, dest.subtract(src).z)));
        return new float[]{ MathHelper.wrapDegrees(yaw), MathHelper.wrapDegrees(pitch) };
    }

    /**
     * Converts pitch and yaw angles (in degrees) into a normalized direction vector.
     *
     * <p>This method transforms Minecraft-style rotation angles into a unit vector
     * pointing in the direction those angles represent in 3D space.
     *
     * @param pitch The vertical rotation angle in degrees (looking up/down).
     * @param yaw   The horizontal rotation angle in degrees (looking left/right).
     * @return A Vec3d representing the direction vector corresponding to the given pitch and yaw.
     */
    public static Vec3d getRotationVector(float pitch, float yaw) {
        // Convert pitch and yaw from degrees to radians
        float pitchRad = pitch * ((float) Math.PI / 180.0f);
        float yawRad = -yaw * ((float) Math.PI / 180.0f);

        // Calculate the cosine and sine of yaw and pitch
        float cosYaw = MathHelper.cos(yawRad);
        float sinYaw = MathHelper.sin(yawRad);
        float cosPitch = MathHelper.cos(pitchRad);
        float sinPitch = MathHelper.sin(pitchRad);

        // Combine to form the direction vector
        return new Vec3d(sinYaw * cosPitch, -sinPitch, cosYaw * cosPitch);
    }
    /**
     * Calculates the yaw and pitch angles required for an entity to look at a specific target position in 3D space.
     *
     * @param targetX    The X-coordinate of the target position.
     * @param targetY    The Y-coordinate of the target position.
     * @param targetZ    The Z-coordinate of the target position.
     * @param entity     The entity from which the rotations are calculated (typically a player).
     * @param randomize  If true, adds small random offsets to yaw and pitch to simulate natural movement.
     * @return A float array where:
     *         index 0 is the yaw (horizontal rotation),
     *         index 1 is the pitch (vertical rotation).
     */
    public static float[] getRotationsTo(double targetX, double targetY, double targetZ, Entity entity, boolean randomize) {
        // Get the position of the entity's eyes (not just feet level)
        Vec3d eyePos = entity.getPos().add(0, entity.getEyeHeight(entity.getPose()), 0);

        // Calculate deltas between the eye position and the target position
        double dx = targetX - eyePos.x;
        double dy = eyePos.y - targetY; // Invert Y for pitch calculation
        double dz = targetZ - eyePos.z;

        // Distance in the horizontal (XZ) plane
        double horizontalDistance = MathHelper.sqrt((float) (dx * dx + dz * dz));

        // Calculate yaw using arctangent and adjust for Minecraft's coordinate system
        float yaw = (float) MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(dz, dx)) - 90.0);

        // Calculate pitch using vertical and horizontal distance, clamp between -90 and 90
        float pitch = (float) MathHelper.clamp(
                MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(dy, horizontalDistance))), -90f, 90f
        );

        // Optionally add small random offset to simulate imperfect aim
        if (randomize) {
            yaw += (Math.random() - 0.5f) * 4f;
            pitch += (Math.random() - 0.5f) * 4f;
        }

        return new float[]{yaw, pitch};
    }


}
