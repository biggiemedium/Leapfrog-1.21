package dev.px.leapfrog.Event.Game.Chat;

import net.minecraft.text.Text;

public class ChatReceiveEvent extends ChatEvent {

    private final String sender;
    private final MessageType type;

    public ChatReceiveEvent(Text message, String sender, MessageType type) {
        super(message);
        this.sender = sender;
        this.type = type;
    }

    public String getSender() {
        return sender;
    }

    public MessageType getType() {
        return type;
    }

    public enum MessageType {
        CHAT,
        WHISPER,
        SYSTEM,
        GAME
    }
}
