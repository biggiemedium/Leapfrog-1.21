package dev.px.leapfrog.Module.Impl.Movement.scaffold.tower;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Event;
import dev.px.leapfrog.Event.Network.Packet.PacketSendEvent;
import dev.px.leapfrog.Event.Player.Movement.PlayerMotionEvent;
import dev.px.leapfrog.Module.Impl.Movement.Scaffold;
import dev.px.leapfrog.Setting.Mode;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class NormalTower extends Mode<Scaffold> {
    /**
     * Constructs a new Mode with the given name and parent.
     *
     * @param name   The name of the mode.
     * @param parent The parent object or module associated with this mode.
     */
    public NormalTower(String name, Scaffold parent) {
        super(name, parent);
    }

    @Subscribe
    public void onMotion(PlayerMotionEvent event) {
        if(isNullCheck()) return;
        if(event.getStage() == Event.Stage.Pre) {
            if (mc.options.jumpKey.isPressed()) {
                if (mc.player.isOnGround()) {
                    final Vec3d velocity = mc.player.getVelocity();
                    mc.player.setVelocity(velocity.x, 0.42f, velocity.z);
                }
            }
        }
    }

    @Subscribe
    public void onPacket(PacketSendEvent event) {
        if(isNullCheck()) return;

        if (mc.player.getVelocity().y > -0.0784000015258789 && event.getPacket() instanceof PlayerInteractBlockC2SPacket) {
            final PlayerInteractBlockC2SPacket wrapper = ((PlayerInteractBlockC2SPacket) event.getPacket());

            if (wrapper.getBlockHitResult().getBlockPos().equals(new BlockPos((int)mc.player.getX(), (int) (mc.player.getY() - 1.4), (int) mc.player.getZ()))) {
                mc.player.setVelocity(new Vec3d(mc.player.getVelocity().x, -0.0784000015258789, mc.player.getVelocity().z));
            }
        }
    }
}
