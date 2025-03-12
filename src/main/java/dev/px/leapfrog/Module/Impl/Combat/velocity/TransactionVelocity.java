package dev.px.leapfrog.Module.Impl.Combat.velocity;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Network.Packet.PacketReceiveEvent;
import dev.px.leapfrog.Event.Network.Packet.PacketSendEvent;
import dev.px.leapfrog.Module.Impl.Combat.Velocity;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Setting.Mode;
import net.minecraft.network.packet.c2s.common.CustomPayloadC2SPacket;
import net.minecraft.network.packet.c2s.common.KeepAliveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicBoolean;

public class TransactionVelocity extends Mode<Velocity> {
    /**
     * Constructs a new Mode with the given name and parent.
     *
     * @param name   The name of the mode.
     * @param parent The parent object or module associated with this mode.
     */
    public TransactionVelocity(String name, Velocity parent) {
        super(name, parent);
    }

    private final NumberSetting cancelTimer = new NumberSetting("CancelTime", this, 500, 0, 2000, 50);
    private final NumberSetting queueLimit = new NumberSetting("QueueLimit", this, 10, 1, 50, 1);

    private final Queue<Long> pendingVelocityTimes = new ConcurrentLinkedQueue<>();
    private final AtomicBoolean velocityReceived = new AtomicBoolean(false);
    private long lastVelocityTime = 0L;

    /**
     * Handles incoming packets to detect velocity packets
     */
    @Subscribe
    public void onPacketReceive(PacketReceiveEvent event) {
        if (mc.player == null) return;

        if (event.getPacket() instanceof EntityVelocityUpdateS2CPacket) {
            EntityVelocityUpdateS2CPacket packet = (EntityVelocityUpdateS2CPacket) event.getPacket();
            if (packet.getEntityId() == mc.player.getId()) {
                velocityReceived.set(true);
                lastVelocityTime = System.currentTimeMillis();
                pendingVelocityTimes.offer(lastVelocityTime);

                while (pendingVelocityTimes.size() > queueLimit.getValue().intValue()) {
                    pendingVelocityTimes.poll();
                }

                event.cancel();
            }
        } else if (event.getPacket() instanceof ExplosionS2CPacket) {
            velocityReceived.set(true);
            lastVelocityTime = System.currentTimeMillis();
            pendingVelocityTimes.offer(lastVelocityTime);

            while (pendingVelocityTimes.size() > queueLimit.getValue().intValue()) {
                pendingVelocityTimes.poll();
            }

            event.cancel();
        }
    }

    /**
     * Handles outgoing packets to implement transaction-like behavior
     */
    @Subscribe
    public void onPacketSend(PacketSendEvent event) {
        if (mc.player == null || !velocityReceived.get() || pendingVelocityTimes.isEmpty()) return;

        long currentTime = System.currentTimeMillis();
        Long oldestPendingVelocity = pendingVelocityTimes.peek();

        if (oldestPendingVelocity != null &&
                currentTime - oldestPendingVelocity < cancelTimer.getValue().longValue()) {

            if (event.getPacket() instanceof KeepAliveC2SPacket ||
                    event.getPacket() instanceof PlayerMoveC2SPacket) {

                event.cancel();
            }
        } else if (oldestPendingVelocity != null) {
            pendingVelocityTimes.poll();

            if (pendingVelocityTimes.isEmpty()) {
                velocityReceived.set(false);
            }
        }
    }

    /**
     * Resets the velocity state when the module is disabled
     */
    @Override
    public void onDisable() {
        pendingVelocityTimes.clear();
        velocityReceived.set(false);
    }
}
