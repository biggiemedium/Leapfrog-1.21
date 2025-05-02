package dev.px.leapfrog.Module.Impl.Visual;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Game.Chat.ChatReceiveEvent;
import dev.px.leapfrog.Event.Game.ChatClearEvent;
import dev.px.leapfrog.Event.Render.RenderChatBackgroundEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Impl.SubMode;
import dev.px.leapfrog.Util.Game.Entity.Friend;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

@Module.ModuleInterface(name = "Chat Adjustments", type = Type.Visual, description = "Modifies chat")
public class ChatAdjustments extends Module {

    private final BooleanSetting clearChat = new BooleanSetting("Clear Chat", this, false);

    private BooleanSetting longerChat = new BooleanSetting("Longer Chat", this, true);

    /**
     * @author SalHack Client
     */
    private BooleanSetting retardChat = new BooleanSetting("Retard Chat", this, false);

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

}