package dev.px.leapfrog.mixin.Network;

import dev.px.leapfrog.Event.Game.Chat.ChatReceiveEvent;
import dev.px.leapfrog.Event.Network.GameJoinEvent;
import dev.px.leapfrog.Event.Player.PlayerDeathEvent;
import dev.px.leapfrog.Event.World.WorldLoadChunkEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Impl.Utility.DeathAdjustments;
import dev.px.leapfrog.UI.Game.DeathScreen.R6DeathScreen;
import dev.px.leapfrog.UI.Game.DeathScreen.ZeldaDeathScreen;
import dev.px.leapfrog.Util.Global;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.DeathScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.entity.Entity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.ChunkDataS2CPacket;
import net.minecraft.network.packet.s2c.play.DeathMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.GameJoinS2CPacket;
import net.minecraft.network.packet.s2c.play.GameMessageS2CPacket;
import net.minecraft.text.Text;
import net.minecraft.world.chunk.WorldChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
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

    @Redirect(
            method = "onDeathMessage",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/MinecraftClient;setScreen(Lnet/minecraft/client/gui/screen/Screen;)V"
            )
    )
    public void redirectDeathScreen(MinecraftClient client, Screen screen) {
        if (Leapfrog.MODULE.isModuleToggled(DeathAdjustments.class)) {
            DeathAdjustments module = (DeathAdjustments) Leapfrog.MODULE.getModule(DeathAdjustments.class);
            if (module != null && module.deathMode.getValue().getName().equalsIgnoreCase("Zelda")) {
                // Only replace if vanilla tried to show the DeathScreen
                if (screen instanceof DeathScreen vanillaDeathScreen) {
                    client.setScreen(new ZeldaDeathScreen());
                    return;
                }
            } else if (module != null && module.deathMode.getValue().getName().equalsIgnoreCase("R6")) {
                if (screen instanceof DeathScreen vanillaDeathScreen) {
                    client.setScreen(new R6DeathScreen());
                    return;
                }
            }

            // Fallback -> proceed with original behavior
            client.setScreen(screen);
        }
    }

    @Inject(method = "onGameJoin", at = @At("HEAD"))
    public void hookGameJoin(GameJoinS2CPacket packet, CallbackInfo ci) {
        GameJoinEvent event = new GameJoinEvent();
        Leapfrog.EVENT_BUS.post(event);
    }
}
