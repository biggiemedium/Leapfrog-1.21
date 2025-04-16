package dev.px.leapfrog.Module.Impl.Combat;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Setting.Impl.SubMode;
import dev.px.leapfrog.Util.Game.Item.EnchantmentUtil;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;

import java.util.PriorityQueue;
import java.util.Queue;

@Module.ModuleInterface(name = "Auto Armor", type = Type.Combat, description = "Puts on armour for you")
public class AutoArmor extends Module {

    private final Queue<ArmorSlot> helmet = new PriorityQueue<>();
    private final Queue<ArmorSlot> chestplate = new PriorityQueue<>();
    private final Queue<ArmorSlot> leggings = new PriorityQueue<>();
    private final Queue<ArmorSlot> boots = new PriorityQueue<>();

    public ModeSetting priority = new ModeSetting("Priority", this)
            .add(new SubMode("Blast"))
            .add(new SubMode("Protection"))
            .add(new SubMode("Projectile"))
            .setDefault("Blast");

    public NumberSetting minDurability = new NumberSetting("Min Durability %", this, 0, 0, 20, 0);
    public BooleanSetting elytraPriority = new BooleanSetting("ElytraPriority", this, true);
    public BooleanSetting blastLeggings = new BooleanSetting("Leggings-BlastPriority", this, true);
    public BooleanSetting noBinding = new BooleanSetting("NoBinding", this, true);
    public BooleanSetting inventory = new BooleanSetting("AllowInventory", this, false);

    @Subscribe
    public void onTick(PlayerTickEvent event) {
        if(isNullCheck()) return;
        if (mc.currentScreen != null && !(mc.currentScreen instanceof InventoryScreen && inventory.getValue())) {
            return;
        }

        helmet.clear();
        chestplate.clear();
        leggings.clear();
        boots.clear();

        for (int j = 9; j < 45; j++) {
            ItemStack stack = mc.player.getInventory().getStack(j);
            if (stack.isEmpty() || !(stack.getItem() instanceof ArmorItem armor)) {
                continue;
            }
            if(mc.world.getRegistryManager().get(RegistryKeys.ENCHANTMENT).getEntry(Enchantments.BINDING_CURSE).isPresent()) {
                if (noBinding.getValue() && EnchantmentHelper.getLevel(mc.world.getRegistryManager().get(RegistryKeys.ENCHANTMENT).getEntry(Enchantments.BINDING_CURSE).get(), stack) > 0) {
                    continue;
                }
            }
            int index = armor.getSlotType().getEntitySlotId();
            float dura = (stack.getMaxDamage() - stack.getDamage()) / (float) stack.getMaxDamage() * 100f;
            if (dura < minDurability.getValue().floatValue()) {
                continue;
            }
            ArmorSlot data = new ArmorSlot(index, j, stack);
            switch (index) {
                case 0 -> helmet.add(data);
                case 1 -> chestplate.add(data);
                case 2 -> leggings.add(data);
                case 3 -> boots.add(data);
            }
        }

        for (int i = 0; i < 4; i++) {
            ItemStack armorStack = mc.player.getInventory().getArmorStack(i);
            if (elytraPriority.getValue() && armorStack.getItem() == Items.ELYTRA) {
                continue;
            }
            float armorDura = 100f;
            if (!armorStack.isEmpty()) {
                armorDura = (armorStack.getMaxDamage() - armorStack.getDamage()) / (float) armorStack.getMaxDamage() * 100f;
            }
            if (!armorStack.isEmpty() && armorDura >= minDurability.getValue().floatValue()) {
                continue;
            }

            switch (i) {
                case 0 -> {
                    if (!helmet.isEmpty()) {
                        ArmorSlot helmetSlot = helmet.poll();
                        swapArmor(helmetSlot.getType(), helmetSlot.getSlot());
                    }
                }
                case 1 -> {
                    if (!chestplate.isEmpty()) {
                        ArmorSlot chestSlot = chestplate.poll();
                        swapArmor(chestSlot.getType(), chestSlot.getSlot());
                    }
                }
                case 2 -> {
                    if (!leggings.isEmpty()) {
                        ArmorSlot leggingsSlot = leggings.poll();
                        swapArmor(leggingsSlot.getType(), leggingsSlot.getSlot());
                    }
                }
                case 3 -> {
                    if (!boots.isEmpty()) {
                        ArmorSlot bootsSlot = boots.poll();
                        swapArmor(bootsSlot.getType(), bootsSlot.getSlot());
                    }
                }
            }
        }

    }

    public void swapArmor(int armorSlot, int slot) {
        ItemStack stack = mc.player.getInventory().getArmorStack(armorSlot);
        //
        armorSlot = 8 - armorSlot;
        Leapfrog.INVENTORY.pickupSlot(slot);
        boolean rt = !stack.isEmpty();
        Leapfrog.INVENTORY.pickupSlot(armorSlot);
        if (rt) {
            Leapfrog.INVENTORY.pickupSlot(slot);
        }
    }

    public class ArmorSlot implements Comparable<ArmorSlot> {
        //
        private final int armorType;
        private final int slot;
        private final ItemStack armorStack;

        public ArmorSlot(int armorType, int slot, ItemStack armorStack) {
            this.armorType = armorType;
            this.slot = slot;
            this.armorStack = armorStack;
        }

        @Override
        public int compareTo(ArmorSlot other) {
            if (armorType != other.armorType) {
                return 0;
            }
            final ItemStack otherStack = other.getArmorStack();
            ArmorItem armorItem = (ArmorItem) armorStack.getItem();
            ArmorItem otherItem = (ArmorItem) otherStack.getItem();
            int durabilityDiff = armorItem.getMaterial().value().getProtection(armorItem.getType())
                    - otherItem.getMaterial().value().getProtection(otherItem.getType());
            if (durabilityDiff != 0) {
                return durabilityDiff;
            }
            Enchantment enchantment = getEnchantmentBySubMode(priority.getValue().getName());

            if (blastLeggings.getValue() && armorType == 2
                    && hasEnchantment(mc.world.getRegistryManager().get(RegistryKeys.ENCHANTMENT).getEntry(Enchantments.BLAST_PROTECTION).get().value())) {
                return -1;
            }
            if (hasEnchantment(enchantment)) {
                return other.hasEnchantment(enchantment) ? 0 : -1;
            } else {
                return other.hasEnchantment(enchantment) ? 1 : 0;
            }
        }

        /**
         * Gets the appropriate enchantment based on the selected mode
         *
         * @param modeName The name of the currently selected mode
         * @return The corresponding enchantment
         */
        private Enchantment getEnchantmentBySubMode(String modeName) {
            return switch (modeName) {
                case "Blast" -> mc.world.getRegistryManager().get(RegistryKeys.ENCHANTMENT).getEntry(Enchantments.BLAST_PROTECTION).get().value();
                case "Protection" -> mc.world.getRegistryManager().get(RegistryKeys.ENCHANTMENT).getEntry(Enchantments.PROTECTION).get().value();
                case "Projectile" -> mc.world.getRegistryManager().get(RegistryKeys.ENCHANTMENT).getEntry(Enchantments.PROJECTILE_PROTECTION).get().value();
                default -> mc.world.getRegistryManager().get(RegistryKeys.ENCHANTMENT).getEntry(Enchantments.PROTECTION).get().value();
            };
        }

        public boolean hasEnchantment(Enchantment enchantment) {
            Object2IntMap<Enchantment> enchants = EnchantmentUtil.getEnchantments(armorStack);
            return enchants.containsKey(enchantment);
        }

        public ItemStack getArmorStack() {
            return armorStack;
        }

        public int getType() {
            return armorType;
        }

        public int getSlot() {
            return slot;
        }
    }
    public enum Priority {
        BLAST_PROTECTION(Enchantments.BLAST_PROTECTION),
        PROTECTION(Enchantments.PROTECTION),
        PROJECTILE_PROTECTION(Enchantments.PROJECTILE_PROTECTION);

        private final RegistryKey<Enchantment> enchantmentKey;

        Priority(RegistryKey<Enchantment> enchantmentKey) {
            this.enchantmentKey = enchantmentKey;
        }

        public Enchantment getEnchantment() {
            // This would need to be updated to use AutoArmor's enchantmentRegistry field
            // But that would require restructuring your code
            throw new UnsupportedOperationException("Registry lookup needed");
        }
    }
}
