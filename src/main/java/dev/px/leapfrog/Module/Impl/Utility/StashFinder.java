package dev.px.leapfrog.Module.Impl.Utility;

import com.google.common.eventbus.Subscribe;
import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.px.leapfrog.Event.World.WorldLoadChunkEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Util.File.Impl.StashConfig;
import dev.px.leapfrog.Util.Render.ChatUtil;
import dev.px.leapfrog.Util.Render.NotificationUtil;
import net.minecraft.block.entity.*;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.WorldChunk;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

// TODO: should be immediately logged if found -> Shulkers, ender chest, double chests
@Module.ModuleInterface(name = "Stash Finder", type = Type.Utility, description = "Searches loaded chunks for storage blocks with encrypted storage")
public class StashFinder extends Module {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private final BooleanSetting chests = new BooleanSetting("Chests", this, true);
    private final BooleanSetting barrels = new BooleanSetting("Barrels", this, true);
    private final BooleanSetting enderChests = new BooleanSetting("Ender Chests", this, true);
    private final BooleanSetting shulkers = new BooleanSetting("Shulker Boxes", this, true);
    private final BooleanSetting dispensers = new BooleanSetting("Dispensers/Droppers", this, true);
    private final BooleanSetting hoppers = new BooleanSetting("Hoppers", this, true);
    private final BooleanSetting furnaces = new BooleanSetting("Furnaces", this, true);

    private final NumberSetting minimumStorageCount = new NumberSetting("Min Storage Count", this, 4, 1, 50, 0);
    private final NumberSetting minimumDistance = new NumberSetting("Min Distance from Spawn", this, 0, 0, 10000, 0);
    private final BooleanSetting logRare = new BooleanSetting("Log rare Containers", this, false);

    private final BooleanSetting playSound = new BooleanSetting("Play Sound", this, true);
    private final BooleanSetting logToChat = new BooleanSetting("Log to Chat", this, true);
    private final BooleanSetting logToFile = new BooleanSetting("Log to File", this, true);
    private final BooleanSetting logToEncryptedConfig = new BooleanSetting("Log to Encrypted Config", this, true);
    private final BooleanSetting showNotifications = new BooleanSetting("Show Notifications", this, true);
    private final BooleanSetting showCoordinates = new BooleanSetting("Show Coordinates", this, true);
    private final BooleanSetting notifyOnImportantStash = new BooleanSetting("Notify Important Stash", this, true);
    private final NumberSetting importantStashThreshold = new NumberSetting("Important Threshold", this, 20, 10, 60, 0);

    public List<Chunk> chunks = new ArrayList<>();
    private StashConfig stashConfig;

    public StashFinder() {}

    @Override
    public void onEnable() {
        stashConfig = Leapfrog.CONFIG.getConfig(StashConfig.class);
        if (stashConfig == null) {
            ChatUtil.error("Failed to load encrypted stash config!");
            return;
        }

        load();

        if (showNotifications.getValue()) {
            NotificationUtil.info()
                    .title("StashFinder")
                    .text("Stash scanning enabled - monitoring chunk loads")
                    .displayTime(3000)
                    .send();
        }

        ChatUtil.info("StashFinder enabled - Found " + chunks.size() + " existing stashes");
    }

    @Override
    public void onDisable() {
        if (showNotifications.getValue()) {
            NotificationUtil.info()
                    .title("StashFinder")
                    .text("Stash scanning disabled")
                    .displayTime(3000)
                    .send();
        }

        ChatUtil.info("StashFinder disabled");
    }

    @Subscribe
    public void onChunkData(WorldLoadChunkEvent event) {
        WorldChunk worldChunk = event.getChunk();

        if(logRare.getValue()) {
            checkForRareContainers(worldChunk);
        }

        // Check the distance from spawn
        double chunkXAbs = Math.abs(worldChunk.getPos().x * 16);
        double chunkZAbs = Math.abs(worldChunk.getPos().z * 16);
        if (Math.sqrt(chunkXAbs * chunkXAbs + chunkZAbs * chunkZAbs) < minimumDistance.getValue().doubleValue()) return;

        Chunk chunk = new Chunk(worldChunk.getPos());

        // Count all block entities in the chunk
        for (BlockEntity blockEntity : worldChunk.getBlockEntities().values()) {
            if (!isTargetBlockEntity(blockEntity)) continue;

            if (blockEntity instanceof ChestBlockEntity) chunk.chests++;
            else if (blockEntity instanceof BarrelBlockEntity) chunk.barrels++;
            else if (blockEntity instanceof ShulkerBoxBlockEntity) chunk.shulkers++;
            else if (blockEntity instanceof EnderChestBlockEntity) chunk.enderChests++;
            else if (blockEntity instanceof AbstractFurnaceBlockEntity) chunk.furnaces++;
            else if (blockEntity instanceof DispenserBlockEntity) chunk.dispensersDroppers++;
            else if (blockEntity instanceof HopperBlockEntity) chunk.hoppers++;
        }

        // Only log if meets minimum storage count
        if (chunk.getTotal() >= minimumStorageCount.getValue().intValue()) {
            Chunk prevChunk = null;
            int i = chunks.indexOf(chunk);

            if (i < 0) {
                chunks.add(chunk);
            } else {
                prevChunk = chunks.set(i, chunk);
            }

            // Save to all configured formats
            saveJson();
            saveCsv();

            // Save to encrypted config
            if (logToEncryptedConfig.getValue() && stashConfig != null) {
                Set<String> containerTypes = getContainerTypesInChunk(chunk);
                boolean isImportant = chunk.getTotal() >= importantStashThreshold.getValue().intValue();
                stashConfig.addStash(chunk.getCenterPos(), chunk.getTotal(), containerTypes, isImportant);
            }

            // Send notifications only if chunk is new or counts changed
            if ((!chunk.equals(prevChunk) || !chunk.countsEqual(prevChunk))) {
                logStash(chunk, prevChunk == null);
            }
        }
    }

    private void checkForRareContainers(WorldChunk worldChunk) {
        // Only proceed if we're in the Overworld
        if (isNullCheck() || !mc.world.getRegistryKey().getValue().toString().equals("minecraft:overworld")) return;

        for (BlockEntity blockEntity : worldChunk.getBlockEntities().values()) {
            if ((shulkers.getValue() && blockEntity instanceof ShulkerBoxBlockEntity) ||
                    (enderChests.getValue() && blockEntity instanceof EnderChestBlockEntity)) {

                String blockType = blockEntity instanceof ShulkerBoxBlockEntity ? "Shulker Box" : "Ender Chest";
                net.minecraft.util.math.BlockPos pos = blockEntity.getPos();

                // Log to chat
                ChatUtil.message()
                        .prefix("StashFinder")
                        .text(blockType + " found in Overworld at ", Formatting.GOLD)
                        .text("(" + pos.getX() + ", " + pos.getY() + ", " + pos.getZ() + ")", Formatting.YELLOW)
                        .send();

                if (logToFile.getValue()) {
                    String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
                    writeToFile("[" + timestamp + "] " + blockType + " found in Overworld at " + pos.getX() + ", " + pos.getY() + ", " + pos.getZ());
                }
                if (playSound.getValue()) {
                    mc.world.playSound(
                            mc.player.getX(), mc.player.getY(), mc.player.getZ(),
                            SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP,
                            SoundCategory.PLAYERS, 1.0F, 1.0F, false
                    );
                }
                if (showNotifications.getValue()) {
                    NotificationUtil.warn()
                            .title("StashFinder")
                            .text(blockType + " found in Overworld at (" + pos.getX() + ", " + pos.getY() + ", " + pos.getZ() + ")")
                            .displayTime(5000)
                            .send();
                }
            }
        }
    }

    /**
     * Checks if we should track this block entity type
     */
    private boolean isTargetBlockEntity(BlockEntity blockEntity) {
        if (chests.getValue() && blockEntity instanceof ChestBlockEntity) return true;
        if (barrels.getValue() && blockEntity instanceof BarrelBlockEntity) return true;
        if (enderChests.getValue() && blockEntity instanceof EnderChestBlockEntity) return true;
        if (shulkers.getValue() && blockEntity instanceof ShulkerBoxBlockEntity) return true;
        if (dispensers.getValue() && blockEntity instanceof DispenserBlockEntity) return true;
        if (hoppers.getValue() && blockEntity instanceof HopperBlockEntity) return true;
        if (furnaces.getValue() && blockEntity instanceof AbstractFurnaceBlockEntity) return true;
        return false;
    }

    /**
     * Gets the container types present in a chunk for display
     */
    private Set<String> getContainerTypesInChunk(Chunk chunk) {
        Set<String> types = new HashSet<>();
        if (chunk.chests > 0) types.add("Chests");
        if (chunk.barrels > 0) types.add("Barrels");
        if (chunk.shulkers > 0) types.add("Shulkers");
        if (chunk.enderChests > 0) types.add("Ender Chests");
        if (chunk.furnaces > 0) types.add("Furnaces");
        if (chunk.dispensersDroppers > 0) types.add("Dispensers");
        if (chunk.hoppers > 0) types.add("Hoppers");
        return types;
    }

    /**
     * Logs a discovered stash using all configured methods
     */
    private void logStash(Chunk chunk, boolean isNew) {
        boolean isImportant = chunk.getTotal() >= importantStashThreshold.getValue().intValue();

        if(playSound.getValue()) {
            mc.world.playSound(
                    mc.player.getX(),
                    mc.player.getY(),
                    mc.player.getZ(),
                    SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP,
                    SoundCategory.PLAYERS,
                    1.0F, 1.0F,
                    false
                    );
        }
        if (logToChat.getValue()) {
            logStashToChat(chunk, isImportant, isNew);
        }

        if (showNotifications.getValue()) {
            logStashToNotification(chunk, isImportant, isNew);
        }

        if (logToFile.getValue()) {
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
            String fileMessage = String.format("[%s] %s stash at chunk %d, %d (%d containers) %s",
                    timestamp, isNew ? "New" : "Updated", chunk.chunkPos.x, chunk.chunkPos.z,
                    chunk.getTotal(), getContainerTypesInChunk(chunk));
            writeToFile(fileMessage);
        }
    }

    /**
     * Logs stash discovery to chat
     */
    private void logStashToChat(Chunk chunk, boolean isImportant, boolean isNew) {
        ChatUtil.MessageBuilder message = ChatUtil.message()
                .prefix("StashFinder");

        if (isImportant) {
            message.text("IMPORTANT STASH " + (isNew ? "FOUND" : "UPDATED") + "! ", Formatting.GOLD, Formatting.BOLD);
        } else {
            message.text("Stash " + (isNew ? "found" : "updated") + "! ", Formatting.GREEN);
        }

        if (showCoordinates.getValue()) {
            message.text("(" + chunk.x + ", " + chunk.z + ") ", Formatting.YELLOW);
        }

        message.text("(" + chunk.getTotal() + " containers)", Formatting.WHITE);

        Set<String> types = getContainerTypesInChunk(chunk);
        if (!types.isEmpty()) {
            message.text(" [", Formatting.GRAY)
                    .text(String.join(", ", types), Formatting.AQUA)
                    .text("]", Formatting.GRAY);
        }

        // Add encrypted storage indicator
        if (logToEncryptedConfig.getValue()) {
            message.text(" 🔒", Formatting.GREEN);
        }

        message.send();
    }

    /**
     * Logs stash discovery to desktop notification
     */
    private void logStashToNotification(Chunk chunk, boolean isImportant, boolean isNew) {
        String locationText = showCoordinates.getValue() ?
                String.format(" at chunk %d, %d", chunk.chunkPos.x, chunk.chunkPos.z) : "";

        Set<String> containerTypes = getContainerTypesInChunk(chunk);
        String containerText = !containerTypes.isEmpty() ?
                String.format(" [%s]", String.join(", ", containerTypes)) : "";

        String encryptedText = logToEncryptedConfig.getValue() ? " (Encrypted)" : "";

        String message = String.format("Stash %s! (%d containers)%s%s%s",
                isNew ? "found" : "updated", chunk.getTotal(), locationText, containerText, encryptedText);

        if (isImportant && notifyOnImportantStash.getValue()) {
            NotificationUtil.warn()
                    .title("StashFinder - Important!")
                    .text("IMPORTANT: " + chunk.getTotal() + " containers" + locationText + encryptedText)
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
     * Writes stash information to file
     */
    private void writeToFile(String message) {
        try {
            Path logDir = Paths.get(Leapfrog.NAME, "stashes");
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
     * Load stashes from file
     */
    private void load() {
        boolean loaded = false;

        // Try to load json
        File file = getJsonFile();
        if (file.exists()) {
            try {
                FileReader reader = new FileReader(file);
                chunks = GSON.fromJson(reader, new TypeToken<List<Chunk>>() {}.getType());
                reader.close();

                for (Chunk chunk : chunks) chunk.calculatePos();

                loaded = true;
            } catch (Exception ignored) {
                if (chunks == null) chunks = new ArrayList<>();
            }
        }

        // Try to load csv as fallback
        file = getCsvFile();
        if (!loaded && file.exists()) {
            try {
                BufferedReader reader = new BufferedReader(new FileReader(file));
                reader.readLine(); // Skip header

                String line;
                while ((line = reader.readLine()) != null) {
                    String[] values = line.split(",");
                    if (values.length >= 9) {
                        ChunkPos chunkPos = new ChunkPos(
                                Integer.parseInt(values[0]) / 16,
                                Integer.parseInt(values[1]) / 16
                        );
                        Chunk chunk = new Chunk(chunkPos);

                        chunk.chests = Integer.parseInt(values[2]);
                        chunk.barrels = Integer.parseInt(values[3]);
                        chunk.shulkers = Integer.parseInt(values[4]);
                        chunk.enderChests = Integer.parseInt(values[5]);
                        chunk.furnaces = Integer.parseInt(values[6]);
                        chunk.dispensersDroppers = Integer.parseInt(values[7]);
                        chunk.hoppers = Integer.parseInt(values[8]);

                        chunks.add(chunk);
                    }
                }

                reader.close();
            } catch (Exception ignored) {
                if (chunks == null) chunks = new ArrayList<>();
            }
        }

        if (chunks == null) chunks = new ArrayList<>();
    }

    /**
     * Save stashes to CSV file
     */
    private void saveCsv() {
        try {
            File file = getCsvFile();
            file.getParentFile().mkdirs();
            Writer writer = new FileWriter(file);

            writer.write("X,Z,Chests,Barrels,Shulkers,EnderChests,Furnaces,DispensersDroppers,Hoppers\n");
            for (Chunk chunk : chunks) chunk.write(writer);

            writer.close();
        } catch (IOException e) {
            ChatUtil.error("Failed to save CSV: " + e.getMessage());
        }
    }

    /**
     * Save stashes to JSON file
     */
    private void saveJson() {
        try {
            File file = getJsonFile();
            file.getParentFile().mkdirs();
            Writer writer = new FileWriter(file);
            GSON.toJson(chunks, writer);
            writer.close();
        } catch (IOException e) {
            ChatUtil.error("Failed to save JSON: " + e.getMessage());
        }
    }

    private File getJsonFile() {
        return new File(new File(new File(Leapfrog.NAME, "stashes"), getWorldName()), "stashes.json");
    }

    private File getCsvFile() {
        return new File(new File(new File(Leapfrog.NAME, "stashes"), getWorldName()), "stashes.csv");
    }

    private String getWorldName() {
        if (mc.world == null) return "unknown";
        if (mc.isInSingleplayer()) {
            return mc.getServer().getSaveProperties().getLevelName();
        }
        String serverAddress = mc.getCurrentServerEntry() != null ? mc.getCurrentServerEntry().address : "unknown";
        return serverAddress.replaceAll("[^a-zA-Z0-9.-]", "_");
    }

    /**
     * Clear all stashes
     */
    public void clearAllStashes() {
        chunks.clear();
        if (stashConfig != null) {
            stashConfig.clearAllStashes();
        }
        saveJson();
        saveCsv();
        ChatUtil.info("All stashes cleared!");
    }

    /**
     * Print stash statistics
     */
    public void printStashStats() {
        int totalStashes = chunks.size();
        int totalContainers = chunks.stream().mapToInt(Chunk::getTotal).sum();
        int importantStashes = (int) chunks.stream().filter(c -> c.getTotal() >= importantStashThreshold.getValue().intValue()).count();

        ChatUtil.message()
                .prefix("StashFinder")
                .text("Statistics: ", Formatting.YELLOW)
                .text(totalStashes + " stashes, ", Formatting.WHITE)
                .text(totalContainers + " containers, ", Formatting.AQUA)
                .text(importantStashes + " important", Formatting.GOLD)
                .send();
    }

    /**
     * Chunk data class matching Meteor's structure
     */
    public static class Chunk {
        private static final StringBuilder sb = new StringBuilder();

        public ChunkPos chunkPos;
        public transient int x, z;
        public int chests, barrels, shulkers, enderChests, furnaces, dispensersDroppers, hoppers;

        public Chunk(ChunkPos chunkPos) {
            this.chunkPos = chunkPos;
            calculatePos();
        }

        public void calculatePos() {
            x = chunkPos.x * 16 + 8;
            z = chunkPos.z * 16 + 8;
        }

        public net.minecraft.util.math.BlockPos getCenterPos() {
            return new net.minecraft.util.math.BlockPos(x, 64, z);
        }

        public int getTotal() {
            return chests + barrels + shulkers + enderChests + furnaces + dispensersDroppers + hoppers;
        }

        public void write(Writer writer) throws IOException {
            sb.setLength(0);
            sb.append(x).append(',').append(z).append(',');
            sb.append(chests).append(',').append(barrels).append(',').append(shulkers).append(',')
                    .append(enderChests).append(',').append(furnaces).append(',').append(dispensersDroppers).append(',')
                    .append(hoppers).append('\n');
            writer.write(sb.toString());
        }

        public boolean countsEqual(Chunk c) {
            if (c == null) return false;
            return chests == c.chests && barrels == c.barrels && shulkers == c.shulkers &&
                    enderChests == c.enderChests && furnaces == c.furnaces &&
                    dispensersDroppers == c.dispensersDroppers && hoppers == c.hoppers;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            Chunk chunk = (Chunk) o;
            return Objects.equals(chunkPos, chunk.chunkPos);
        }

        @Override
        public int hashCode() {
            return Objects.hash(chunkPos);
        }
    }
}