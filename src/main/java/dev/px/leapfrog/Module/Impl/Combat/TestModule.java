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
import dev.px.leapfrog.Setting.Impl.*;
import dev.px.leapfrog.Util.ADT.Bind;
import dev.px.leapfrog.Util.Interfaces.IMixinPlayerInteractEntityC2SPacket;
import dev.px.leapfrog.Util.Math.MovementUtil;
import dev.px.leapfrog.Util.Release.Development;
import dev.px.leapfrog.Util.Render.ChatUtil;
import dev.px.leapfrog.mixin.Accessor.IMixinClientPlayerInteractionManager;
import net.minecraft.block.Blocks;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.s2c.play.EntityDamageS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

import java.awt.*;

@Development
@Module.ModuleInterface(name = "Test Module", type = Type.Combat, description = "Test Module", keyBind = 71)
public class TestModule extends Module {

    public TestModule() {

    }

    private NumberSetting speed = new NumberSetting("Speed", this, 1.0, 1.0, 3.0, 1);
    private StringSetting testString = new StringSetting("Test String", this, "");
    private ColorSetting colorSetting = new ColorSetting("Color setting", this, new Color(255, 255, 255, 150));
    private BindSetting bind = new BindSetting("Bind", this, new Bind(-1));
    private BoundNumberSetting boundNumberSetting = new BoundNumberSetting("Bounded Number", this, 1, 2, 1, 5, 1);

    @Subscribe
    public void onMotion(PlayerMotionEvent event) {
        //event.setOnGround(true);
    }

    @Subscribe
    public void onPacketSend(PacketSendEvent event) {
        if(isNullCheck()) return;


    }

}