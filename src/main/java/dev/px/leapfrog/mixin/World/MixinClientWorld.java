package dev.px.leapfrog.mixin.World;

import dev.px.leapfrog.Event.World.WorldChangeEvent;
import dev.px.leapfrog.Leapfrog;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientWorld.class)
public class MixinClientWorld {

    @Inject(method = "<init>*", at = @At("RETURN"))
    private void onWorldLoad(CallbackInfo ci) {
        Leapfrog.EVENT_BUS.post(new WorldChangeEvent((World) (Object) this));
    }

    @Inject(method = "disconnect", at = @At("HEAD"))
    private void onWorldUnload(CallbackInfo ci) {
        Leapfrog.EVENT_BUS.post(new WorldChangeEvent(null));
    }

}
