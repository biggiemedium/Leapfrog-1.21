package dev.px.leapfrog.Manager.Game;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Network.DisconnectEvent;
import dev.px.leapfrog.Event.Network.Packet.PacketReceiveEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Network.RubberBandData;
import net.minecraft.network.packet.s2c.common.CommonPingS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.util.math.Vec3d;

import java.util.Arrays;


/**
 * Manages anti-cheat detection by analyzing network packets.
 * Specifically, it detects Grim AntiCheat by monitoring ping packets.
 *
 * @author xgraza
 * @since 1.0
 *
 * Taken from shoreline client, sorry not sorry
 *
 * https://www.youtube.com/watch?v=aE69eCmhRRM&t=68s
 *
 * NCP
 * https://github.com/NoCheatPlus/NoCheatPlus/tree/master/NCPCore/src/main/java/fr/neatmonster/nocheatplus
 */
public class AntiCheatManager implements Global {

    private RubberBandData lastSetback;

    private final int[] transactions = new int[4];
    private int index;
    private boolean isGrim;

    /**
     * Sets up the manager and hooks into the event bus.
     * Fills the transaction array with -1s to start clean.
     *
     * Vid for reference: https://www.youtube.com/watch?v=aE69eCmhRRM&t=68s
     */
    public AntiCheatManager() {
        Leapfrog.EVENT_BUS.register(this);
        Arrays.fill(transactions, -1);
    }

    /**
     * Catches incoming packets and does the dirty work.
     * - `CommonPingS2CPacket`: Logs the params to spot Grim’s funky sequence.
     * - `PlayerPositionLookS2CPacket`: Keeps tabs on server-forced rubberbands.
     */
    @Subscribe
    public void onPacket(PacketReceiveEvent event) {
        if(event.getPacket() instanceof CommonPingS2CPacket) {
            if(index > 3) { // revent overflow
                return;
            }

            // Basically servers send an interaction packet in a certain sequence
            transactions[index] = ((CommonPingS2CPacket) event.getPacket()).getParameter();
            ++index;
            if (index == 4) {
                //this is how grims sequence works
                grimCheck();
            }
        }

        if (event.getPacket() instanceof PlayerPositionLookS2CPacket packet) {
            lastSetback = new RubberBandData(new Vec3d(packet.getX(), packet.getY(), packet.getZ()), System.currentTimeMillis(), packet.getTeleportId());
        }

    }

    /**
     * Resets stored transactions and detection flags upon player disconnect.
     * Prevents false positives when joining a new server.
     *
     * @param event The disconnect event triggered when leaving a server.
     */
    @Subscribe
    public void onDisconnect(DisconnectEvent event) {
        Arrays.fill(transactions, -1);
        this.index = 0;
        this.isGrim = false;
    }

    /**
     * Checks if the transaction sequence matches Grim’s signature (-0, -1, -2, -3).
     * If it does, we’ve got GrimAC on the server.
     */
    private void grimCheck() {
        for (int i = 0; i < 4; ++i) {
            if (transactions[i] != -i) {
                break;
            }
        }
        isGrim = true;
        LOGGER.info("Server is running GrimAC.");
    }

    public boolean isGrim() {
        return isGrim;
    }

    /**
     * Checks whether a specified time threshold has passed since the last setback.
     * Grim gets angry at us when we try to send packets while its trying to set us back
     *
     * @param timeMS The time threshold in milliseconds.
     * @return True if the last setback occurred before the given threshold, otherwise false.
     */
    public boolean hasPassed(final long timeMS) {
        return lastSetback != null && lastSetback.timeSince() >= timeMS;
    }
}
