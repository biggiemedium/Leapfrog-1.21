package dev.px.leapfrog.Module.Impl.Combat;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Event;
import dev.px.leapfrog.Event.Network.Packet.PacketSendEvent;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Impl.SubMode;
import dev.px.leapfrog.Util.Math.Timer;
import dev.px.leapfrog.Util.Interfaces.IMixinPlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

@Module.ModuleInterface(name = "Criticals", type = Type.Combat, description = "Spoofs so that server thinks player did critcal damage")
public class Criticals extends Module {

    public Criticals() {

    }

    protected PlayerInteractEntityC2SPacket attackPacket;
    protected HandSwingC2SPacket swingPacket;
    private final Timer attackTimer = new Timer();

    public ModeSetting mode = new ModeSetting("Mode", this)
            .add(new SubMode("Grim"))
            .setDefault("Packet");

    public BooleanSetting tickSync = new BooleanSetting("TickSync", this, false);

    @Override
    public String getMetaData() {
        return this.mode.getValue().getName();
    }

    @Subscribe
    public void onTick(PlayerTickEvent event) {
        if (event.getStage() != Event.Stage.Post) {
            return;
        }

        if (tickSync.getValue() && attackPacket != null && swingPacket != null) {
            this.sendPacket(attackPacket);
            this.sendPacket(swingPacket);
            attackPacket = null;
            swingPacket = null;
        }
    }

    @Subscribe
    public void onPacketSend(PacketSendEvent event) {
        if(event.getPacket() instanceof IMixinPlayerInteractEntityC2SPacket packet
                && packet.getType() == PlayerInteractEntityC2SPacket.InteractType.ATTACK) {
            if(this.mode.getValue().getName().equalsIgnoreCase("Grim")) {
                if (!mc.player.isOnGround()) {
                    double x = mc.player.getX();
                    double y = mc.player.getY();
                    double z = mc.player.getZ();
                    this.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(
                            x, y - 0.000001, z, false));
                }
                return;
            }
        }
    }
}
