package dev.px.leapfrog.Module.Impl.Movement.guimove;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Network.Packet.PacketSendEvent;
import dev.px.leapfrog.Module.Impl.Movement.GuiMove;
import dev.px.leapfrog.Util.Math.MovementUtil;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.screen.slot.SlotActionType;

/**
 * Grim-specific implementation of GuiMove
 */
public class GrimGuiMove extends StandardGuiMove {

    /**
     * Constructs a new Grim GuiMove mode
     *
     * @param name The name of the mode
     * @param parent The parent GuiMove module
     */
    public GrimGuiMove(String name, GuiMove parent) {
        super(name, parent);
    }

    /**
     * Handles packet sending to bypass Grim anticheat
     */
    @Subscribe
    public void onPacketSend(PacketSendEvent event) {
        if (!MovementUtil.isMoving() || !mc.options.jumpKey.isPressed()) {
            return;
        }

        if (event.getPacket() instanceof ClickSlotC2SPacket click) {
            if (click.getActionType() != SlotActionType.PICKUP &&
                    click.getActionType() != SlotActionType.PICKUP_ALL) {
                getParent().sendPacket(new CloseHandledScreenC2SPacket(0));
            }
        }
    }
}