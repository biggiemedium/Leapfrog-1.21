package dev.px.leapfrog.Module.Impl.Movement.jesus;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Network.Packet.PacketSendEvent;
import dev.px.leapfrog.Event.Player.PlayerMotionEvent;
import dev.px.leapfrog.Event.Player.PlayerWalkOnFluidEvent;
import dev.px.leapfrog.Event.World.WorldBlockAABBEvent;
import dev.px.leapfrog.Module.Impl.Movement.Jesus;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Impl.SubMode;
import dev.px.leapfrog.Setting.Mode;
import dev.px.leapfrog.Util.Entity.PlayerUtil;
import dev.px.leapfrog.mixin.Accessor.IMixinPlayerMoveC2SPacket;
import net.minecraft.block.Blocks;
import net.minecraft.block.FluidBlock;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

public class VanillaJesus extends Mode<Jesus> {

    private ModeSetting size = new ModeSetting("Size", this)
            .add(new SubMode("Full"))
            .add(new SubMode("Semi"))
            .setDefault("Full");

    /**
     * Constructs a new Mode with the given name and parent.
     *
     * @param name   The name of the mode.
     * @param parent The parent object or module associated with this mode.
     */
    public VanillaJesus(String name, Jesus parent) {
        super(name, parent);
    }

    @Subscribe
    public void onCollision(WorldBlockAABBEvent event) {
        if(event.getState().getBlock() instanceof FluidBlock) {
            event.cancel();
            event.setState(size.getValue().getName().equalsIgnoreCase("Full") ? Blocks.DIRT.getDefaultState() : Blocks.ENDER_CHEST.getDefaultState());
        }
    }

}
