package dev.px.leapfrog.Event.Render.Entity;

import dev.px.leapfrog.Event.Event;
import net.minecraft.client.network.AbstractClientPlayerEntity;

public class RenderPlayerEvent extends Event {

    private AbstractClientPlayerEntity player;
    private float yaw;
    private float pitch;

    public RenderPlayerEvent(AbstractClientPlayerEntity player) {
        this.player = player;
    }

    public AbstractClientPlayerEntity getPlayer() {
        return player;
    }

    public void setPlayer(AbstractClientPlayerEntity player) {
        this.player = player;
    }

    public float getYaw() {
        return yaw;
    }

    public void setYaw(float yaw) {
        this.yaw = yaw;
    }

    public float getPitch() {
        return pitch;
    }

    public void setPitch(float pitch) {
        this.pitch = pitch;
    }
}
