package dev.px.leapfrog.mixin.Accessor;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(PlayerEntityRenderer.class)
public interface IMixinPlayerEntityRenderer {

    @Invoker("setModelPose")
    void setModelPose(AbstractClientPlayerEntity player);

}
