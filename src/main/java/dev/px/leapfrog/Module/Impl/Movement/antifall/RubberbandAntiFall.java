package dev.px.leapfrog.Module.Impl.Movement.antifall;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Player.Movement.PlayerMotionEvent;
import dev.px.leapfrog.Event.Player.PlayerUpdateEvent;
import dev.px.leapfrog.Module.Impl.Movement.AntiFall;
import dev.px.leapfrog.Setting.Mode;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

/**
 * Rubberband NoFall implementation
 * Sends on-ground packets while falling to trick the server
 */
public class RubberbandAntiFall extends Mode<AntiFall> {

    /**
     * Creates a new RubberbandNoFall mode
     * @param name Name of the mode
     * @param parent Parent NoFall module
     */
    public RubberbandAntiFall(String name, AntiFall parent) {
        super(name, parent);
    }

    /**
     * Handles player motion updates to send ground packets
     */
    @Subscribe
    public void onPlayerMotion(PlayerUpdateEvent event) {
        if (mc.player == null) return;

        if (getParent().isFalling()) {
            getParent().sendPacket(new PlayerMoveC2SPacket.OnGroundOnly(true));
        }
    }
}