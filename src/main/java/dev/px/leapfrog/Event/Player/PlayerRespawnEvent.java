package dev.px.leapfrog.Event.Player;

import dev.px.leapfrog.Event.Event;
import net.minecraft.text.Text;

public class PlayerRespawnEvent extends Event {

    private final Text deathMessage;

    public PlayerRespawnEvent(Text deathMessage) {
        this.deathMessage = deathMessage;
    }

    public Text getDeathMessage() {
        return deathMessage;
    }

}
