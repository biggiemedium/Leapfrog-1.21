package dev.px.leapfrog.Module.Impl.Movement.scaffold;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Input.InputMoveEvent;
import dev.px.leapfrog.Event.Player.Movement.PlayerMotionEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Impl.Movement.Scaffold;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Setting.Mode;
import dev.px.leapfrog.Util.Math.Rotations.RotationCallback;
import net.minecraft.block.AirBlock;
import net.minecraft.item.BlockItem;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/**
 * Simulates legit speed bridging. automatically sneaks/unsneaks player
 */
public class SpeedBridge extends Mode<Scaffold> {

    private BooleanSetting activeWhileSneaking = new BooleanSetting("Sneak Activation", this, false);
    private NumberSetting lookAngle = new NumberSetting("Look Angle", this, 75, 45, 85, 0);
    private NumberSetting edgeDistance = new NumberSetting("Edge Distance", this, 0.35, 0.2, 0.45, 1);
    private BooleanSetting rotations = new BooleanSetting("Rotations", this, true);
    private NumberSetting placeDelay = new NumberSetting("Place Delay", this, 2, 0, 10, 0);

    private BlockPos targetPos;
    private BlockPos supportPos;
    private Direction targetFace;
    private boolean shouldPlace = false;
    private boolean isSneaking = false;
    private boolean blockJustPlaced = false;
    private int delayTicks = 0;

    /**
     * Constructs a new Mode with the given name and parent.
     *
     * @param name   The name of the mode.
     * @param parent The parent object or module associated with this mode.
     */
    public SpeedBridge(String name, Scaffold parent) {
        super(name, parent);
    }

    @Subscribe
    public void onMotion(PlayerMotionEvent event) {
        if(isNullCheck()) return;

        if(!isHoldingBlock()) return;

        if(activeWhileSneaking.getValue() && !mc.player.isSneaking()) return;

        if(event.getStage() == PlayerMotionEvent.Stage.Pre) {
            boolean isOnEdge = isPlayerOnEdge();
            BlockPos targetBlockPos = getTargetPlacementPos();
            boolean canPlace = targetBlockPos != null && findSupportBlock(targetBlockPos);

            if(blockJustPlaced) {
                mc.options.sneakKey.setPressed(false);
                isSneaking = false;
                blockJustPlaced = false;
            } else if(isOnEdge && canPlace) {
                mc.options.sneakKey.setPressed(true);
                isSneaking = true;
                shouldPlace = true;
            } else if(!isOnEdge) {
                mc.options.sneakKey.setPressed(false);
                isSneaking = false;
            }

            if(rotations.getValue() && shouldPlace && targetPos != null) {
                float pitch = lookAngle.getValue().floatValue();
                event.setPitch(pitch);

                if(supportPos != null) {
                    Vec3d vecToBlock = Vec3d.ofCenter(supportPos).subtract(mc.player.getEyePos());
                    vecToBlock = vecToBlock.normalize();

                    double yaw = Math.toDegrees(Math.atan2(vecToBlock.z, vecToBlock.x)) - 90.0;
                    event.setYaw((float) yaw);
                }
            }
        } else if(event.getStage() == PlayerMotionEvent.Stage.Post) {
            if(delayTicks > 0) {
                delayTicks--;
            } else if(shouldPlace && targetPos != null && isHoldingBlock()) {
                placeBlock();
                blockJustPlaced = true;
                delayTicks = placeDelay.getValue().intValue();
            }

            shouldPlace = false;
        }
    }

    @Subscribe
    public void onInputMove(InputMoveEvent event) {
        if(isNullCheck()) return;

        if(!isHoldingBlock()) return;

        if(activeWhileSneaking.getValue() && !mc.player.isSneaking()) return;

        boolean isOnEdge = isPlayerOnEdge();
        BlockPos targetBlockPos = getTargetPlacementPos();
        boolean canPlace = targetBlockPos != null && findSupportBlock(targetBlockPos);

        if(isOnEdge && canPlace) {
            event.setSneak(true);
        }
    }

    private boolean isHoldingBlock() {
        return mc.player.getMainHandStack().getItem() instanceof BlockItem;
    }

    private boolean isPlayerOnEdge() {
        if(isNullCheck()) return false;

        BlockPos playerPos = BlockPos.ofFloored(mc.player.getPos().subtract(0, 0.1, 0));
        Direction facing = mc.player.getHorizontalFacing();

        double edgeDist = edgeDistance.getValue().doubleValue();

        if(facing == Direction.NORTH) {
            double zDist = mc.player.getZ() - playerPos.getZ();
            return zDist < edgeDist;
        } else if(facing == Direction.SOUTH) {
            double zDist = playerPos.getZ() + 1.0 - mc.player.getZ();
            return zDist < edgeDist;
        } else if(facing == Direction.WEST) {
            double xDist = mc.player.getX() - playerPos.getX();
            return xDist < edgeDist;
        } else if(facing == Direction.EAST) {
            double xDist = playerPos.getX() + 1.0 - mc.player.getX();
            return xDist < edgeDist;
        }

        return false;
    }

    private BlockPos getTargetPlacementPos() {
        if(isNullCheck()) return null;

        BlockPos playerPos = BlockPos.ofFloored(mc.player.getPos().subtract(0, 0.1, 0));
        Direction facing = mc.player.getHorizontalFacing();

        BlockPos targetPos = playerPos.offset(facing);

        if(mc.world.getBlockState(targetPos).getBlock() instanceof AirBlock &&
                mc.world.getBlockState(targetPos.down()).getBlock() instanceof AirBlock) {
            return targetPos.down();
        }

        return null;
    }

    private boolean findSupportBlock(BlockPos targetBlockPos) {
        for(Direction facing : Direction.values()) {
            BlockPos supportBlock = targetBlockPos.offset(facing);
            if(!(mc.world.getBlockState(supportBlock).getBlock() instanceof AirBlock)) {
                supportPos = supportBlock;
                targetPos = targetBlockPos;
                targetFace = facing.getOpposite();
                return true;
            }
        }

        return false;
    }

    private void placeBlock() {
        if(targetPos == null || supportPos == null) return;

        Vec3d hitVec = Vec3d.ofCenter(supportPos)
                .add(new Vec3d(
                        targetFace.getOffsetX() * 0.5,
                        targetFace.getOffsetY() * 0.5,
                        targetFace.getOffsetZ() * 0.5
                ));

        BlockHitResult hitResult = new BlockHitResult(
                hitVec,
                targetFace,
                supportPos,
                false
        );

        RotationCallback callback = null;
        if(rotations.getValue()) {
            callback = (lock, rotations) -> {
                if(lock) {
                    getParent().setRotation(rotations[0], rotations[1]);
                }
            };
        }

        int slot = mc.player.getInventory().selectedSlot;
        Leapfrog.INTERACTION.placeBlock(hitResult, slot, true, callback);
    }
}