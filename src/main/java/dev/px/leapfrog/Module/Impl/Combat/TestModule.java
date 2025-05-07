package dev.px.leapfrog.Module.Impl.Combat;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Input.InputMoveEvent;
import dev.px.leapfrog.Event.Network.Packet.PacketReceiveEvent;
import dev.px.leapfrog.Event.Network.Packet.PacketSendEvent;
import dev.px.leapfrog.Event.Player.Movement.PlayerMotionEvent;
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
import dev.px.leapfrog.Util.Math.MovementUtil;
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
import net.minecraft.util.math.Vec3d;

@Development
@Module.ModuleInterface(name = "Test Module", type = Type.Combat, description = "Test Module", keyBind = 71)
public class TestModule extends Module {

    public TestModule() {

    }

    private NumberSetting speed = new NumberSetting("Speed", this, 1.0, 1.0, 3.0, 1);


    @Subscribe
    public void onMotion(PlayerMotionEvent event) {
        event.setOnGround(true);
    }

    @Subscribe
    public void ontick(PlayerTickEvent event) {

        mc.player.setVelocity(new Vec3d(mc.player.getVelocity().x, 0, mc.player.getVelocity().z));
        if (mc.options.jumpKey.isPressed()) {
            mc.player.setVelocity(new Vec3d(mc.player.getVelocity().x, 1, mc.player.getVelocity().z));
        } else if (mc.options.sneakKey.isPressed()) {
            mc.player.setVelocity(new Vec3d(mc.player.getVelocity().x, -1, mc.player.getVelocity().z));
        }

        double spe = Math.max(speed.getValue().floatValue(), 0.2873f);
        float forward = mc.player.input.movementForward;
        float strafe = mc.player.input.movementSideways;
        float yaw = mc.player.getYaw();
        if (!MovementUtil.isMoving()) {
            mc.player.setVelocity(new Vec3d(0, 0, 0));
            return;
        }
        double rx = Math.cos(Math.toRadians(yaw + 90.0f));
        double rz = Math.sin(Math.toRadians(yaw + 90.0f));
        mc.player.setVelocity(
                (forward * spe * rx) + (strafe * spe * rz),
                mc.player.getVelocity().y,
                (forward * spe * rz) - (strafe * spe * rx));
    }

}