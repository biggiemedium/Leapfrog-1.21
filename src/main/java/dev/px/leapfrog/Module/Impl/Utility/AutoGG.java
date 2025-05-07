package dev.px.leapfrog.Module.Impl.Utility;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Player.PlayerDeathEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Impl.StringSetting;
import dev.px.leapfrog.Setting.Impl.SubMode;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Release.Beta;
import net.minecraft.entity.player.PlayerEntity;

import java.util.LinkedList;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Module for automatically sending messages after a fight
 */
@Beta
@Module.ModuleInterface(name = "Auto GG", type = Type.Utility, description = "Send custom message to chat after a fight")
public class AutoGG extends Module implements Global {

    /**
     * Global chat settings
     */
    private BooleanSetting sendGlobalChat = new BooleanSetting("Global Chat", this, true);
    private ModeSetting globalChatMode = new ModeSetting("Global Chat Mode", this, () -> !sendGlobalChat.getValue())
            .add(new SubMode("GG"))
            .add(new SubMode("EZ"))
            .add(new SubMode("Custom"));
    private StringSetting customGlobalChatMode = new StringSetting("Custom global message", this, "GG",
            () -> !globalChatMode.getValue().getName().equalsIgnoreCase("Custom") || !sendGlobalChat.getValue());

    /**
     * Private message settings
     */
    private BooleanSetting sendPrivateChat = new BooleanSetting("Private Message", this, false);
    private StringSetting privateMessageUsername = new StringSetting("Username", this, "",
            () -> !sendPrivateChat.getValue());
    private ModeSetting privateChatMode = new ModeSetting("Private Message Mode", this, () -> !sendPrivateChat.getValue())
            .add(new SubMode("GG"))
            .add(new SubMode("EZ"))
            .add(new SubMode("Custom"));
    private StringSetting customPrivateChatMode = new StringSetting("Custom private message", this, "GG",
            () -> !privateChatMode.getValue().getName().equalsIgnoreCase("Custom") || !sendPrivateChat.getValue());

    private List<PlayerEntity> targets = new LinkedList<>();


    /**
     * Random number generator for message selection
     */
    private final Random random = new Random();

    /**
     * Collection of GG messages to randomly select from
     * %s placeholder will be replaced with player name
     */
    private String[] messageGG = {
            "GG",
            "Good fight %s",
            "Nice skills %s",
            "GG WP",
            "Good fight %s",
            "Impressive %s",
            "That was close!",
            "GG, I enjoyed that",
            "Well fought %s",
            "Nice one!",
            "That was intense",
            "GG, until next time %s",
            "Solid performance!"
    };

    /**
     * Collection of toxic messages to randomly select from
     * %s placeholder will be replaced with player name
     */
    private String[] messageToxic = {
            "EZZZZZZ",
            "Dogwater",
            "Too easy!",
            "%s is so bad lol",
            "Did you even try?",
            "Get rekt %s",
            "EZ clap",
            "Outplayed and outskilled",
            "Maybe uninstall?",
            "You're trash %s",
            "How are you so bad?",
            "That wasn't even fun",
            "Absolute bot %s",
            "L + ratio",
            "Skill issue",
            "Maybe practice more %s",
            "LLLLLLL",
            "Hold this L",
            "Embarrassing performance %s",
            "Back to lobby you go"
    };

    public AutoGG() {

    }

    @Subscribe
    public void onPlayerDeath(PlayerDeathEvent event) {
        if (isNullCheck()) return;

    }

}