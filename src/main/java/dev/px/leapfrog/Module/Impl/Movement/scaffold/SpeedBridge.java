package dev.px.leapfrog.Module.Impl.Movement.scaffold;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Input.InputMoveEvent;
import dev.px.leapfrog.Event.Player.Movement.PlayerMotionEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Impl.Movement.Scaffold;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Setting.Mode;
import net.minecraft.block.AirBlock;
import net.minecraft.block.Block;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public class SpeedBridge extends Mode<Scaffold> {

    private BooleanSetting activeOnSneak = new BooleanSetting("Active on Sneak", this, true);
    private NumberSetting sneakSlowdownMultiplier = new NumberSetting("Sneak Slowdown", this, 3.0, 0.1, 5.0, 1);
    private BooleanSetting place = new BooleanSetting("Place", this, true);
    private BooleanSetting renderPlacements = new BooleanSetting("Render Placements", this, true);
    private BooleanSetting lock45Degrees = new BooleanSetting("Lock 45°", this, true);

    private BlockPos lastPlacedPos = null;
    private long lastPlaceTime = 0;
    private static final long PLACE_DELAY = 50;

    /**
     * Constructs a SpeedBridge mode
     *
     * @param name   The name of the mode.
     * @param parent The parent Scaffold module.
     */
    public SpeedBridge(String name, Scaffold parent) {
        super(name, parent);
    }

    @Override
    public void onDisable() {
        if(mc.player != null && mc.player.isSneaking()) {
            mc.options.sneakKey.setPressed(false);
        }
    }

    @Subscribe
    public void onMotion(PlayerMotionEvent event) {
        if(isNullCheck()) return;

        switch (event.getStage()) {
            case Pre -> {
                if (lock45Degrees.getValue()) {
                    float adjustedYaw = adjustYawToNearest45(mc.player.getYaw());
                    mc.player.setYaw(adjustedYaw);
                }

                if (getBlockUnderPlayer(mc.player) instanceof AirBlock) {
                    if (mc.player.isOnGround()) {
                        mc.options.sneakKey.setPressed(true);

                        if (place.getValue() && mc.player.getMainHandStack().getItem() instanceof BlockItem) {
                            handleBlockPlacement();
                        }
                    }
                } else if (mc.player.isOnGround()) {
                    mc.options.sneakKey.setPressed(false);
                }
            }

            case Post -> {
                if (place.getValue() && mc.player.isOnGround()) {
                    BlockPos pos = mc.player.getBlockPos().down();
                    if (!(getBlock(pos) instanceof AirBlock)) {
                        mc.options.sneakKey.setPressed(false);
                    }
                }
            }
        }
    }

    @Subscribe
    public void onInput(InputMoveEvent event) {
        boolean shouldSneak = activeOnSneak.getValue() && mc.options.sneakKey.isPressed();
        event.setSneak(shouldSneak || (!activeOnSneak.getValue() && mc.options.sneakKey.isPressed()));

        if (shouldSneak && mc.player.isOnGround()) {
            event.setSneakSlowDownMultiplier(sneakSlowdownMultiplier.getValue().floatValue());
        }
    }

    /**
     * Handles block placement logic
     */
    private void handleBlockPlacement() {
        if (System.currentTimeMillis() - lastPlaceTime < PLACE_DELAY) {
            return;
        }

        Direction facing = mc.player.getHorizontalFacing();
        BlockPos playerPos = new BlockPos(mc.player.getBlockX(), (int)Math.floor(mc.player.getY() - 1), mc.player.getBlockZ());
        BlockPos placementPos = playerPos.offset(facing);

        if (!mc.world.getBlockState(placementPos).isReplaceable()) {
            return;
        }

        boolean strictDir = ((Scaffold)getParent()).strictDirection.getValue();
        boolean grimMode = ((Scaffold)getParent()).grim.getValue();

        Direction placeDir;
        if (grimMode) {
            placeDir = Leapfrog.INTERACTION.getPlaceDirectionGrim(placementPos);
        } else {
            placeDir = Leapfrog.INTERACTION.getInteractDirection(placementPos, strictDir);
            if (placeDir == null && strictDir) {
                placeDir = Leapfrog.INTERACTION.getInteractDirection(placementPos, false);
            }
        }

        if (placeDir == null) {
            return;
        }

        int hotbarSlot = mc.player.getInventory().selectedSlot;

        boolean placed = Leapfrog.INTERACTION.placeBlock(
                placementPos,
                placeDir,
                hotbarSlot,
                true,
                (state, angles) -> {
                    if (state) {
                        float targetYaw = mc.player.getYaw();
                        if (lock45Degrees.getValue()) {
                            targetYaw = adjustYawToNearest45(targetYaw);
                        }
                        ((Scaffold)getParent()).setRotation(targetYaw, 75.0f);
                    }
                }
        );

        if (placed) {
            lastPlacedPos = placementPos;
            lastPlaceTime = System.currentTimeMillis();

            if (renderPlacements.getValue()) {
                // Use your own rendering implementation
                Leapfrog.RENDERER.addPlacement(placementPos);
            }

            // Briefly unshift and then shift again to create a natural bridging pattern
            mc.options.sneakKey.setPressed(false);
            mc.player.setSprinting(false);
        }
    }

    /**
     * Gets the block under a player
     * @param player The player entity
     * @return The block under the player
     */
    public Block getBlockUnderPlayer(PlayerEntity player) {
        return getBlock(new BlockPos((int) player.getX(), (int) player.getY() - 1, (int) player.getZ()));
    }

    /**
     * Gets the block at a position
     * @param pos The block position
     * @return The block at the position
     */
    public Block getBlock(BlockPos pos) {
        return mc.world.getBlockState(pos).getBlock();
    }

    /**
     * Adjusts yaw to nearest 45 degree angle
     * @param yaw Current yaw
     * @return Adjusted yaw
     */
    private float adjustYawToNearest45(float yaw) {
        return Math.round(yaw / 45.0f) * 45.0f;
    }
}
