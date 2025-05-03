package dev.px.leapfrog.Event.Input;

import dev.px.leapfrog.Event.Event;
import net.minecraft.client.network.ClientPlayerEntity;

public class InputMouseUpdateEvent extends Event {

    private final ClientPlayerEntity player;
    private final double deltaX;
    private final double deltaY;

    public InputMouseUpdateEvent(ClientPlayerEntity player, double deltaX, double deltaY) {
        this.player = player;
        this.deltaX = deltaX;
        this.deltaY = deltaY;
    }

    public ClientPlayerEntity getPlayer() {
        return player;
    }

    public double getDeltaX() {
        return deltaX;
    }

    public double getDeltaY() {
        return deltaY;
    }

}
