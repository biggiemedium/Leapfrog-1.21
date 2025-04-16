package dev.px.leapfrog.Module.Impl.Combat.velocity;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Event;
import dev.px.leapfrog.Event.Network.Packet.PacketReceiveEvent;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Impl.Combat.Velocity;
import dev.px.leapfrog.Setting.Mode;
import dev.px.leapfrog.Util.Network.PacketUtil;
import dev.px.leapfrog.mixin.Accessor.IMixinClientWorld;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Direction;

import java.util.concurrent.ThreadLocalRandom;

/**
 * GrimVelocity mode that prevents knockback on Grim anticheat
 */
public class GrimVelocity extends Mode<Velocity> {

    /**
     * Flag to track if velocity cancellation is active
     */
    private boolean cancelVelocity;

    /**
     * Constructs a new GrimVelocity mode
     *
     * @param name   The name of the mode
     * @param parent The parent velocity module
     */
    public GrimVelocity(String name, Velocity parent) {
        super(name, parent);
    }

    /**
     * Handles incoming packets to cancel velocity and explosion effects
     * <p>
     * This method intercepts and cancels velocity packets before the client processes them,
     * preventing knockback application while maintaining explosion sound effects.
     * <p>
     * GrimAC attempts to verify velocity application in ExplosionHandler through a transaction
     * system that expects specific movement after these packets.
     *
     * @param event The packet receive event
     * @see <a href="https://github.com/GrimAnticheat/Grim/blob/2.0/src/main/java/ac/grim/grimac/checks/impl/velocity/ExplosionHandler.java#L131-L154">ExplosionHandler.addPlayerExplosion</a>
     */
    @Subscribe
    public void onPacket(PacketReceiveEvent event) {
        if(isNullCheck()) return;

        if (event.getPacket() instanceof EntityVelocityUpdateS2CPacket packet) {
            if (packet.getEntityId() != mc.player.getId()) {
                return;
            }

            // Only cancel when anticheat has passed safety threshold
            if(Leapfrog.ANTICHEAT.hasPassed(100)) {
                event.cancel();
                cancelVelocity = true;
            }
        } else if(event.getPacket() instanceof ExplosionS2CPacket packet) {
            // Only cancel when anticheat has passed safety threshold
            if(Leapfrog.ANTICHEAT.hasPassed(100)) {
                event.cancel();
                cancelVelocity = true;

                // Play explosion sound to make it look like explosion still happened
                mc.execute(() -> {
                    ((IMixinClientWorld) mc.world).playSoundHook(
                            packet.getX(), packet.getY(), packet.getZ(),
                            SoundEvents.ENTITY_GENERIC_EXPLODE.value(),
                            SoundCategory.BLOCKS,
                            4.0f,
                            (1.0f + (ThreadLocalRandom.current().nextFloat() - ThreadLocalRandom.current().nextFloat()) * 0.2f) * 0.7f,
                            false,
                            ThreadLocalRandom.current().nextLong()
                    );
                });
            }
        }
    }



    /**
     * Handles player tick events to send spoofed packets that bypass velocity checks
     * <p>
     * This is the key method that exploits GrimAC's transaction system by:
     * 1. Sending a player movement packet with unchanged position since no velocity was applied
     * 2. Immediately sending a STOP_DESTROY_BLOCK action packet
     * <p>
     * The STOP_DESTROY_BLOCK action disrupts GrimAC's velocity tracking by triggering
     * transaction ID updates that interfere with velocity verification in ExplosionHandler.
     * This fools GrimAC into thinking velocity was properly applied.
     *
     * @param event The player tick event
     * @see <a href="https://github.com/GrimAnticheat/Grim/blob/2.0/src/main/java/ac/grim/grimac/events/packets/PacketPlayerDigging.java#L111-L123">PacketPlayerDigging.handleDiggingAction</a>
     * @see <a href="https://github.com/GrimAnticheat/Grim/blob/2.0/src/main/java/ac/grim/grimac/checks/impl/velocity/ExplosionHandler.java#L234-L254">ExplosionHandler.handleTransactionPacket</a>
     */
    @Subscribe
    public void onTick(PlayerTickEvent event) {
        if(isNullCheck()) return;

        if(event.getStage() == Event.Stage.Pre && cancelVelocity) {
            // Send packets to fix rotation after velocity
            float yaw = Leapfrog.ROTATION.getServerYaw();
            float pitch = Leapfrog.ROTATION.getServerPitch();

            PacketUtil.sendPacket(new PlayerMoveC2SPacket.Full(
                    mc.player.getX(),
                    mc.player.getY(),
                    mc.player.getZ(),
                    yaw, pitch,
                    mc.player.isOnGround()
            ));

            PacketUtil.sendPacket(new PlayerActionC2SPacket(
                    PlayerActionC2SPacket.Action.STOP_DESTROY_BLOCK,
                    mc.player.isCrawling() ? mc.player.getBlockPos() : mc.player.getBlockPos().up(),
                    Direction.DOWN
            ));

            cancelVelocity = false;
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();

        // Send cleanup packets when disabling
        if (cancelVelocity && mc.player != null) {
            float yaw = Leapfrog.ROTATION.getServerYaw();
            float pitch = Leapfrog.ROTATION.getServerPitch();

            PacketUtil.sendPacket(new PlayerMoveC2SPacket.Full(
                    mc.player.getX(),
                    mc.player.getY(),
                    mc.player.getZ(),
                    yaw, pitch,
                    mc.player.isOnGround()
            ));

            if (!mc.player.isCrawling()) {
                PacketUtil.sendPacket(new PlayerActionC2SPacket(
                        PlayerActionC2SPacket.Action.ABORT_DESTROY_BLOCK,
                        mc.player.getBlockPos().up(),
                        Direction.DOWN
                ));
            }

            PacketUtil.sendPacket(new PlayerActionC2SPacket(
                    PlayerActionC2SPacket.Action.STOP_DESTROY_BLOCK,
                    mc.player.isCrawling() ? mc.player.getBlockPos() : mc.player.getBlockPos().up(),
                    Direction.DOWN
            ));

            cancelVelocity = false;
        }
    }

    @Override
    public void onEnable() {
        super.onEnable();
        cancelVelocity = false;
    }
}