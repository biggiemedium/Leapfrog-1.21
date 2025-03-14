package dev.px.leapfrog.Util.Math;

import dev.px.leapfrog.Util.Global;
import net.minecraft.util.math.Vec3d;

public class MovementUtil implements Global {

    public static void stopMovement() {
        mc.player.setVelocity(new Vec3d(0, 0, 0));
    }

    public static boolean isMoving() {
        return mc.player.forwardSpeed != 0 || mc.player.sidewaysSpeed != 0;
    }
}
