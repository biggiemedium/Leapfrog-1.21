package dev.px. leapfrog.mixin.GUI. Chat;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.px.leapfrog.Event.Game.Chat.ChatReceiveEvent;
import dev.px. leapfrog.Event. Render.RenderChatBackgroundEvent;
import dev.px. leapfrog.Leapfrog;
import dev.px.leapfrog.Module. Impl.Visual. ChatAdjustments;
import dev.px.leapfrog.Module.Module;
import net.minecraft.client.gui.DrawContext;
import net.minecraft. client.gui.hud.ChatHud;
import net.minecraft.client.gui.hud.ChatHudLine;
import net.minecraft.text.Text;
import org.spongepowered. asm.mixin. Mixin;
import org.spongepowered.asm. mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm. mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org. spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(ChatHud.class)
public class MixinChatHUD {

    @Shadow
    private List<ChatHudLine. Visible> visibleMessages;

    @Unique
    private Module chatModule;

    @Inject(method = "addMessage(Lnet/minecraft/text/Text;)V", at = @At("HEAD"), cancellable = true)
    private void onReceiveMessage(Text message, CallbackInfo ci) {
        String messageStr = message.getString();
        String sender = "Unknown";
        ChatReceiveEvent. MessageType type = ChatReceiveEvent.MessageType.CHAT;

        if(messageStr.startsWith("<")) {
            int endIndex = messageStr.indexOf(">");
            if(endIndex != -1) {
                sender = messageStr.substring(1, endIndex);
                type = ChatReceiveEvent.MessageType. CHAT;
            }
        } else if(messageStr.startsWith("[Server]")) {
            sender = "Server";
            type = ChatReceiveEvent.MessageType. SYSTEM;
        } else if(messageStr.contains("whispers to you: ")) {
            sender = messageStr.substring(0, messageStr.indexOf(" whispers"));
            type = ChatReceiveEvent.MessageType.WHISPER;
        }

        ChatReceiveEvent event = new ChatReceiveEvent(message, sender, type);
        Leapfrog.EVENT_BUS.post(event);

        if(event.isCancelled()) {
            ci.cancel();
        }
    }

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
            return 0;
        }
        return originalColor;
    }

    // == Chat Heads ==

    @ModifyExpressionValue(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/util/math/MathHelper;ceil(F)I"
            )
    )
    private int expandChatWidth(int width) {
        ChatAdjustments module = getChatModule();
        return module.modifyChatWidth(width);
    }

    @Unique
    private ChatAdjustments getChatModule() {
        if (chatModule == null) {
            chatModule = Leapfrog.MODULE. getModule(ChatAdjustments. class);
        }
        return (ChatAdjustments) chatModule;
    }
}