package dev.px.leapfrog.Module.Impl.Movement.elyraFly;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Network.Packet.PacketSendEvent;
import dev.px.leapfrog.Event.Player.Movement.PlayerTravelEvent;
import dev.px.leapfrog.Module.Impl.Movement.ElytraFly;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Setting.Mode;
import dev.px.leapfrog.mixin.Accessor.Packet.IMixinPlayerMoveC2SPacket;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.math.Vec3d;

/**
 * @author Shoreline Client
 */
public class ElytraControl extends Mode<ElytraFly> {
    /**
     * Constructs a new Mode with the given name and parent.
     *
     * @param name   The name of the mode.
     * @param parent The parent object or module associated with this mode.
     */
    public ElytraControl(String name, ElytraFly parent) {
        super(name, parent);
    }

    private NumberSetting speed = new NumberSetting("Speed", this, 2.5, 0.1, 8.0, 1);
    private NumberSetting vSpeed = new NumberSetting("Vertical Speed", this, 1, 0.1, 4.0, 1);

    private float pitch;

    @Subscribe
    public void onTravel(PlayerTravelEvent event) {
        if(isNullCheck()) return;
        if(!mc.player.isFallFlying() || !(mc.player.getInventory().getArmorStack(2).getItem() == Items.ELYTRA)) return;
        event.cancel();


        float forward = mc.player.input.movementForward;
        float strafe = mc.player.input.movementSideways;
        float yaw = mc.player.getYaw();
        if (forward == 0.0f && strafe == 0.0f) {
            mc.player.setVelocity(new Vec3d( 0, mc.player.getVelocity().y, 0));

        } else {
            pitch = 12;
            double rx = Math.cos(Math.toRadians(yaw + 90.0f));
            double rz = Math.sin(Math.toRadians(yaw + 90.0f));

            mc.player.setVelocity(new Vec3d(
                    ((forward * speed.getValue().floatValue() * rx) + (strafe * speed.getValue().floatValue() * rz)),
                    mc.player.getVelocity().y,
                    (forward * speed.getValue().floatValue() * rz) - (strafe * speed.getValue().floatValue() * rx)
            ));
        }
        mc.player.setVelocity(new Vec3d(mc.player.getVelocity().x, 0, mc.player.getVelocity().z));
        pitch = 0;
        if (mc.options.jumpKey.isPressed()) {
            pitch = -51;
            mc.player.setVelocity(new Vec3d(mc.player.getVelocity().x, vSpeed.getValue().floatValue(), mc.player.getVelocity().z));
        } else if (mc.options.sneakKey.isPressed()) {
            mc.player.setVelocity(new Vec3d(mc.player.getVelocity().x, -vSpeed.getValue().floatValue(), mc.player.getVelocity().z));
        }
    }

    @Subscribe
    public void onPacketSend(PacketSendEvent event) {
        if(isNullCheck()) return;

        if (event.getPacket() instanceof PlayerMoveC2SPacket packet && packet.changesLook() && mc.player.isFallFlying()) {
            if (mc.options.leftKey.isPressed()) {
                ((IMixinPlayerMoveC2SPacket) packet).setYaw(packet.getYaw(0.0f) - 90.0f);
            }
            if (mc.options.rightKey.isPressed()) {
                ((IMixinPlayerMoveC2SPacket) packet).setYaw(packet.getYaw(0.0f) + 90.0f);
            }
            ((IMixinPlayerMoveC2SPacket) packet).setPitch(pitch);
        }
    }
}
