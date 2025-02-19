package dev.px.leapfrog.Event.Game.Chat;

import dev.px.leapfrog.Event.Event;
import net.minecraft.text.Text;

public class ChatEvent extends Event {

    private Text message;
    public ChatEvent(Text message) {
        this.message = message;
    }

    public Text getMessage() {
        return message;
    }

    public void setMessage(Text message) {
        this.message = message;
    }
}
