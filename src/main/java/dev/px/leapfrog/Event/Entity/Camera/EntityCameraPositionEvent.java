package dev.px.leapfrog.Event.Entity.Camera;

import dev.px.leapfrog.Event.Event;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;

public class EntityCameraPositionEvent extends Event {

    private Vec3d position;
    private Entity entity;
    private float tickDelta;

    public EntityCameraPositionEvent(Vec3d position, Entity entity, float tickDelta) {
        this.position = position;
        this.entity = entity;
        this.tickDelta = tickDelta;
    }

    public Entity getEntity() {
        return entity;
    }

    public void setEntity(Entity entity) {
        this.entity = entity;
    }

    public float getTickDelta() {
        return tickDelta;
    }

    public void setTickDelta(float tickDelta) {
        this.tickDelta = tickDelta;
    }

    public Vec3d getPosition() {
        return position;
    }

    public void setPosition(Vec3d position) {
        this.position = position;
    }
}
