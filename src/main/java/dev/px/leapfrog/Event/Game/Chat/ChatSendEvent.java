package dev.px.leapfrog.Event.Game.Chat;

import net.minecraft.text.Text;

public class ChatSendEvent extends ChatEvent {

    private String recipient;
    private final SendType type;

    public ChatSendEvent(Text message, SendType type) {
        super(message);
        this.type = type;
    }

    public ChatSendEvent(Text message, String recipient, SendType type) {
        super(message);
        this.recipient = recipient;
        this.type = type;
    }

    public String getRecipient() {
        return recipient;
    }

    public void setRecipient(String recipient) {
        this.recipient = recipient;
    }

    public SendType getType() {
        return type;
    }

    public enum SendType {
        CHAT,
        WHISPER,
        COMMAND
    }
}
