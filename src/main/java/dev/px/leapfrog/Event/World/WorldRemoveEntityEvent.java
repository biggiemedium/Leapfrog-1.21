package dev.px.leapfrog.Event.World;

import net.minecraft.entity.Entity;

public class WorldRemoveEntityEvent {

    private final Entity entity;
    private final Entity.RemovalReason removalReason;

    public WorldRemoveEntityEvent(Entity entity, Entity.RemovalReason removalReason) {
        this.entity = entity;
        this.removalReason = removalReason;
    }

    /**
     * @return
     */
    public Entity getEntity() {
        return entity;
    }

    public Entity.RemovalReason getRemovalReason() {
        return removalReason;
    }

}
