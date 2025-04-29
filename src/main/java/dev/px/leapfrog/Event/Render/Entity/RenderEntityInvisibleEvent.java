package dev.px.leapfrog.Event.Render.Entity;

import dev.px.leapfrog.Event.Event;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;

public class RenderEntityInvisibleEvent extends Event {

    private LivingEntity entity;

    public RenderEntityInvisibleEvent(LivingEntity entity) {
        this.entity = entity;
    }

    public LivingEntity getEntity() {
        return entity;
    }

    public void setEntity(PlayerEntity entity) {
        this.entity = entity;
    }
}
