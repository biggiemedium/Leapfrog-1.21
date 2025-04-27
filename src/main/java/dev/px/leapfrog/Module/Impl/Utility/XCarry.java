package dev.px.leapfrog.Module.Impl.Utility;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Network.Packet.PacketSendEvent;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.network.packet.s2c.play.CloseScreenS2CPacket;

/**
 * Allows players to store items in the crafting grid slots of their inventory.
 * Works by intercepting and canceling the packets that would normally cause
 * items in those slots to be dropped when the inventory is closed.
 */
@Module.ModuleInterface(name = "X Carry", type = Type.Utility, description = "Allows you to cary items in crafting inventory")
public class XCarry extends Module {

    public XCarry() {

    }

    /**
     * Intercepts outgoing CloseHandledScreenC2SPacket packets.
     * Cancels any packets that would close the player's own inventory screen,
     * allowing items to remain in the crafting slots which would normally be dropped.
     *
     * @param event The packet send event
     */
    @Subscribe
    public void onPacket(PacketSendEvent event) {
        if(isNullCheck()) return;

        if(event.getPacket() instanceof CloseHandledScreenC2SPacket packet) {
            if(packet.getSyncId() == mc.player.playerScreenHandler.syncId) {
                event.cancel();
            }
        }
    }

}
