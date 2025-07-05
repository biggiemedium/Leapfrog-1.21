package dev.px.leapfrog.Util.File.Impl;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.px.leapfrog.Util.File.File;
import net.minecraft.util.math.BlockPos;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class StashConfig extends File {

    private final Map<String, StashEntry> stashes = new HashMap<>();
    private final Set<String> importantStashes = new HashSet<>();

    public StashConfig() {
        super("stashes", "stashes", true); // encrypted config in stashes folder
    }

    @Override
    public void save() {
        JsonArray stashArray = new JsonArray();

        for (Map.Entry<String, StashEntry> entry : stashes.entrySet()) {
            JsonObject stashObj = new JsonObject();
            StashEntry stash = entry.getValue();

            stashObj.addProperty("id", entry.getKey());
            stashObj.addProperty("x", stash.pos.getX());
            stashObj.addProperty("y", stash.pos.getY());
            stashObj.addProperty("z", stash.pos.getZ());
            stashObj.addProperty("containerCount", stash.containerCount);
            stashObj.addProperty("timestamp", stash.timestamp);
            stashObj.addProperty("isImportant", stash.isImportant);

            JsonArray containerTypesArray = new JsonArray();
            for (String type : stash.containerTypes) {
                containerTypesArray.add(type);
            }
            stashObj.add("containerTypes", containerTypesArray);

            stashArray.add(stashObj);
        }

        config.add("stashes", stashArray);

        JsonArray importantArray = new JsonArray();
        for (String id : importantStashes) {
            importantArray.add(id);
        }
        config.add("importantStashes", importantArray);

        config.addProperty("lastSaved", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        write();
    }

    @Override
    public void load() {
        stashes.clear();
        importantStashes.clear();

        if (config.has("stashes")) {
            JsonArray stashArray = config.getAsJsonArray("stashes");

            for (JsonElement element : stashArray) {
                JsonObject stashObj = element.getAsJsonObject();

                String id = stashObj.get("id").getAsString();
                int x = stashObj.get("x").getAsInt();
                int y = stashObj.get("y").getAsInt();
                int z = stashObj.get("z").getAsInt();
                int containerCount = stashObj.get("containerCount").getAsInt();
                String timestamp = stashObj.get("timestamp").getAsString();
                boolean isImportant = stashObj.has("isImportant") ? stashObj.get("isImportant").getAsBoolean() : false;

                Set<String> containerTypes = new HashSet<>();
                if (stashObj.has("containerTypes")) {
                    JsonArray typesArray = stashObj.getAsJsonArray("containerTypes");
                    for (JsonElement typeElement : typesArray) {
                        containerTypes.add(typeElement.getAsString());
                    }
                }

                BlockPos pos = new BlockPos(x, y, z);
                StashEntry entry = new StashEntry(pos, containerCount, containerTypes, timestamp, isImportant);
                stashes.put(id, entry);
            }
        }

        if (config.has("importantStashes")) {
            JsonArray importantArray = config.getAsJsonArray("importantStashes");
            for (JsonElement element : importantArray) {
                importantStashes.add(element.getAsString());
            }
        }
    }

    /**
     * Adds a new stash entry
     */
    public String addStash(BlockPos pos, int containerCount, Set<String> containerTypes, boolean isImportant) {
        String id = generateStashId(pos);
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        StashEntry entry = new StashEntry(pos, containerCount, containerTypes, timestamp, isImportant);
        stashes.put(id, entry);

        if (isImportant) {
            importantStashes.add(id);
        }

        save();
        return id;
    }

    /**
     * Checks if a stash already exists at the given position
     */
    public boolean hasStashAt(BlockPos pos) {
        String id = generateStashId(pos);
        return stashes.containsKey(id);
    }

    /**
     * Gets a stash by position
     */
    public StashEntry getStashAt(BlockPos pos) {
        String id = generateStashId(pos);
        return stashes.get(id);
    }

    /**
     * Gets all stashes
     */
    public Map<String, StashEntry> getAllStashes() {
        return new HashMap<>(stashes);
    }

    /**
     * Gets stashes within a certain distance of a position
     */
    public List<StashEntry> getStashesNear(BlockPos center, double maxDistance) {
        List<StashEntry> nearbyStashes = new ArrayList<>();

        for (StashEntry stash : stashes.values()) {
            if (stash.pos.isWithinDistance(center, maxDistance)) {
                nearbyStashes.add(stash);
            }
        }

        return nearbyStashes;
    }

    /**
     * Gets only important stashes
     */
    public List<StashEntry> getImportantStashes() {
        List<StashEntry> important = new ArrayList<>();

        for (Map.Entry<String, StashEntry> entry : stashes.entrySet()) {
            if (importantStashes.contains(entry.getKey())) {
                important.add(entry.getValue());
            }
        }

        return important;
    }

    /**
     * Removes a stash
     */
    public boolean removeStash(BlockPos pos) {
        String id = generateStashId(pos);
        StashEntry removed = stashes.remove(id);

        if (removed != null) {
            importantStashes.remove(id);
            save();
            return true;
        }

        return false;
    }

    /**
     * Clears all stashes
     */
    public void clearAllStashes() {
        stashes.clear();
        importantStashes.clear();
        save();
    }

    /**
     * Gets stash count
     */
    public int getStashCount() {
        return stashes.size();
    }

    /**
     * Gets important stash count
     */
    public int getImportantStashCount() {
        return importantStashes.size();
    }

    /**
     * Generates a unique ID for a stash based on its position
     */
    private String generateStashId(BlockPos pos) {
        return String.format("stash_%d_%d_%d", pos.getX(), pos.getY(), pos.getZ());
    }

    /**
     * Stash entry class to hold stash information
     */
    public static class StashEntry {
        public final BlockPos pos;
        public final int containerCount;
        public final Set<String> containerTypes;
        public final String timestamp;
        public final boolean isImportant;

        public StashEntry(BlockPos pos, int containerCount, Set<String> containerTypes, String timestamp, boolean isImportant) {
            this.pos = pos;
            this.containerCount = containerCount;
            this.containerTypes = new HashSet<>(containerTypes);
            this.timestamp = timestamp;
            this.isImportant = isImportant;
        }

        public String getContainerTypesString() {
            return String.join(", ", containerTypes);
        }

        public String getCoordinatesString() {
            return String.format("%d, %d, %d", pos.getX(), pos.getY(), pos.getZ());
        }
    }
}