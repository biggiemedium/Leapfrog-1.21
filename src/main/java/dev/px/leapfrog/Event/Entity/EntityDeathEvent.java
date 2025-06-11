package dev.px.leapfrog.Event.Entity;

import dev.px.leapfrog.Event.Event;
import net.minecraft.entity.Entity;

/**
 * Posts event when an entity dies or is removed from the world
 */
public class EntityDeathEvent extends Event {

    private Entity entity;

    public EntityDeathEvent(Entity entity) {
        this.entity = entity;
    }

    public Entity getEntity() {
        return entity;
    }

    public void setEntity(Entity entity) {
        this.entity = entity;
    }
}
