package dev.px.leapfrog.Module.Impl.Combat.velocity;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Network.Packet.PacketReceiveEvent;
import dev.px.leapfrog.Module.Impl.Combat.Velocity;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Setting.Mode;
import dev.px.leapfrog.mixin.Accessor.Packet.IMixinEntityVelocityUpdateS2CPacket;
import dev.px.leapfrog.mixin.Accessor.Packet.IMixinExplosionS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;

public class StandardVelocity extends Mode<Velocity> {

    /**
     * Constructs a new Mode with the given name and parent.
     *
     * @param name   The name of the mode.
     * @param parent The parent object or module associated with this mode.
     */
    public StandardVelocity(String name, Velocity parent) {
        super(name, parent);
    }

    private final NumberSetting horizontal = new NumberSetting("Horizontal", this, 0, 0, 100, 0);
    private final NumberSetting vertical = new NumberSetting("Vertical", this, 0, 0, 100, 0);

    @Subscribe
    public void onPacket(PacketReceiveEvent event) {
        if(mc.player == null) return;

        if(event.getPacket() instanceof EntityVelocityUpdateS2CPacket) {
            EntityVelocityUpdateS2CPacket packet = (EntityVelocityUpdateS2CPacket) event.getPacket();
            if(packet.getEntityId() == mc.player.getId()) {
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
            }
        }

        if(event.getPacket() instanceof ExplosionS2CPacket) {
            ExplosionS2CPacket packet = (ExplosionS2CPacket) event.getPacket();
            IMixinExplosionS2CPacket accessor = (IMixinExplosionS2CPacket) packet;

            double horizontalMultiplier = horizontal.getValue().doubleValue() / 100.0;
            double verticalMultiplier = vertical.getValue().doubleValue() / 100.0;

            accessor.setPlayerVelocityX((float)(packet.getPlayerVelocityX() * horizontalMultiplier));
            accessor.setPlayerVelocityY((float)(packet.getPlayerVelocityY() * verticalMultiplier));
            accessor.setPlayerVelocityZ((float)(packet.getPlayerVelocityZ() * horizontalMultiplier));

            event.setPacket(packet);
        }
    }
}