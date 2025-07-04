package dev.px.leapfrog.Module.Impl.Utility;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Event.World.WorldLoadChunkEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Util.File.Impl.StashConfig;
import dev.px.leapfrog.Util.Render.ChatUtil;
import dev.px.leapfrog.Util.Render.NotificationUtil;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.WorldChunk;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Module.ModuleInterface(name = "Stash Finder", type = Type.Utility, description = "Logs stashes while AFK")
public class StashFinder extends Module {

    private final BooleanSetting chests = new BooleanSetting("Chests", this, true);
    private final BooleanSetting enderChests = new BooleanSetting("Ender Chests", this, true);
    private final BooleanSetting shulkers = new BooleanSetting("Shulker Boxes", this, true);
    private final BooleanSetting dispensers = new BooleanSetting("Dispensers", this, false);
    private final BooleanSetting hoppers = new BooleanSetting("Hoppers", this, false);

    private final NumberSetting minContainers = new NumberSetting("Min Containers", this, 5, 1, 50, 0);
    private final NumberSetting clusterDistance = new NumberSetting("Cluster Distance", this, 8, 3, 20, 0);
    private final NumberSetting maxChunkDistance = new NumberSetting("Max Chunk Distance", this, 8, 1, 32, 0);

    private final BooleanSetting logToChat = new BooleanSetting("Log to Chat", this, true);
    private final BooleanSetting logToFile = new BooleanSetting("Log to File", this, false);
    private final BooleanSetting persistStashes = new BooleanSetting("Persist Stashes", this, true);
    private final BooleanSetting showCoordinates = new BooleanSetting("Show Coordinates", this, false);
    private final BooleanSetting showNotifications = new BooleanSetting("Show Notifications", this, true);
    private final BooleanSetting notifyOnImportantStash = new BooleanSetting("Notify Important Stash", this, true);
    private final NumberSetting importantStashThreshold = new NumberSetting("Important Threshold", this, 20, 10, 60, 0);

    private final Set<BlockPos> loggedStashes = new HashSet<>();
    private final Set<ChunkPos> processedChunks = new HashSet<>();

    public StashFinder() {}

    @Subscribe
    public void onChunkLoaded(WorldLoadChunkEvent event) {
        if (mc.player == null || mc.world == null) return;

        WorldChunk chunk = event.getChunk();
        ChunkPos chunkPos = chunk.getPos();

        /**
         * Check if we're within the configured distance from the player
         */
        if (!isWithinPlayerRange(chunkPos)) {
            return;
        }

        /**
         * Avoid processing the same chunk multiple times
         */
        if (processedChunks.contains(chunkPos)) {
            return;
        }

        processedChunks.add(chunkPos);
        scanChunkForStashes(chunk);
    }

    /**
     * Checks if the chunk is within the configured distance from the player
     */
    private boolean isWithinPlayerRange(ChunkPos chunkPos) {
        if (mc.player == null) return false;

        ChunkPos playerChunk = new ChunkPos(mc.player.getBlockPos());
        int maxDistance = maxChunkDistance.getValue().intValue();

        return Math.abs(chunkPos.x - playerChunk.x) <= maxDistance &&
                Math.abs(chunkPos.z - playerChunk.z) <= maxDistance;
    }

    /**
     * Scans a loaded chunk for container stashes
     */
    private void scanChunkForStashes(WorldChunk chunk) {
        Map<BlockPos, StashInfo> containerClusters = new HashMap<>();
        ChunkPos chunkPos = chunk.getPos();

        /**
         * Iterate through all blocks in the chunk
         */
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                for (int y = chunk.getBottomY(); y < chunk.getTopY(); y++) {
                    BlockPos pos = new BlockPos(chunkPos.getStartX() + x, y, chunkPos.getStartZ() + z);
                    Block block = chunk.getBlockState(pos).getBlock();

                    if (isTargetContainer(block)) {
                        BlockPos clusterCenter = findNearestClusterCenter(pos, containerClusters.keySet());
                        if (clusterCenter == null) {
                            containerClusters.put(pos, new StashInfo(1, getContainerType(block)));
                        } else {
                            StashInfo info = containerClusters.get(clusterCenter);
                            info.incrementCount();
                            info.addContainerType(getContainerType(block));
                        }
                    }
                }
            }
        }

        checkForNewStashes(containerClusters);
    }

    /**
     * Finds the nearest cluster center within the configured distance
     */
    private BlockPos findNearestClusterCenter(BlockPos pos, Set<BlockPos> clusterCenters) {
        double maxDistance = clusterDistance.getValue().doubleValue();
        for (BlockPos center : clusterCenters) {
            if (center.isWithinDistance(pos, maxDistance)) {
                return center;
            }
        }
        return null;
    }

    /**
     * Checks for new stashes and logs them
     */
    private void checkForNewStashes(Map<BlockPos, StashInfo> containerClusters) {
        int minCount = minContainers.getValue().intValue();

        for (Map.Entry<BlockPos, StashInfo> entry : containerClusters.entrySet()) {
            BlockPos pos = entry.getKey();
            StashInfo info = entry.getValue();

            if (info.getCount() >= minCount && !loggedStashes.contains(pos)) {
                logStash(pos, info);
                loggedStashes.add(pos);
            }
        }
    }

    /**
     * Logs a discovered stash using both ChatUtil and NotificationUtil
     */
    private void logStash(BlockPos pos, StashInfo info) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        boolean isImportantStash = info.getCount() >= importantStashThreshold.getValue().intValue();

        if (logToChat.getValue()) {
            logStashToChat(pos, info, isImportantStash);
        }

        if (showNotifications.getValue()) {
            logStashToNotification(pos, info, isImportantStash);
        }

        if (logToFile.getValue()) {
            String fileMessage = String.format("[%s] Stash found at %d, %d, %d (%d containers) [%s]",
                    timestamp, pos.getX(), pos.getY(), pos.getZ(), info.getCount(),
                    String.join(", ", info.getContainerTypes()));
            writeToFile(fileMessage);
        }

        // Save to encrypted config if persistence is enabled
        if (persistStashes.getValue()) {
            saveStashToConfig(pos, info);
        }
    }

    /**
     * Logs stash discovery to chat
     */
    private void logStashToChat(BlockPos pos, StashInfo info, boolean isImportant) {
        ChatUtil.MessageBuilder message = ChatUtil.message()
                .prefix("StashFinder");

        if (isImportant) {
            message.text("IMPORTANT STASH DISCOVERED! ", Formatting.GOLD, Formatting.BOLD);
        } else {
            message.text("Stash discovered! ", Formatting.GREEN);
        }

        message.text("(" + info.getCount() + " containers)", Formatting.YELLOW);

        if (!info.getContainerTypes().isEmpty()) {
            message.text(" [", Formatting.GRAY)
                    .text(String.join(", ", info.getContainerTypes()), Formatting.WHITE)
                    .text("]", Formatting.GRAY);
        }

        message.send();
    }

    /**
     * Logs stash discovery to desktop notification
     */
    private void logStashToNotification(BlockPos pos, StashInfo info, boolean isImportant) {
        String locationText = showCoordinates.getValue() ?
                String.format(" at %d, %d, %d", pos.getX(), pos.getY(), pos.getZ()) : "";

        String containerText = !info.getContainerTypes().isEmpty() ?
                String.format(" [%s]", String.join(", ", info.getContainerTypes())) : "";

        String message = String.format("Stash discovered! (%d containers)%s%s",
                info.getCount(), locationText, containerText);

        if (isImportant && notifyOnImportantStash.getValue()) {
            NotificationUtil.warn()
                    .title("StashFinder - Important!")
                    .text("IMPORTANT STASH: " + info.getCount() + " containers" + locationText)
                    .focusGameOnClick()
                    .displayTime(10000)
                    .send();
        } else {
            NotificationUtil.success()
                    .title("StashFinder")
                    .text(message)
                    .focusGameOnClick()
                    .displayTime(7000)
                    .send();
        }
    }

    /**
     * Writes stash information to file with proper directory creation
     */
    private void writeToFile(String message) {
        try {
            Path logDir = Paths.get(Leapfrog.NAME, "logs");
            Files.createDirectories(logDir);

            Path logFile = logDir.resolve("stashes.txt");

            try (FileWriter writer = new FileWriter(logFile.toFile(), true)) {
                writer.write(message + "\n");
            }
        } catch (IOException e) {
            ChatUtil.error("Failed to write stash log: " + e.getMessage());
        }
    }

    /**
     * Gets the display name for a container type
     */
    private String getContainerType(Block block) {
        if (block == Blocks.CHEST) return "Chest";
        if (block == Blocks.TRAPPED_CHEST) return "Trapped Chest";
        if (block == Blocks.ENDER_CHEST) return "Ender Chest";
        if (block == Blocks.DISPENSER) return "Dispenser";
        if (block == Blocks.DROPPER) return "Dropper";
        if (block == Blocks.HOPPER) return "Hopper";
        if (isShulkerBox(block)) return "Shulker Box";
        return "Container";
    }

    /**
     * Checks if a block is a container we're looking for
     */
    private boolean isTargetContainer(Block block) {
        if (chests.getValue() && (block == Blocks.CHEST || block == Blocks.TRAPPED_CHEST)) {
            return true;
        }
        if (enderChests.getValue() && block == Blocks.ENDER_CHEST) {
            return true;
        }
        if (shulkers.getValue() && isShulkerBox(block)) {
            return true;
        }
        if (dispensers.getValue() && (block == Blocks.DISPENSER || block == Blocks.DROPPER)) {
            return true;
        }
        if (hoppers.getValue() && block == Blocks.HOPPER) {
            return true;
        }
        return false;
    }

    /**
     * Checks if block is any type of shulker box
     */
    private boolean isShulkerBox(Block block) {
        return block == Blocks.SHULKER_BOX ||
                block == Blocks.WHITE_SHULKER_BOX ||
                block == Blocks.ORANGE_SHULKER_BOX ||
                block == Blocks.MAGENTA_SHULKER_BOX ||
                block == Blocks.LIGHT_BLUE_SHULKER_BOX ||
                block == Blocks.YELLOW_SHULKER_BOX ||
                block == Blocks.LIME_SHULKER_BOX ||
                block == Blocks.PINK_SHULKER_BOX ||
                block == Blocks.GRAY_SHULKER_BOX ||
                block == Blocks.LIGHT_GRAY_SHULKER_BOX ||
                block == Blocks.CYAN_SHULKER_BOX ||
                block == Blocks.PURPLE_SHULKER_BOX ||
                block == Blocks.BLUE_SHULKER_BOX ||
                block == Blocks.BROWN_SHULKER_BOX ||
                block == Blocks.GREEN_SHULKER_BOX ||
                block == Blocks.RED_SHULKER_BOX ||
                block == Blocks.BLACK_SHULKER_BOX;
    }

    @Override
    public void onEnable() {
        loggedStashes.clear();
        processedChunks.clear();

        if (showNotifications.getValue()) {
            String persistenceStatus = isPersistenceEnabled() ? " (with persistence)" : "";
            NotificationUtil.info()
                    .title("StashFinder")
                    .text("Stash scanning enabled - monitoring chunk loads" + persistenceStatus)
                    .displayTime(3000)
                    .send();
        }

        String persistenceInfo = isPersistenceEnabled() ? 
            String.format(" [%d stashes saved]", getSavedStashCount()) : " [persistence disabled]";
        ChatUtil.info("StashFinder enabled - Monitoring chunk loads for stashes..." + persistenceInfo);
    }

    @Override
    public void onDisable() {
        loggedStashes.clear();
        processedChunks.clear();

        if (showNotifications.getValue()) {
            NotificationUtil.info()
                    .title("StashFinder")
                    .text("Stash scanning disabled")
                    .displayTime(3000)
                    .send();
        }

        ChatUtil.info("StashFinder disabled");
    }

    /**
     * Called by the notification system to clean up expired listeners
     */
    @Subscribe
    public void onNotificationTick(PlayerTickEvent event) {
        NotificationUtil.tick();
    }

    // ===== STASH PERSISTENCE AND MANAGEMENT METHODS =====

    /**
     * Saves a discovered stash to the encrypted config
     */
    private void saveStashToConfig(BlockPos pos, StashInfo info) {
        try {
            StashConfig stashConfig = Leapfrog.CONFIG.getConfig(StashConfig.class);
            if (stashConfig != null) {
                stashConfig.writeStash(pos, info.getCount(), info.getContainerTypes(), System.currentTimeMillis());
            }
        } catch (Exception e) {
            ChatUtil.error("Failed to save stash to config: " + e.getMessage());
        }
    }

    /**
     * Gets all saved stashes from the encrypted config
     */
    public List<StashConfig.StashData> getSavedStashes() {
        try {
            StashConfig stashConfig = Leapfrog.CONFIG.getConfig(StashConfig.class);
            if (stashConfig != null) {
                return stashConfig.getStashes();
            }
        } catch (Exception e) {
            ChatUtil.error("Failed to load stashes from config: " + e.getMessage());
        }
        return new ArrayList<>();
    }

    /**
     * Gets stashes near the player within a specified distance
     */
    public List<StashConfig.StashData> getNearbyStashes(double maxDistance) {
        if (mc.player == null) return new ArrayList<>();
        
        try {
            StashConfig stashConfig = Leapfrog.CONFIG.getConfig(StashConfig.class);
            if (stashConfig != null) {
                return stashConfig.getStashesNear(mc.player.getBlockPos(), maxDistance);
            }
        } catch (Exception e) {
            ChatUtil.error("Failed to search nearby stashes: " + e.getMessage());
        }
        return new ArrayList<>();
    }

    /**
     * Gets important stashes (above threshold)
     */
    public List<StashConfig.StashData> getImportantStashes() {
        try {
            StashConfig stashConfig = Leapfrog.CONFIG.getConfig(StashConfig.class);
            if (stashConfig != null) {
                return stashConfig.getImportantStashes(importantStashThreshold.getValue().intValue());
            }
        } catch (Exception e) {
            ChatUtil.error("Failed to load important stashes: " + e.getMessage());
        }
        return new ArrayList<>();
    }

    /**
     * Clears all saved stashes
     */
    public void clearSavedStashes() {
        try {
            StashConfig stashConfig = Leapfrog.CONFIG.getConfig(StashConfig.class);
            if (stashConfig != null) {
                stashConfig.clearStashes();
                ChatUtil.info("All saved stashes have been cleared.");
            }
        } catch (Exception e) {
            ChatUtil.error("Failed to clear stashes: " + e.getMessage());
        }
    }

    /**
     * Gets the total count of saved stashes
     */
    public int getSavedStashCount() {
        try {
            StashConfig stashConfig = Leapfrog.CONFIG.getConfig(StashConfig.class);
            if (stashConfig != null) {
                return stashConfig.getStashCount();
            }
        } catch (Exception e) {
            ChatUtil.error("Failed to get stash count: " + e.getMessage());
        }
        return 0;
    }

    /**
     * Checks if stash persistence is enabled and working
     */
    public boolean isPersistenceEnabled() {
        return persistStashes.getValue() && Leapfrog.CONFIG.getConfig(StashConfig.class) != null;
    }

    /**
     * Helper class to store stash information
     */
    private static class StashInfo {
        private int count;
        private final Set<String> containerTypes;

        public StashInfo(int initialCount, String initialType) {
            this.count = initialCount;
            this.containerTypes = new HashSet<>();
            this.containerTypes.add(initialType);
        }

        public void incrementCount() {
            this.count++;
        }

        public void addContainerType(String type) {
            this.containerTypes.add(type);
        }

        public int getCount() {
            return count;
        }

        public Set<String> getContainerTypes() {
            return containerTypes;
        }
    }
}