package dev.px.leapfrog.Module.Impl.Utility;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Network.PlayerConnectEvent;
import dev.px.leapfrog.Event.Network.PlayerDisconnectEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Impl.StringSetting;
import dev.px.leapfrog.Setting.Impl.SubMode;
import dev.px.leapfrog.Util.Render.ChatUtil;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Formatting;

import java.util.Random;
import java.util.UUID;

@Module.ModuleInterface(name = "Join Messages", type = Type.Utility, description = "Notifies you when someone joins/leaves the server")
public class JoinMessages extends Module {

    private final BooleanSetting showJoins = new BooleanSetting("Show Joins", this, true);
    private final BooleanSetting showLeaves = new BooleanSetting("Show Leaves", this, true);
    private final BooleanSetting friendsOnly = new BooleanSetting("Friends Only", this, false);
    private final BooleanSetting randomMessages = new BooleanSetting("Random Messages", this, false);
    private final ModeSetting messageStyle = new ModeSetting("Message Style", this)
            .add(new SubMode("Simple"))
            .add(new SubMode("Detailed"))
            .add(new SubMode("Compact"))
            .add(new SubMode("Fun"))
            .add(new SubMode("Professional"))
            .add(new SubMode("Custom"))
            .setDefault("Simple");

    private final StringSetting customJoinMessage = new StringSetting("Custom Join", this, "{player} joined the server",
            () -> !messageStyle.getValue().equals("Custom"));
    private final StringSetting customLeaveMessage = new StringSetting("Custom Leave", this, "{player} left the server",
            () -> !messageStyle.getValue().equals("Custom"));

    private final Random random = new Random();

    private final String[] joinMessages = {
            "has entered the game",
            "joined the server",
            "has connected",
            "arrived at the server",
            "has spawned in",
            "entered the world",
            "has logged in",
            "joined the party"
    };

    private final String[] leaveMessages = {
            "has left the game",
            "left the server",
            "has disconnected",
            "departed from the server",
            "has logged out",
            "exited the world",
            "has quit",
            "left the party"
    };

    private final String[] funJoinMessages = {
            "teleported into existence!",
            "crashed through the dimensional barrier!",
            "materialized from thin air!",
            "has been summoned!",
            "emerged from the void!",
            "spawned like a boss!",
            "has entered the chat!"
    };

    private final String[] funLeaveMessages = {
            "vanished into the void!",
            "has been yeeted from existence!",
            "faded away like dust!",
            "has ragequit!",
            "disconnected from reality!",
            "has left the building!",
            "went to touch grass!"
    };

    public JoinMessages() {

    }

    @Subscribe
    public void PlayerConnectEvent(PlayerConnectEvent event) {
        if(isNullCheck()) return;
        if (!showJoins.getValue()) return;

        PlayerEntity player = mc.world.getPlayerByUuid(event.getUuid());
        if (player == null) return;

        String playerName = player.getName().getString();
        if (friendsOnly.getValue() && !Leapfrog.SOCIAL.isFriend(playerName)) return;

        String style = messageStyle.getValue().getName();

        switch (style) {
            case "Simple":
                sendSimpleJoinMessage(playerName);
                break;

            case "Detailed":
                sendDetailedJoinMessage(playerName);
                break;

            case "Compact":
                sendCompactJoinMessage(playerName);
                break;

            case "Fun":
                sendFunJoinMessage(playerName);
                break;

            case "Professional":
                sendProfessionalJoinMessage(playerName);
                break;

            case "Custom":
                sendCustomJoinMessage(playerName);
                break;
        }
    }

    @Subscribe
    public void PlayerDisconnectEvent(PlayerDisconnectEvent event) {
        if(isNullCheck()) return;
        if (!showLeaves.getValue()) return;

        PlayerEntity player = mc.world.getPlayerByUuid(event.getUuid());
        String playerName = (player != null) ? player.getName().getString() : "Unknown Player";

        if (friendsOnly.getValue() && !Leapfrog.SOCIAL.isFriend(playerName)) return;

        String style = messageStyle.getValue().getName();

        switch (style) {
            case "Simple":
                sendSimpleLeaveMessage(playerName);
                break;

            case "Detailed":
                sendDetailedLeaveMessage(playerName);
                break;

            case "Compact":
                sendCompactLeaveMessage(playerName);
                break;

            case "Fun":
                sendFunLeaveMessage(playerName);
                break;

            case "Professional":
                sendProfessionalLeaveMessage(playerName);
                break;

            case "Custom":
                sendCustomLeaveMessage(playerName);
                break;
        }
    }

    private void sendSimpleJoinMessage(String playerName) {
        String message = randomMessages.getValue() ?
                joinMessages[random.nextInt(joinMessages.length)] :
                "joined the server";

        ChatUtil.info()
                .text(playerName, Formatting.GREEN, Formatting.BOLD)
                .text(" " + message, Formatting.GRAY)
                .send();
    }

    private void sendDetailedJoinMessage(String playerName) {
        String message = randomMessages.getValue() ?
                joinMessages[random.nextInt(joinMessages.length)] :
                "has joined the server";

        ChatUtil.message()
                .text("-> ", Formatting.GREEN, Formatting.BOLD)
                .text(playerName, Formatting.WHITE, Formatting.BOLD)
                .text(" " + message, Formatting.GRAY)
                .send();
    }

    private void sendCompactJoinMessage(String playerName) {
        ChatUtil.message()
                .noPrefix()
                .text("+ ", Formatting.GREEN, Formatting.BOLD)
                .text(playerName, Formatting.WHITE)
                .send();
    }

    private void sendFunJoinMessage(String playerName) {
        String message = funJoinMessages[random.nextInt(funJoinMessages.length)];

        ChatUtil.success()
                .text(playerName, Formatting.GREEN, Formatting.BOLD)
                .text(" " + message, Formatting.YELLOW)
                .send();
    }

    private void sendProfessionalJoinMessage(String playerName) {
        ChatUtil.message()
                .text("[CONNECT] ", Formatting.DARK_GREEN, Formatting.BOLD)
                .text("User ", Formatting.GRAY)
                .text(playerName, Formatting.WHITE, Formatting.UNDERLINE)
                .text(" has established connection to the server", Formatting.GRAY)
                .send();
    }

    private void sendCustomJoinMessage(String playerName) {
        String message = customJoinMessage.getValue().replace("{player}", playerName);

        ChatUtil.info()
                .text(message, Formatting.WHITE)
                .send();
    }

    private void sendSimpleLeaveMessage(String playerName) {
        String message = randomMessages.getValue() ?
                leaveMessages[random.nextInt(leaveMessages.length)] :
                "left the server";

        ChatUtil.info()
                .text(playerName, Formatting.RED, Formatting.BOLD)
                .text(" " + message, Formatting.GRAY)
                .send();
    }

    private void sendDetailedLeaveMessage(String playerName) {
        String message = randomMessages.getValue() ?
                leaveMessages[random.nextInt(leaveMessages.length)] :
                "has left the server";

        ChatUtil.message()
                .text("<- ", Formatting.RED, Formatting.BOLD)
                .text(playerName, Formatting.WHITE, Formatting.BOLD)
                .text(" " + message, Formatting.GRAY)
                .send();
    }

    private void sendCompactLeaveMessage(String playerName) {
        ChatUtil.message()
                .noPrefix()
                .text("- ", Formatting.RED, Formatting.BOLD)
                .text(playerName, Formatting.WHITE)
                .send();
    }

    private void sendFunLeaveMessage(String playerName) {
        String message = funLeaveMessages[random.nextInt(funLeaveMessages.length)];

        ChatUtil.warn()
                .text(playerName, Formatting.RED, Formatting.BOLD)
                .text(" " + message, Formatting.GOLD)
                .send();
    }

    private void sendProfessionalLeaveMessage(String playerName) {
        ChatUtil.message()
                .text("[DISCONNECT] ", Formatting.DARK_RED, Formatting.BOLD)
                .text("User ", Formatting.GRAY)
                .text(playerName, Formatting.WHITE, Formatting.UNDERLINE)
                .text(" has terminated connection to the server", Formatting.GRAY)
                .send();
    }

    private void sendCustomLeaveMessage(String playerName) {
        String message = customLeaveMessage.getValue().replace("{player}", playerName);

        ChatUtil.info()
                .text(message, Formatting.WHITE)
                .send();
    }

    @Override
    public String getMetaData() {
        return messageStyle.getValue().getName();
    }
}