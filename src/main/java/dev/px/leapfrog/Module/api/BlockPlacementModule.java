package dev.px.leapfrog.Module.api;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Render.Render3DEvent;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ColorSetting;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Impl.SubMode;
import dev.px.leapfrog.Util.ADT.Pair;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;

import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

public class BlockPlacementModule<T extends Block> extends RotationModule {

    private static final List<Block> RESISTANT_BLOCKS = new LinkedList<>() {{
        add(Blocks.OBSIDIAN);
        add(Blocks.CRYING_OBSIDIAN);
        add(Blocks.ENDER_CHEST);
    }};


    private Map<BlockPos, Timer> fadeMap = new TreeMap<>();
    private AtomicBoolean renderPlacements = new AtomicBoolean(true);

    public BlockPlacementModule() {
        super();
    }

    public BlockPlacementModule(int rotation) {
        super();
        this.rotation = rotation;
    }

    public BooleanSetting strictDirection = new BooleanSetting("Strict Direction", this, false);
    public BooleanSetting grim = new BooleanSetting("Grim", this, false);
    private ModeSetting colorMode = new ModeSetting("Color Mode", this)
            .add(new SubMode("Accent"))
            .add(new SubMode("Custom"))
            .setDefault("Accent");
    private ColorSetting blockColor = new ColorSetting("Block Color", this, new Color(255, 255, 255, 150),
            () -> colorMode.getValue().getName().equalsIgnoreCase("Accent"));
    

    @Subscribe
    public void onRender(Render3DEvent event) {
        if(isNullCheck()) return;
        if(this.renderPlacements.get()) {
            this.fadeMap.forEach((pos, timer) -> {

            });
        }
    }

}
