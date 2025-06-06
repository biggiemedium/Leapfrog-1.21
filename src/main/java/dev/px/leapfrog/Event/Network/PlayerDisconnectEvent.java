package dev.px.leapfrog.Event.Network;

import dev.px.leapfrog.Event.Event;

import java.util.UUID;

public class PlayerDisconnectEvent extends Event {

    private UUID uuid;

    public PlayerDisconnectEvent(UUID uuid) {
        this.uuid = uuid;
    }

    public UUID getUuid() {
        return uuid;
    }

    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

}
