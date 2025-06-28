package dev.px.leapfrog.Event.Entity.Camera;

import dev.px.leapfrog.Event.Event;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;

public class EntityCameraRotationEvent extends Event {

    private float tickDelta;
    private Entity entity;
    private Vec3d position;

    public EntityCameraRotationEvent(float tickDelta, Entity entity, Vec3d position) {
        this.tickDelta = tickDelta;
        this.entity = entity;
        this.position = position;
    }

    public float getTickDelta() {
        return tickDelta;
    }

    public void setTickDelta(float tickDelta) {
        this.tickDelta = tickDelta;
    }

    public Entity getEntity() {
        return entity;
    }

    public void setEntity(Entity entity) {
        this.entity = entity;
    }

    public Vec3d getPosition() {
        return position;
    }

    public void setPosition(Vec3d position) {
        this.position = position;
    }
}
