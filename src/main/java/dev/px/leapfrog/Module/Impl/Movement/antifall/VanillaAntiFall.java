package dev.px.leapfrog.Module.Impl.Movement.antifall;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Network.Packet.PacketSendEvent;
import dev.px.leapfrog.Event.Player.PlayerMotionEvent;
import dev.px.leapfrog.Module.Impl.Movement.AntiFall;
import dev.px.leapfrog.Setting.Mode;
import dev.px.leapfrog.mixin.Accessor.IMixinPlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

/**
 * Vanilla NoFall implementation
 * Sets on-ground to false in outgoing packets
 */
public class VanillaAntiFall extends Mode<AntiFall> {

    /**
     * Flag to control packet modification
     */
    private boolean cancelGround = false;

    /**
     * Creates a new VanillaNoFall mode
     * @param name Name of the mode
     * @param parent Parent NoFall module
     */
    public VanillaAntiFall(String name, AntiFall parent) {
        super(name, parent);
    }

    /**
     * Sets flag to modify outgoing packets
     */
    @Subscribe
    public void onPlayerMotion(PlayerMotionEvent event) {
        if (mc.player == null) return;

        if (getParent().isFalling(getName())) {
            cancelGround = true;
        }
    }

    /**
     * Modifies outgoing movement packets
     */
    @Subscribe
    public void onPacketSend(PacketSendEvent event) {
        if (event.getPacket() instanceof PlayerMoveC2SPacket packet && cancelGround) {
            try {
                ((IMixinPlayerMoveC2SPacket) packet).setOnGround(true);
            } catch (Exception ignored) {
            }
        }
    }

    /**
     * Reset state when enabled
     */
    @Override
    public void onEnable() {
        cancelGround = false;
    }

    /**
     * Reset state when disabled
     */
    @Override
    public void onDisable() {
        cancelGround = false;
    }
}