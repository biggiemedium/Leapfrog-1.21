package dev.px.leapfrog.Module.Impl.Movement.noslow;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Event;
import dev.px.leapfrog.Event.Player.PlayerMotionEvent;
import dev.px.leapfrog.Event.Player.NoSlow.PlayerUsingItemEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Impl.Movement.NoSlow;
import dev.px.leapfrog.Setting.Mode;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.*;
import net.minecraft.util.Hand;

/**
 * @author linus
 * @since 1.0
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

    private boolean flag = false;

    @Subscribe
    public void onTick(PlayerMotionEvent event) {
        if(isNullCheck()) return;
        if (event.getStage() == Event.Stage.Pre && mc.player.isUsingItem() && !mc.player.isSneaking()) {
            flag = true;
            ItemStack offHandStack = mc.player.getOffHandStack();
            if (mc.player.getActiveHand() == Hand.OFF_HAND) {
                Leapfrog.INVENTORY.setSlotForced(mc.player.getInventory().selectedSlot % 8 + 1);
                Leapfrog.INVENTORY.syncToClient();
            } else if (mc.player.getOffHandStack().getComponents().contains(DataComponentTypes.FOOD) && offHandStack.getItem() != Items.BOW && offHandStack.getItem() != Items.CROSSBOW && offHandStack.getItem() != Items.SHIELD) {
                getParent().sendSequencedPacket(id -> new PlayerInteractItemC2SPacket(Hand.OFF_HAND, id, mc.player.getYaw(), mc.player.getPitch()));
            }
        }
    }

    @Subscribe
    public void onSLow(PlayerUsingItemEvent event) {
        if(flag) {
            //event.setMultiplier(1.0f, 1.0f);
            event.cancel();
        }
    }
}