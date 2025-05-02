package dev.px.leapfrog.Event.Render;

import dev.px.leapfrog.Event.Event;
import net.minecraft.entity.Entity;

public class RenderNametagEvent extends Event {

    private Entity entity;

    public RenderNametagEvent(Entity entity) {
        this.entity = entity;
    }

    public Entity getEntity() {
        return entity;
    }

    public void setEntity(Entity entity) {
        this.entity = entity;
    }
}
