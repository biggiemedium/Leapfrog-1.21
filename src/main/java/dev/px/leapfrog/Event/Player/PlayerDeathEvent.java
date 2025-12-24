package dev.px.leapfrog.Event.Player;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;

public class PlayerDeathEvent {

    private final PlayerEntity player;
    private Text message;
    private final boolean isHardcore;

    public PlayerDeathEvent(PlayerEntity player, Text message, boolean isHardcore) {
        this.player = player;
        this.message = message;
        this.isHardcore = isHardcore;
    }

    public PlayerEntity getPlayer() {
        return player;
    }

    public Text getMessage() {
        return message;
    }

    public void setMessage(Text message) {
        this.message = message;
    }

    public boolean isHardcore() {
        return isHardcore;
    }
}
