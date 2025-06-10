package dev.px.leapfrog.Event.Network.Packet;

import dev.px.leapfrog.Event.Event;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.PacketType;


public class SilentPacketEvent extends Event implements Packet<PacketListener> {

    private final Packet<?> packet;

    public SilentPacketEvent(Packet<?> packet) {
        this.packet = packet;
    }

    /**
     * Gets the underlying packet
     * @return The packet
     */
    public Packet<?> getPacket() {
        return packet;
    }

    /**
     * Creates a new silent packet
     * @param packet The packet to wrap
     * @return A new SilentPacket instance
     */
    public static SilentPacketEvent create(Packet<?> packet) { // no privacy leaks
        return new SilentPacketEvent(packet);
    }

    @Override
    public PacketType<? extends Packet<PacketListener>> getPacketId() {
        return (PacketType<? extends Packet<PacketListener>>) ((Packet<?>) packet).getPacketId();
    }

    @Override
    public void apply(PacketListener listener) {
        ((Packet<PacketListener>) packet).apply(listener);
    }
}
