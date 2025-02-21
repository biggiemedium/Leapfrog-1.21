package dev.px.leapfrog.Manager.Game;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Hole.Hole;
import net.minecraft.util.math.BlockPos;

import java.util.concurrent.ConcurrentHashMap;

public class HoleManager extends ConcurrentHashMap<BlockPos, Hole> implements Global {

    public HoleManager() {


    }


}
