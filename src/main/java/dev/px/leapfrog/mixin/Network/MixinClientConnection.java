package dev.px.leapfrog.mixin.Network;

import dev.px.leapfrog.Event.Network.DisconnectEvent;
import dev.px.leapfrog.Event.Network.Packet.PacketReceiveEvent;
import dev.px.leapfrog.Event.Network.Packet.PacketSendEvent;
import dev.px.leapfrog.Event.Network.Packet.SilentPacketEvent;
import dev.px.leapfrog.Leapfrog;
import io.netty.channel.Channel;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.DisconnectionInfo;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.network.packet.Packet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientConnection.class)
public class MixinClientConnection {

    @Shadow
    private Channel channel;

    @Inject(method = "send(Lnet/minecraft/network/packet/Packet;)V", at = @At("HEAD"), cancellable = true)
    private void onSendPacket(Packet<?> packet, CallbackInfo ci) {
        if (packet == null) return;

        if(packet instanceof SilentPacketEvent) {
            packet = ((SilentPacketEvent) packet).getPacket();
            return;
        }

        PacketSendEvent event = new PacketSendEvent(packet);
        Leapfrog.EVENT_BUS.post(event);

        if(event.isCancelled()) {
            ci.cancel();
        }
    }

    @Inject(method = "handlePacket", at = @At("HEAD"), cancellable = true)
    private static <T extends PacketListener> void onReceivePacket(Packet<T> packet, T listener, CallbackInfo ci) {
        if (packet == null || listener == null) return;

        if(packet instanceof SilentPacketEvent) {
            packet = (Packet<T>) ((SilentPacketEvent) packet).getPacket();
            return;
        }

        PacketReceiveEvent event = new PacketReceiveEvent(packet);
        Leapfrog.EVENT_BUS.post(event);

        if(event.isCancelled()) {
            ci.cancel();
        }
    }

    @Inject(method = "disconnect(Lnet/minecraft/network/DisconnectionInfo;)V", at = @At("TAIL"), cancellable = true)
    public void onDisconnect(DisconnectionInfo disconnectionInfo, CallbackInfo ci) {
        Leapfrog.EVENT_BUS.post(new DisconnectEvent());
    }
}
