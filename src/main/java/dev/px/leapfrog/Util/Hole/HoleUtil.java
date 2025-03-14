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
                HoleMaterial material = calculateMaterial(pos, HoleType.SINGLE);
                return new Hole(pos, HoleType.SINGLE, material);
            }
        } else if (type == HoleType.DOUBLE) {
            if (isDoubleHole(pos)) {
                HoleMaterial material = calculateMaterial(pos, HoleType.DOUBLE);
                return new Hole(pos, HoleType.DOUBLE, material);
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
        // Ensure there is a floor
        if (isAir(mc.world.getBlockState(pos.down()).getBlock())) return false;

        // Check surroundings are indestructible
        for (Direction dir : Direction.values()) {
            if (dir == Direction.UP) continue;

            BlockState state = mc.world.getBlockState(pos.offset(dir));
            Block block = state.getBlock();

            if (dir == Direction.DOWN) {
                if (block != Blocks.OBSIDIAN && block != Blocks.BEDROCK) return false;
            } else {
                if (block != Blocks.OBSIDIAN && block != Blocks.BEDROCK) return false;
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
        // First check if this position itself is air with a solid floor
        if (!mc.world.getBlockState(pos).isAir()) return false;
        if (!mc.world.getBlockState(pos.up()).isAir()) return false;
        if (!mc.world.getBlockState(pos.up(2)).isAir()) return false;
        if (isAir(mc.world.getBlockState(pos.down()).getBlock())) return false;

        // Check all four possible adjacent positions to find the second part of the hole
        for (Direction dir : Direction.Type.HORIZONTAL) {
            BlockPos adjacent = pos.offset(dir);

            // Check if adjacent block has air with solid floor
            if (!mc.world.getBlockState(adjacent).isAir() ||
                    !mc.world.getBlockState(adjacent.up()).isAir() ||
                    !mc.world.getBlockState(adjacent.up(2)).isAir() ||
                    isAir(mc.world.getBlockState(adjacent.down()).getBlock())) {
                continue;
            }

            // Check surroundings of both positions
            boolean valid = true;

            // Check current position surroundings except the shared side
            for (Direction checkDir : Direction.values()) {
                if (checkDir == Direction.UP || checkDir == dir) continue;

                BlockState state = mc.world.getBlockState(pos.offset(checkDir));
                Block block = state.getBlock();
                if (checkDir == Direction.DOWN) {
                    if (block != Blocks.OBSIDIAN && block != Blocks.BEDROCK) {
                        valid = false;
                        break;
                    }
                } else {
                    if (block != Blocks.OBSIDIAN && block != Blocks.BEDROCK) {
                        valid = false;
                        break;
                    }
                }
            }

            if (!valid) continue;

            // Check adjacent position surroundings except the shared side
            for (Direction checkDir : Direction.values()) {
                if (checkDir == Direction.UP || checkDir == dir.getOpposite()) continue;

                BlockState state = mc.world.getBlockState(adjacent.offset(checkDir));
                Block block = state.getBlock();
                if (checkDir == Direction.DOWN) {
                    if (block != Blocks.OBSIDIAN && block != Blocks.BEDROCK) {
                        valid = false;
                        break;
                    }
                } else {
                    if (block != Blocks.OBSIDIAN && block != Blocks.BEDROCK) {
                        valid = false;
                        break;
                    }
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

        // For single holes, check all surrounding blocks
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
        } else if (type == HoleType.DOUBLE) {
            // For double holes, need to find the second position
            BlockPos secondPos = null;

            // Find the second position in the double hole
            for (Direction dir : Direction.Type.HORIZONTAL) {
                BlockPos adjacent = pos.offset(dir);
                if (isSingleHole(adjacent)) {
                    secondPos = adjacent;
                    break;
                }
            }

            if (secondPos != null) {
                // Check all blocks surrounding both positions except the shared wall
                for (Direction dir : Direction.values()) {
                    if (dir == Direction.UP) continue;

                    // Check first position
                    Block block1 = mc.world.getBlockState(pos.offset(dir)).getBlock();
                    if (secondPos.equals(pos.offset(dir))) continue; // Skip shared wall

                    if (block1 == Blocks.BEDROCK) {
                        hasBedrock = true;
                    } else if (block1 == Blocks.OBSIDIAN || block1 == Blocks.CRYING_OBSIDIAN ||
                            block1 == Blocks.ENDER_CHEST) {
                        hasObsidian = true;
                    }

                    // Check second position
                    Block block2 = mc.world.getBlockState(secondPos.offset(dir)).getBlock();
                    if (pos.equals(secondPos.offset(dir))) continue; // Skip shared wall

                    if (block2 == Blocks.BEDROCK) {
                        hasBedrock = true;
                    } else if (block2 == Blocks.OBSIDIAN || block2 == Blocks.CRYING_OBSIDIAN ||
                            block2 == Blocks.ENDER_CHEST) {
                        hasObsidian = true;
                    }
                }
            }
        }

        if (hasBedrock && !hasObsidian) return HoleMaterial.BEDROCK;
        if (hasObsidian && !hasBedrock) return HoleMaterial.OBSIDIAN;
        if (hasBedrock && hasObsidian) return HoleMaterial.MIXED;

        return HoleMaterial.NONE;
    }
}