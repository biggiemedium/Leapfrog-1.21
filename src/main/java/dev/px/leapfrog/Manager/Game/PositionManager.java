package dev.px.leapfrog.Manager.Game;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Network.Packet.PacketSneakEvent;
import dev.px.leapfrog.Event.Player.Movement.PlayerMotionEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec3d;
import dev.px.leapfrog.Util.Network.PacketUtil;
import dev.px.leapfrog.mixin.Entity.MixinClientPlayerEntity;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;

import static net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode.PRESS_SHIFT_KEY;
import static net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode.RELEASE_SHIFT_KEY;

public class PositionManager implements Global {

    private Vec3d position;
    private Vec2d rotations;
    private boolean onGround;
    private int onGroundTicks;
    private int offGroundTicks;

    /**
     * TODO: Implement
     *
     * Alter mixins to allow sprinting in all directions if this is true
     * @see MixinClientPlayerEntity#onLivingUpdateModified()
     *
     * our current only implementation using this is
     * @see dev.px.leapfrog.Module.Impl.Movement.speed.MatrixSpeed
     */
    private boolean omniSprinting;

    private boolean packetSneaking;

    public PositionManager() {
        Leapfrog.EVENT_BUS.register(this);

        this.position = new Vec3d(0, 0, 0);
        this.rotations = new Vec2d(0, 0);
        this.onGround = false;
        this.onGroundTicks = 0;
        this.offGroundTicks = 0;
    }

    @Subscribe
    public void onMotionUpdate(PlayerMotionEvent event) {
        if(mc.player == null || mc.world == null) return;

        this.update(event.x, event.y, event.z, event.getYaw(), event.getPitch(), event.isOnGround());
    }

    public void update(double x, double y, double z, float yaw, float pitch, boolean onGround) {
        this.position = new Vec3d(x, y, z);
        this.rotations = new Vec2d(yaw, pitch);
        this.onGround = onGround;

        if (onGround) {
            this.onGroundTicks++;
            this.offGroundTicks = 0;
        } else {
            this.offGroundTicks++;
            this.onGroundTicks = 0;
        }
    }

    /**
     * Gets the current player position
     * @return The player's position as a Vec3d
     */
    public Vec3d getPosition() {
        return position;
    }

    /**
     * Gets the current player rotations
     * @return The player's rotations as a Vec2d (yaw, pitch)
     */
    public Vec2d getRotations() {
        return rotations;
    }

    /**
     * Gets the current ground state
     * @return True if the player is on the ground, false otherwise
     */
    public boolean isOnGround() {
        return onGround;
    }

    /**
     * Gets the number of consecutive ticks the player has been on the ground
     * @return Number of on-ground ticks
     */
    public int getOnGroundTicks() {
        return onGroundTicks;
    }

    /**
     * Gets the number of consecutive ticks the player has been off the ground
     * @return Number of off-ground ticks
     */
    public int getOffGroundTicks() {
        return offGroundTicks;
    }

    /**
     * Check if the player is in air for at least the specified number of ticks
     * @param ticks Minimum number of ticks in air
     * @return True if player has been in air for at least the specified ticks
     */
    public boolean isInAir(int ticks) {
        return offGroundTicks >= ticks;
    }

    /**
     * Check if the player has been on ground for at least the specified number of ticks
     * @param ticks Minimum number of ticks on ground
     * @return True if player has been on ground for at least the specified ticks
     */
    public boolean isOnGround(int ticks) {
        return onGroundTicks >= ticks;
    }

    public void setPosition(Vec3d position) {
        this.position = position;
    }

    public void setRotations(Vec2d rotations) {
        this.rotations = rotations;
    }

    public void setOnGround(boolean onGround) {
        this.onGround = onGround;
    }

    public void setOnGroundTicks(int onGroundTicks) {
        this.onGroundTicks = onGroundTicks;
    }

    public void setOffGroundTicks(int offGroundTicks) {
        this.offGroundTicks = offGroundTicks;
    }

    public boolean isOmniSprinting() {
        return omniSprinting;
    }

    public void setOmniSprinting(boolean omniSprinting) {
        this.omniSprinting = omniSprinting;
    }

    /**
     * Reset the position and state tracking
     */
    public void reset() {
        this.position = new Vec3d(0, 0, 0);
        this.rotations = new Vec2d(0, 0);
        this.onGround = false;
        this.onGroundTicks = 0;
        this.offGroundTicks = 0;
    }

    public void setPacketSneaking(final boolean packetSneaking) {
        this.packetSneaking = packetSneaking;
        if (packetSneaking) {
            PacketUtil.sendPacket(new ClientCommandC2SPacket(mc.player, PRESS_SHIFT_KEY));
        }
        else
        {
            PacketUtil.sendPacket(new ClientCommandC2SPacket(mc.player, RELEASE_SHIFT_KEY));
        }
    }

    @Subscribe
    public void onPacketSneak(PacketSneakEvent event) {
        if(packetSneaking) {
            event.cancel();
        }
    }
}