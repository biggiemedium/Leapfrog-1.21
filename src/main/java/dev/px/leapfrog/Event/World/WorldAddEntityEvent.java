package dev.px.leapfrog.Event.World;

import net.minecraft.entity.Entity;

public class WorldAddEntityEvent {

    private final Entity entity;

    public WorldAddEntityEvent(Entity entity) {
        this.entity = entity;
    }

    public Entity getEntity() {
        return entity;
    }

}
