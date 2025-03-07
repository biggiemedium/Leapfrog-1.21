package dev.px.leapfrog.Module.Impl.Movement.jesus;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Network.Packet.PacketSendEvent;
import dev.px.leapfrog.Event.World.WorldBlockAABBEvent;
import dev.px.leapfrog.Module.Impl.Movement.Jesus;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Setting.Mode;
import dev.px.leapfrog.Util.Entity.PlayerUtil;
import dev.px.leapfrog.mixin.Accessor.IMixinPlayerMoveC2SPacket;
import net.minecraft.block.Blocks;
import net.minecraft.block.FluidBlock;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;


public class KharuJesus extends Mode<Jesus> {
    /**
     * Constructs a new Mode with the given name and parent.
     *
     * @param name   The name of the mode.
     * @param parent The parent object or module associated with this mode.
     */
    public KharuJesus(String name, Jesus parent) {
        super(name, parent);
    }

    @Subscribe
    public void onCollision(WorldBlockAABBEvent event) {
        if (isNullCheck()) return;
        if (event.getState().getBlock() instanceof FluidBlock) {
            event.cancel();
            event.setState(Blocks.STONE.getDefaultState());
        }
    }

    @Subscribe
    public void onPacket(PacketSendEvent event) {
        if (isNullCheck()) return;
        if (PlayerUtil.onLiquid() && event.getPacket() instanceof PlayerMoveC2SPacket packet) {
            ((IMixinPlayerMoveC2SPacket) packet).setOnGround(false);
        }
    }
}
