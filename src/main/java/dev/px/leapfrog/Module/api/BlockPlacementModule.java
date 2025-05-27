package dev.px.leapfrog.Module.api;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Render.Render3DEvent;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ColorSetting;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Impl.SubMode;
import dev.px.leapfrog.Util.ADT.Pair;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import dev.px.leapfrog.Util.Render.Color.ColorUtil;
import dev.px.leapfrog.Util.Render.WorldRenderer.WorldRendererUtil;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;
import java.util.stream.IntStream;

/**
 * A base module for block placement-related features.
 * Provides utilities for rendering placements, checking resistant blocks,
 * and selecting block items from the player's hotbar.
 * @author Shoreline Client
 */
public class BlockPlacementModule extends RotationModule {

    /**
     *  Must have a resistance of >= 1200
     *
     * @see Blocks#OBSIDIAN
     */
    private final Set<Block> RESISTANT_BLOCKS = Set.of(
            Blocks.OBSIDIAN,
            Blocks.CRYING_OBSIDIAN,
            Blocks.ENDER_CHEST
    );

    public BlockPlacementModule() {
        super();
    }

    public BlockPlacementModule(int rotation) {
        super();
        this.rotation = rotation;
    }

    //public BooleanSetting strictDirection = new BooleanSetting("Strict Direction", this, false);
    //public BooleanSetting grim = new BooleanSetting("Grim", this, false);

    /**
     * Finds the first hotbar slot containing a resistant block item.
     *
     * @return the slot index if found, otherwise -1
     */
    public int getBlockResistantSlot() {
        return RESISTANT_BLOCKS.stream()
                .map(this::getBlockItemSlot)
                .filter(slot -> slot != -1)
                .findFirst()
                .orElse(-1);
    }

    /**
     * Finds the hotbar slot index containing the specified block.
     *
     * @param block the block to search for
     * @return the slot index if found, otherwise -1
     */
    protected int getBlockItemSlot(Block block) {
        return IntStream.range(0, 9)
                .filter(i -> {
                    ItemStack stack = mc.player.getInventory().getStack(i);
                    return stack.getItem() instanceof BlockItem blockItem && blockItem.getBlock() == block;
                })
                .findFirst()
                .orElse(-1);
    }

    /**
     * Finds the hotbar slot index containing the specified block.
     *
     * @param block the block to search for
     * @return the slot index if found, otherwise -1
     */
    protected int getBlockItemSlot(Supplier<Block> block) {
        return IntStream.range(0, 9)
                .filter(i -> {
                    ItemStack stack = mc.player.getInventory().getStack(i);
                    return stack.getItem() instanceof BlockItem blockItem && blockItem.getBlock() == block.get();
                })
                .findFirst()
                .orElse(-1);
    }
}
