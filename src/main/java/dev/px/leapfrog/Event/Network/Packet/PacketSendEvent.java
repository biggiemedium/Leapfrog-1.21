package dev.px.leapfrog.Event.Network.Packet;

import dev.px.leapfrog.Event.Network.PacketEvent;
import net.minecraft.network.packet.Packet;

public class PacketSendEvent extends PacketEvent {

    public PacketSendEvent(Packet<?> packet) {
        super(packet);
    }

}
