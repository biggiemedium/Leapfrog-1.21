package dev.px.leapfrog.mixin.Accessor.Packet;

import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(PlayerMoveC2SPacket.class)
public interface IMixinPlayerMoveC2SPacket {
    @Mutable
    @Accessor("onGround")
    void setOnGround(boolean onGround);

    @Accessor("x")
    double getX();

    @Mutable
    @Accessor("x")
    void setX(double x);

    @Accessor("y")
    double getY();

    @Mutable
    @Accessor("y")
    void setY(double y);

    @Accessor("z")
    double getZ();

    @Mutable
    @Accessor("z")
    void setZ(double z);

    @Accessor("yaw")
    float getYaw();

    @Mutable
    @Accessor("yaw")
    void setYaw(float yaw);

    @Accessor("pitch")
    float getPitch();

    @Mutable
    @Accessor("pitch")
    void setPitch(float pitch);

    @Accessor("onGround")
    boolean getOnGround();

    @Accessor("changePosition")
    boolean getChangePosition();

    @Mutable
    @Accessor("changePosition")
    void setChangePosition(boolean changePosition);

    @Accessor("changeLook")
    boolean getChangeLook();

    @Mutable
    @Accessor("changeLook")
    void setChangeLook(boolean changeLook);
}