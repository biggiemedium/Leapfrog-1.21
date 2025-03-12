package dev.px.leapfrog.Event.Network;

import net.minecraft.network.packet.Packet;
import dev.px.leapfrog.Event.Event;

public class PacketEvent extends Event {

    private Packet packet;

    public PacketEvent(Packet packet) {
        this.packet = packet;
    }

    /**
     * Gets the packet associated with this event
     * @return The packet
     */
    public Packet getPacket() {
        return packet;
    }

    public void setPacket(Packet packet) {
        this.packet = packet;
    }
}
