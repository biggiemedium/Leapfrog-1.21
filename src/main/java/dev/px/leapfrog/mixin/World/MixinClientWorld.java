package dev.px.leapfrog.mixin.World;

import dev.px.leapfrog.Event.World.WorldAddEntityEvent;
import dev.px.leapfrog.Event.World.WorldChangeEvent;
import dev.px.leapfrog.Event.World.WorldRemoveEntityEvent;
import dev.px.leapfrog.Leapfrog;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientWorld.class)
public abstract class MixinClientWorld {

    @Shadow public abstract @Nullable Entity getEntityById(int id);

    @Inject(method = "<init>*", at = @At("RETURN"))
    private void onWorldLoad(CallbackInfo ci) {
        Leapfrog.EVENT_BUS.post(new WorldChangeEvent((World) (Object) this));
    }

    @Inject(method = "disconnect", at = @At("HEAD"))
    private void onWorldUnload(CallbackInfo ci) {
        Leapfrog.EVENT_BUS.post(new WorldChangeEvent(null));
    }

    @Inject(method = "removeEntity", at = @At("HEAD"))
    public void onWorldRemoveEntity(int entityId, Entity.RemovalReason removalReason, CallbackInfo ci) {
        Entity entity = this.getEntityById(entityId);
        if (entity == null) {
            return;
        }
        Leapfrog.EVENT_BUS.post(new WorldRemoveEntityEvent(entity, removalReason));
    }

    @Inject(method = "addEntity", at = @At("HEAD"))
    public void onWorldAddEntity(Entity entity, CallbackInfo ci) {
        Leapfrog.EVENT_BUS.post(new WorldAddEntityEvent(entity));
    }
}
