package dev.px.leapfrog.Module.Impl.Movement;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Event;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Event.Player.PlayerUpdateEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Util.Math.MovementUtil;
import dev.px.leapfrog.Util.Release.Beta;

@Beta
@Module.ModuleInterface(name = "Tick Shift", type = Type.Movement, description = "Saves then suddenly releases packets")
public class TickShift extends Module {

    public TickShift() {

    }

    private NumberSetting ticks = new NumberSetting("Max Ticks", this, 20, 1, 40, 0);
    private NumberSetting packetRelease = new NumberSetting("Packet Release", this, 1, 1, 5, 0);
    private NumberSetting chargeSpeed = new NumberSetting("Charge Speed", this, 1, 1, 5, 0);
    private int packets;

    @Override
    protected void onDisable() {
        Leapfrog.TICK.setClientTick(1.0F);
    }

    @Subscribe
    public void onTick(PlayerUpdateEvent event) {
        if (event.getStage() != Event.Stage.Pre) {
            return;
        }

        if (MovementUtil.isMoving() || !mc.player.isOnGround()) {
            packets -= packetRelease.getValue().intValue();
            if (packets <= 0) {
                packets = 0;
                Leapfrog.TICK.setClientTick(1.0f);
                return;
            }
            Leapfrog.TICK.setClientTick(packetRelease.getValue().intValue() + 1.0f);
        } else {
            packets += chargeSpeed.getValue().intValue();
            if (packets > ticks.getValue().intValue()) {
                packets = ticks.getValue().intValue();
            }
        }
    }

    @Override
    public String getMetaData() {
        return String.valueOf(packets);
    }
}
