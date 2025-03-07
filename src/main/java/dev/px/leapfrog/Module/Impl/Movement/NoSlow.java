package dev.px.leapfrog.Module.Impl.Movement;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Player.PlayerMotionEvent;
import dev.px.leapfrog.Event.Player.PlayerSlowDownEvent;
import dev.px.leapfrog.Module.Impl.Movement.noslow.GrimNoSlow;
import dev.px.leapfrog.Module.Impl.Movement.noslow.NCPNoSlow;
import dev.px.leapfrog.Module.Impl.Movement.noslow.SimpleNoSlow;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Setting;
import net.minecraft.network.packet.c2s.play.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

import static net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action.RELEASE_USE_ITEM;

@Module.ModuleInterface(name = "No Slow", type = Type.Movement)
public class NoSlow extends Module {

    public NoSlow() {

    }

    private ModeSetting mode = new ModeSetting("Mode", this)
        .add(new SimpleNoSlow("Simple", this))
            .add(new GrimNoSlow("Grim", this))
            .add(new GrimNoSlow("Grim New", this))
            .add(new NCPNoSlow("NCP", this))
            .setDefault("Simple");

    @Override
    protected void onEnable() {
        super.onEnable();
    }

    @Override
    protected void onDisable() {
        super.onDisable();
    }

}
