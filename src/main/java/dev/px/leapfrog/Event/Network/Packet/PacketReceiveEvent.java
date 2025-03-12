package dev.px.leapfrog.Event.Network.Packet;

import dev.px.leapfrog.Event.Event;
import dev.px.leapfrog.Event.Network.PacketEvent;
import net.minecraft.network.packet.Packet;

public class PacketReceiveEvent extends PacketEvent {

    public PacketReceiveEvent(Packet<?> packet) {
        super(packet);
    }

}
