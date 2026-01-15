package dev.px.leapfrog.Manager.Game;

import dev.px.leapfrog.Util.Game.Block.BlockUtil;
import dev.px.leapfrog.Util.Game.Item.EnchantmentUtil;
import dev.px.leapfrog.Util.Math.MovementUtil;
import dev.px.leapfrog.Util.Math.Rotations.RotationCallback;
import dev.px.leapfrog.Util.Math.Rotations.RotationUtil;
import dev.px.leapfrog.Util.Network.PacketUtil;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.*;
import net.minecraft.util.shape.VoxelShape;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.Global;

import java.util.HashSet;
import java.util.Set;

/**
 * @author xgraza
 * @since 2.0
 */
public class InteractionManager implements Global {

    public InteractionManager() {
        Leapfrog.EVENT_BUS.register(this);
    }

    /**
     * Places a block at the given position with automatic neighbor detection
     *
     * @param pos The position to place the block
     * @param slot The hotbar slot containing the block item
     * @param strictDirection Whether to use strict NCP direction validation
     * @param clientSwing Whether to swing client-side or packet-side
     * @param rotationCallback Optional rotation handler for the placement
     * @return true if placement was successful
     */
    public boolean placeBlock(final BlockPos pos,
                              final int slot,
                              final boolean strictDirection,
                              final boolean clientSwing,
                              final RotationCallback rotationCallback)
    {
        Direction direction = getInteractDirectionInternal(pos, strictDirection);
        if (direction == null)
        {
            return false;
        }
        final BlockPos neighbor = pos.offset(direction.getOpposite());
        return placeBlock(neighbor, direction, slot, clientSwing, rotationCallback);
    }

    /**
     * Places a block at the given position with automatic neighbor detection
     *
     * @param pos The position to place the block
     * @param slot The hotbar slot containing the block item
     * @param strictDirection Whether to use strict NCP direction validation
     * @param clientSwing Whether to swing client-side or packet-side
     * @param packet Whether to use packet placement or internal placement
     * @param rotationCallback Optional rotation handler for the placement
     * @return true if placement was successful
     */
    public boolean placeBlock(final BlockPos pos,
                              final int slot,
                              final boolean strictDirection,
                              final boolean clientSwing,
                              final boolean packet,
                              final RotationCallback rotationCallback)
    {
        Direction direction = getInteractDirectionInternal(pos, strictDirection);
        if (direction == null)
        {
            return false;
        }
        final BlockPos neighbor = pos.offset(direction.getOpposite());
        return placeBlock(neighbor, direction, slot, clientSwing, packet, rotationCallback);
    }

    public boolean placeBlock(final BlockPos pos,
                              final Direction direction,
                              final int slot,
                              final boolean clientSwing,
                              final RotationCallback rotationCallback)
    {
        return placeBlock(pos, direction, slot, clientSwing, true, rotationCallback);
    }

    /**
     * Places a block at the given position with explicit direction
     *
     * @param pos The position to place against
     * @param direction The direction to place from
     * @param slot The hotbar slot containing the block item
     * @param clientSwing Whether to swing client-side or packet-side
     * @param packet Whether to use packet placement or internal placement
     * @param rotationCallback Optional rotation handler for the placement
     * @return true if placement was successful
     */
    public boolean placeBlock(final BlockPos pos,
                              final Direction direction,
                              final int slot,
                              final boolean clientSwing,
                              final boolean packet,
                              final RotationCallback rotationCallback)
    {
        Vec3d hitVec = pos. toCenterPos().add(new Vec3d(direction.getUnitVector()).multiply(0.5));
        return placeBlock(new BlockHitResult(hitVec, direction, pos, false),
                slot, clientSwing, packet, rotationCallback);
    }

    public boolean placeBlock(final BlockHitResult hitResult,
                              final int slot,
                              final boolean clientSwing,
                              final RotationCallback rotationCallback)
    {
        return placeBlock(hitResult, slot, clientSwing, true, rotationCallback);
    }

    /**
     * Places a block using a pre-calculated BlockHitResult
     *
     * @param hitResult The hit result containing position, direction, and hit vector
     * @param slot The hotbar slot containing the block item
     * @param clientSwing Whether to swing client-side or packet-side
     * @param packet Whether to use packet placement or internal placement
     * @param rotationCallback Optional rotation handler for the placement
     * @return true if placement was successful
     */
    public boolean placeBlock(final BlockHitResult hitResult,
                              final int slot,
                              final boolean clientSwing,
                              final boolean packet,
                              final RotationCallback rotationCallback)
    {
        final boolean isSpoofing = slot != Leapfrog.INVENTORY.getServerSlot();
        if (isSpoofing) {
            Leapfrog. INVENTORY.setSlot(slot);
        }

        final boolean isRotating = rotationCallback != null;
        if (isRotating) {
            float[] angles = RotationUtil.getRotationsTo(mc. player.getEyePos(), hitResult.getPos());
            rotationCallback.handleRotation(true, angles);
        }

        final boolean result = placeBlockImmediately(hitResult, Hand. MAIN_HAND, clientSwing, packet);

        if (isRotating) {
            float[] angles = RotationUtil.getRotationsTo(mc.player.getEyePos(), hitResult.getPos());
            rotationCallback.handleRotation(false, angles);
        }

        if (isSpoofing) {
            Leapfrog.INVENTORY.syncToClient();
        }

        return result;
    }

    /**
     * Immediately places a block with automatic sneaking for interactive blocks
     *
     * @param result The block hit result
     * @param hand The hand to use for placement
     * @param clientSwing Whether to swing client-side or packet-side
     * @param packet Whether to use packet placement or internal placement
     * @return true if placement was successful
     */
    public boolean placeBlockImmediately(final BlockHitResult result,
                                         final Hand hand,
                                         final boolean clientSwing,
                                         final boolean packet)
    {
        final BlockState state = mc.world.getBlockState(result.getBlockPos());
        final boolean shouldSneak = BlockUtil.isSneakBlock(state) && ! mc.player.isSneaking();

        if (shouldSneak) {
            Leapfrog.POSITION.setPacketSneaking(true);
            final float modifier = MathHelper.clamp(0.3f + (EnchantmentUtil.getLevel(mc.player. getEquippedStack(EquipmentSlot.FEET), Enchantments.SWIFT_SNEAK) * 0.15F), 0.0f, 1.0f);
            mc.player.input.movementForward *= modifier;
            mc.player. input.movementSideways *= modifier;
        }

        final ActionResult actionResult = packet ? placeBlockPacket(result, hand) : placeBlockInternally(result, hand);

        if (actionResult.isAccepted() && actionResult.shouldSwingHand()) {
            if (clientSwing) {
                mc.player.swingHand(Hand.MAIN_HAND);
            }
            else {
                PacketUtil.sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
            }
        }

        if (shouldSneak) {
            Leapfrog.POSITION.setPacketSneaking(false);
        }

        return actionResult.isAccepted();
    }

    private ActionResult placeBlockInternally(final BlockHitResult hitResult, final Hand hand) {
        return mc.interactionManager.interactBlock(mc.player, hand, hitResult);
        // Managers.NETWORK.sendSequencedPacket(sequence -> new PlayerInteractBlockC2SPacket(Hand.MAIN_HAND, hitResult, sequence));
        // return ((AccessorClientPlayerInteractionManager) mc.interactionManager).hookInteractBlockInternal(mc.player, Hand.MAIN_HAND, hitResult);
    }

    public ActionResult placeBlockPacket(final BlockHitResult hitResult, final Hand hand) {
        PacketUtil.sendSequencedPacket(id -> new PlayerInteractBlockC2SPacket(hand, hitResult, id));
        return ActionResult.SUCCESS;
    }

    /**
     * Gets the direction to interact from for placing at the given position
     *
     * @param blockPos The position to place the block
     * @param strictDirection Whether to use strict NCP direction validation
     * @return The interaction direction, or Direction.UP if none found
     */
    public Direction getInteractDirection(final BlockPos blockPos, final boolean strictDirection) {
        Set<Direction> ncpDirections = getPlaceDirectionsNCP(mc.player.getEyePos(), blockPos.toCenterPos());
        Direction interactDirection = null;
        for (final Direction direction : Direction.values()) {
            final BlockState state = mc.world.getBlockState(blockPos.offset(direction));
            if (state.isAir() || !state.getFluidState().isEmpty()) {
                continue;
            }
            if (strictDirection && !ncpDirections.contains(direction.getOpposite())) {
                continue;
            }
            interactDirection = direction;
            break;
        }
        if (interactDirection == null) {
            return null;
        }
        return interactDirection.getOpposite();
    }

    /**
     * Internal method to find a valid neighbor block for placement
     * Skips air, fluids, and anvils when searching for a placeable surface
     *
     * @param blockPos The position to place the block
     * @param strictDirection Whether to enforce NCP-valid placement directions
     * @return The interaction direction, or null if no valid neighbor exists
     */
    public Direction getInteractDirectionInternal(final BlockPos blockPos, final boolean strictDirection) {
        Set<Direction> validDirections = getPlaceDirectionsNCP(mc.player.getEyePos(), blockPos.toCenterPos());
        Direction interactDirection = null;
        for (final Direction direction : Direction.values()) {
            final BlockState state = mc.world.getBlockState(blockPos.offset(direction));
            if (state.isAir() || !state.getFluidState().isEmpty()) {
                continue;
            }

            if (state.getBlock() == Blocks.ANVIL || state.getBlock() == Blocks.CHIPPED_ANVIL
                    || state.getBlock() == Blocks.DAMAGED_ANVIL) {
                continue;
            }

            if (strictDirection && !validDirections.contains(direction.getOpposite())) {
                continue;
            }
            interactDirection = direction;
            break;
        }
        if (interactDirection == null) {
            return null;
        }
        return interactDirection.getOpposite();
    }

    /**
     * Gets the placement direction using NCP validation rules
     *
     * @param blockPos The block position to place at
     * @param visible Whether the placement surface must be visible/air
     * @return The valid NCP placement direction
     */
    public Direction getPlaceDirectionNCP(BlockPos blockPos, boolean visible) {
        Vec3d eyePos = new Vec3d(mc.player.getX(), mc.player.getY() + mc.player.getStandingEyeHeight(), mc.player.getZ());
        if (blockPos.getX() == eyePos.getX() && blockPos.getY() == eyePos.getY() && blockPos.getZ() == eyePos.getZ()) {
            return Direction.DOWN;
        } else {
            Set<Direction> ncpDirections = getPlaceDirectionsNCP(eyePos, blockPos.toCenterPos());
            for (Direction dir : ncpDirections) {
                if (visible && !mc.world.isAir(blockPos.offset(dir))) {
                    continue;
                }
                return dir;
            }
        }
        return Direction.UP;
    }

    public Set<Direction> getPlaceDirectionsNCP(Vec3d eyePos, Vec3d blockPos) {
        return getPlaceDirectionsNCP(eyePos.x, eyePos.y, eyePos.z, blockPos.x, blockPos.y, blockPos.z);
    }

    /**
     * Calculates valid placement directions using NoCheatPlus logic
     * Determines which block faces can be interacted with based on player eye position
     *
     * @param x Player eye X coordinate
     * @param y Player eye Y coordinate
     * @param z Player eye Z coordinate
     * @param dx Block center X coordinate
     * @param dy Block center Y coordinate
     * @param dz Block center Z coordinate
     * @return Set of valid placement directions according to NCP
     */
    public Set<Direction> getPlaceDirectionsNCP(final double x, final double y, final double z,
                                                final double dx, final double dy, final double dz) {
        // directly from NCP src
        final double xdiff = x - dx;
        final double ydiff = y - dy;
        final double zdiff = z - dz;
        final Set<Direction> dirs = new HashSet<>(6);
        if (ydiff > 0.5) {
            dirs.add(Direction.UP);
        } else if (ydiff < -0.5) {
            dirs.add(Direction.DOWN);
        } else {
            dirs.add(Direction.UP);
            dirs.add(Direction.DOWN);
        }
        if (xdiff > 0.5) {
            dirs.add(Direction.EAST);
        } else if (xdiff < -0.5) {
            dirs.add(Direction.WEST);
        } else {
            dirs.add(Direction.EAST);
            dirs.add(Direction.WEST);
        }
        if (zdiff > 0.5) {
            dirs.add(Direction.SOUTH);
        } else if (zdiff < -0.5) {
            dirs.add(Direction.NORTH);
        } else {
            dirs.add(Direction.SOUTH);
            dirs.add(Direction.NORTH);
        }
        return dirs;
    }

    /**
     * Checks if the block is within our "eye range"
     * You can't place blocks above your head for any direction other than DOWN
     * @param pos the block position
     * @return if the block pos is in range of our eye y coordinate
     */
    public boolean isInEyeRange(final BlockPos pos) {
        return pos.getY() > mc.player.getY() + mc.player.getStandingEyeHeight();
    }
}
