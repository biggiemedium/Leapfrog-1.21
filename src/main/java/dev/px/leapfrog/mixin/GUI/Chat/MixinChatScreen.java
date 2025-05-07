package dev.px.leapfrog.mixin.GUI.Chat;

import dev.px.leapfrog.Event.Game.Chat.ChatSendEvent;
import dev.px.leapfrog.Event.Game.ChatClearEvent;
import dev.px.leapfrog.Leapfrog;
import net.minecraft.client.gui.screen.ChatInputSuggestor;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import org.checkerframework.checker.units.qual.A;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(ChatScreen.class)
public class MixinChatScreen {

    @Shadow protected TextFieldWidget chatField;

    @Shadow private ChatInputSuggestor chatInputSuggestor;

    @Inject(method = "init", at = @At("RETURN"))
    public void onInit(CallbackInfo ci) {
        ChatClearEvent event = new ChatClearEvent();
        Leapfrog.EVENT_BUS.post(event);
        if(event.isCancelled()) {
            chatField.setMaxLength(Integer.MAX_VALUE);
        }
    }

    @Inject(method = "sendMessage", at = @At("HEAD"), cancellable = true)
    private void onSendMessage(String chatText, boolean addToHistory, CallbackInfo ci) {
        ChatSendEvent.SendType type = chatText.startsWith("/") ?
                ChatSendEvent.SendType.COMMAND :
                chatText.startsWith("/msg ") || chatText.startsWith("/w ") || chatText.startsWith("/tell ") ? ChatSendEvent.SendType.WHISPER : ChatSendEvent.SendType.CHAT;

        ChatSendEvent event = new ChatSendEvent(Text.literal(chatText), type);
        Leapfrog.EVENT_BUS.post(event);

        if(event.isCancelled()) {
            ci.cancel();
        }
    }

    /**
     * Updates suggestions when chat field text changes with our prefix
     */
    @Inject(method = "onChatFieldUpdate", at = @At("TAIL"))
    private void onChatFieldUpdateTail(String chatText, CallbackInfo ci) {
        String prefix = Leapfrog.COMMAND.getPrefix();

        if (chatText.startsWith(prefix) && !chatText.startsWith("/")) {
            // Force refresh suggestions
            this.chatInputSuggestor.refresh();
        }
    }
}
