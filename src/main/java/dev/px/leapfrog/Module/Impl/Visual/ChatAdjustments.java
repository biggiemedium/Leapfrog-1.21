package dev.px.leapfrog.Module.Impl.Visual;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Game.Chat.ChatReceiveEvent;
import dev.px.leapfrog.Event.Game.ChatClearEvent;
import dev.px.leapfrog.Event.Network.Packet.PacketSendEvent;
import dev.px.leapfrog.Event.Render.RenderChatBackgroundEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Impl.SubMode;
import dev.px.leapfrog.Util.Game.Entity.Friend;
import dev.px.leapfrog.Util.Render.ChatUtil;
import net.minecraft.network.packet.c2s.play.ChatMessageC2SPacket;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;

@Module.ModuleInterface(name = "Chat Adjustments", type = Type.Visual, description = "Modifies chat")
public class ChatAdjustments extends Module {

    private final BooleanSetting clearChat = new BooleanSetting("Clear Chat", this, false);
    private BooleanSetting longerChat = new BooleanSetting("Longer Chat", this, true);

    /**
     * @author SalHack Client
     */
    private BooleanSetting retardChat = new BooleanSetting("Retard Chat", this, false);

    private final Set<String> processedMessages = new HashSet<>(); // use this to prevent infinite loop

    @Subscribe
    public void onRenderChatBackground(RenderChatBackgroundEvent event) {
        if (clearChat.getValue()) {
            event.cancel();
        }
    }

    @Subscribe
    public void onLongerChat(ChatClearEvent event) {
        if(longerChat.getValue()) {
            event.cancel();
        }
    }

    @Subscribe
    public void onChatSend(PacketSendEvent event) {
        if(event.getPacket() instanceof ChatMessageC2SPacket packet) {
            if(retardChat.getValue()) {
                String message = packet.chatMessage();

                if (packet.chatMessage.startsWith("/") || packet.chatMessage.startsWith(Leapfrog.COMMAND.getPrefix())) return;

                /**
                 * Check if this message was already processed to prevent infinite loop
                 */
                if (processedMessages.contains(message)) {
                    processedMessages.remove(message);
                    return;
                }

                event.cancel();
                StringBuilder sb = new StringBuilder();
                char[] chars = message.toCharArray();
                for (int i = 0; i < chars.length; i++) {
                    if (Character.isLetter(chars[i])) {
                        if ((i % 2) == 0) {
                            sb.append(Character.toUpperCase(chars[i]));
                        } else {
                            sb.append(Character.toLowerCase(chars[i]));
                        }
                    } else {
                        sb.append(chars[i]);
                    }
                }

                String modifiedMessage = sb.toString();
                processedMessages.add(modifiedMessage);
                ChatUtil.sendGlobalChat(modifiedMessage);
            }
        }
    }

}