package dev.px.leapfrog.Module.Impl.Combat.velocity;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Network.Packet.PacketReceiveEvent;
import dev.px.leapfrog.Module.Impl.Combat.Velocity;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Setting.Mode;
import dev.px.leapfrog.mixin.Accessor.Packet.IMixinEntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;

public class BufferAbuseVelocity extends Mode<Velocity> {
    /**
     * Constructs a new Mode with the given name and parent.
     *
     * @param name   The name of the mode.
     * @param parent The parent object or module associated with this mode.
     */
    public BufferAbuseVelocity(String name, Velocity parent) {
        super(name, parent);
    }

    private final NumberSetting horizontal = new NumberSetting("Horizontal", this, 100, 0, 100, 1);
    private final NumberSetting vertical = new NumberSetting("Vertical", this, 100, 0, 100, 1);
    private final NumberSetting buffer = new NumberSetting("Buffer", this, 1, 1, 3, 1);

    private int amount;

    @Subscribe
    public void onPacket(PacketReceiveEvent event) {
        if(mc.player == null) return;

        if(event.getPacket() instanceof EntityVelocityUpdateS2CPacket) {
            EntityVelocityUpdateS2CPacket packet = (EntityVelocityUpdateS2CPacket) event.getPacket();
            if (packet.getEntityId() == mc.player.getId()) {
                if (amount < buffer.getValue().intValue()) {
                    event.cancel();
                    amount++;
                    return;
                }

                IMixinEntityVelocityUpdateS2CPacket accessor = (IMixinEntityVelocityUpdateS2CPacket) packet;

                // Get the horizontal and vertical percentages as decimals
                double horizontalMultiplier = horizontal.getValue().doubleValue() / 100.0;
                double verticalMultiplier = vertical.getValue().doubleValue() / 100.0;

                // Calculate the new velocity values
                int newVelocityX = (int)(packet.getVelocityX() * 8000.0F * horizontalMultiplier);
                int newVelocityY = (int)(packet.getVelocityY() * 8000.0F * verticalMultiplier);
                int newVelocityZ = (int)(packet.getVelocityZ() * 8000.0F * horizontalMultiplier);

                // Set the new velocity values
                accessor.setVelocityX(newVelocityX);
                accessor.setVelocityY(newVelocityY);
                accessor.setVelocityZ(newVelocityZ);

                event.setPacket(packet);
                amount = 0;
            }
        }
    }
}