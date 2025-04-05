package dev.px.leapfrog.mixin.GUI.Chat;

import dev.px.leapfrog.Event.Game.Chat.ChatReceiveEvent;
import dev.px.leapfrog.Event.Render.RenderChatBackgroundEvent;
import dev.px.leapfrog.Leapfrog;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChatHud.class)
public class MixinChatHUD {

    @Inject(method = "addMessage(Lnet/minecraft/text/Text;)V", at = @At("HEAD"), cancellable = true)
    private void onReceiveMessage(Text message, CallbackInfo ci) {

        String messageStr = message.getString();
        String sender = "Unknown";
        ChatReceiveEvent.MessageType type = ChatReceiveEvent.MessageType.CHAT;

        if(messageStr.startsWith("<")) {
            int endIndex = messageStr.indexOf(">");
            if(endIndex != -1) {
                sender = messageStr.substring(1, endIndex);
                type = ChatReceiveEvent.MessageType.CHAT;
            }
        } else if(messageStr.startsWith("[Server]")) {
            sender = "Server";
            type = ChatReceiveEvent.MessageType.SYSTEM;
        } else if(messageStr.contains("whispers to you:")) {
            sender = messageStr.substring(0, messageStr.indexOf(" whispers"));
            type = ChatReceiveEvent.MessageType.WHISPER;
        }

        ChatReceiveEvent event = new ChatReceiveEvent(message, sender, type);
        Leapfrog.EVENT_BUS.post(event);

        if(event.isCancelled()) {
            ci.cancel();
        }
    }

    /**
     * Modifies the color argument of fill method calls to make background transparent
     * when chat background clearing is enabled
     */
    @ModifyArg(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/DrawContext;fill(IIIII)V"
            ),
            index = 4
    )
    private int modifyChatBackgroundColor(int originalColor) {
        RenderChatBackgroundEvent event = new RenderChatBackgroundEvent();
        Leapfrog.EVENT_BUS.post(event);
        if (event.isCancelled()) {
            return 0; // Make background transparent by setting alpha to 0
        }
        return originalColor;
    }

}
