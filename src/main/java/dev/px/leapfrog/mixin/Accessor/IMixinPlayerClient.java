package dev.px.leapfrog.mixin.Accessor;

import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ClientPlayerEntity.class)
public interface IMixinPlayerClient {

    @Accessor("ticksSinceLastPositionPacketSent")
    public int ticksSinceLastPositionPacket();

}
