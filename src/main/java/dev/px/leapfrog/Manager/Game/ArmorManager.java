package dev.px.leapfrog.Manager.Game;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Network.Packet.PacketReceiveEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.Game.Item.EnchantmentUtil;
import dev.px.leapfrog.Util.Global;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;


public class ArmorManager implements Global {

    private final InventoryManager inventoryManager;

    // Track armor slots for change detection
    private final ItemStack[] cachedArmorSlots = new ItemStack[4];

    public ArmorManager(InventoryManager inventoryManager) {
        this.inventoryManager = inventoryManager;
        Leapfrog.EVENT_BUS.register(this);
        initializeCache();
    }

    @Subscribe
    public void onPacketReceive(PacketReceiveEvent event) {
        if (event.getPacket() instanceof ScreenHandlerSlotUpdateS2CPacket packet) {
            // Update cache when armor slots change (slots 5-8 in screen handler)
            if (packet.getSlot() >= 5 && packet.getSlot() <= 8) {
                updateArmorCache();
            }
        }
    }

    /**
     * Initializes the armor cache with current armor slots
     */
    private void initializeCache() {
        if (mc.player == null) return;
        for (int i = 0; i < 4; i++) {
            cachedArmorSlots[i] = mc.player.getInventory().getArmorStack(i).copy();
        }
    }

    /**
     * Updates the cached armor slots to match current state
     */
    private void updateArmorCache() {
        if (mc.player == null) return;
        for (int i = 0; i < 4; i++) {
            cachedArmorSlots[i] = mc.player.getInventory().getArmorStack(i).copy();
        }
    }

    /**
     * Equips the best armor piece for the specified slot from inventory
     *
     * @param armorSlotIndex       the armor slot index (0=boots, 1=leggings, 2=chestplate, 3=helmet)
     * @param priorityEnchantment  the enchantment to prioritize (can be null)
     * @param minDurabilityPercent minimum durability percentage required (0-100)
     * @param allowElytra          whether to allow elytra in chestplate slot
     * @param noBinding            whether to avoid curse of binding items
     * @return true if armor was equipped, false otherwise
     */
    public boolean equipBestArmor(int armorSlotIndex, Enchantment priorityEnchantment,
                                  float minDurabilityPercent, boolean allowElytra, boolean noBinding) {
        if (armorSlotIndex < 0 || armorSlotIndex > 3) return false;

        // Check if current armor is elytra and we want to preserve it
        ItemStack currentArmor = mc.player.getInventory().getArmorStack(armorSlotIndex);
        if (allowElytra && armorSlotIndex == 1 && currentArmor.getItem() == Items.ELYTRA) {
            return false;
        }

        // Find best armor in inventory
        int bestSlot = findBestArmorInInventory(armorSlotIndex, priorityEnchantment,
                minDurabilityPercent, noBinding);

        if (bestSlot == -1) return false;

        ItemStack bestArmor = mc.player.getInventory().getStack(bestSlot);

        // Check if we should replace current armor
        if (shouldReplaceArmor(currentArmor, bestArmor, armorSlotIndex, priorityEnchantment, minDurabilityPercent)) {
            equipArmor(armorSlotIndex, bestSlot);
            return true;
        }

        return false;
    }

    /**
     * Equips armor from inventory slot to armor slot
     *
     * @param armorSlotIndex the armor slot index (0=boots, 1=leggings, 2=chestplate, 3=helmet)
     * @param inventorySlot  the inventory slot containing the armor
     */
    public void equipArmor(int armorSlotIndex, int inventorySlot) {
        ItemStack currentArmor = mc.player.getInventory().getArmorStack(armorSlotIndex);
        int screenHandlerSlot = 8 - armorSlotIndex; // Convert to screen handler slot

        inventoryManager.pickupSlot(inventorySlot);
        inventoryManager.pickupSlot(screenHandlerSlot);

        // If there was armor in the slot, place it back in inventory
        if (!currentArmor.isEmpty()) {
            inventoryManager.pickupSlot(inventorySlot);
        }
    }

    /**
     * Finds the best armor piece for the given slot in the player's inventory
     *
     * @param armorSlotIndex       the armor slot index (0=boots, 1=leggings, 2=chestplate, 3=helmet)
     * @param priorityEnchantment  the enchantment to prioritize (can be null)
     * @param minDurabilityPercent minimum durability percentage required
     * @param noBinding            whether to avoid curse of binding items
     * @return the inventory slot index, or -1 if none found
     */
    private int findBestArmorInInventory(int armorSlotIndex, Enchantment priorityEnchantment,
                                         float minDurabilityPercent, boolean noBinding) {
        List<ArmorSlotData> armorPieces = new ArrayList<>();

        // Search inventory (slots 9-44)
        for (int i = 9; i < 45; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.isEmpty() || !(stack.getItem() instanceof ArmorItem armorItem)) {
                continue;
            }

            // Check if armor matches the slot type
            if (armorItem.getSlotType().getEntitySlotId() != armorSlotIndex) {
                continue;
            }

            // Check for curse of binding
            if (noBinding && hasBindingCurse(stack)) {
                continue;
            }

            // Check durability
            float durability = getDurabilityPercent(stack);
            if (durability < minDurabilityPercent) {
                continue;
            }

            armorPieces.add(new ArmorSlotData(armorSlotIndex, i, stack));
        }

        if (armorPieces.isEmpty()) return -1;

        // Sort by priority and return best
        return armorPieces.stream()
                .max(new ArmorComparator(priorityEnchantment))
                .map(ArmorSlotData::getSlot)
                .orElse(-1);
    }

    /**
     * Determines if current armor should be replaced with new armor
     *
     * @param currentArmor         the current armor equipped
     * @param newArmor             the potential replacement armor
     * @param armorSlotIndex       the armor slot index
     * @param priorityEnchantment  the enchantment to prioritize
     * @param minDurabilityPercent minimum durability percentage
     * @return true if armor should be replaced
     */
    private boolean shouldReplaceArmor(ItemStack currentArmor, ItemStack newArmor,
                                       int armorSlotIndex, Enchantment priorityEnchantment,
                                       float minDurabilityPercent) {
        // Always replace if slot is empty
        if (currentArmor.isEmpty()) return true;

        // Check if current armor meets durability requirement
        float currentDurability = getDurabilityPercent(currentArmor);

        // If current armor is below durability threshold, replace it
        if (currentDurability < minDurabilityPercent) {
            return true;
        }

        // Current armor meets durability - compare quality
        ArmorSlotData current = new ArmorSlotData(armorSlotIndex, -1, currentArmor);
        ArmorSlotData newData = new ArmorSlotData(armorSlotIndex, -1, newArmor);
        ArmorComparator comparator = new ArmorComparator(priorityEnchantment);

        // Replace if new armor is better (comparator returns positive if newData > current)
        return comparator.compare(newData, current) > 0;
    }

    /**
     * Calculates the durability percentage of an item stack
     *
     * @param stack the item stack
     * @return durability percentage (0-100)
     */
    public float getDurabilityPercent(ItemStack stack) {
        if (!stack.isDamageable()) return 100f;
        return (stack.getMaxDamage() - stack.getDamage()) / (float) stack.getMaxDamage() * 100f;
    }

    /**
     * Checks if an item has curse of binding
     *
     * @param stack the item stack to check
     * @return true if item has curse of binding
     */
    private boolean hasBindingCurse(ItemStack stack) {
        Optional<RegistryEntry.Reference<Enchantment>> bindingCurse =
                mc.world.getRegistryManager().get(RegistryKeys.ENCHANTMENT).getEntry(Enchantments.BINDING_CURSE);

        if (bindingCurse.isEmpty()) return false;

        return EnchantmentUtil.getLevel(stack, Enchantments.BINDING_CURSE) > 0;
    }

    /**
     * Gets the armor piece in the specified slot
     *
     * @param armorSlotIndex the armor slot index (0=boots, 1=leggings, 2=chestplate, 3=helmet)
     * @return the armor ItemStack, or empty stack if none
     */
    public ItemStack getArmorInSlot(int armorSlotIndex) {
        if (armorSlotIndex < 0 || armorSlotIndex > 3) return ItemStack.EMPTY;
        return mc.player.getInventory().getArmorStack(armorSlotIndex);
    }

    /**
     * Counts the total number of armor pieces of a specific type in inventory and armor slots
     *
     * @param item the armor item to count
     * @return the total count
     */
    public int countArmor(Item item) {
        if (!(item instanceof ArmorItem)) return 0;

        int count = 0;

        // Check inventory
        for (int i = 0; i < 36; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.getItem() == item) {
                count += stack.getCount();
            }
        }

        // Check armor slots
        for (int i = 0; i < 4; i++) {
            ItemStack stack = mc.player.getInventory().getArmorStack(i);
            if (stack.getItem() == item) {
                count += stack.getCount();
            }
        }

        return count;
    }

    /**
     * Checks if any armor slot is empty
     *
     * @return true if at least one armor slot is empty
     */
    public boolean hasEmptyArmorSlot() {
        for (int i = 0; i < 4; i++) {
            if (mc.player.getInventory().getArmorStack(i).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks if all armor slots are filled
     *
     * @return true if all armor slots have items
     */
    public boolean hasFullArmor() {
        return !hasEmptyArmorSlot();
    }

    /**
     * Gets the total armor points the player currently has equipped
     *
     * @return the total armor value
     */
    public int getTotalArmorValue() {
        int total = 0;
        for (int i = 0; i < 4; i++) {
            ItemStack stack = mc.player.getInventory().getArmorStack(i);
            if (stack.getItem() instanceof ArmorItem armorItem) {
                total += armorItem.getMaterial().value().getProtection(armorItem.getType());
            }
        }
        return total;
    }

    /**
     * Gets the cached armor stack for the given slot
     *
     * @param armorSlotIndex the armor slot index (0=boots, 1=leggings, 2=chestplate, 3=helmet)
     * @return the cached armor ItemStack
     */
    public ItemStack getCachedArmor(int armorSlotIndex) {
        if (armorSlotIndex < 0 || armorSlotIndex > 3) return ItemStack.EMPTY;
        return cachedArmorSlots[armorSlotIndex];
    }

    /**
     * Checks if armor in the given slot has changed since last cache update
     *
     * @param armorSlotIndex the armor slot index (0=boots, 1=leggings, 2=chestplate, 3=helmet)
     * @return true if armor changed
     */
    public boolean hasArmorChanged(int armorSlotIndex) {
        if (armorSlotIndex < 0 || armorSlotIndex > 3) return false;
        ItemStack current = mc.player.getInventory().getArmorStack(armorSlotIndex);
        return !ItemStack.areEqual(current, cachedArmorSlots[armorSlotIndex]);
    }

    /**
     * Checks if an armor piece has a specific enchantment
     *
     * @param stack       the armor stack
     * @param enchantment the enchantment to check for
     * @return true if the armor has the enchantment
     */
    public boolean hasEnchantment(ItemStack stack, Enchantment enchantment) {
        Object2IntMap<Enchantment> enchants = EnchantmentUtil.getEnchantments(stack);
        return enchants.containsKey(enchantment);
    }

    /**
     * Gets the level of a specific enchantment on an armor piece
     *
     * @param stack       the armor stack
     * @param enchantment the enchantment
     * @return the enchantment level, or 0 if not present
     */
    public int getEnchantmentLevel(ItemStack stack, Enchantment enchantment) {
        Object2IntMap<Enchantment> enchants = EnchantmentUtil.getEnchantments(stack);
        return enchants.getOrDefault(enchantment, 0);
    }

    /**
     * Internal class to represent an armor slot with its data
     */
    private static class ArmorSlotData {
        private final int armorType;
        private final int slot;
        private final ItemStack armorStack;

        public ArmorSlotData(int armorType, int slot, ItemStack armorStack) {
            this.armorType = armorType;
            this.slot = slot;
            this.armorStack = armorStack;
        }

        public int getArmorType() {
            return armorType;
        }

        public int getSlot() {
            return slot;
        }

        public ItemStack getArmorStack() {
            return armorStack;
        }
    }

    /**
     * Comparator for armor pieces based on protection, enchantments, and durability
     */
    private class ArmorComparator implements Comparator<ArmorSlotData> {
        private final Enchantment priorityEnchantment;

        public ArmorComparator(Enchantment priorityEnchantment) {
            this.priorityEnchantment = priorityEnchantment;
        }

        @Override
        public int compare(ArmorSlotData a1, ArmorSlotData a2) {
            if (a1.getArmorType() != a2.getArmorType()) {
                return 0;
            }

            ItemStack stack1 = a1.getArmorStack();
            ItemStack stack2 = a2.getArmorStack();
            ArmorItem armor1 = (ArmorItem) stack1.getItem();
            ArmorItem armor2 = (ArmorItem) stack2.getItem();

            // Compare base armor protection
            int protectionDiff = armor1.getMaterial().value().getProtection(armor1.getType())
                    - armor2.getMaterial().value().getProtection(armor2.getType());

            if (protectionDiff != 0) {
                return protectionDiff;
            }

            // Compare priority enchantment
            if (priorityEnchantment != null) {
                boolean has1 = hasEnchantment(stack1, priorityEnchantment);
                boolean has2 = hasEnchantment(stack2, priorityEnchantment);

                if (has1 && !has2) return 1;
                if (!has1 && has2) return -1;
            }

            return 0;
        }
    }
}