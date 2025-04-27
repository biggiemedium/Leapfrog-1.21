package dev.px.leapfrog.Module.api;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Render.Render3DEvent;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Util.ADT.Pair;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;

import java.util.LinkedList;
import java.util.List;
import java.util.Timer;

public class BlockPlacementModule<T extends Block> extends RotationModule {

    private static final List<Block> RESISTANT_BLOCKS = new LinkedList<>() {{
        add(Blocks.OBSIDIAN);
        add(Blocks.CRYING_OBSIDIAN);
        add(Blocks.ENDER_CHEST);
    }};


    private List<Pair<BlockPos, Timer>> placementHighlight = new LinkedList<>();

    public BlockPlacementModule() {
        super();
    }

    public BlockPlacementModule(int rotation) {
        super();
        this.rotation = rotation;
    }

    public BooleanSetting strictDirection = new BooleanSetting("Strict Direction", this, false);
    public BooleanSetting grim = new BooleanSetting("Grim", this, false);

    @Subscribe
    public void onRender(Render3DEvent event) {
        if(isNullCheck()) return;

    }

}
