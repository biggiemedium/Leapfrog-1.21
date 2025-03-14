package dev.px.leapfrog.Module.Impl.Movement;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Player.PlayerMotionEvent;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Util.Hole.Hole;
import dev.px.leapfrog.Util.Hole.HoleMaterial;
import dev.px.leapfrog.Util.Hole.HoleType;
import dev.px.leapfrog.Util.Hole.HoleUtil;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/**
 * HoleAnchor module - Automatically moves player into holes when looking down
 * Helps with preventing falling off edges when near holes
 */
@Module.ModuleInterface(name = "Anchor", type = Type.Movement)
public class Anchor extends Module {

    /**
     * Required pitch angle to activate hole anchoring
     */
    private final NumberSetting pitch = new NumberSetting("Pitch", this, 60, 0, 90, 1);

    /**
     * Whether to pull player to center of hole or just stop movement
     */
    private final BooleanSetting pull = new BooleanSetting("Pull", this, true);

    /**
     * Maximum distance to check for holes below player
     */
    private final NumberSetting maxDistance = new NumberSetting("MaxDistance", this, 3, 1, 5, 1);

    /**
     * Whether to only anchor in pure bedrock or obsidian holes (not mixed)
     */
    private final BooleanSetting fullHoleOnly = new BooleanSetting("Full Hole Only", this, false);

    /**
     * Handles player tick events for hole anchoring functionality
     */
    @Subscribe
    public void onPlayerTick(PlayerTickEvent event) {
        if (mc.player == null) return;

        if (mc.player.getPitch() > pitch.getValue().intValue()) {
            BlockPos playerPos = BlockPos.ofFloored(mc.player.getPos());

            if (isAboveHole(playerPos)) {
                if (!pull.getValue()) {
                    mc.player.setVelocity(0, mc.player.getVelocity().getY(), 0);
                } else {
                    Vec3d center = new Vec3d(
                            Math.floor(mc.player.getX()) + 0.5,
                            Math.floor(mc.player.getY()),
                            Math.floor(mc.player.getZ()) + 0.5
                    );

                    if (Math.abs(center.x - mc.player.getX()) > 0.1 || Math.abs(center.z - mc.player.getZ()) > 0.1) {
                        double xDiff = center.x - mc.player.getX();
                        double zDiff = center.z - mc.player.getZ();
                        mc.player.setVelocity(
                                Math.min(xDiff / 2.0, 0.2),
                                mc.player.getVelocity().getY(),
                                Math.min(zDiff / 2.0, 0.2)
                        );
                    }
                }
            }
        }
    }

    /**
     * Checks if the player is above a valid hole
     * @param playerPos The position to check from
     * @return true if a valid hole is detected below
     */
    private boolean isAboveHole(BlockPos playerPos) {
        int maxDist = maxDistance.getValue().intValue();

        for (int i = 1; i <= maxDist; i++) {
            BlockPos pos = playerPos.down(i);

            Hole singleHole = HoleUtil.isHole(pos, HoleType.SINGLE);
            if (singleHole != null && singleHole.isValid() && isValidHoleMaterial(singleHole)) {
                return true;
            }

            Hole doubleHole = HoleUtil.isHole(pos, HoleType.DOUBLE);
            if (doubleHole != null && doubleHole.isValid() && isValidHoleMaterial(doubleHole)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks if the hole material meets the requirements
     * @param hole The hole to check
     * @return true if the hole material is valid based on settings
     */
    private boolean isValidHoleMaterial(Hole hole) {
        if (!fullHoleOnly.getValue()) {
            return true;
        }

        HoleMaterial material = hole.getMaterial();
        return material == HoleMaterial.BEDROCK || material == HoleMaterial.OBSIDIAN;
    }
}