package dev.px.leapfrog.Module.Impl.Movement.guimove;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Network.Packet.PacketSendEvent;
import dev.px.leapfrog.Module.Impl.Movement.GuiMove;
import dev.px.leapfrog.Util.Math.MovementUtil;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;

import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Delay-based implementation of GuiMove
 */
public class DelayGuiMove extends StandardGuiMove {

    private final Queue<ClickSlotC2SPacket> storedClicks = new LinkedList<>();
    private final AtomicBoolean pause = new AtomicBoolean(false);

    /**
     * Constructs a new Delay GuiMove mode
     *
     * @param name The name of the mode
     * @param parent The parent GuiMove module
     */
    public DelayGuiMove(String name, GuiMove parent) {
        super(name, parent);
    }

    /**
     * Handles packet sending to delay click packets
     */
    @Subscribe
    public void onPacketSend(PacketSendEvent event) {
        // Skip if we're not moving or jumping or we're in pause mode
        if (!MovementUtil.isMoving() || !mc.options.jumpKey.isPressed() || pause.get()) {
            return;
        }

        // Store and cancel click packets
        if (event.getPacket() instanceof ClickSlotC2SPacket click) {
            storedClicks.add(click);
            event.cancel();
        }

        // Process stored clicks when inventory is closed
        if (event.getPacket() instanceof CloseHandledScreenC2SPacket) {
            pause.set(true);

            // Send all stored clicks
            while (!storedClicks.isEmpty()) {
                getParent().sendPacket(storedClicks.poll());
            }

            pause.set(false);
        }
    }

    /**
     * Clears stored packets on disable
     */
    @Override
    public void onDisable() {
        storedClicks.clear();
        pause.set(false);
    }
}