package dev.px.leapfrog.Module.Impl.Utility;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Event;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

@Module.ModuleInterface(name = "Fast Drop", type = Type.Utility, description = "Drops items faster")
public class FastDrop extends Module {

    public FastDrop() {

    }

    private NumberSetting delay = new NumberSetting("Delay", this, 0, 0, 4, 0);

    private int dropTicks;

    @Subscribe
    public void onTick(PlayerTickEvent event) {
        if(event.getStage() != Event.Stage.Pre) return;

        if (mc.options.dropKey.isPressed() && dropTicks > delay.getValue().intValue()) {
            this.sendPacket(new PlayerActionC2SPacket(PlayerActionC2SPacket.Action.DROP_ITEM,
                    BlockPos.ORIGIN, Direction.DOWN));
            dropTicks = 0;
        }
        ++dropTicks;
    }

}
