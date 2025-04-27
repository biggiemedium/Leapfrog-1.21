package dev.px.leapfrog.Event.Player;

import dev.px.leapfrog.Event.Event;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;

public class PlayerCurseOfBindingEvent extends Event {

    private final PlayerEntity player;
    private final ItemStack itemStack;
    private final Slot slot;

    /**
     * Creates a new BindingCurseEvent
     *
     * @param player The player attempting to remove the cursed item
     * @param itemStack The cursed item being removed
     * @param slot The slot containing the cursed item
     */
    public PlayerCurseOfBindingEvent(PlayerEntity player, ItemStack itemStack, Slot slot) {
        super();
        this.player = player;
        this.itemStack = itemStack;
        this.slot = slot;
    }

    /**
     * Gets the player attempting to remove the cursed item
     *
     * @return The player
     */
    public PlayerEntity getPlayer() {
        return player;
    }

    /**
     * Gets the cursed item being removed
     *
     * @return The item stack
     */
    public ItemStack getItemStack() {
        return itemStack;
    }

    /**
     * Gets the slot containing the cursed item
     *
     * @return The slot
     */
    public Slot getSlot() {
        return slot;
    }

}
