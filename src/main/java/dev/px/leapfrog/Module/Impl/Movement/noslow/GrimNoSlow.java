package dev.px.leapfrog.Module.Impl.Movement.noslow;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Player.PlayerSlowDownEvent;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Module.Impl.Movement.NoSlow;
import dev.px.leapfrog.Setting.Mode;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.util.Hand;

public class GrimNoSlow extends Mode<NoSlow> {

    /**
     * Constructs a new Mode with the given name and parent.
     *
     * @param name   The name of the mode.
     * @param parent The parent object or module associated with this mode.
     */
    public GrimNoSlow(String name, NoSlow parent) {
        super(name, parent);
    }

    @Subscribe
    public void onTick(PlayerTickEvent event) {
        switch (mc.player.getActiveHand()) {
            case MAIN_HAND -> {
                getParent().sendPacket(new UpdateSelectedSlotC2SPacket(mc.player.getInventory().selectedSlot % 8 + 1));
                getParent().sendPacket(new UpdateSelectedSlotC2SPacket(mc.player.getInventory().selectedSlot % 7 + 2));
                getParent().sendPacket(new UpdateSelectedSlotC2SPacket(mc.player.getInventory().selectedSlot));
            }
            case OFF_HAND -> {
                getParent().sendSequencedPacket(id -> new PlayerInteractItemC2SPacket(Hand.OFF_HAND, id, mc.player.getYaw(), mc.player.getPitch()));
            }
        }
    }

    @Override
    public void onEnable() {
        super.onEnable();
    }

    @Override
    public void onDisable() {
        super.onDisable();
    }
}
