package dev.px.leapfrog.Util.File.Impl;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.File.File;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.util.math.BlockPos;

import java.util.*;

public class StashConfig extends File {

    public StashConfig() {
        super("stashes", "stashes", true);
    }

    @Override
    public void save() {
        // Configuration will be saved when stashes are added/updated via writeStash method
        write();
    }

    @Override
    public void load() {
        // Stashes are loaded on-demand via getStashes method
        // No need to load into memory structures here
    }

    /**
     * Saves a discovered stash to the encrypted config
     */
    public void writeStash(BlockPos pos, int containerCount, Set<String> containerTypes, long timestamp) {
        JsonArray stashesArray = config.has("stashes") ? config.getAsJsonArray("stashes") : new JsonArray();
        
        // Check if stash already exists at this position
        if (!hasStashAt(pos)) {
            JsonObject stashObj = new JsonObject();
            stashObj.addProperty("x", pos.getX());
            stashObj.addProperty("y", pos.getY());
            stashObj.addProperty("z", pos.getZ());
            stashObj.addProperty("containerCount", containerCount);
            stashObj.addProperty("timestamp", timestamp);
            stashObj.addProperty("discovered", true);
            
            // Store container types as JSON array
            JsonArray typesArray = new JsonArray();
            for (String type : containerTypes) {
                typesArray.add(type);
            }
            stashObj.add("containerTypes", typesArray);
            
            stashesArray.add(stashObj);
            config.add("stashes", stashesArray);
            write();
        }
    }

    /**
     * Retrieves all saved stashes
     */
    public List<StashData> getStashes() {
        List<StashData> stashes = new ArrayList<>();
        
        if (config.has("stashes")) {
            JsonArray stashesArray = config.getAsJsonArray("stashes");
            
            for (JsonElement element : stashesArray) {
                JsonObject stashObj = element.getAsJsonObject();
                
                int x = stashObj.get("x").getAsInt();
                int y = stashObj.get("y").getAsInt();
                int z = stashObj.get("z").getAsInt();
                BlockPos pos = new BlockPos(x, y, z);
                
                int containerCount = stashObj.get("containerCount").getAsInt();
                long timestamp = stashObj.get("timestamp").getAsLong();
                boolean discovered = stashObj.has("discovered") ? stashObj.get("discovered").getAsBoolean() : true;
                
                Set<String> containerTypes = new HashSet<>();
                if (stashObj.has("containerTypes")) {
                    JsonArray typesArray = stashObj.getAsJsonArray("containerTypes");
                    for (JsonElement typeElement : typesArray) {
                        containerTypes.add(typeElement.getAsString());
                    }
                }
                
                stashes.add(new StashData(pos, containerCount, containerTypes, timestamp, discovered));
            }
        }
        
        return stashes;
    }

    /**
     * Checks if a stash exists at the given position
     */
    public boolean hasStashAt(BlockPos pos) {
        if (config.has("stashes")) {
            JsonArray stashesArray = config.getAsJsonArray("stashes");
            
            for (JsonElement element : stashesArray) {
                JsonObject stashObj = element.getAsJsonObject();
                
                int x = stashObj.get("x").getAsInt();
                int y = stashObj.get("y").getAsInt();
                int z = stashObj.get("z").getAsInt();
                
                if (pos.getX() == x && pos.getY() == y && pos.getZ() == z) {
                    return true;
                }
            }
        }
        
        return false;
    }

    /**
     * Retrieves stashes within a specified distance from a position
     */
    public List<StashData> getStashesNear(BlockPos center, double maxDistance) {
        List<StashData> nearbyStashes = new ArrayList<>();
        List<StashData> allStashes = getStashes();
        
        for (StashData stash : allStashes) {
            if (stash.getPosition().isWithinDistance(center, maxDistance)) {
                nearbyStashes.add(stash);
            }
        }
        
        return nearbyStashes;
    }

    /**
     * Retrieves stashes with container count above a threshold
     */
    public List<StashData> getImportantStashes(int minContainers) {
        List<StashData> importantStashes = new ArrayList<>();
        List<StashData> allStashes = getStashes();
        
        for (StashData stash : allStashes) {
            if (stash.getContainerCount() >= minContainers) {
                importantStashes.add(stash);
            }
        }
        
        return importantStashes;
    }

    /**
     * Clears all saved stashes
     */
    public void clearStashes() {
        config.remove("stashes");
        write();
    }

    /**
     * Gets the total number of saved stashes
     */
    public int getStashCount() {
        if (config.has("stashes")) {
            return config.getAsJsonArray("stashes").size();
        }
        return 0;
    }

    /**
     * Data class representing a discovered stash
     */
    public static class StashData {
        private final BlockPos position;
        private final int containerCount;
        private final Set<String> containerTypes;
        private final long timestamp;
        private final boolean discovered;

        public StashData(BlockPos position, int containerCount, Set<String> containerTypes, long timestamp, boolean discovered) {
            this.position = position;
            this.containerCount = containerCount;
            this.containerTypes = containerTypes;
            this.timestamp = timestamp;
            this.discovered = discovered;
        }

        public BlockPos getPosition() {
            return position;
        }

        public int getContainerCount() {
            return containerCount;
        }

        public Set<String> getContainerTypes() {
            return containerTypes;
        }

        public long getTimestamp() {
            return timestamp;
        }

        public boolean isDiscovered() {
            return discovered;
        }

        @Override
        public String toString() {
            return String.format("Stash[%d,%d,%d: %d containers, types=%s, time=%d]", 
                position.getX(), position.getY(), position.getZ(), 
                containerCount, containerTypes, timestamp);
        }
    }
}