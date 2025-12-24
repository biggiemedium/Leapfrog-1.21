package dev.px.leapfrog.mixin.Network;

import dev.px.leapfrog.Event.Player.PlayerTeleportEvent;
import dev.px.leapfrog.Leapfrog;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.s2c.play.PositionFlag;
import net.minecraft.server.network.ServerPlayNetworkHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.intellij.lang.annotations.JdkConstants;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Set;

@Mixin(ServerPlayNetworkHandler.class)
public abstract class MixinServerPlayNetworkHandler {

    @Shadow public ServerPlayerEntity player;

    @Shadow private @Nullable Vec3d requestedTeleportPos;

    @Shadow private int requestedTeleportId;

    @Shadow private int prevTeleportCheckTicks;

    @Shadow private int ticks;

    @Shadow public abstract void requestTeleport(double x, double y, double z, float yaw, float pitch, Set<PositionFlag> flags);

    @Inject(method = "requestTeleport", at = @At("HEAD"), cancellable = true)
    public void onTeleport(double x, double y, double z, float yaw, float pitch, Set<PositionFlag> flags, CallbackInfo ci) {
        ci.cancel();
        this.requestTeleportModified(x, y, z, yaw, pitch, flags);
    }

    /**
     * Modified teleport request method that fires events and allows cancellation.
     * This method calculates relative offsets based on position flags and creates the appropriate packet.
     */
    public void requestTeleportModified(double x, double y, double z, float yaw, float pitch, Set<PositionFlag> flags) {
        double relativeX = flags.contains(PositionFlag.X) ? this.player.getX() : 0.0;
        double relativeY = flags.contains(PositionFlag.Y) ? this.player.getY() : 0.0;
        double relativeZ = flags.contains(PositionFlag.Z) ? this.player.getZ() : 0.0;
        float relativeYaw = flags.contains(PositionFlag.Y_ROT) ? this.player.getYaw() : 0.0F;
        float relativePitch = flags.contains(PositionFlag.X_ROT) ? this.player.getPitch() : 0.0F;

        this.requestedTeleportPos = new Vec3d(x, y, z);
        if (++this.requestedTeleportId == Integer.MAX_VALUE) {
            this.requestedTeleportId = 0;
        }

        double packetX = x - relativeX;
        double packetY = y - relativeY;
        double packetZ = z - relativeZ;
        float packetYaw = yaw - relativeYaw;
        float packetPitch = pitch - relativePitch;

        PlayerPositionLookS2CPacket teleportPacket = new PlayerPositionLookS2CPacket(
                packetX,
                packetY,
                packetZ,
                packetYaw,
                packetPitch,
                flags,
                this.requestedTeleportId
        );

        PlayerTeleportEvent event = new PlayerTeleportEvent(
                teleportPacket,
                packetX,
                packetY,
                packetZ,
                packetYaw,
                packetPitch,
                flags,
                this.requestedTeleportId
        );

        Leapfrog.EVENT_BUS.post(event);

        if (event.isCancelled()) {
            return;
        }

        this.prevTeleportCheckTicks = this.ticks;
        this.player.updatePositionAndAngles(x, y, z, yaw, pitch);

        PlayerPositionLookS2CPacket finalPacket = new PlayerPositionLookS2CPacket(
                event.getX(),
                event.getY(),
                event.getZ(),
                event.getYaw(),
                event.getPitch(),
                event.getFlags(),
                event.getTeleportId()
        );

        this.player.networkHandler.sendPacket(finalPacket);
    }

}
