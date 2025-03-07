package dev.px.leapfrog.mixin.Entity;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.px.leapfrog.Event.Player.PlayerWalkOnFluidEvent;
import dev.px.leapfrog.Leapfrog;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
public abstract class MixinLivingEntity {

    @Shadow public abstract void remove(Entity.RemovalReason reason);

    @ModifyReturnValue(method = "canWalkOnFluid", at = @At("RETURN"))
    public boolean fluid(boolean original) {
        if ((Object) this != MinecraftClient.getInstance().player) return original;
        PlayerWalkOnFluidEvent event = new PlayerWalkOnFluidEvent();
        Leapfrog.EVENT_BUS.post(event);
        if(event.isCancelled()) {
            return true;
        }

        return original;
    }

}
