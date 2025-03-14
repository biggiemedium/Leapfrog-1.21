package dev.px.leapfrog.Util.Hole;

import dev.px.leapfrog.Util.ADT.Pair;
import dev.px.leapfrog.Util.Global;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

/**
 * Utility class for detecting and analyzing holes
 */
public class HoleUtil implements Global {

    /**
     * Checks if a position is a valid hole of the specified type
     * @param pos Position to check
     * @param type The hole type (SINGLE or DOUBLE)
     * @return Hole object if position is a valid hole, null otherwise
     */
    public static Hole isHole(BlockPos pos, HoleType type) {
        if (type == HoleType.SINGLE) {
            if (isSingleHole(pos)) {
                return new Hole(pos, HoleType.SINGLE);
            }
        } else if (type == HoleType.DOUBLE) {
            if (isDoubleHole(pos)) {
                return new Hole(pos, HoleType.DOUBLE);
            }
        }
        return null;
    }

    /**
     * Checks if a position is a valid single block hole
     * @param pos Position to check
     * @return true if position is a valid single block hole
     */
    private static boolean isSingleHole(BlockPos pos) {
        // Must have air in the hole position
        if (!mc.world.getBlockState(pos).isAir()) return false;
        if (!mc.world.getBlockState(pos.up()).isAir()) return false;
        if (!mc.world.getBlockState(pos.up(2)).isAir()) return false;

        // Check surroundings are indestructible
        for (Direction dir : Direction.values()) {
            if (dir == Direction.UP) continue;

            BlockState state = mc.world.getBlockState(pos.offset(dir));
            Block block = state.getBlock();

            if (dir == Direction.DOWN) {
                if (isAir(block)) return false;
            } else {
                if (isAir(block)) return false;
            }
        }

        return true;
    }

    /**
     * Checks if a position is a valid double block hole
     * @param pos Starting position to check
     * @return true if position is part of a valid double hole
     */
    private static boolean isDoubleHole(BlockPos pos) {
        // First check if this position itself is air
        if (!mc.world.getBlockState(pos).isAir()) return false;
        if (!mc.world.getBlockState(pos.up()).isAir()) return false;
        if (!mc.world.getBlockState(pos.up(2)).isAir()) return false;

        // Check all four possible adjacent positions to find the second part of the hole
        for (Direction dir : Direction.Type.HORIZONTAL) {
            BlockPos adjacent = pos.offset(dir);

            // Check if adjacent block has air
            if (!mc.world.getBlockState(adjacent).isAir() ||
                    !mc.world.getBlockState(adjacent.up()).isAir() ||
                    !mc.world.getBlockState(adjacent.up(2)).isAir()) {
                continue;
            }

            // Check surroundings of both positions
            boolean valid = true;

            // Check current position surroundings except the shared side
            for (Direction checkDir : Direction.values()) {
                if (checkDir == Direction.UP || checkDir == dir) continue;

                BlockState state = mc.world.getBlockState(pos.offset(checkDir));
                if (isAir(state.getBlock())) {
                    valid = false;
                    break;
                }
            }

            if (!valid) continue;

            // Check adjacent position surroundings except the shared side
            for (Direction checkDir : Direction.values()) {
                if (checkDir == Direction.UP || checkDir == dir.getOpposite()) continue;

                BlockState state = mc.world.getBlockState(adjacent.offset(checkDir));
                if (isAir(state.getBlock())) {
                    valid = false;
                    break;
                }
            }

            if (valid) {
                return true;
            }
        }

        return false;
    }

    /**
     * Checks if a block is air or similar (non-solid)
     * @param block Block to check
     * @return true if the block is considered air-like
     */
    private static boolean isAir(Block block) {
        return block == Blocks.AIR ||
                block == Blocks.CAVE_AIR ||
                block == Blocks.VOID_AIR;
    }

    /**
     * Calculates hole material based on surrounding blocks
     * @param pos Position of the hole
     * @param type Type of the hole
     * @return Material of the hole (BEDROCK, OBSIDIAN, or MIXED)
     */
    public static HoleMaterial calculateMaterial(BlockPos pos, HoleType type) {
        boolean hasBedrock = false;
        boolean hasObsidian = false;

        if (type == HoleType.SINGLE) {
            for (Direction dir : Direction.values()) {
                if (dir == Direction.UP) continue;

                Block block = mc.world.getBlockState(pos.offset(dir)).getBlock();

                if (block == Blocks.BEDROCK) {
                    hasBedrock = true;
                } else if (block == Blocks.OBSIDIAN || block == Blocks.CRYING_OBSIDIAN ||
                        block == Blocks.ENDER_CHEST) {
                    hasObsidian = true;
                }
            }
        }

        if (hasBedrock && !hasObsidian) return HoleMaterial.BEDROCK;
        if (hasObsidian && !hasBedrock) return HoleMaterial.OBSIDIAN;
        if (hasBedrock && hasObsidian) return HoleMaterial.MIXED;

        return HoleMaterial.NONE;
    }
}
