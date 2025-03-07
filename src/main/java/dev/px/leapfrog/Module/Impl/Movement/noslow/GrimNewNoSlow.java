package dev.px.leapfrog.Module.Impl.Movement.noslow;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Player.PlayerSlowDownEvent;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Module.Impl.Movement.NoSlow;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Mode;
import dev.px.leapfrog.Setting.Setting;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.util.Hand;

public class GrimNewNoSlow extends Mode<NoSlow> {
    /**
     * Constructs a new Mode with the given name and parent.
     *
     * @param name   The name of the mode.
     * @param parent The parent object or module associated with this mode.
     */
    public GrimNewNoSlow(String name, NoSlow parent) {
        super(name, parent);
    }

    private BooleanSetting mainHand = new BooleanSetting("Main Hand", this, true);

    @Subscribe
    public void onTick(PlayerTickEvent event) {
        if(isNullCheck()) return;
        if (mc.player.getActiveHand() == Hand.OFF_HAND) {
            getParent().sendPacket(new UpdateSelectedSlotC2SPacket(mc.player.getInventory().selectedSlot % 8 + 1));
            getParent().sendPacket(new UpdateSelectedSlotC2SPacket(mc.player.getInventory().selectedSlot % 7 + 2));
            getParent().sendPacket(new UpdateSelectedSlotC2SPacket(mc.player.getInventory().selectedSlot));
        } else if (mainHand.getValue() && (mc.player.getItemUseTime() <= 3 || mc.player.age % 2 == 0)) {
            getParent().sendSequencedPacket(id -> new PlayerInteractItemC2SPacket(Hand.OFF_HAND, id, mc.player.getYaw(), mc.player.getPitch()));
        }
    }

    @Override
    public void onEnable() {
        super.onEnable();
    }

    @Override
    public void onDisable() {
        super.onDisable();
    }

}
