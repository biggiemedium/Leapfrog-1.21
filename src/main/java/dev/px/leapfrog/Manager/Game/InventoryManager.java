package dev.px.leapfrog.Manager.Game;


import dev.px.leapfrog.Util.Global;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;

public class InventoryManager extends HashMap<Item, Integer> implements Global {

    public InventoryManager() {
        refreshItemCache();
    }

    /**
     * Updates the local cache of inventory items.
     */
    public void refreshItemCache() {
        this.clear();
        if (isNullCheck()) return;

        for (int i = 0; i < mc.player.getInventory().size(); i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (!stack.isEmpty()) {
                Item item = stack.getItem();
                this.put(item, this.getOrDefault(item, 0) + stack.getCount());
            }
        }
    }

    /**
     * Finds the slot containing a specific item.
     */
    public int findItemInInventory(Item item) {
        if (isNullCheck()) return -1;

        for (int i = 0; i < mc.player.getInventory().size(); i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (!stack.isEmpty() && stack.getItem() == item) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Swaps items between two inventory slots.
     */
    public boolean swapSlots(int sourceSlot, int destinationSlot) {
        if (isNullCheck()) return false;

        if (sourceSlot < 0 || sourceSlot >= mc.player.getInventory().size() ||
                destinationSlot < 0 || destinationSlot >= mc.player.getInventory().size()) {
            return false;
        }

        ItemStack sourceStack = mc.player.getInventory().getStack(sourceSlot).copy();
        ItemStack destStack = mc.player.getInventory().getStack(destinationSlot).copy();

        mc.player.getInventory().setStack(sourceSlot, destStack);
        mc.player.getInventory().setStack(destinationSlot, sourceStack);
        refreshItemCache();
        return true;
    }

    /**
     * Gets the total count of a specific item in the inventory.
     */
    public int getItemCount(Item item) {
        return this.getOrDefault(item, 0);
    }

    /**
     * Checks if the player has at least the specified amount of an item.
     */
    public boolean hasItem(Item item, int amount) {
        return getItemCount(item) >= amount;
    }

    /**
     * Gets all slots containing a specific item.
     */
    public List<Integer> getAllSlotsWithItem(Item item) {
        List<Integer> slots = new ArrayList<>();
        if (isNullCheck()) return slots;

        for (int i = 0; i < mc.player.getInventory().size(); i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (!stack.isEmpty() && stack.getItem() == item) {
                slots.add(i);
            }
        }
        return slots;
    }

    /**
     * Moves an item to the specified hotbar slot.
     */
    public boolean moveToHotbar(Item item, int hotbarSlot) {
        if (isNullCheck() || hotbarSlot < 0 || hotbarSlot > 8) {
            return false;
        }

        int itemSlot = findItemInInventory(item);
        if (itemSlot == -1) {
            return false;
        }

        return swapSlots(itemSlot, hotbarSlot);
    }

    /**
     * Sorts inventory items by category and quantity.
     */
    public void sortInventory() {
        if (isNullCheck()) return;

        List<ItemStack> allItems = new ArrayList<>();

        for (int i = 9; i < 36; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (!stack.isEmpty()) {
                allItems.add(stack.copy());
                mc.player.getInventory().setStack(i, ItemStack.EMPTY);
            }
        }

        allItems.sort(Comparator
                .comparing((ItemStack stack) -> stack.getItem().getClass().getName())
                .thenComparing(ItemStack::toString)
                .thenComparing(ItemStack::getCount, Comparator.reverseOrder()));

        int slot = 9;
        for (ItemStack stack : allItems) {
            if (slot < 36) {
                mc.player.getInventory().setStack(slot++, stack);
            }
        }

        refreshItemCache();
    }

    /**
     * Finds the best tool in inventory for the given task.
     */
    public ItemStack findBestTool(String toolType) {
        if (isNullCheck()) return ItemStack.EMPTY;

        ItemStack bestTool = ItemStack.EMPTY;
        float bestEfficiency = -1;

        for (int i = 0; i < mc.player.getInventory().size(); i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.isEmpty()) continue;

            float efficiency = calculateToolEfficiency(stack, toolType);
            if (efficiency > bestEfficiency) {
                bestEfficiency = efficiency;
                bestTool = stack;
            }
        }

        return bestTool;
    }

    /**
     * Calculates efficiency of a tool for a specific task type.
     */
    private float calculateToolEfficiency(ItemStack tool, String toolType) {
        if (tool.isEmpty()) return 0;

        String itemName = tool.getItem().toString().toLowerCase();
        boolean isRightType = itemName.contains(toolType.toLowerCase());

        if (!isRightType) return 0;

        if (itemName.contains("netherite")) return 9.0f;
        if (itemName.contains("diamond")) return 8.0f;
        if (itemName.contains("iron")) return 6.0f;
        if (itemName.contains("stone")) return 4.0f;
        if (itemName.contains("gold")) return 12.0f;
        if (itemName.contains("wooden")) return 2.0f;

        return 1.0f;
    }

    /**
     * Auto-refills an item in the hotbar when it runs out.
     */
    public boolean refillHotbarSlot(int hotbarSlot) {
        if (isNullCheck() || hotbarSlot < 0 || hotbarSlot > 8) {
            return false;
        }

        ItemStack currentStack = mc.player.getInventory().getStack(hotbarSlot);

        if (!currentStack.isEmpty()) {
            return false;
        }

        ItemStack lastItem = mc.player.getInventory().getStack(hotbarSlot + 36);
        if (lastItem.isEmpty()) {
            return false;
        }

        Item itemToRefill = lastItem.getItem();
        List<Integer> availableSlots = getAllSlotsWithItem(itemToRefill);

        for (int slot : availableSlots) {
            if (slot >= 9 && slot < 36) {
                swapSlots(slot, hotbarSlot);
                return true;
            }
        }

        return false;
    }

    /**
     * Drops all items of a specific type.
     */
    public void dropAllItems(Item itemToDrop) {
        if (isNullCheck()) return;

        List<Integer> slots = getAllSlotsWithItem(itemToDrop);
        for (int slot : slots) {
            mc.player.dropItem(mc.player.getInventory().getStack(slot), true);
        }

        refreshItemCache();
    }

    /**
     * Gets the first empty slot in the inventory
     */
    public int getFirstEmptySlot() {
        if (isNullCheck()) return -1;

        for (int i = 0; i < mc.player.getInventory().size(); i++) {
            if (mc.player.getInventory().getStack(i).isEmpty()) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Counts total empty slots in inventory
     */
    public int getEmptySlotsCount() {
        if (isNullCheck()) return 0;

        int count = 0;
        for (int i = 0; i < mc.player.getInventory().size(); i++) {
            if (mc.player.getInventory().getStack(i).isEmpty()) {
                count++;
            }
        }
        return count;
    }

    /**
     * Checks if the inventory is full
     */
    public boolean isInventoryFull() {
        return getEmptySlotsCount() == 0;
    }

}
