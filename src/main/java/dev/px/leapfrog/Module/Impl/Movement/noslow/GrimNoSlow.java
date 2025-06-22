package dev.px.leapfrog.Module.Impl.Movement.noslow;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Event;
import dev.px.leapfrog.Event.Player.Movement.PlayerMotionEvent;
import dev.px.leapfrog.Event.Player.NoSlow.PlayerMovementSlowDownEvent;
import dev.px.leapfrog.Event.Player.NoSlow.PlayerSlowDownEvent;
import dev.px.leapfrog.Event.Player.NoSlow.PlayerUsingItemEvent;
import dev.px.leapfrog.Event.Player.PlayerUpdateEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Impl.Movement.NoSlow;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Mode;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.*;
import net.minecraft.util.Hand;
import net.minecraft.world.RaycastContext;

/**
 * @deprecated patched on grim
 */
public class GrimNoSlow extends Mode<NoSlow> {

    /**
     * Constructs a new GrimNoSlow mode
     *
     * @param name   The name of the mode
     * @param parent The parent NoSlow module
     */
    public GrimNoSlow(String name, NoSlow parent) {
        super(name, parent);
    }

    private BooleanSetting strict = new BooleanSetting("Strict", this, true);

    /**
     * GrimNoSlow bypass for Grim anticheat.
     *
     * When the player is using an item, we exploit the fact that Grim stops applying slowdown
     * if the hotbar slot is updated during item usage. By forcibly sending an updated selected slot
     * to the client each tick (and occasionally spoofing offhand interactions), we prevent Grim from
     * detecting that the player should be slowed.
     *
     * This works because Grim clears the "slowedByUsingItem" flag after seeing certain inventory or
     * slot changes, assuming the player has stopped using the item.
     *
     * Reference (Grim source):
     * https://github.com/GrimAnticheat/Grim/blob/2.0/src/main/java/ac/grim/grimac/events/packets/PacketEntityReplication.java#L285
     */
    @Subscribe
    public void onTick(PlayerUpdateEvent event) {
        if(isNullCheck()) return;
        if (event.getStage() == Event.Stage.Pre && mc.player.isUsingItem() && !mc.player.isSneaking()) {
            ItemStack offHandStack = mc.player.getOffHandStack();
            if (mc.player.getActiveHand() == Hand.OFF_HAND) {
                Leapfrog.INVENTORY.setSlotForced(mc.player.getInventory().selectedSlot % 8 + 1); // spoof so that slot + 1 sets slowedByUsingItem to false
                if(strict.getValue()) {
                    Leapfrog.INVENTORY.setSlotForced(mc.player.getInventory().selectedSlot % 7 + 2); // I have no clue why this works - from thunderhack client
                }
                Leapfrog.INVENTORY.syncToClient(); // uh oh, because we sent that packet (slot + 1) we are desynced. resync
            } else if (!mc.player.getOffHandStack().getComponents().contains(DataComponentTypes.FOOD) && offHandStack.getItem() != Items.BOW && offHandStack.getItem() != Items.CROSSBOW && offHandStack.getItem() != Items.SHIELD) {
                getParent().sendSequencedPacket(id -> new PlayerInteractItemC2SPacket(Hand.OFF_HAND, id, Leapfrog.ROTATION.getServerYaw(), Leapfrog.ROTATION.getServerPitch()));
            }
        }

    }

    @Subscribe
    public void onSlow(PlayerSlowDownEvent event) {
        if(this.slowCheck()) {
            event.setMultiplier(1.0f, 1.0f);
            event.cancel();
        }
    }

    @Subscribe
    public void onSlowDown(PlayerMovementSlowDownEvent event) {

    }

    public boolean slowCheck() {
        return !mc.player.isRiding() && !mc.player.isSneaking() && (mc.player.isUsingItem());
    }
   


}