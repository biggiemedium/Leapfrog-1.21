package dev.px.leapfrog.Event.Player;

import dev.px.leapfrog.Event.Event;
import net.minecraft.client.network.ClientPlayerEntity;

public class PlayerRecastEvent extends Event {

    private boolean overrideFallFlying = false;
    private final ClientPlayerEntity player;

    public PlayerRecastEvent(ClientPlayerEntity player) {
        this.player = player;
    }

    public ClientPlayerEntity getPlayer() {
        return player;
    }

    public void setOverrideFallFlying(boolean overrideFallFlying) {
        this.overrideFallFlying = overrideFallFlying;
    }

    public boolean getOverrideFallFlying() {
        return overrideFallFlying;
    }
}
