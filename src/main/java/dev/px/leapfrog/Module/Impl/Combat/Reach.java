package dev.px.leapfrog.Module.Impl.Combat;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Network.Packet.PacketSendEvent;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Event.Player.Reach.PlayerReachEvent;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Util.Release.Beta;
import net.minecraft.network.packet.c2s.common.CommonPongC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

/**
 * https://github.com/GrimAnticheat/Grim/blob/2.0/common/src/main/java/ac/grim/grimac/checks/impl/combat/Reach.java#L165
 *
 * isUpdate
 * https://github.com/GrimAnticheat/Grim/blob/2.0/common/src/main/java/ac/grim/grimac/checks/Check.java#L179
 *
 * The idea is that as long as we send on pre tick & we don't send a transaction flag (Pong or Window confirmation packet) it should by pass the angle check
 *
 * Reach checks are only ran entity interaction packet receive
 */
//@Beta // unmarking this as beta because it "works" but doesn't bypass grim -> also this is patched above
@Module.ModuleInterface(name = "Reach", type = Type.Combat, description = "Changes vanilla reach range")
public class Reach extends Module {

    private NumberSetting distance = new NumberSetting("Reach Distance", this, 3.5, 2.5, 6, 1);

    @Subscribe
    public void onReach(PlayerReachEvent event) {
        event.cancel();
        event.setReach(distance.getValue().floatValue());
    }
}
