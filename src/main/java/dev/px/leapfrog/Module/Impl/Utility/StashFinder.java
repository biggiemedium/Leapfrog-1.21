package dev.px.leapfrog.Module.Impl.Utility;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.World.WorldLoadChunkEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Util.Constructors.Stash;
import dev.px.leapfrog.Util.Render.ChatUtil;
import dev.px.leapfrog.Util.Render.Notification.NotificationUtil;
import net.minecraft.block.entity.*;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.WorldChunk;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

// TODO: should be immediately logged if found -> Shulkers, ender chest, double chests
@Module.ModuleInterface(name = "Stash Finder", type = Type.Utility, description = "Searches loaded chunks for storage blocks")
public class StashFinder extends Module {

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
    private final BooleanSetting showNotifications = new BooleanSetting("Show Notifications", this, true);
    private final BooleanSetting showCoordinates = new BooleanSetting("Show Coordinates", this, true);
    private final BooleanSetting notifyOnImportantStash = new BooleanSetting("Notify Important Stash", this, true);
    private final NumberSetting importantStashThreshold = new NumberSetting("Important Threshold", this, 20, 10, 60, 0,
            () -> ! notifyOnImportantStash. getValue());

    private final BooleanSetting autoRegisterStashes = new BooleanSetting("Auto-Register Stashes", this, true);
    private final BooleanSetting onlyRegisterImportant = new BooleanSetting("Only Register Important", this, false,
            () -> !autoRegisterStashes.getValue());

    public List<Chunk> chunks = new ArrayList<>();

    public StashFinder() {}

    @Override
    public void onEnable() {
        if (showNotifications.getValue()) {
            NotificationUtil.info()
                    .title("StashFinder")
                    . text("Stash scanning enabled - monitoring chunk loads")
                    .displayTime(3000)
                    . send();
        }

        ChatUtil.info("StashFinder enabled - Found " + chunks.size() + " existing stashes");
    }

    @Override
    public void onDisable() {
        if (showNotifications.getValue()) {
            NotificationUtil.info()
                    . title("StashFinder")
                    .text("Stash scanning disabled")
                    .displayTime(3000)
                    .send();
        }

        ChatUtil.info("StashFinder disabled");
    }

    @Subscribe
    public void onChunkData(WorldLoadChunkEvent event) {
        WorldChunk worldChunk = event. getChunk();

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
            if (! isTargetBlockEntity(blockEntity)) continue;

            if (blockEntity instanceof ChestBlockEntity) chunk.chests++;
            else if (blockEntity instanceof BarrelBlockEntity) chunk.barrels++;
            else if (blockEntity instanceof ShulkerBoxBlockEntity) chunk.shulkers++;
            else if (blockEntity instanceof EnderChestBlockEntity) chunk.enderChests++;
            else if (blockEntity instanceof AbstractFurnaceBlockEntity) chunk.furnaces++;
            else if (blockEntity instanceof DispenserBlockEntity) chunk.dispensersDroppers++;
            else if (blockEntity instanceof HopperBlockEntity) chunk.hoppers++;
        }

        if (chunk.getTotal() >= minimumStorageCount.getValue().intValue()) {
            Chunk prevChunk = null;
            int i = chunks.indexOf(chunk);

            boolean isNew = false;
            if (i < 0) {
                chunks.add(chunk);
                isNew = true;
            } else {
                prevChunk = chunks.set(i, chunk);
            }

            // Send notifications only if chunk is new or counts changed
            if ((! chunk.equals(prevChunk) || !chunk.countsEqual(prevChunk))) {
                logStash(chunk, isNew);

                // Register to StashManager if enabled
                if (autoRegisterStashes.getValue()) {
                    boolean isImportant = chunk.getTotal() >= importantStashThreshold.getValue().intValue();

                    // Only register if it passes the importance filter
                    if (! onlyRegisterImportant. getValue() || isImportant) {
                        registerStashToManager(chunk, isNew, isImportant);
                    }
                }
            }
        }
    }

    /**
     * Registers a discovered stash to the StashManager
     */
    private void registerStashToManager(Chunk chunk, boolean isNew, boolean isImportant) {
        if (isNullCheck()) return;

        BlockPos centerPos = chunk.getCenterPos();

        // Check if this stash already exists in the manager
        boolean alreadyRegistered = Leapfrog.STASH.stream()
                .anyMatch(stash -> stash. getPos().equals(centerPos)
                        && stash.getDimension().equals(mc.world.getRegistryKey()));

        if (alreadyRegistered && !isNew) {
            // Stash already exists, don't re-register
            return;
        }

        // Determine tag based on importance and content
        String tag = determineStashTag(chunk, isImportant);

        // Build note with container breakdown
        String note = buildStashNote(chunk);

        try {
            Stash stash = new Stash(
                    centerPos,
                    mc.world.getRegistryKey(),
                    chunk.getTotal(),
                    tag,
                    note,
                    getCurrentServerIp()
            );

            Leapfrog.STASH.register(stash);

            if (showNotifications.getValue()) {
                NotificationUtil.success()
                        .title("StashFinder")
                        . text("Registered stash to manager:  " + tag)
                        .displayTime(3000)
                        .send();
            }

            ChatUtil.message()
                    .prefix("StashFinder")
                    . text("Registered to StashManager: ", Formatting.GREEN)
                    .text(tag, Formatting.YELLOW)
                    .text(" (" + chunk.getTotal() + " containers)", Formatting.WHITE)
                    .send();

        } catch (IllegalArgumentException e) {
            // Stash already exists at this exact location
            if (logToChat.getValue()) {
                ChatUtil.warn("Stash already registered at this location");
            }
        }
    }

    /**
     * Determines appropriate tag for the stash based on its characteristics
     */
    private String determineStashTag(Chunk chunk, boolean isImportant) {
        if (isImportant) {
            return "MAIN";
        }

        // Shulker-heavy stashes are likely dupe stashes
        if (chunk.shulkers > chunk.getTotal() / 2) {
            return "DUPE";
        }

        // Lots of ender chests might be a backup stash
        if (chunk.enderChests > 5) {
            return "BACKUP";
        }

        // Small stashes are probably temporary
        if (chunk.getTotal() < importantStashThreshold.getValue().intValue() / 2) {
            return "TEMP";
        }

        return "GENERAL";
    }

    /**
     * Builds a descriptive note for the stash
     */
    private String buildStashNote(Chunk chunk) {
        StringBuilder note = new StringBuilder();
        List<String> parts = new ArrayList<>();

        if (chunk.chests > 0) parts.add(chunk.chests + " chests");
        if (chunk.barrels > 0) parts.add(chunk.barrels + " barrels");
        if (chunk.shulkers > 0) parts.add(chunk.shulkers + " shulkers");
        if (chunk.enderChests > 0) parts.add(chunk.enderChests + " ender chests");
        if (chunk.furnaces > 0) parts.add(chunk.furnaces + " furnaces");
        if (chunk.dispensersDroppers > 0) parts.add(chunk.dispensersDroppers + " dispensers");
        if (chunk.hoppers > 0) parts.add(chunk.hoppers + " hoppers");

        note.append("Auto-discovered:  ");
        note.append(String. join(", ", parts));

        return note.toString();
    }

    /**
     * Gets the current server IP address
     */
    private String getCurrentServerIp() {
        if (isNullCheck()) return "localhost";

        // Try to get server IP from current server info
        if (mc.getCurrentServerEntry() != null) {
            return mc.getCurrentServerEntry().address;
        }

        // Fallback to integrated server or localhost
        if (mc.isIntegratedServerRunning()) {
            return "localhost";
        }

        return "unknown";
    }


    private void checkForRareContainers(WorldChunk worldChunk) {
        // Only proceed if we're in the Overworld
        if (isNullCheck() || !mc.world.getRegistryKey().getValue().toString().equals("minecraft:overworld")) return;

        for (BlockEntity blockEntity : worldChunk.getBlockEntities().values()) {
            if ((shulkers.getValue() && blockEntity instanceof ShulkerBoxBlockEntity) ||
                    (enderChests.getValue() && blockEntity instanceof EnderChestBlockEntity)) {

                String blockType = blockEntity instanceof ShulkerBoxBlockEntity ? "Shulker Box" : "Ender Chest";
                BlockPos pos = blockEntity.getPos();

                // Log to chat
                ChatUtil.message()
                        . prefix("StashFinder")
                        .text(blockType + " found in Overworld at ", Formatting.GOLD)
                        .text("(" + pos.getX() + ", " + pos.getY() + ", " + pos.getZ() + ")", Formatting.YELLOW)
                        .send();

                if (playSound.getValue()) {
                    mc.world.playSound(
                            mc.player.getX(), mc.player.getY(), mc.player.getZ(),
                            SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP,
                            SoundCategory. PLAYERS, 1.0F, 1.0F, false
                    );
                }
                if (showNotifications.getValue()) {
                    NotificationUtil.warn()
                            .title("StashFinder")
                            .text(blockType + " found in Overworld at (" + pos.getX() + ", " + pos.getY() + ", " + pos.getZ() + ")")
                            . displayTime(5000)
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
        if (hoppers. getValue() && blockEntity instanceof HopperBlockEntity) return true;
        if (furnaces.getValue() && blockEntity instanceof AbstractFurnaceBlockEntity) return true;
        return false;
    }

    /**
     * Gets the container types present in a chunk for display
     */
    private Set<String> getContainerTypesInChunk(Chunk chunk) {
        Set<String> types = new HashSet<>();
        if (chunk.chests > 0) types.add("Chests");
        if (chunk. barrels > 0) types.add("Barrels");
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
                    SoundCategory. PLAYERS,
                    1.0F, 1.0F,
                    false
            );
        }
        if (logToChat.getValue()) {
            logStashToChat(chunk, isImportant, isNew);
        }
    }

    /**
     * Logs stash discovery to chat
     */
    private void logStashToChat(Chunk chunk, boolean isImportant, boolean isNew) {
        ChatUtil.MessageBuilder message = ChatUtil.message()
                .prefix("StashFinder");

        if (isImportant) {
            message.text("IMPORTANT STASH " + (isNew ? "FOUND" :  "UPDATED") + "! ", Formatting.GOLD, Formatting.BOLD);
        } else {
            message.text("Stash " + (isNew ?  "found" : "updated") + "! ", Formatting.GREEN);
        }

        if (showCoordinates.getValue()) {
            message.text("(" + chunk.x + ", " + chunk.z + ") ", Formatting.YELLOW);
        }

        message. text("(" + chunk.getTotal() + " containers)", Formatting.WHITE);

        Set<String> types = getContainerTypesInChunk(chunk);
        if (!types.isEmpty()) {
            message.text(" [", Formatting.GRAY)
                    . text(String.join(", ", types), Formatting.AQUA)
                    .text("]", Formatting.GRAY);
        }

        message.send();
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

        public BlockPos getCenterPos() {
            return new BlockPos(x, 64, z);
        }

        public int getTotal() {
            return chests + barrels + shulkers + enderChests + furnaces + dispensersDroppers + hoppers;
        }

        public void write(Writer writer) throws IOException {
            sb.setLength(0);
            sb.append(x).append(',').append(z).append(',');
            sb.append(chests).append(',').append(barrels).append(',').append(shulkers).append(',')
                    .append(enderChests).append(',').append(furnaces).append(',').append(dispensersDroppers).append(',')
                    . append(hoppers).append('\n');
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