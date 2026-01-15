package dev.px.leapfrog.Util.Game.Item;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;

import java.util.Map;

public class EnchantmentUtil {

    public static int getLevel(ItemStack stack, RegistryKey<Enchantment> enchantmentRegistryKey) {
        if (!stack.getComponents().contains(DataComponentTypes.ENCHANTMENTS)) {
            return 0;
        }
        for (Object2IntMap.Entry<RegistryEntry<Enchantment>> e : stack.getComponents()
                .get(DataComponentTypes.ENCHANTMENTS).getEnchantmentEntries()) {
            if (e.getKey().getKey().isPresent() && e.getKey().getKey().get().equals(enchantmentRegistryKey)) {
                return e.getIntValue();
            }
        }
        return 0;
    }


    /**
     * Gets all enchantments on an item stack
     * @param itemStack the item stack to check
     * @return a map of enchantments to their levels
     */
    public static Object2IntMap<Enchantment> getEnchantments(ItemStack itemStack) {
        Object2IntMap<Enchantment> enchants = new Object2IntOpenHashMap<>();

        ItemEnchantmentsComponent enchantmentsComponent = itemStack.getEnchantments();
        if (enchantmentsComponent != null) {
            for (Object2IntMap.Entry<RegistryEntry<Enchantment>> entry : enchantmentsComponent.getEnchantmentEntries()) {
                Enchantment enchantment = entry.getKey().value();
                enchants.put(enchantment, entry.getIntValue());
            }
        }

        return enchants;
    }

}
