package dev.px.leapfrog.Module. Impl. Combat;

import com.google.common.eventbus.Subscribe;
import dev. px.leapfrog.Event.Game.KeyPressEvent;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px. leapfrog. Leapfrog;
import dev.px.leapfrog. Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting. Impl.*;
import dev.px.leapfrog.Setting.SettingGroup;
import dev.px.leapfrog. Util.ADT. Bind;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.enchantment. Enchantment;
import net. minecraft.enchantment. Enchantments;
import net. minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.RegistryKeys;
import org.lwjgl.glfw.GLFW;

@Module.ModuleInterface(name = "Auto Armor", type = Type.Combat, description = "Puts on armour for you")
public class AutoArmor extends Module {

    SettingGroup slotGroup = new SettingGroup("Slot Enchantment", this);
    public ModeSetting helmet = new ModeSetting("Helmet", slotGroup)
            .add(new SubMode("Blast"))
            .add(new SubMode("Protection"))
            .add(new SubMode("Projectile"))
            .setDefault("Protection");

    public ModeSetting chestplate = new ModeSetting("Chestplate", slotGroup)
            .add(new SubMode("Blast"))
            .add(new SubMode("Protection"))
            .add(new SubMode("Projectile"))
            .setDefault("Protection");

    public ModeSetting leggings = new ModeSetting("Leggings", slotGroup)
            .add(new SubMode("Blast"))
            .add(new SubMode("Protection"))
            .add(new SubMode("Projectile"))
            .setDefault("Blast");

    public ModeSetting boots = new ModeSetting("Boots", slotGroup)
            .add(new SubMode("Blast"))
            .add(new SubMode("Protection"))
            .add(new SubMode("Projectile"))
            .setDefault("Protection");

    public NumberSetting minDurability = new NumberSetting("Min Durability %", this, 0, 0, 20, 0);
    public BooleanSetting elytraPriority = new BooleanSetting("ElytraPriority", this, true);
    public BooleanSetting noBinding = new BooleanSetting("NoBinding", this, true);
    public BooleanSetting inventory = new BooleanSetting("AllowInventory", this, false);
    public BindSetting elytraSwapKey = new BindSetting("ElytraSwap", this, new Bind(GLFW.GLFW_KEY_UNKNOWN));

    private int autoArmorCooldown = 0;

    @Subscribe
    public void onTick(PlayerTickEvent event) {
        if (isNullCheck()) return;

        if (mc.currentScreen != null && !(mc.currentScreen instanceof InventoryScreen && inventory.getValue())) {
            return;
        }

        // Handle auto-armor cooldown
        if (autoArmorCooldown > 0) {
            autoArmorCooldown--;
            return;
        }

        // Auto-equip armor for each slot
        for (int i = 0; i < 4; i++) {
            ItemStack armorStack = mc.player.getInventory().getArmorStack(i);

            // Skip if elytra priority is enabled and chestplate slot has elytra
            if (elytraPriority.getValue() && i == 2 && armorStack.getItem() == Items.ELYTRA) {
                continue;
            }

            // Get priority enchantment for this specific armor slot
            Enchantment priorityEnchantment = getPriorityEnchantmentForSlot(i);

            // Try to equip better armor
            boolean equipped = Leapfrog. ARMOR. equipBestArmor(
                    i,
                    priorityEnchantment,
                    minDurability.getValue().floatValue(),
                    elytraPriority.getValue(),
                    noBinding.getValue()
            );

            // If we equipped something, add a small delay before next slot
            if (equipped) {
                autoArmorCooldown = 2;
                return;
            }
        }
    }

    @Subscribe
    public void onKeyPressed(KeyPressEvent event) {
        if (isNullCheck()) return;

        // Check if the elytra swap key was pressed
        if (elytraSwapKey.getValue().getBind() == event.getKey()) {
            handleElytraSwap();
            autoArmorCooldown = 10; // 10 tick cooldown to prevent interference
        }
    }

    /**
     * Gets the priority enchantment for a specific armor slot based on settings
     * @param armorSlotIndex the armor slot index (0=boots, 1=leggings, 2=chestplate, 3=helmet)
     * @return The priority enchantment for that slot
     */
    private Enchantment getPriorityEnchantmentForSlot(int armorSlotIndex) {
        String modeName = switch (armorSlotIndex) {
            case 0 -> boots.getValue().getName();
            case 1 -> leggings.getValue().getName();
            case 2 -> chestplate.getValue().getName();
            case 3 -> helmet. getValue().getName();
            default -> "Protection";
        };

        return getEnchantmentByName(modeName);
    }

    /**
     * Handles swapping between chestplate and elytra
     */
    private void handleElytraSwap() {
        if (isNullCheck()) return;

        // Chestplate slot is index 2 (0=boots, 1=leggings, 2=chestplate, 3=helmet)
        ItemStack currentChest = mc.player.getInventory().getArmorStack(2);

        if (currentChest.getItem() == Items.ELYTRA) {
            // Currently wearing elytra, swap to best chestplate
            swapToChestplate();
        } else {
            // Currently wearing chestplate (or nothing), swap to elytra
            swapToElytra();
        }
    }

    /**
     * Swaps current chestplate for elytra from inventory
     */
    private void swapToElytra() {
        // Find elytra in inventory
        int elytraSlot = findItemInInventory(Items.ELYTRA);

        if (elytraSlot == -1) {
            return; // No elytra found
        }

        // Perform swap - chestplate is armor slot index 2
        Leapfrog.ARMOR. equipArmor(2, elytraSlot);
    }

    /**
     * Swaps current elytra for best chestplate from inventory
     */
    private void swapToChestplate() {
        // Find best chestplate in inventory
        int chestplateSlot = findBestChestplateInInventory();

        if (chestplateSlot == -1) {
            return; // No chestplate found
        }

        // Perform swap - chestplate is armor slot index 2
        Leapfrog. ARMOR.equipArmor(2, chestplateSlot);
    }

    /**
     * Finds the best chestplate in inventory
     * @return inventory slot index, or -1 if none found
     */
    private int findBestChestplateInInventory() {
        int bestSlot = -1;
        int bestProtection = -1;

        for (int i = 9; i < 45; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);

            if (stack.isEmpty() || !(stack.getItem() instanceof ArmorItem armorItem)) {
                continue;
            }

            // Check if it's a chestplate (slot type 2)
            if (armorItem.getSlotType().getEntitySlotId() != 2) {
                continue;
            }

            // Check durability
            float durability = Leapfrog.ARMOR. getDurabilityPercent(stack);
            if (durability < minDurability.getValue().floatValue()) {
                continue;
            }

            // Check for curse of binding
            if (noBinding.getValue() && mc.world. getRegistryManager().get(RegistryKeys.ENCHANTMENT)
                    .getEntry(Enchantments.BINDING_CURSE).isPresent()) {
                if (Leapfrog.ARMOR. hasEnchantment(stack,
                        mc.world.getRegistryManager().get(RegistryKeys. ENCHANTMENT)
                                . getEntry(Enchantments. BINDING_CURSE).get().value())) {
                    continue;
                }
            }

            // Compare protection
            int protection = armorItem.getMaterial().value().getProtection(armorItem.getType());
            if (protection > bestProtection) {
                bestProtection = protection;
                bestSlot = i;
            }
        }

        return bestSlot;
    }

    /**
     * Finds a specific item in inventory
     * @param item the item to find
     * @return inventory slot index, or -1 if not found
     */
    private int findItemInInventory(net.minecraft.item.Item item) {
        for (int i = 9; i < 45; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.getItem() == item) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Gets the appropriate enchantment based on the mode name
     * @param modeName The name of the mode
     * @return The corresponding enchantment
     */
    private Enchantment getEnchantmentByName(String modeName) {
        return switch (modeName) {
            case "Blast" -> mc.world.getRegistryManager().get(RegistryKeys. ENCHANTMENT)
                    . getEntry(Enchantments. BLAST_PROTECTION).get().value();
            case "Protection" -> mc.world.getRegistryManager().get(RegistryKeys.ENCHANTMENT)
                    .getEntry(Enchantments.PROTECTION).get().value();
            case "Projectile" -> mc.world.getRegistryManager().get(RegistryKeys.ENCHANTMENT)
                    .getEntry(Enchantments.PROJECTILE_PROTECTION).get().value();
            default -> mc.world.getRegistryManager().get(RegistryKeys.ENCHANTMENT)
                    .getEntry(Enchantments.PROTECTION).get().value();
        };
    }

    @Override
    public void onDisable() {
        super.onDisable();
        autoArmorCooldown = 0;
    }
}