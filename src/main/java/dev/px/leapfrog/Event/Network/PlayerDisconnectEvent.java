package dev.px.leapfrog.Event.Network;

import dev.px.leapfrog.Event.Event;

import java.util.UUID;

public class PlayerDisconnectEvent {
    private final UUID uuid;
    private final String playerName;

    public PlayerDisconnectEvent(UUID uuid, String playerName) {
        this.uuid = uuid;
        this.playerName = playerName;
    }

    public UUID getUuid() {
        return uuid;
    }

    public String getPlayerName() {
        return playerName;
    }
}
