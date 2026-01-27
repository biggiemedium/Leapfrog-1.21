package dev.px.leapfrog.Manager.Game;

import com.google.common.collect.Lists;
import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Game.TickCounterEvent;
import dev.px.leapfrog.Event.Network.DisconnectEvent;
import dev.px.leapfrog.Event.Network.Packet.PacketReceiveEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.ADT.CircularDequeue;
import dev.px.leapfrog.Util.Global;
import net.minecraft.network.packet.s2c.play.WorldTimeUpdateS2CPacket;

import java.util.*;

/**
 * Manages TPS (Ticks Per Second) tracking and client tick synchronization with priority-based adjustments.
 */
public class TPSManager implements Global {
    private final CircularDequeue<Float> ticks = new CircularDequeue<>(20);
    // The TPS tick handler.
    //
    private long time;
    //
    private float clientTick = 1.0f;

    /**
     *
     */
    public TPSManager() {
        Leapfrog.EVENT_BUS.register(this);
    }

    @Subscribe
    public void onDisconnect(DisconnectEvent event) {
        ticks.clear();
    }

    /**
     * @param event
     * @see WorldTimeUpdateS2CPacket
     */
    @Subscribe
    public void onPacketInbound(PacketReceiveEvent event) {
        if (mc.player == null || mc.world == null) {
            return;
        }
        // ticks/actual
        if (event.getPacket() instanceof WorldTimeUpdateS2CPacket) {
            float last = 20000.0f / (System.currentTimeMillis() - time);
            ticks.addFirst(last);
            time = System.currentTimeMillis();
        }
    }

    /**
     * @param ticks
     */
    public void setClientTick(float ticks) {
        clientTick = ticks;
    }

    /**
     * @param event
     */
    @Subscribe
    public void onTickCounter(TickCounterEvent event) {
        if (clientTick != 1.0f) {
            event.cancel();
            event.setTicks(clientTick);
        }
    }

    /**
     * @return
     */
    public Queue<Float> getTicks() {
        return ticks;
    }

    // So many fucking issues with the EvictingQueue fuck stackoverflow
    // Im just gonna try catch everything atp

    /**
     * @return
     */
    public float getTpsAverage() {
        float avg = 0.0f;
        try {
            // fix ConcurrentModificationException
            ArrayList<Float> ticksCopy = Lists.newArrayList(ticks);
            if (!ticksCopy.isEmpty()) {
                for (float t : ticksCopy) {
                    avg += t;
                }
                avg /= Math.max(ticksCopy.size(), 1.0f);
            }
        } catch (NullPointerException e) {

        }
        return Math.min(100.0f, avg); // Server may compensate
    }

    /**
     * @return
     */
    public float getTpsCurrent() {
        try {
            if (!ticks.isEmpty()) {
                return Math.min(100.0f, ticks.peekLast());
            }
        } catch (NoSuchElementException ignored) {

        }
        return 20.0f;
    }

    /**
     * @return
     */
    public float getTpsMin() {
        float min = 20.0f;
        try {
            for (float t : ticks) {
                if (t < min) {
                    min = t;
                }
            }
        } catch (NullPointerException e) {

        }
        return min;
    }

    public boolean isTicksFilled() {
        return ticks.size() >= 20;
    }

    /**
     * @param tps
     * @return
     */
    public float getTickSync(TickSync tps) {
        return switch (tps) {
            case AVERAGE -> getTpsAverage();
            case CURRENT -> getTpsCurrent();
            case MINIMAL -> getTpsMin();
            case NONE -> 20.0f;
        };
    }

    public enum TickSync {
        CURRENT,
        AVERAGE,
        MINIMAL,
        NONE
    }
}