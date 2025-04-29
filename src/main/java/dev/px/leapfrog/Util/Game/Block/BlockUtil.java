package dev.px.leapfrog.Util.Game.Block;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;

import java.util.Set;

public class BlockUtil {
    public static final Set<Block> SNEAK_BLOCKS = Set.of(
            Blocks.CHEST,
            Blocks.ENDER_CHEST,
            Blocks.TRAPPED_CHEST,
            Blocks.CRAFTING_TABLE,
            Blocks.FURNACE,
            Blocks.BLAST_FURNACE,
            Blocks.FLETCHING_TABLE,
            Blocks.CARTOGRAPHY_TABLE,
            Blocks.ENCHANTING_TABLE,
            Blocks.SMITHING_TABLE,
            Blocks.STONECUTTER,
            Blocks.ANVIL,
            Blocks.CHIPPED_ANVIL,
            Blocks.DAMAGED_ANVIL,
            Blocks.JUKEBOX,
            Blocks.NOTE_BLOCK
    );
}
