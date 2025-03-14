package dev.px.leapfrog.Module.Impl.Combat.velocity;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Network.Packet.PacketReceiveEvent;
import dev.px.leapfrog.Event.Network.Packet.PacketSendEvent;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Module.Impl.Combat.Velocity;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Impl.SubMode;
import dev.px.leapfrog.Setting.Mode;
import dev.px.leapfrog.mixin.Accessor.IMixinEntityVelocityUpdateS2CPacket;
import dev.px.leapfrog.mixin.Accessor.IMixinExplosionS2CPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.s2c.common.CommonPingS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

/**
 * Grim anticheat velocity bypass
 * Based on techniques used in modern clients to bypass Grim's velocity checks
 */
public class GrimVelocity extends Mode<Velocity> {
    /**
     * Constructs a new GrimVelocity mode
     *
     * @param name   The name of the mode
     * @param parent The parent velocity module
     */
    public GrimVelocity(String name, Velocity parent) {
        super(name, parent);
    }

    private final ModeSetting mode = new ModeSetting("Mode", this)
            .add(new SubMode("New"))
            .add(new SubMode("Old"))
            .setDefault("New");
    private final BooleanSetting explosions = new BooleanSetting("Explosions", this, true);
    private final BooleanSetting pauseOnFlag = new BooleanSetting("PauseOnFlag", this, true);

    private boolean flag = false;
    private int grimTicks = 0;
    private int flagCooldown = 0;

    /**
     * Handles incoming packets to cancel or modify velocity
     */
    @Subscribe
    public void onPacketReceive(PacketReceiveEvent event) {
        if (mc.player == null) return;

        // Flag detection (teleport packets)
        if (event.getPacket() instanceof PlayerPositionLookS2CPacket) {
            if (pauseOnFlag.getValue()) {
                flagCooldown = 5;
            }
            return;
        }

        // Process ping packets for old Grim mode
        if (mode.getValue().equals("Old") && event.getPacket() instanceof CommonPingS2CPacket && grimTicks > 0) {
            event.cancel();
            grimTicks--;
            return;
        }

        // Process velocity packets
        if (event.getPacket() instanceof EntityVelocityUpdateS2CPacket packet) {
            if (packet.getEntityId() == mc.player.getId()) {
                if (flagCooldown > 0) return;

                if (mode.getValue().equals("Old")) {
                    event.cancel();
                    grimTicks = 6; // Set the tick counter
                } else { // New mode
                    event.cancel();
                    flag = true; // Set flag for later processing
                }
            }
        }

        // Process explosion packets
        if (explosions.getValue() && event.getPacket() instanceof ExplosionS2CPacket explosion) {
            if (flagCooldown > 0) return;

            if (mode.getValue().equals("Old")) {
                // Cancel explosion velocity
                IMixinExplosionS2CPacket accessor = (IMixinExplosionS2CPacket) explosion;
                accessor.setPlayerVelocityX(0);
                accessor.setPlayerVelocityY(0);
                accessor.setPlayerVelocityZ(0);
            } else { // New mode
                // Cancel explosion velocity
                IMixinExplosionS2CPacket accessor = (IMixinExplosionS2CPacket) explosion;
                accessor.setPlayerVelocityX(0);
                accessor.setPlayerVelocityY(0);
                accessor.setPlayerVelocityZ(0);
                flag = true; // Set flag for later processing
            }
        }
    }

    /**
     * Handles tick updates to process velocity bypass logic
     */
    @Subscribe
    public void onTick(PlayerTickEvent event) {
        if (mc.player == null) return;

        // Handle flag cooldown
        if (flagCooldown > 0) {
            flagCooldown--;
        }

        // Handle grimTicks for old mode
        if (grimTicks > 0) {
            grimTicks--;
        }

        // Process flag for new Grim mode
        if (mode.getValue().getName().equalsIgnoreCase("New") && flag) {
            if (flagCooldown <= 0) {
                // Send special packets to bypass Grim checks
                float lastYaw = mc.player.getYaw();
                float lastPitch = mc.player.getPitch();

                // Send a full movement packet
                mc.getNetworkHandler().sendPacket(new PlayerMoveC2SPacket.Full(
                        mc.player.getX(),
                        mc.player.getY(),
                        mc.player.getZ(),
                        lastYaw,
                        lastPitch,
                        mc.player.isOnGround()
                ));

                // Send block action packet to confuse anticheat
                mc.getNetworkHandler().sendPacket(new PlayerActionC2SPacket(
                        PlayerActionC2SPacket.Action.STOP_DESTROY_BLOCK,
                        BlockPos.ofFloored(mc.player.getPos()),
                        Direction.DOWN
                ));
            }
            flag = false;
        }
    }

    /**
     * Resets state when the mode is enabled
     */
    @Override
    public void onEnable() {
        grimTicks = 0;
        flag = false;
        flagCooldown = 0;
    }

    /**
     * Resets state when the mode is disabled
     */
    @Override
    public void onDisable() {
        grimTicks = 0;
        flag = false;
        flagCooldown = 0;
    }
}