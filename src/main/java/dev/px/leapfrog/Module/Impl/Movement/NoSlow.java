package dev.px.leapfrog.Module.Impl.Movement;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Player.PlayerMotionEvent;
import dev.px.leapfrog.Event.Player.PlayerSlowDownEvent;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Setting.Setting;
import net.minecraft.network.packet.c2s.play.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

import static net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action.RELEASE_USE_ITEM;

@Module.ModuleInterface(name = "No Slow", type = Type.Movement)
public class NoSlow extends Module {

    public NoSlow() {

    }


    @Subscribe
    public void onSlowDownEvent(PlayerSlowDownEvent event) {

    }

    @Subscribe
    public void onMotionUpdateEvent(PlayerMotionEvent event) {
        if(mc.player == null || mc.world == null) {
            return;
        }


    }

    private enum Mode {
        Vanilla,
        NCP,
        Grim
    }

}
