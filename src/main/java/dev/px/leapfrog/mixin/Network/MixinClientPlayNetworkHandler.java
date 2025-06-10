package dev.px.leapfrog.mixin.Network;

import dev.px.leapfrog.Event.Game.Chat.ChatReceiveEvent;
import dev.px.leapfrog.Event.World.WorldLoadChunkEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.Global;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.ChunkDataS2CPacket;
import net.minecraft.network.packet.s2c.play.GameMessageS2CPacket;
import net.minecraft.text.Text;
import net.minecraft.world.chunk.WorldChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public class MixinClientPlayNetworkHandler {

    @Inject(method = "onGameMessage", at = @At("HEAD"), cancellable = true)
    private void onGameMessage(GameMessageS2CPacket packet, CallbackInfo ci) {
        Text message = packet.content();

        ChatReceiveEvent event = new ChatReceiveEvent(
                message,
                "Server",
                ChatReceiveEvent.MessageType.GAME
        );

        Leapfrog.EVENT_BUS.post(event);

        if(event.isCancelled()) {
            ci.cancel();
        }
    }


    @Inject(method = "onChunkData", at = @At("TAIL"), cancellable = true)
    public void onChunkLoad(ChunkDataS2CPacket packet, CallbackInfo ci) {
        WorldChunk chunk = Global.mc.world.getChunk(packet.getChunkX(), packet.getChunkZ());
        WorldLoadChunkEvent event = new WorldLoadChunkEvent(chunk);
        Leapfrog.EVENT_BUS.post(event);
    }

}
