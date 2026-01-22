package dev.px.leapfrog.Util.File.Impl;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.px.leapfrog.Util.File.File;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Configuration file for TreeGUI state persistence
 * Saves window position, size, expanded nodes, selected category, etc.
 */
public class TreeGUIConfig extends File {

    // Window state
    private double windowX;
    private double windowY;
    private double windowWidth;
    private double windowHeight;
    private double sidebarWidth;

    // Category state
    private int selectedCategoryIndex;
    private String selectedItemId;

    // Tree expansion state (category -> set of expanded item IDs)
    private final Map<String, Set<String>> expandedItems;

    // Scroll positions (category -> scroll offset)
    private final Map<String, Double> scrollPositions;

    public TreeGUIConfig() {
        super("TreeGUI", "UI");
        this.expandedItems = new HashMap<>();
        this.scrollPositions = new HashMap<>();
    }

    @Override
    public void save() {
        batchWrite(() -> {
            // Window position and size - rounded to 1 decimal place
            writeValue("windowX", round(windowX, 1));
            writeValue("windowY", round(windowY, 1));
            writeValue("windowWidth", round(windowWidth, 1));
            writeValue("windowHeight", round(windowHeight, 1));
            writeValue("sidebarWidth", round(sidebarWidth, 1));

            // Category state
            writeValue("selectedCategoryIndex", selectedCategoryIndex);
            if (selectedItemId != null) {
                writeValue("selectedItemId", selectedItemId);
            }

            // Expanded items per category
            JsonObject expandedObj = new JsonObject();
            for (Map.Entry<String, Set<String>> entry : expandedItems.entrySet()) {
                JsonArray itemArray = new JsonArray();
                for (String itemId : entry.getValue()) {
                    itemArray.add(itemId);
                }
                expandedObj.add(entry.getKey(), itemArray);
            }
            config.add("expandedItems", expandedObj);

            // Scroll positions per category - rounded to 1 decimal place
            JsonObject scrollObj = new JsonObject();
            for (Map.Entry<String, Double> entry : scrollPositions.entrySet()) {
                scrollObj.addProperty(entry.getKey(), round(entry.getValue(), 1));
            }
            config.add("scrollPositions", scrollObj);
        });
    }

    @Override
    public void load() {
        // Load window state with defaults
        windowX = readDouble("windowX", -1);
        windowY = readDouble("windowY", -1);
        windowWidth = readDouble("windowWidth", 480);
        windowHeight = readDouble("windowHeight", 320);
        sidebarWidth = readDouble("sidebarWidth", 140);

        // Load category state
        selectedCategoryIndex = readInt("selectedCategoryIndex", 0);
        selectedItemId = readString("selectedItemId", null);

        // Load expanded items
        expandedItems.clear();
        if (config.has("expandedItems")) {
            JsonObject expandedObj = config.getAsJsonObject("expandedItems");
            for (Map.Entry<String, JsonElement> entry : expandedObj.entrySet()) {
                Set<String> items = new HashSet<>();
                JsonArray itemArray = entry.getValue().getAsJsonArray();
                for (JsonElement element : itemArray) {
                    items.add(element.getAsString());
                }
                expandedItems.put(entry.getKey(), items);
            }
        }

        // Load scroll positions
        scrollPositions.clear();
        if (config.has("scrollPositions")) {
            JsonObject scrollObj = config.getAsJsonObject("scrollPositions");
            for (Map.Entry<String, JsonElement> entry : scrollObj.entrySet()) {
                scrollPositions.put(entry.getKey(), entry.getValue().getAsDouble());
            }
        }
    }

    /**
     * Round a double to a specified number of decimal places
     */
    private double round(double value, int decimals) {
        double multiplier = Math.pow(10, decimals);
        return Math.round(value * multiplier) / multiplier;
    }

    // Window state getters/setters
    public double getWindowX() {
        return windowX;
    }

    public void setWindowX(double windowX) {
        this.windowX = windowX;
    }

    public double getWindowY() {
        return windowY;
    }

    public void setWindowY(double windowY) {
        this.windowY = windowY;
    }

    public double getWindowWidth() {
        return windowWidth;
    }

    public void setWindowWidth(double windowWidth) {
        this.windowWidth = windowWidth;
    }

    public double getWindowHeight() {
        return windowHeight;
    }

    public void setWindowHeight(double windowHeight) {
        this.windowHeight = windowHeight;
    }

    public double getSidebarWidth() {
        return sidebarWidth;
    }

    public void setSidebarWidth(double sidebarWidth) {
        this.sidebarWidth = sidebarWidth;
    }

    // Category state getters/setters
    public int getSelectedCategoryIndex() {
        return selectedCategoryIndex;
    }

    public void setSelectedCategoryIndex(int selectedCategoryIndex) {
        this.selectedCategoryIndex = selectedCategoryIndex;
    }

    public String getSelectedItemId() {
        return selectedItemId;
    }

    public void setSelectedItemId(String selectedItemId) {
        this.selectedItemId = selectedItemId;
    }

    // Expanded items management
    public boolean isItemExpanded(String category, String itemId) {
        return expandedItems.containsKey(category) &&
                expandedItems.get(category).contains(itemId);
    }

    public void setItemExpanded(String category, String itemId, boolean expanded) {
        expandedItems.computeIfAbsent(category, k -> new HashSet<>());
        if (expanded) {
            expandedItems.get(category).add(itemId);
        } else {
            expandedItems.get(category).remove(itemId);
        }
    }

    public Set<String> getExpandedItems(String category) {
        return expandedItems.getOrDefault(category, new HashSet<>());
    }

    public void clearExpandedItems(String category) {
        expandedItems.remove(category);
    }

    // Scroll position management
    public double getScrollPosition(String category) {
        return scrollPositions.getOrDefault(category, 0.0);
    }

    public void setScrollPosition(String category, double position) {
        scrollPositions.put(category, position);
    }

    public void clearScrollPosition(String category) {
        scrollPositions.remove(category);
    }

    // Batch operations for better performance
    public void updateWindowState(double x, double y, double width, double height, double sidebar) {
        batchWrite(() -> {
            setWindowX(x);
            setWindowY(y);
            setWindowWidth(width);
            setWindowHeight(height);
            setSidebarWidth(sidebar);
        });
    }

    /**
     * Check if this is the first time opening the GUI (no saved position)
     */
    public boolean isFirstTime() {
        return windowX == -1 || windowY == -1;
    }

    /**
     * Reset to default state
     */
    public void reset() {
        windowX = -1;
        windowY = -1;
        windowWidth = 480;
        windowHeight = 320;
        sidebarWidth = 140;
        selectedCategoryIndex = 0;
        selectedItemId = null;
        expandedItems.clear();
        scrollPositions.clear();
        save();
    }
}