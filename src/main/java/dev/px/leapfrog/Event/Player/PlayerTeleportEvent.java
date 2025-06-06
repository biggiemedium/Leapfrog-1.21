package dev.px.leapfrog.Event.Player;

import dev.px.leapfrog.Event.Event;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.s2c.play.PositionFlag;

import java.util.Set;

/**
 * Event fired when a player teleport is requested through the server network handler.
 * This event allows modification of teleport parameters and can be cancelled.
 *
 * @see net.minecraft.server.network.ServerPlayNetworkHandler
 */
public class PlayerTeleportEvent extends Event {

    private PlayerPositionLookS2CPacket packet;

    private double x;
    private double y;
    private double z;
    public float yaw;
    public float pitch;
    private Set<PositionFlag> flags;
    private int teleportId;

    public PlayerTeleportEvent(PlayerPositionLookS2CPacket packet, double x, double y, double z, float yaw, float pitch, Set<PositionFlag> flags, int teleportId) {
        this.packet = packet;
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        this.pitch = pitch;
        this.flags = flags;
        this.teleportId = teleportId;
    }

    public PlayerPositionLookS2CPacket getPacket() {
        return packet;
    }

    public void setPacket(PlayerPositionLookS2CPacket packet) {
        this.packet = packet;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getZ() {
        return z;
    }

    public float getYaw() {
        return yaw;
    }

    public float getPitch() {
        return pitch;
    }

    public Set<PositionFlag> getFlags() {
        return flags;
    }

    public int getTeleportId() {
        return teleportId;
    }

    public void setX(double x) {
        this.x = x;
    }

    public void setY(double y) {
        this.y = y;
    }

    public void setZ(double z) {
        this.z = z;
    }

    public void setYaw(float yaw) {
        this.yaw = yaw;
    }

    public void setPitch(float pitch) {
        this.pitch = pitch;
    }

    public void setFlags(Set<PositionFlag> flags) {
        this.flags = flags;
    }

    public void setTeleportId(int teleportId) {
        this.teleportId = teleportId;
    }
}
