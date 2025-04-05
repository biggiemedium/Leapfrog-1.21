package dev.px.leapfrog.Module.Impl.Visual;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Game.Chat.ChatReceiveEvent;
import dev.px.leapfrog.Event.Render.RenderChatBackgroundEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ColorSetting;
import dev.px.leapfrog.Util.Entity.Friend;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.awt.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Module.ModuleInterface(name = "Chat Adjustments", type = Type.Visual, description = "Modifies chat")
public class ChatAdjustments extends Module {

    public ChatAdjustments() {

    }

    private BooleanSetting highlightName = new BooleanSetting("Highlight Name", this, true);
    private BooleanSetting highlightFriend = new BooleanSetting("Highlight Friend", this, true);

    private BooleanSetting clearChat = new BooleanSetting("Clear Chat", this, false);

    @Subscribe
    public void onChat(RenderChatBackgroundEvent event) {
        if(clearChat.getValue()) {
            event.cancel();
        }
    }

    @Subscribe
    public void onChatReceive(ChatReceiveEvent event) {
        if (isNullCheck()) {
            return;
        }

        Text message = event.getMessage();
        String messageStr = message.getString();

        if (highlightName.getValue()) {
            String playerName = mc.getSession().getUsername();
            if (messageStr.contains(playerName)) {
                message = highlightText(message, playerName, Formatting.GOLD);
            }
        }

        if (highlightFriend.getValue()) {
            for (Friend friend : Leapfrog.SOCIAL) {
                if (messageStr.contains(friend.getName())) {
                    message = highlightText(message, friend.getName(), Formatting.BLUE);
                }
            }
        }

        event.setMessage(message);
    }

    /**
     * Highlights specific text with the given formatting
     * @param original The original Text object
     * @param textToHighlight The text to highlight
     * @param formatting The formatting to apply
     * @return The modified Text with highlighting applied
     */
    private Text highlightText(Text original, String textToHighlight, Formatting formatting) {
        String originalStr = original.getString();

        Pattern pattern = Pattern.compile("\\b" + Pattern.quote(textToHighlight) + "\\b");
        Matcher matcher = pattern.matcher(originalStr);

        if (!matcher.find()) {
            return original;
        }

        MutableText result = Text.empty();
        matcher.reset();

        int lastEnd = 0;
        while (matcher.find()) {
            String beforeMatch = originalStr.substring(lastEnd, matcher.start());
            if (!beforeMatch.isEmpty()) {
                result.append(Text.literal(beforeMatch).setStyle(original.getStyle()));
            }

            Style highlightStyle = original.getStyle().withFormatting(formatting);
            result.append(Text.literal(textToHighlight).setStyle(highlightStyle));

            lastEnd = matcher.end();
        }

        if (lastEnd < originalStr.length()) {
            String afterMatch = originalStr.substring(lastEnd);
            result.append(Text.literal(afterMatch).setStyle(original.getStyle()));
        }

        return result;
    }
}
