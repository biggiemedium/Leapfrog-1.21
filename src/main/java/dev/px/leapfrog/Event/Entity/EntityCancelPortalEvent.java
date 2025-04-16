package dev.px.leapfrog.Event.Entity;

import dev.px.leapfrog.Event.Event;
import net.minecraft.entity.Entity;

public class EntityCancelPortalEvent extends Event {

    private Entity entity;

    public EntityCancelPortalEvent(Entity entity) {
        this.entity = entity;
    }

    public Entity getEntity() {
        return entity;
    }

    public void setEntity(Entity entity) {
        this.entity = entity;
    }
}
