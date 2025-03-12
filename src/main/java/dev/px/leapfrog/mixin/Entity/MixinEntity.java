package dev.px.leapfrog.mixin.Entity;

import dev.px.leapfrog.Event.Player.PlayerMoveEvent;
import dev.px.leapfrog.Leapfrog;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.MovementType;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public class MixinEntity {

    @Inject(method = "move", at = @At("HEAD"))
    public void onMove(MovementType movementType, Vec3d movement, CallbackInfo ci) {
        if ((Object) this == MinecraftClient.getInstance().player) {
            Leapfrog.EVENT_BUS.post(new PlayerMoveEvent(movementType, movement));
        }
    }
}
