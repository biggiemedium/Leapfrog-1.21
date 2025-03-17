package dev.px.leapfrog.Module.Impl.Utility;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Network.Packet.PacketSendEvent;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.network.packet.s2c.play.CloseScreenS2CPacket;

@Module.ModuleInterface(name = "X Carry", type = Type.Utility, description = "Allows you to cary items in crafting inventory")
public class XCarry extends Module {

    public XCarry() {

    }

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
