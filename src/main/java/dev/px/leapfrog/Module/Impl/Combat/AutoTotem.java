package dev.px.leapfrog.Module.Impl.Combat;

import com.google.common.collect.Lists;
import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Setting.Impl.SubMode;
import dev.px.leapfrog.Util.Entity.PlayerUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.*;
import net.minecraft.screen.slot.SlotActionType;

import java.util.List;

/**
 * @author xgraza
 * @since 1.0
 */
@Module.ModuleInterface(name = "Auto Totem", type = Type.Combat, description = "Automatically puts totem in offhand")
public class AutoTotem extends Module {

    // The player inventory sync ID
    private static final int INVENTORY_SYNC_ID = 0;
    private static final List<Item> HOTBAR_ITEMS = List.of(Items.TOTEM_OF_UNDYING,
            Items.GOLDEN_APPLE, Items.ENCHANTED_GOLDEN_APPLE);

    private int lastSlot;

    public AutoTotem() {

    }

    private ModeSetting itemConfig = new ModeSetting("Item", this)
            .add(new SubMode("Totem"))
            .add(new SubMode("Crystal"))
            .add(new SubMode("Gapple"))
            .setDefault("Totem");
    private NumberSetting healthConfig = new NumberSetting("Health fallback", this, 14, 0, 20, 0);
    private BooleanSetting gappleConfig = new BooleanSetting("Gap on use", this, false);
    private BooleanSetting fastConfig = new BooleanSetting("Fast Swap", this, false);


    @Override
    protected void onEnable() {
        super.onEnable();
        lastSlot = -1;
    }

    @Override
    protected void onDisable() {
        super.onDisable();
    }

    @Subscribe
    public void onTick(PlayerTickEvent event) {
        if (mc.currentScreen != null)
        {
            return;
        }
        if(isNullCheck()) return;

        // Get the item to wield in our offhand, and make sure we are already not holding the item
        final Item itemToWield = getItemToWield();
        if (PlayerUtil.isHolding(itemToWield)) {
            return;
        }
        // Find the item in our inventory
        final int itemSlot = getSlotFor(itemToWield);
        if (itemSlot != -1)
        {
            if (itemSlot < 9) {
                lastSlot = itemSlot;
            }
            // Do another quick swap (equivalent to hovering over an item & pressing F)
            if (fastConfig.getValue()) {
                mc.interactionManager.clickSlot(INVENTORY_SYNC_ID,
                        itemSlot < 9 ? itemSlot + 36 : itemSlot, 40, SlotActionType.SWAP, mc.player);
            } else {
                mc.interactionManager.clickSlot(INVENTORY_SYNC_ID, itemSlot < 9 ? itemSlot + 36 : itemSlot, 0, SlotActionType.PICKUP, mc.player);
                mc.interactionManager.clickSlot(INVENTORY_SYNC_ID, 45, 0, SlotActionType.PICKUP, mc.player);
                if (!mc.player.currentScreenHandler.getCursorStack().isEmpty()) {
                    mc.interactionManager.clickSlot(INVENTORY_SYNC_ID,
                            itemSlot < 9 ? itemSlot + 36 : itemSlot, 0, SlotActionType.PICKUP, mc.player);
                }
            }
        }
    }

    private int getSlotFor(final Item item)
    {
        if (lastSlot != -1 && item.equals(mc.player.getInventory().getStack(lastSlot).getItem())) {
            int slot = lastSlot;
            lastSlot = -1;
            return slot;
        }
        // Only take totems from the hotbar
        final int startSlot = HOTBAR_ITEMS.contains(item) ? 0 : 9;
        // Search through our inventory
        for (int slot = 35; slot >= startSlot; slot--) {
            final ItemStack itemStack = mc.player.getInventory().getStack(slot);
            if (!itemStack.isEmpty() && itemStack.getItem().equals(item)) {
                return slot;
            }
        }
        return -1;
    }

    private Item getItemToWield()
    {
        // If the player's health (+absorption) falls below the "safe" amount, equip a totem
        final float health = PlayerUtil.getHealth(mc.player);
        if (health <= healthConfig.getValue().floatValue())
        {
            return Items.TOTEM_OF_UNDYING;
        }
        // Check fall damage
        if (PlayerUtil.computeFallDamage(mc.player.fallDistance, 1.0f) + 0.5f > mc.player.getHealth())
        {
            return Items.TOTEM_OF_UNDYING;
        }

        // If offhand gap is enabled & the use key is pressed down, equip a golden apple.
        if (gappleConfig.getValue() && mc.options.useKey.isPressed() && (mc.player.getMainHandStack().getItem() instanceof SwordItem
                || mc.player.getMainHandStack().getItem() instanceof TridentItem || mc.player.getMainHandStack().getItem() instanceof AxeItem)) {
            return getGoldenAppleType();
        }
        if(itemConfig.getValue().getName().equalsIgnoreCase("Totem")) {
            return Items.TOTEM_OF_UNDYING;
        } else if(itemConfig.getValue().getName().equalsIgnoreCase("Crystal")) {
            return Items.END_CRYSTAL;
        } else if(itemConfig.getValue().getName().equalsIgnoreCase("Gapple")) {
            return Items.ENCHANTED_GOLDEN_APPLE;
        } else {
            return Items.TOTEM_OF_UNDYING;
        }
    }

    private Item getGoldenAppleType()
    {
        return Items.ENCHANTED_GOLDEN_APPLE;
    }

    @Override
    public String getMetaData() {
        return String.valueOf(Leapfrog.INVENTORY.count(Items.TOTEM_OF_UNDYING));
    }
}
