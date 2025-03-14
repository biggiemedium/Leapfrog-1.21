package dev.px.leapfrog.Util.Hole;

import dev.px.leapfrog.Util.ADT.Pair;
import dev.px.leapfrog.Util.Global;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;

/**
 * Represents a hole in the world
 */
public class Hole implements Global {

    private final Pair<BlockPos, HoleType> hole;
    private final HoleMaterial material;
    private final Box boundingBox;

    /**
     * Creates a new hole at the specified position with the given type and material
     * @param position The position of the hole
     * @param type The type of hole (single or double)
     * @param material The material of the hole
     */
    public Hole(BlockPos position, HoleType type, HoleMaterial material) {
        this.hole = Pair.of(position, type);
        this.material = material;
        this.boundingBox = calculateBoundingBox(position, type);
    }

    /**
     * Calculates the material of the hole by checking surrounding blocks
     * @param pos The position of the hole
     * @param type The type of hole
     * @return The material of the hole
     */
    private HoleMaterial calculateMaterial(BlockPos pos, HoleType type) {
        boolean hasBedrock = false;
        boolean hasObsidian = false;

        for (BlockPos check : getSurroundingBlocks(pos, type)) {
            Block block = mc.world.getBlockState(check).getBlock();
            if (block == Blocks.BEDROCK) {
                hasBedrock = true;
            } else if (block == Blocks.OBSIDIAN || block == Blocks.CRYING_OBSIDIAN ||
                    block == Blocks.ENDER_CHEST) {
                hasObsidian = true;
            } else {
                return HoleMaterial.NONE;
            }
        }

        if (hasBedrock && !hasObsidian) return HoleMaterial.BEDROCK;
        if (hasObsidian && !hasBedrock) return HoleMaterial.OBSIDIAN;
        if (hasObsidian && hasBedrock) return HoleMaterial.MIXED;

        return HoleMaterial.NONE;
    }

    /**
     * Gets all blocks surrounding the hole to check for safe materials
     * @param pos The hole position
     * @param type The hole type
     * @return List of positions to check
     */
    private java.util.List<BlockPos> getSurroundingBlocks(BlockPos pos, HoleType type) {
        java.util.List<BlockPos> positions = new java.util.ArrayList<>();

        positions.add(pos.north());
        positions.add(pos.south());
        positions.add(pos.east());
        positions.add(pos.west());
        positions.add(pos.down());

        if (type == HoleType.DOUBLE) {
            BlockPos second = getSecondHolePos(pos);
            if (second != null) {
                positions.add(second.north());
                positions.add(second.south());
                positions.add(second.east());
                positions.add(second.west());
                positions.add(second.down());

                if (second.equals(pos.north())) positions.remove(pos.north());
                else if (second.equals(pos.south())) positions.remove(pos.south());
                else if (second.equals(pos.east())) positions.remove(pos.east());
                else if (second.equals(pos.west())) positions.remove(pos.west());

                positions = positions.stream().distinct().collect(java.util.stream.Collectors.toList());
            }
        }

        return positions;
    }

    /**
     * Finds the second position of a double hole
     * @param pos First hole position
     * @return Second hole position or null if not found
     */
    private BlockPos getSecondHolePos(BlockPos pos) {
        for (Direction dir : Direction.Type.HORIZONTAL) {
            BlockPos adjacent = pos.offset(dir);
            if (isValidHolePosition(adjacent) && isSurroundedBySolidBlocks(adjacent)) {
                return adjacent;
            }
        }
        return null;
    }

    /**
     * Checks if a position is valid for a hole (air blocks)
     * @param pos Position to check
     * @return True if position is valid for a hole
     */
    private boolean isValidHolePosition(BlockPos pos) {
        return mc.world.getBlockState(pos).isAir() &&
                mc.world.getBlockState(pos.up()).isAir() &&
                mc.world.getBlockState(pos.up(2)).isAir() &&
                !mc.world.getBlockState(pos.down()).isAir(); // Ensure there is a floor
    }

    /**
     * Checks if a position is surrounded by safe blocks
     * @param pos Position to check
     * @return True if surrounded by obsidian or bedrock
     */
    private boolean isSurroundedBySolidBlocks(BlockPos pos) {
        Block floor = mc.world.getBlockState(pos.down()).getBlock();
        if (floor != Blocks.BEDROCK && floor != Blocks.OBSIDIAN) {
            return false;
        }

        for (Direction dir : Direction.Type.HORIZONTAL) {
            Block block = mc.world.getBlockState(pos.offset(dir)).getBlock();
            if (block != Blocks.OBSIDIAN && block != Blocks.BEDROCK) {
                return false;
            }
        }
        return true;
    }

    /**
     * Calculates the bounding box for rendering
     * @param pos Hole position
     * @param type Hole type
     * @return Bounding box
     */
    private Box calculateBoundingBox(BlockPos pos, HoleType type) {
        if (type == HoleType.SINGLE) {
            return new Box(
                    pos.getX(), pos.getY(), pos.getZ(),
                    pos.getX() + 1.0, pos.getY() + 2.0, pos.getZ() + 1.0
            );
        } else {
            BlockPos second = getSecondHolePos(pos);
            if (second != null) {
                return new Box(
                        Math.min(pos.getX(), second.getX()), pos.getY(), Math.min(pos.getZ(), second.getZ()),
                        Math.max(pos.getX(), second.getX()) + 1.0, pos.getY() + 2.0, Math.max(pos.getZ(), second.getZ()) + 1.0
                );
            } else {
                return new Box(
                        pos.getX(), pos.getY(), pos.getZ(),
                        pos.getX() + 1.0, pos.getY() + 2.0, pos.getZ() + 1.0
                );
            }
        }
    }

    /**
     * Checks if the hole is still valid
     * @return True if the hole is still valid
     */
    public boolean isValid() {
        if (hole.getKey() == null || hole.getValue() == null) {
            return false;
        }

        BlockPos pos = hole.getKey();
        if (!mc.world.getBlockState(pos).isAir() ||
                !mc.world.getBlockState(pos.up()).isAir() ||
                mc.world.getBlockState(pos.down()).isAir()) {
            return false;
        }

        return true;
    }

    /**
     * Gets the position of the hole
     * @return BlockPos of the hole
     */
    public BlockPos getPosition() {
        return hole.getKey();
    }

    /**
     * Gets the type of the hole
     * @return HoleType (SINGLE or DOUBLE)
     */
    public HoleType getType() {
        return hole.getValue();
    }

    /**
     * Gets the material of the hole
     * @return HoleMaterial (BEDROCK, OBSIDIAN, MIXED, NONE)
     */
    public HoleMaterial getMaterial() {
        return material;
    }

    /**
     * Gets the bounding box for rendering
     * @return Box representing hole bounds
     */
    public Box getBoundingBox() {
        return boundingBox;
    }
}