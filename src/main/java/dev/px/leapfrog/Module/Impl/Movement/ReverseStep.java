package dev.px.leapfrog.Module.Impl.Movement;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Player.Movement.PlayerMotionEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Setting.SettingGroup;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

@Module.ModuleInterface(name = "Reverse Step", type = Type.Movement, description = "Makes you fall faster")
public class ReverseStep extends Module {

    public ReverseStep() {

    }

    private NumberSetting fallDistance = new NumberSetting("Fall distance", this, 3, 0, 10, 1);

    @Subscribe
    public void onMotion(PlayerMotionEvent event) {
        if(isNullCheck()) return;
        if(Leapfrog.ANTICHEAT.hasPassed(300)) return;
        if (mc.player.isRiding() || mc.player.isFallFlying() || mc.player.isHoldingOntoLadder() ||
                mc.player.isInLava() || mc.player.isTouchingWater() || mc.player.input.jumping ||
                mc.player.input.sneaking) {
            return;
        }

        /**
         * Check if player is on ground and at an edge where they could fall
         */
        if (mc.player.isOnGround() && isAtBlockEdge()) {
            double fallSpeed = fallDistance.getValue().doubleValue();
            mc.player.setVelocity(mc.player.getVelocity().getX(), -fallSpeed, mc.player.getVelocity().getZ());
        }
    }

    /**
     * Checks if the player is standing at the edge of a block
     * by verifying there's no solid ground directly beneath them
     */
    private boolean isAtBlockEdge() {
        BlockPos playerPos = mc.player.getBlockPos();
        double playerX = mc.player.getX();
        double playerZ = mc.player.getZ();
        double playerY = mc.player.getY();

        /**
         * Check multiple points around the player's feet to detect edges
         */
        double[][] checkPoints = {
                {playerX + 0.3, playerZ + 0.3},
                {playerX - 0.3, playerZ + 0.3},
                {playerX + 0.3, playerZ - 0.3},
                {playerX - 0.3, playerZ - 0.3}
        };

        for (double[] point : checkPoints) {
            BlockPos checkPos = new BlockPos((int)point[0], (int)(playerY - 1), (int)point[1]);
            if (mc.world.getBlockState(checkPos).isAir()) {
                return true;
            }
        }

        return false;
    }

    /**
     * Alternative edge detection method - checks if there's empty space below
     * within the specified fall distance
     */
    private boolean hasSpaceBelow() {
        Box playerBox = mc.player.getBoundingBox();
        double fallDist = fallDistance.getValue().doubleValue();

        /**
         * Check every 0.5 blocks down instead of 0.01 for better performance
         */
        for (double i = 0.5; i <= fallDist; i += 0.5) {
            if (mc.world.isSpaceEmpty(mc.player, playerBox.offset(0, -i, 0))) {
                return true;
            }
        }

        return false;
    }

    @Override
    public String getMetaData() {
        return String.valueOf(fallDistance.getValue().floatValue());
    }
}
