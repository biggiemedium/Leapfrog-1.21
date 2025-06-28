package dev.px.leapfrog.Manager.Game;


import com.google.common.collect.Lists;
import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Network.Packet.PacketReceiveEvent;
import dev.px.leapfrog.Event.Network.Packet.PacketSendEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Network.PacketUtil;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.s2c.play.UpdateSelectedSlotS2CPacket;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.collection.DefaultedList;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.stream.IntStream;

/**
 * @author Shoreline Client
 * Sorry for skidding but I don't think this client is going public so its fine
 */
public class InventoryManager implements Global {

    private int slot;

    public InventoryManager() {
        Leapfrog.EVENT_BUS.register(this);
    }

    @Subscribe
    public void onPacketSent(PacketSendEvent event) {
        if (event.getPacket() instanceof UpdateSelectedSlotC2SPacket packet) {
            slot = packet.getSelectedSlot();
        }
    }

    @Subscribe
    public void onPacketRecieve(PacketReceiveEvent event) {
        if (event.getPacket() instanceof UpdateSelectedSlotS2CPacket packet) {
            slot = packet.getSlot();
        }
    }

    /**
     * Sets the server slot via a {@link UpdateSelectedSlotC2SPacket}
     * @param barSlot the player hotbar slot 0-8
     * @see InventoryManager#setSlotForced(int)
     * @apiNote Method will not do anything if the slot provided is already the server slot
     */
    public void setSlot(final int barSlot) {
        if (slot != barSlot && PlayerInventory.isValidHotbarIndex(barSlot)) {
            setSlotForced(barSlot);
        }
    }

    /**
     * Sets the server & client slot
     * @param barSlot the player hotbar slot 0-8
     * @apiNote Method will not do anything if the slot provided is already the server slot
     * @see InventoryManager#setSlotForced(int)
     * @see InventoryManager#setSlot(int)
     */
    public void setClientSlot(final int barSlot) {
        if (mc.player.getInventory().selectedSlot != barSlot
                && PlayerInventory.isValidHotbarIndex(barSlot)) {
            mc.player.getInventory().selectedSlot = barSlot;
            setSlotForced(barSlot);
        }
    }

    /**
     * Sends a {@link UpdateSelectedSlotC2SPacket} without any slot chekcs
     * @param barSlot the player hotbar slot 0-8
     */
    public void setSlotForced(final int barSlot) {
        PacketUtil.sendPacket(new UpdateSelectedSlotC2SPacket(barSlot));
    }

    /**
     * Syncs the server slot to the client slot
     */
    public void syncToClient() {
        if (isDesynced()) {
            setSlotForced(mc.player.getInventory().selectedSlot);
        }
    }

    public boolean isDesynced() {
        return mc.player.getInventory().selectedSlot != slot;
    }

    public void closeScreen() {
        PacketUtil.sendPacket(new CloseHandledScreenC2SPacket(mc.player.currentScreenHandler.syncId));
    }

    /**
     * @param slot
     */
    public void pickupSlot(final int slot) {
        click(slot, 0, SlotActionType.PICKUP);
    }

    public void quickMove(final int slot) {
        click(slot, 0, SlotActionType.QUICK_MOVE);
    }

    /**
     * @param slot
     */
    public void throwSlot(final int slot) {
        click(slot, 0, SlotActionType.THROW);
    }

    /**
     * @param slot
     * @param button
     * @param type
     */
    private void click(int slot, int button, SlotActionType type) {
        ScreenHandler screenHandler = mc.player.currentScreenHandler;
        DefaultedList<Slot> defaultedList = screenHandler.slots;
        int i = defaultedList.size();
        ArrayList<ItemStack> list = Lists.newArrayListWithCapacity(i);
        for (Slot slot1 : defaultedList) {
            list.add(slot1.getStack().copy());
        }
        screenHandler.onSlotClick(slot, button, type, mc.player);
        Int2ObjectOpenHashMap<ItemStack> int2ObjectMap = new Int2ObjectOpenHashMap<>();
        for (int j = 0; j < i; ++j) {
            ItemStack itemStack2;
            ItemStack itemStack = list.get(j);
            if (ItemStack.areEqual(itemStack, itemStack2 = defaultedList.get(j).getStack())) continue;
            int2ObjectMap.put(j, itemStack2.copy());
        }
        mc.player.networkHandler.sendPacket(new ClickSlotC2SPacket(screenHandler.syncId, screenHandler.getRevision(), slot, button, type, screenHandler.getCursorStack().copy(), int2ObjectMap));
    }

    /**
     * @param item
     * @return
     */
    public int count(Item item) {
        ItemStack offhandStack = mc.player.getOffHandStack();
        int itemCount = offhandStack.getItem() == item ? offhandStack.getCount() : 0;
        for (int i = 0; i < 36; i++) {
            ItemStack slot = mc.player.getInventory().getStack(i);
            if (slot.getItem() == item) {
                itemCount += slot.getCount();
            }
        }
        return itemCount;
    }

    /**
     * @return
     */
    public int getServerSlot() {
        return slot;
    }

    /**
     * @return
     */
    public ItemStack getServerItem() {
        if (mc.player != null && getServerSlot() != -1) {
            return mc.player.getInventory().getStack(getServerSlot());
        }
        return null;
    }

    /**
     * Searches the player's hotbar (slots 0–8) for the first occurrence of a given item type.
     *
     * @param item The item to look for in the hotbar.
     * @return The slot index (0–8) if found; otherwise, -1.
     */
    public int getItemInHotbar(Item item) {
        return IntStream.range(0, 9)
                .filter(i -> mc.player.getInventory().getStack(i).getItem() == item)
                .findFirst()
                .orElse(-1);
    }

}
