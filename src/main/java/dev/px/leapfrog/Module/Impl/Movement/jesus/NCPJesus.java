package dev.px.leapfrog.Module.Impl.Movement.jesus;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Network.Packet.PacketSendEvent;
import dev.px.leapfrog.Event.Player.PlayerMotionEvent;
import dev.px.leapfrog.Event.Player.PlayerWalkOnFluidEvent;
import dev.px.leapfrog.Event.World.WorldBlockAABBEvent;
import dev.px.leapfrog.Module.Impl.Movement.Jesus;
import dev.px.leapfrog.Setting.Mode;
import dev.px.leapfrog.Util.Entity.PlayerUtil;
import dev.px.leapfrog.mixin.Accessor.IMixinPlayerMoveC2SPacket;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.FluidBlock;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.shape.VoxelShapes;

public class NCPJesus extends Mode<Jesus> {

    /**
     * Constructs a new Mode with the given name and parent.
     *
     * @param name   The name of the mode.
     * @param parent The parent object or module associated with this mode.
     */
    public NCPJesus(String name, Jesus parent) {
        super(name, parent);
    }


    @Subscribe
    public void onPlayerUpdate(PlayerMotionEvent event) {
        if(isNullCheck()) return;
        if(!PlayerUtil.onLiquid()) return;
        switch (event.getStage()) {
            case Pre -> {
                if (mc.player.age % 2 == 0 && PlayerUtil.onLiquid()) {
                    event.setY(event.getY() - 0.131f);
                }
            }

            case Post -> {

            }
        }
    }

    @Subscribe
    public void onCollision(WorldBlockAABBEvent event) {
        if(event.getState().getBlock() instanceof FluidBlock) {
            event.cancel();
            event.setState(Blocks.DIRT.getDefaultState());
        }
    }

    @Subscribe
    public void onPacket(PacketSendEvent event) {
        if(isNullCheck()) return;
        if(PlayerUtil.onLiquid()) {
            if(event.getPacket() instanceof PlayerMoveC2SPacket) {
                PlayerMoveC2SPacket packet = ((PlayerMoveC2SPacket) event.getPacket());
                ((IMixinPlayerMoveC2SPacket) packet).setOnGround(false);
                ((IMixinPlayerMoveC2SPacket) packet).setY(mc.player.age % 2 == 0 ? ((IMixinPlayerMoveC2SPacket) packet).getY() - 0.05 : ((IMixinPlayerMoveC2SPacket) packet).getY());
            }
        }
    }
}
