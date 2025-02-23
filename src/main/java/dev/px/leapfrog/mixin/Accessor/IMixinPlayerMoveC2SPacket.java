package dev.px.leapfrog.mixin.Accessor;

import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(PlayerMoveC2SPacket.class)
public interface IMixinPlayerMoveC2SPacket {

    @Accessor("x")
    double getX();

    @Accessor("x")
    void setX(double x);

    @Accessor("y")
    double getY();

    @Accessor("y")
    void setY(double y);

    @Accessor("z")
    double getZ();

    @Accessor("z")
    void setZ(double z);

    @Accessor("yaw")
    float getYaw();

    @Accessor("yaw")
    void setYaw(float yaw);

    @Accessor("pitch")
    float getPitch();

    @Accessor("pitch")
    void setPitch(float pitch);

    @Accessor("onGround")
    boolean getOnGround();

    @Accessor("onGround")
    void setOnGround(boolean onGround);

    @Accessor("changePosition")
    boolean getChangePosition();

    @Accessor("changePosition")
    void setChangePosition(boolean changePosition);

    @Accessor("changeLook")
    boolean getChangeLook();

    @Accessor("changeLook")
    void setChangeLook(boolean changeLook);

}
