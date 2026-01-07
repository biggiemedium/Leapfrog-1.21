package dev.px.leapfrog.Module.Impl.Movement;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Network.DisconnectEvent;
import dev.px.leapfrog.Event.Player.Movement.PlayerMotionEvent;
import dev.px.leapfrog.Event.Render.Render3DEvent;
import dev.px.leapfrog.Event.World.WorldChangeEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Manager.Visuals.BlockRendererManager;
import dev.px.leapfrog.Module.Impl.Movement.scaffold.tower.AirTower;
import dev.px.leapfrog.Module.Impl.Movement.scaffold.tower.NormalTower;
import dev.px.leapfrog.Module.Impl.Movement.scaffold.tower.VanillaTower;
import dev.px.leapfrog.Module.Module;

import dev.px.leapfrog.Module.api.BlockPlacementModule;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.BoundNumberSetting;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Impl.SubMode;
import dev.px.leapfrog.Util.ADT.CircularQueue;
import dev.px.leapfrog.Util.Game.Entity.PlayerUtil;
import dev.px.leapfrog.Util.Math.MathUtil;
import dev.px.leapfrog.Util.Math.MovementUtil;
import dev.px.leapfrog.Util.Math.Rotations.RotationUtil;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.Queue;

/**
 * @author xgraza & hockeyl8
 * @since 04/13/24
 *
 * Modified by PX
 * @since 07/12/2025
 */
@Module.ModuleInterface(name = "Scaffold", type = Type.Movement, description = "Automatically places blocks for you")
public class Scaffold extends BlockPlacementModule {

    public Scaffold() {
        super(600);
    }

    private BooleanSetting grim = new BooleanSetting("Grim", this, false);

    private final ModeSetting mode = new ModeSetting("Mode", this)
            .add(new SubMode("Normal"))
            .add(new SubMode("Snap"))
            .add(new SubMode("Telly"))
            .setDefault("Normal");

    private ModeSetting towerMode = new ModeSetting("Tower Mode", this)
            .add(new SubMode("Disabled"))
            .add(new NormalTower("Normal", this))
            .add(new VanillaTower("Vanilla", this))
            .add(new AirTower("Air", this))
            .setDefault("Disabled");

    private ModeSetting keepY = new ModeSetting("Keep Y", this)
            .add(new SubMode("Off"))
            .add(new SubMode("On"))
            .add(new SubMode("Auto Jump"))
            .setDefault("Off");

    private BoundNumberSetting rotationSpeed = new BoundNumberSetting("Rotation Speed", this,5, 10, 0, 10, 1);
    private BlockData lastPlaced;

    private Queue<BlockData> previousPlaced; // for rendering

    @Override
    protected void onEnable() {
        this.lastPlaced = null;
        this.previousPlaced = new CircularQueue<>(5);
    }

    @Override
    protected void onDisable() {
        if(isNullCheck()) return;
        Leapfrog.INVENTORY.syncToClient();
        this.lastPlaced = null;
    }

    @Subscribe
    public void onMotion(PlayerMotionEvent event) {
        final BlockData blockData = getBlockData();

        // Don't run ts unless we got a block
        if (blockData == null) return;

        this.lastPlaced = blockData;

        final int blockSlot = getBlockSlot();
        if (blockSlot == -1) {
            return;
        }

        if (grim.getValue() && blockData.getHitResult() == null) {
            return;
        }

        // Don't rotate if standing still
        if(!MovementUtil.isMoving() && !mc.options.jumpKey.isPressed()) {
            return;
        }

        float currentYaw = mc.player.getYaw();
        float currentPitch = mc.player.getPitch();

        float targetYaw = currentYaw;
        float targetPitch = currentPitch;

        // Calculate rotations depending on mode
        switch (mode.getValue().getName()) {
            case "Normal" -> {
                float[] rotations = calculateRotationsToBlock(blockData);
                targetYaw = rotations[0];
                targetPitch = rotations[1];
            }
            case "Snap" -> { // no smothing
                // Snap instantly to the target rotation (no smoothing)
                float[] rotations = calculateRotationsToBlock(blockData);
                targetYaw = rotations[0];
                targetPitch = rotations[1];
            }
            case "Telly" -> {
                if (mc.player.isOnGround() && MovementUtil.isMoving() && Leapfrog.POSITION.getOffGroundTicks() == 0) {
                    mc.player.jump();
                }
                float[] rotations = calculateRotationsToBlock(blockData);
                targetYaw = rotations[0];
                targetPitch = rotations[1];
            }
        }

        // Smoothly interpolate current rotation toward target rotation
        float speed = rotationSpeed.getValue().floatValue();
        if(mode.getValue().getName().equalsIgnoreCase("Normal")) {
            speed = (float) MathUtil.getRandom(rotationSpeed.getValue().doubleValue(), rotationSpeed.getSecondValue().doubleValue());
        }
        float smoothYaw = smoothRotation(currentYaw, targetYaw, speed);
        float smoothPitch = smoothRotation(currentPitch, targetPitch, speed);

        // Instead of immediately setting rotation here -> pass smooth rotations to placeBlock callback
        boolean result = Leapfrog.INTERACTION.placeBlock(blockData.getHitResult(), blockSlot, false, (state, angles) -> {
            if (!state) {
                // Place failed or done -> optionally reset rotation or sync here
                if (grim.getValue()) {
                    Leapfrog.ROTATION.setRotationSilentSync(true);
                }
                return;
            }

            this.previousPlaced.add(blockData);
            // If no angles provided by blockData -> fallback to smooth rotations
            float[] usedAngles = angles;
            if (usedAngles == null) {
                usedAngles = new float[]{smoothYaw, smoothPitch};
            }

            if (grim.getValue()) {
                Leapfrog.ROTATION.setRotationSilent(usedAngles[0], usedAngles[1], true);
            } else {
                setRotation(usedAngles[0], usedAngles[1]);
            }
        });

        // Renders

        if (lastPlaced == null || lastPlaced.getHitResult() == null) {
            return;
        }

        Leapfrog.RENDERER.addPlacement(lastPlaced.getPos().offset(lastPlaced.getSide()), 1_000);

    }

    @Subscribe
    public void onRender3D(Render3DEvent event) {
        // Add block placements
        if(isNullCheck() || previousPlaced.isEmpty()) return;
       // BlockRendererManager renderer = Leapfrog.RENDERER;
//
       // for (BlockData b : previousPlaced) {
       //     BlockPos pos = b.getPos();
       //     if (!renderer.isRendering(pos)) {
       //         renderer.addPlacement(pos, 3000); // TODO: configurable fadeTime
       //     }
       // }
    }

    private float[] calculateRotationsToBlock(BlockData blockData) {
        Vec3d eyePos = mc.player.getCameraPosVec(1.0f);
        Vec3d targetPos = blockData.getHitResult().getPos();

        return RotationUtil.getRotationsTo(eyePos, targetPos);
    }

    private float smoothRotation(float current, float target, float speed) {
        float delta = MathHelper.wrapDegrees(target - current);

        if (delta > speed) {
            delta = speed;
        } else if (delta < -speed) {
            delta = -speed;
        }

        return current + delta;
    }

    private BlockData getBlockData() {
        double posY = mc.player.getY();
        if (!keepY.getValue().getName().equalsIgnoreCase("On") || mc.player.isOnGround()) {
            posY = (int) Math.round(mc.player.getY());
        }

        final BlockPos pos = PlayerUtil.getRoundedBlockPos(mc.player.getX(), posY, mc.player.getZ()).down();

        for (final Direction direction : Direction.values()) {
            final BlockPos neighbor = pos.offset(direction);
            if (!mc.world.getBlockState(neighbor).isReplaceable()) {
                return new BlockData(neighbor, direction.getOpposite());
            }
        }

        for (final Direction direction : Direction.values()) {
            final BlockPos neighbor = pos.offset(direction);
            if (mc.world.getBlockState(neighbor).isReplaceable()) {
                for (final Direction direction1 : Direction.values()) {
                    final BlockPos neighbor1 = neighbor.offset(direction1);
                    if (!mc.world.getBlockState(neighbor1).isReplaceable()) {
                        return new BlockData(neighbor1, direction1.getOpposite());
                    }
                }
            }
        }

        return null;
    }

    private int getBlockSlot() {
        final ItemStack serverStack = Leapfrog.INVENTORY.getServerItem();
        if (!serverStack.isEmpty() && serverStack.getItem() instanceof BlockItem) {
            return Leapfrog.INVENTORY.getServerSlot();
        }

        int blockSlot = -1;
        int count = 0;
        for (int i = 0; i < 9; ++i) {
            final ItemStack itemStack = mc.player.getInventory().getStack(i);

                if (blockSlot == -1 || itemStack.getCount() > count) {
                    blockSlot = i;
                    count = itemStack.getCount();
                }
            }

        return blockSlot;
    }

    private static class BlockData {
        private BlockHitResult hitResult;
        private float[] angles;

        public BlockData(final BlockPos pos, final Direction direction) {
            this(new BlockHitResult(pos.toCenterPos(), direction, pos, false), null);
        }

        public BlockData(final BlockHitResult hitResult, final float[] angles) {
            this.hitResult = hitResult;
            this.angles = angles;
        }

        public BlockHitResult getHitResult() {
            return hitResult;
        }

        public void setHitResult(BlockHitResult hitResult) {
            this.hitResult = hitResult;
        }

        public BlockPos getPos() {
            return hitResult.getBlockPos();
        }

        public Direction getSide() {
            return hitResult.getSide();
        }

        public float[] getAngles() {
            return angles;
        }

        public void setAngles(float[] angles) {
            this.angles = angles;
        }
    }

    @Subscribe
    public void onDisconnect(DisconnectEvent event) {
        this.lastPlaced = null;
        this.toggle();
    }

    @Subscribe
    public void onWorldChange(WorldChangeEvent event) {
        this.lastPlaced = null;
        this.toggle();
    }
}
