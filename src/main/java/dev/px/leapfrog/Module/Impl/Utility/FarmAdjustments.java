package dev.px.leapfrog.Module.Impl.Utility;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Event.World.WorldBlockBreakEvent;
import dev.px.leapfrog.Event.World.WorldCropBlockCollision;
import dev.px.leapfrog.Event.World.WorldFarmLandTrampleEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.RotationModule;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Setting.SettingGroup;
import dev.px.leapfrog.Util.Game.Block.BlockUtil;
import dev.px.leapfrog.Util.Math.Rotations.RotationUtil;
import net.minecraft.block.*;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/*
TODO: Fix Rendering and test rotations
 */
@Module.ModuleInterface(name = "Farm Adjustments", type = Type.Utility, description = "Makes Farming easier")
public class FarmAdjustments extends RotationModule {

    private BooleanSetting noTrample = new BooleanSetting("No Trample", this, true);
    private BooleanSetting protectCrops = new BooleanSetting("No Crop Break", this, false); // buggy ?

    private BooleanSetting lawnMower = new BooleanSetting("Lawn Mower", this, false);
    private SettingGroup mowerSettings = new SettingGroup("Mower Settings", this, () -> !lawnMower.getValue());
    private BooleanSetting flowers = new BooleanSetting("Flowers", mowerSettings, false,
            () -> !lawnMower.getValue());
    private NumberSetting range = new NumberSetting("Lawn Mower Range", mowerSettings, 3.5, 2.5, 4.5, 1,
            () -> !lawnMower.getValue());
    private BooleanSetting renderBreak = new BooleanSetting("Render Break", mowerSettings, true,
            () -> !lawnMower.getValue());

    @Subscribe
    public void onTick(PlayerTickEvent event) {
        if(isNullCheck() || mc.interactionManager == null) return;

        if(lawnMower.getValue()) {
            BlockPos mowerBlock = BlockUtil.getSphere(mc.player.getBlockPos(), range.getValue().floatValue(), range.getValue().intValue(), false, true, 0)
                    .stream()
                    .filter(filter -> lawnMowerCheck(filter))
                    .findFirst()
                    .orElse(null);

            if(mowerBlock != null && !isRotationBlocked()) {
                float[] getLookAt = RotationUtil.getRotationsTo(
                        new Vec3d(
                                mc.player.getX(),
                                mc.player.getY(),
                                mc.player.getZ()
                        ),
                        new Vec3d(
                           mowerBlock.getX() + 0.5,
                        mowerBlock.getY() + 0.5,
                        mowerBlock.getZ() + 0.5));

                this.setRotation(getLookAt[0], getLookAt[1]);
                mc.interactionManager.updateBlockBreakingProgress(mowerBlock, Direction.DOWN);


                if(renderBreak.getValue()) {
                    Leapfrog.RENDERER.addPlacement(mowerBlock, 1_000);
                }
            }

        }
    }

    /**
     * Im pretty sure no AC detects this because its so stupid of a module
     * @param event
     */
    @Subscribe
    public void onTrample(WorldFarmLandTrampleEvent event) {
        if(noTrample.getValue()) {
            event.cancel();
        }
    }

    @Subscribe
    public void onBreak(WorldBlockBreakEvent event) {
        if(isNullCheck()) return;
        if(protectCrops.getValue()) {
            if (mc.world.getBlockState(event.getBlockPosition()).getBlock() instanceof CropBlock) {
                event.cancel();
            }
        }
    }

    @Subscribe
    public void onCropCollision(WorldCropBlockCollision event) {
        if(protectCrops.getValue()) {
            event.cancel();
        }
    }

    private boolean lawnMowerCheck(BlockPos pos) {
        Block block = mc.world.getBlockState(pos).getBlock();

        // Target plant blocks (tall grass, ferns, etc.) but not grass blocks (terrain)
        if (block instanceof PlantBlock && !(block instanceof CropBlock) && !(block instanceof StemBlock))
            return true;

        // Specific check for tall plants
        if (block instanceof TallPlantBlock)
            return true;

        // Optional flower breaking
        if (flowers.getValue() && block instanceof FlowerBlock)
            return true;

        return false;
    }
}
