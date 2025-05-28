package dev.px.leapfrog.Module.Impl.Movement;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Util.Release.Beta;

@Beta
@Module.ModuleInterface(name = "Tick Shift", type = Type.Movement, description = "Saves then suddenly releases packets")
public class TickShift extends Module {

    public TickShift() {

    }

    private NumberSetting ticks = new NumberSetting("Max Ticks", this, 10, 0.1, 20, 0);

    @Override
    protected void onDisable() {
        Leapfrog.TICK
                .adjustTick()
                .from("Timer")
                .highPriority()
                .rate(1.0f);
    }

    @Subscribe
    public void onTick(PlayerTickEvent event) {
        Leapfrog.TICK
                .adjustTick()
                .from("Timer")
                .lowPriority()
                .rate(ticks.getValue().intValue());
    }

    @Override
    public String getMetaData() {
        return String.valueOf(ticks.getValue().intValue());
    }
}
