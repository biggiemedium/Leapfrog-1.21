package dev.px.leapfrog.Module.Impl.Combat.velocity;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Event;
import dev.px.leapfrog.Event.Input.InputMoveEvent;
import dev.px.leapfrog.Event.Network.Packet.PacketReceiveEvent;
import dev.px.leapfrog.Event.Player.Movement.PlayerMotionEvent;
import dev.px.leapfrog.Module.Impl.Combat.Velocity;
import dev.px.leapfrog.Setting.Mode;
import dev.px.leapfrog.Util.Math.MovementUtil;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;

public class LegitVelocity extends Mode<Velocity> {
    /**
     * Constructs a new Mode with the given name and parent.
     *
     * @param name   The name of the mode.
     * @param parent The parent object or module associated with this mode.
     */
    public LegitVelocity(String name, Velocity parent) {
        super(name, parent);
    }

    private boolean jump;

    @Subscribe
    public void onMotionUpdate(PlayerMotionEvent event) {
        if(mc.player == null) return;
        if(event.getStage() == Event.Stage.Pre) {
            jump = false;
        }
    }

    @Subscribe
    public void onInput(InputMoveEvent event) {
        if(mc.player == null) return;
        if (jump && MovementUtil.isMoving()) {
            event.cancel();
            event.setJump(true);
        }
    }

    @Subscribe
    public void onPacketRecieve(PacketReceiveEvent event) {
        if(mc.player == null) return;
        if(!mc.player.isOnGround()) return;

        if(event.getPacket() instanceof EntityVelocityUpdateS2CPacket packet) {
            if(packet.getEntityId() == mc.player.getId()) {
                jump = true;
            }
        }

        if(event.getPacket() instanceof ExplosionS2CPacket) {
            jump = true;
        }
    }
}
