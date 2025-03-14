package dev.px.leapfrog.Module.Impl.Movement.antifall;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Module.Impl.Movement.AntiFall;
import dev.px.leapfrog.Setting.Mode;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

/**
 * Grim2b2t NoFall implementation
 * Specialized for 2b2t's Grim anticheat
 */
public class GrimAntiFall extends Mode<AntiFall> {

    /**
     * Creates a new GrimNoFall mode
     * @param name Name of the mode
     * @param parent Parent NoFall module
     */
    public GrimAntiFall(String name, AntiFall parent) {
        super(name, parent);
    }

    /**
     * Handles player tick updates for Grim bypass
     */
    @Subscribe
    public void onPlayerTick(PlayerTickEvent event) {
        if (mc.player == null) return;

        if (getParent().isFalling(getName())) {
            getParent().sendPacket(
                    new PlayerMoveC2SPacket.Full(
                            mc.player.getX(),
                            mc.player.getY() + 0.000000001,
                            mc.player.getZ(),
                            mc.player.getYaw(),
                            mc.player.getPitch(),
                            false
                    )
            );
            mc.player.onLanding();
        }
    }
}