package dev.px.leapfrog. Util. File. Impl;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.px.leapfrog. Leapfrog;
import dev. px.leapfrog. Util.ADT.Stash;
import dev.px.leapfrog.Util.File.File;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util. Identifier;
import net.minecraft. util.math.BlockPos;
import net. minecraft.world.World;

/**
 * Stash configuration manager for saving and loading stash locations
 *
 * @author PX
 */
public class StashConfig extends File {

    /**
     * Creates a new stash configuration
     */
    public StashConfig() {
        super("Stashes", "data");
    }

    @Override
    public void save() {
        JsonArray stashesArray = new JsonArray();

        for (Stash stash :  Leapfrog.STASH) {
            JsonObject stashJson = new JsonObject();

            // Position
            JsonObject posJson = new JsonObject();
            posJson.addProperty("x", stash.getPos().getX());
            posJson.addProperty("y", stash.getPos().getY());
            posJson.addProperty("z", stash.getPos().getZ());
            stashJson. add("pos", posJson);

            // Dimension
            stashJson.addProperty("dimension", stash.getDimension().getValue().toString());

            // Metadata
            stashJson.addProperty("chestCount", stash.getChestCount());
            stashJson.addProperty("tag", stash.getTag());
            stashJson.addProperty("note", stash.getNote());
            stashJson.addProperty("burned", stash.isBurned());
            stashJson.addProperty("createdAt", stash.getCreatedAt());

            stashesArray.add(stashJson);
        }

        config.add("stashes", stashesArray);
        write();
    }

    @Override
    public void load() {
        if (config == null || !config.has("stashes")) {
            return;
        }

        // Clear existing stashes
        Leapfrog.STASH.clearAll();

        JsonArray stashesArray = config.getAsJsonArray("stashes");

        for (JsonElement element : stashesArray) {
            try {
                JsonObject stashJson = element.getAsJsonObject();

                // Parse position
                JsonObject posJson = stashJson.getAsJsonObject("pos");
                BlockPos pos = new BlockPos(
                        posJson.get("x").getAsInt(),
                        posJson.get("y").getAsInt(),
                        posJson.get("z").getAsInt()
                );

                // Parse dimension
                String dimensionString = stashJson.get("dimension").getAsString();
                RegistryKey<World> dimension = RegistryKey.of(
                        RegistryKeys. WORLD,
                         Identifier.of(dimensionString)
                );

                // Parse metadata
                int chestCount = stashJson. get("chestCount").getAsInt();
                String tag = stashJson.get("tag").getAsString();
                String note = stashJson.get("note").getAsString();
                boolean burned = stashJson.get("burned").getAsBoolean();
                long createdAt = stashJson.get("createdAt").getAsLong();

                // Create and register stash
                Stash stash = new Stash(pos, dimension, chestCount, tag, note);

                // Restore burned state and creation time using reflection or setters
                // (You'll need to add setters to Stash class for these)
                if (burned) {
                    stash.markBurned();
                }

                Leapfrog.STASH.register(stash);

            } catch (Exception e) {
                // Skip invalid stash entries
                e.printStackTrace();
            }
        }
    }

    /**
     * Exports stashes to a human-readable format
     */
    public void exportToText(String fileName) {
        try {
            StringBuilder sb = new StringBuilder();
            sb.append("=== STASH LOG ===\n");
            sb.append("Total Stashes: ").append(Leapfrog.STASH.size()).append("\n\n");

            for (Stash stash : Leapfrog.STASH) {
                sb.append("Position: ").append(stash.getPos().toShortString()).append("\n");
                sb.append("Dimension: ").append(stash.getDimension().getValue().toString()).append("\n");
                sb.append("Tag: ").append(stash.getTag()).append("\n");
                sb.append("Chests: ").append(stash.getChestCount()).append("\n");
                sb.append("Note: ").append(stash.getNote()).append("\n");
                sb.append("Burned: ").append(stash.isBurned() ? "YES" : "NO").append("\n");
                sb.append("Created: ").append(new java.util.Date(stash.getCreatedAt())).append("\n");
                sb.append("---\n\n");
            }

            java.nio.file.Files.write(
                    java.nio.file.Paths. get(Leapfrog.NAME, "exports", fileName + ".txt"),
                    sb. toString().getBytes()
            );
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Imports stashes from another config file (for backup/restore)
     */
    public void importFrom(String backupFileName) {
        try {
            java.nio.file.Path backupPath = java.nio. file.Paths.get(
                    Leapfrog. NAME, "backups", backupFileName + ".json"
            );

            if (java.nio.file.Files. exists(backupPath)) {
                String content = new String(java.nio.file. Files.readAllBytes(backupPath));
                this.config = com.google.gson.JsonParser.parseString(content).getAsJsonObject();
                load();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Creates a backup of current stashes
     */
    public void backup() {
        try {
            java.nio.file.Path backupDir = java.nio.file. Paths.get(Leapfrog.NAME, "backups");
            java.nio.file.Files.createDirectories(backupDir);

            String timestamp = new java.text.SimpleDateFormat("yyyy-MM-dd_HH-mm-ss")
                    .format(new java.util.Date());

            java.nio.file.Path backupFile = backupDir.resolve("stashes_" + timestamp + ".json");

            save();
            java.nio.file.Files.copy(
                    java.nio.file.Paths. get(Leapfrog. NAME, "data", "Stashes.json"),
                    backupFile,
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING
            );
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}