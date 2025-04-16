package dev.px.leapfrog.mixin.Accessor.Packet;

import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ExplosionS2CPacket.class)
public interface IMixinExplosionS2CPacket {


    @Accessor("playerVelocityX")
    @Mutable
    void setPlayerVelocityX(float velocityX);

    @Accessor("playerVelocityY")
    @Mutable
    void setPlayerVelocityY(float velocityY);

    @Accessor("playerVelocityZ")
    @Mutable
    void setPlayerVelocityZ(float velocityZ);
}
