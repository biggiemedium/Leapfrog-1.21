package dev.px.leapfrog.Event.Player;

import net.minecraft.entity.player.PlayerEntity;

public class PlayerDeathEvent {

    private PlayerEntity player;

    public PlayerDeathEvent(PlayerEntity player) {
        this.player = player;
    }

    public PlayerEntity getPlayer() {
        return player;
    }

    public void setPlayer(PlayerEntity player) {
        this.player = player;
    }
}
