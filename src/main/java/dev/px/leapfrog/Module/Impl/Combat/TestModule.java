package dev.px.leapfrog.Module.Impl.Combat;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Event.World.WorldBlockBreakEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Util.Release.Development;

@Development
@Module.ModuleInterface(name = "Test Module", type = Type.Combat, description = "Test Module", keyBind = 71)
public class TestModule extends Module {

    @Subscribe
    public void onTick(PlayerTickEvent event) {
        if(isNullCheck()) return;


    }

    @Subscribe
    public void onBreak(WorldBlockBreakEvent event) {
        Leapfrog.RENDERER.addPlacement(event.getBlockPosition(), 5_000);
    }

}