package dev.px.leapfrog.Module.Impl.Combat;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Input.InputMoveEvent;
import dev.px.leapfrog.Event.Network.Packet.PacketReceiveEvent;
import dev.px.leapfrog.Event.Network.Packet.PacketSendEvent;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Event.Player.Reach.PlayerReachEvent;
import dev.px.leapfrog.Event.World.WorldBlockBreakEvent;
import dev.px.leapfrog.Event.World.WorldCobWebCollisionEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Setting.Impl.SubMode;
import dev.px.leapfrog.Util.Release.Development;
import dev.px.leapfrog.mixin.Accessor.IMixinClientPlayerInteractionManager;
import net.minecraft.block.Blocks;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.s2c.play.EntityDamageS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

@Development
@Module.ModuleInterface(name = "Test Module", type = Type.Combat, description = "Test Module", keyBind = 71)
public class TestModule extends Module {

    private final BooleanSetting alternativeBypass = new BooleanSetting("AlternativeBypass", this, true);


    private boolean cancel = false;
    private boolean isWaitingForTick = false;
    private int targetTick = 0;

    @Subscribe
    public void onTick(PlayerTickEvent event) {
        if(isNullCheck()) return;
        if (isWaitingForTick) {
            if (mc.player.age >= targetTick) {
                isWaitingForTick = false;

                for (int i = 0; i < (alternativeBypass.getValue() ? 4 : 1); i++) {
                    this.sendPacket(new PlayerMoveC2SPacket.Full(
                            mc.player.getX(),
                            mc.player.getY(),
                            mc.player.getZ(),
                            mc.player.getYaw(),
                            mc.player.getPitch(),
                            mc.player.isOnGround()
                    ));
                }

                this.sendPacket(new PlayerActionC2SPacket(
                        PlayerActionC2SPacket.Action.STOP_DESTROY_BLOCK,
                        mc.player.getBlockPos(),
                        mc.player.getHorizontalFacing().getOpposite()
                ));
            }
        }
    }

    @Subscribe
    public void onRecieve(PacketReceiveEvent event) {
        if(isNullCheck()) return;

        if(event.getPacket() instanceof EntityDamageS2CPacket packet && packet.entityId() == mc.player.getId()) {
            this.cancel = true;
        }

        if((event.getPacket() instanceof EntityVelocityUpdateS2CPacket packet && packet.getEntityId() == mc.player.getId())
                || (event.getPacket() instanceof ExplosionS2CPacket && cancel)) {
            event.cancel();

            isWaitingForTick = true;
            targetTick = mc.player.age + 1; // Wait 1 tick

            cancel = false;
        }
    }

}