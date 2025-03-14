package dev.px.leapfrog.Module.Impl.Movement.guimove;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Network.Packet.PacketSendEvent;
import dev.px.leapfrog.Module.Impl.Movement.GuiMove;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Util.Math.MovementUtil;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

/**
 * Strict implementation of GuiMove with NCP bypass
 */
public class StrictGuiMove extends StandardGuiMove {

    private final NumberSetting hoverHeight = new NumberSetting("HoverHeight", this, 0.0656, 0.00001, 0.1, 0.00001);

    /**
     * Constructs a new Strict GuiMove mode
     *
     * @param name The name of the mode
     * @param parent The parent GuiMove module
     */
    public StrictGuiMove(String name, GuiMove parent) {
        super(name, parent);
    }

    /**
     * Handles packet sending to bypass anticheat protections
     */
    @Subscribe
    public void onPacketSend(PacketSendEvent event) {
        if(mc.player == null) return;

        if (!MovementUtil.isMoving() || !mc.options.jumpKey.isPressed()) {
            return;
        }

        if (event.getPacket() instanceof ClickSlotC2SPacket) {
            // Apply strict bypass for NCP
            if (mc.player.isOnGround() && !mc.world.getBlockCollisions(
                    mc.player,
                    mc.player.getBoundingBox().offset(0.0, hoverHeight.getValue().doubleValue(), 0.0)
            ).iterator().hasNext()) {

                // Stop sprinting if needed
                if (mc.player.isSprinting()) {
                    mc.getNetworkHandler().sendPacket(new ClientCommandC2SPacket(
                            mc.player,
                            ClientCommandC2SPacket.Mode.STOP_SPRINTING
                    ));
                }

                // Send hover packet
                mc.getNetworkHandler().sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(
                        mc.player.getX(),
                        mc.player.getY() + hoverHeight.getValue().doubleValue(),
                        mc.player.getZ(),
                        false
                ));
            }
        }
    }

    /**
     * Restores sprinting after slot click if needed
     */
    @Subscribe
    public void onPacketSendPost(PacketSendEvent event) {
        if(mc.player == null) return;
        if (event.getPacket() instanceof ClickSlotC2SPacket) {
            if (mc.player.isSprinting()) {
                mc.getNetworkHandler().sendPacket(new ClientCommandC2SPacket(
                        mc.player,
                        ClientCommandC2SPacket.Mode.START_SPRINTING
                ));
            }
        }
    }
}