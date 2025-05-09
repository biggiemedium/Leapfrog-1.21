package dev.px.leapfrog.Module.Impl.Visual;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Network.Packet.PacketReceiveEvent;
import dev.px.leapfrog.Event.Network.Packet.PacketSendEvent;
import dev.px.leapfrog.Event.Player.Movement.PlayerMotionEvent;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Event.Render.Render2DEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.*;
import dev.px.leapfrog.Util.Release.Development;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.awt.*;
import java.text.DecimalFormat;
import java.util.ArrayDeque;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

@Development
@Module.ModuleInterface(name = "Debug Info", type = Type.Visual, description = "Developer Debug Info")
public class DebugInfo extends Module {

    private final Queue<String> packetReceiveQueue = new ArrayDeque<>();
    private final Queue<String> packetSendQueue = new ArrayDeque<>();
    private final Queue<String> motionQueue = new ArrayDeque<>();

    private final DecimalFormat df = new DecimalFormat("0.00");
    private final DecimalFormat df1 = new DecimalFormat("0.0");
    private long lastPacketSent = 0;
    private long lastPacketReceived = 0;
    private int packetsSentLastSecond = 0;
    private int packetsReceivedLastSecond = 0;
    private int packetSendCounter = 0;
    private int packetReceiveCounter = 0;
    private int updateCounter = 0;

    /**
     * Stores recent tick times for TPS calculation
     */
    private final List<Long> tickTimes = new LinkedList<>();
    private long lastTickTime = 0;
    private float tps = 20.0f;

    /**
     * Player movement tracking
     */
    private Vec3d lastPosition = Vec3d.ZERO;
    private double speed = 0.0;

    /**
     * Memory tracking variables
     */
    private long usedMemory = 0;
    private long totalMemory = 0;

    /**
     * Entity count cache
     */
    private int entityCount = 0;
    private int chunkCount = 0;

    // Settings
    private final ModeSetting displayMode = new ModeSetting("Display", this)
            .add(new SubMode("Basic"))
            .add(new SubMode("Advanced"))
            .add(new SubMode("Network"))
            .add(new SubMode("Performance"))
            .setDefault("Basic");

    private final BooleanSetting showPlayer = new BooleanSetting("Player Info", this, true);
    private final BooleanSetting showNetwork = new BooleanSetting("Network", this, true);
    private final BooleanSetting showPerformance = new BooleanSetting("Performance", this, true);
    private final BooleanSetting coloredText = new BooleanSetting("Colored Text", this, true);

    private final NumberSetting fontSize = new NumberSetting("Font Size", this, 16, 12, 24, 0);
    private final NumberSetting maxLines = new NumberSetting("Max Lines", this, 8, 3, 15, 0);
    private final NumberSetting updateRate = new NumberSetting("Update Rate", this, 5, 1, 20, 0);

    private final BooleanSetting motionGraph = new BooleanSetting("Motion Graph", this, true);

    public DebugInfo() {
        // Initialize module
    }

    @Subscribe
    public void onPlayerTick(PlayerTickEvent event) {
        if (isNullCheck()) return;

        updateCounter++;

        // Update TPS calculation
        long now = System.currentTimeMillis();
        if (lastTickTime != 0) {
            long elapsed = now - lastTickTime;
            tickTimes.add(elapsed);

            while (tickTimes.size() > 20) {
                tickTimes.remove(0);
            }

            long total = 0;
            for (long time : tickTimes) {
                total += time;
            }

            float averageTickTime = (float)total / tickTimes.size();
            tps = MathHelper.clamp(1000.0f / averageTickTime, 0.0f, 20.0f);
        }
        lastTickTime = now;

        // Calculate speed (blocks per second)
        Vec3d currentPos = new Vec3d(mc.player.getX(), mc.player.getY(), mc.player.getZ());
        if (!lastPosition.equals(Vec3d.ZERO)) {
            double distance = currentPos.distanceTo(lastPosition);
            speed = distance * (20.0 / Math.max(1, updateRate.getValue().intValue())); // Estimated blocks per second
        }
        lastPosition = currentPos;

        // Count entities and chunks every second
        if (updateCounter % 20 == 0) {
            // Count entities manually
            entityCount = 0;
            if (mc.world != null) {
                for (Object ignored : mc.world.getEntities()) {
                    entityCount++;
                }
            }

            // Get chunk count (may vary by Minecraft version)
            chunkCount = (int) mc.worldRenderer.getChunkCount();

            // Update memory stats
            Runtime runtime = Runtime.getRuntime();
            usedMemory = (runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024);
            totalMemory = runtime.totalMemory() / (1024 * 1024);
        }
    }

    @Subscribe
    public void onRenderText(Render2DEvent event) {
        if (isNullCheck()) return;

        // Calculate base positions and styling
        float x = 10;
        float y = 10;
        float lineHeight = fontSize.getValue().floatValue() + 4;
        Color headerColor = new Color(255, 215, 80);
        Color labelColor = coloredText.getValue() ? new Color(130, 230, 255) : Color.WHITE;
        Color valueColor = coloredText.getValue() ? new Color(255, 255, 255) : Color.WHITE;
        Color highlightColor = new Color(100, 255, 100);
        Color warnColor = new Color(255, 100, 100);

        // Update network stats
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastPacketSent >= 1000) {
            packetsSentLastSecond = packetSendCounter;
            packetSendCounter = 0;
            lastPacketSent = currentTime;
        }

        if (currentTime - lastPacketReceived >= 1000) {
            packetsReceivedLastSecond = packetReceiveCounter;
            packetReceiveCounter = 0;
            lastPacketReceived = currentTime;
        }

        // Draw header with module name and current display mode
        String header = "Debug Info [" + displayMode.getValue().getName() + "]";
        Leapfrog.NANOVG.drawText(header, x, y, "bold", fontSize.getValue().floatValue() + 2, headerColor);
        y += lineHeight + 6;

        // Render different sections based on selected display mode
        String mode = displayMode.getValue().getName();

        if (mode.equals("Basic") || mode.equals("Advanced")) {
            if (showPlayer.getValue()) {
                renderPlayerInfo(x, y, lineHeight, labelColor, valueColor, highlightColor);
                y += lineHeight * 4 + 10;
            }

            if (showNetwork.getValue()) {
                renderNetworkBasicInfo(x, y, lineHeight, labelColor, valueColor);
                y += lineHeight * 2 + 5;
            }

            if (showPerformance.getValue()) {
                renderPerformanceInfo(x, y, lineHeight, labelColor, valueColor, warnColor);
                y += lineHeight * 3 + 5;
            }

            // Advanced mode shows additional info
            if (mode.equals("Advanced") && motionGraph.getValue()) {
                renderMotionInfo(x, y, lineHeight, labelColor, valueColor);
            }
        } else if (mode.equals("Network")) {
            renderNetworkDetailedInfo(x, y, lineHeight, labelColor, valueColor, highlightColor, warnColor);
        } else if (mode.equals("Performance")) {
            renderDetailedPerformanceInfo(x, y, lineHeight, labelColor, valueColor, warnColor);
        }
    }

    private void renderPlayerInfo(float x, float y, float lineHeight, Color labelColor, Color valueColor, Color highlightColor) {
        // Position section
        Leapfrog.NANOVG.drawText("Position:", x, y, fontSize.getValue().floatValue(), labelColor);
        y += lineHeight;

        String posInfo = String.format("X: %.1f  Y: %.1f  Z: %.1f",
                mc.player.getX(), mc.player.getY(), mc.player.getZ());
        Leapfrog.NANOVG.drawText(posInfo, x + 10, y, fontSize.getValue().floatValue(), valueColor);
        y += lineHeight;

        // Chunk information
        int chunkX = MathHelper.floor(mc.player.getX()) >> 4;
        int chunkZ = MathHelper.floor(mc.player.getZ()) >> 4;
        String chunkInfo = String.format("Chunk: %d, %d", chunkX, chunkZ);
        Leapfrog.NANOVG.drawText(chunkInfo, x + 10, y, fontSize.getValue().floatValue(), valueColor);
        y += lineHeight;

        // Player motion data
        String motionInfo = String.format("Speed: %.2f b/s | Yaw: %.1f | Pitch: %.1f",
                speed, mc.player.getYaw(), mc.player.getPitch());
        Color speedColor = speed > 5.0 ? highlightColor : valueColor;
        Leapfrog.NANOVG.drawText(motionInfo, x + 10, y, fontSize.getValue().floatValue(), speedColor);
    }

    private void renderNetworkBasicInfo(float x, float y, float lineHeight, Color labelColor, Color valueColor) {
        Leapfrog.NANOVG.drawText("Network:", x, y, fontSize.getValue().floatValue(), labelColor);
        y += lineHeight;

        int ping = 0;
        if (mc.getNetworkHandler() != null && mc.player != null) {
            ping = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid()) != null ?
                    mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid()).getLatency() : 0;
        }

        String packetInfo = String.format("Out: %d/s | In: %d/s | Ping: %dms",
                packetsSentLastSecond, packetsReceivedLastSecond, ping);
        Leapfrog.NANOVG.drawText(packetInfo, x + 10, y, fontSize.getValue().floatValue(), valueColor);
    }

    private void renderNetworkDetailedInfo(float x, float y, float lineHeight, Color labelColor,
                                           Color valueColor, Color highlightColor, Color warnColor) {
        Leapfrog.NANOVG.drawText("Network Details:", x, y, "bold", fontSize.getValue().floatValue(), labelColor);
        y += lineHeight;

        int ping = 0;
        if (mc.getNetworkHandler() != null && mc.player != null) {
            ping = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid()) != null ?
                    mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid()).getLatency() : 0;
        }

        Color pingColor = ping > 100 ? warnColor : (ping < 50 ? highlightColor : valueColor);

        Leapfrog.NANOVG.drawText(String.format("Ping: %dms", ping), x + 10, y, fontSize.getValue().floatValue(), pingColor);
        y += lineHeight;

        Leapfrog.NANOVG.drawText(String.format("Packets: Out %d/s | In %d/s",
                packetsSentLastSecond, packetsReceivedLastSecond), x + 10, y, fontSize.getValue().floatValue(), valueColor);
        y += lineHeight;

        Leapfrog.NANOVG.drawText(String.format("TPS: %.1f", tps), x + 10, y, fontSize.getValue().floatValue(),
                tps < 19.0f ? warnColor : valueColor);
        y += lineHeight * 2;

        // Outgoing packets
        if (!packetSendQueue.isEmpty()) {
            Leapfrog.NANOVG.drawText("Recent Outgoing:", x, y, fontSize.getValue().floatValue(), labelColor);
            y += lineHeight;

            int count = 0;
            for (String packet : packetSendQueue) {
                if (count >= maxLines.getValue().intValue()) break;
                Leapfrog.NANOVG.drawText("→ " + packet, x + 10, y, fontSize.getValue().floatValue() - 2, new Color(180, 255, 180));
                y += lineHeight;
                count++;
            }
            y += lineHeight;
        }

        // Incoming packets
        if (!packetReceiveQueue.isEmpty()) {
            Leapfrog.NANOVG.drawText("Recent Incoming:", x, y, fontSize.getValue().floatValue(), labelColor);
            y += lineHeight;

            int count = 0;
            for (String packet : packetReceiveQueue) {
                if (count >= maxLines.getValue().intValue()) break;
                Leapfrog.NANOVG.drawText("← " + packet, x + 10, y, fontSize.getValue().floatValue() - 2, new Color(255, 180, 180));
                y += lineHeight;
                count++;
            }
        }
    }

    private void renderPerformanceInfo(float x, float y, float lineHeight, Color labelColor, Color valueColor, Color warnColor) {
        Leapfrog.NANOVG.drawText("Performance:", x, y, fontSize.getValue().floatValue(), labelColor);
        y += lineHeight;

        String[] fpsInfo = mc.fpsDebugString.split(" ");
        int fps = fpsInfo.length > 0 && !fpsInfo[0].isEmpty() ? Integer.parseInt(fpsInfo[0]) : 0;
        Color fpsColor = fps < 60 ? warnColor : valueColor;

        Leapfrog.NANOVG.drawText(String.format("FPS: %d | TPS: %.1f", fps, tps), x + 10, y, fontSize.getValue().floatValue(), fpsColor);
        y += lineHeight;

        Color memColor = (usedMemory > totalMemory * 0.8) ? warnColor : valueColor;
        Leapfrog.NANOVG.drawText(String.format("Memory: %dMB / %dMB", usedMemory, totalMemory),
                x + 10, y, fontSize.getValue().floatValue(), memColor);
    }

    private void renderDetailedPerformanceInfo(float x, float y, float lineHeight, Color labelColor, Color valueColor, Color warnColor) {
        Leapfrog.NANOVG.drawText("Performance Details:", x, y, "bold", fontSize.getValue().floatValue(), labelColor);
        y += lineHeight;

        String[] fpsInfo = mc.fpsDebugString.split(" ");
        int fps = fpsInfo.length > 0 && !fpsInfo[0].isEmpty() ? Integer.parseInt(fpsInfo[0]) : 0;
        Color fpsColor = fps < 60 ? warnColor : valueColor;

        Leapfrog.NANOVG.drawText(String.format("FPS: %d", fps), x + 10, y, fontSize.getValue().floatValue(), fpsColor);
        y += lineHeight;

        Leapfrog.NANOVG.drawText(String.format("TPS: %.1f", tps), x + 10, y, fontSize.getValue().floatValue(),
                tps < 19.0f ? warnColor : valueColor);
        y += lineHeight;

        // Memory usage
        Runtime runtime = Runtime.getRuntime();
        long maxMemory = runtime.maxMemory() / (1024 * 1024);

        Color memColor = (usedMemory > totalMemory * 0.8) ? warnColor : valueColor;
        Leapfrog.NANOVG.drawText(String.format("Memory: %dMB / %dMB (Max: %dMB)",
                usedMemory, totalMemory, maxMemory), x + 10, y, fontSize.getValue().floatValue(), memColor);
        y += lineHeight;

        // Entities and chunks (using the cached values from the tick event)
        Leapfrog.NANOVG.drawText(String.format("Entities: %d | Chunks: %d",
                entityCount, chunkCount), x + 10, y, fontSize.getValue().floatValue(), valueColor);
        y += lineHeight;

        // Game version
        String version = mc.getGameVersion();
        Leapfrog.NANOVG.drawText("Version: " + version, x + 10, y, fontSize.getValue().floatValue(), valueColor);
    }

    private void renderMotionInfo(float x, float y, float lineHeight, Color labelColor, Color valueColor) {
        if (motionQueue.isEmpty()) return;

        Leapfrog.NANOVG.drawText("Motion History:", x, y, fontSize.getValue().floatValue(), labelColor);
        y += lineHeight;

        int count = 0;
        for (String motion : motionQueue) {
            if (count >= maxLines.getValue().intValue()) break;
            Leapfrog.NANOVG.drawText(motion, x + 10, y, fontSize.getValue().floatValue() - 2, valueColor);
            y += lineHeight;
            count++;
        }
    }

    @Subscribe
    public void onPacketReceive(PacketReceiveEvent event) {
        packetReceiveCounter++;

        if (updateCounter % updateRate.getValue().intValue() == 0) {
            String packetName = event.getPacket().getClass().getSimpleName();
            addToQueue(packetReceiveQueue, packetName, maxLines.getValue().intValue());
        }
    }

    @Subscribe
    public void onPacketSend(PacketSendEvent event) {
        packetSendCounter++;

        if (updateCounter % updateRate.getValue().intValue() == 0) {
            String packetName = event.getPacket().getClass().getSimpleName();
            addToQueue(packetSendQueue, packetName, maxLines.getValue().intValue());
        }
    }

    /**
     * Track player motion events
     */
    @Subscribe
    public void onMotionSend(PlayerMotionEvent event) {
        updateCounter++;

        if (updateCounter % updateRate.getValue().intValue() == 0) {
            String motionInfo = String.format("Y:%.1f P:%.1f G:%s",
                    event.getYaw(), event.getPitch(), event.isOnGround());

            addToQueue(motionQueue, motionInfo, maxLines.getValue().intValue());
        }
    }

    /**
     * Helper method to add an item to a queue with size limit
     */
    private void addToQueue(Queue<String> queue, String item, int maxSize) {
        queue.add(item);
        while (queue.size() > maxSize) {
            queue.poll();
        }
    }

    @Override
    public void onDisable() {
        packetReceiveQueue.clear();
        packetSendQueue.clear();
        motionQueue.clear();
        tickTimes.clear();
        lastPosition = Vec3d.ZERO;
    }

    @Override
    public String getMetaData() {
        return this.displayMode.getValue().getName();
    }
}
