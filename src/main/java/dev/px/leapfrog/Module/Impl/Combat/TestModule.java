package dev.px.leapfrog.Module.Impl.Combat;

import com.google.common.eventbus.Subscribe;
import com.mojang.authlib.GameProfile;
import dev.px.leapfrog.Event.Event;
import dev.px.leapfrog.Event.Player.PlayerMotionEvent;
import dev.px.leapfrog.Event.Player.PlayerSlowDownEvent;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Setting.Impl.*;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec3d;
import dev.px.leapfrog.Util.Release.Development;
import dev.px.leapfrog.mixin.Accessor.IMixinRenderTickCounterDynamic;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.Entity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.VehicleMoveC2SPacket;

import java.awt.*;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;

@Development
@Module.ModuleInterface(name = "Test Module", type = Type.Combat, description = "Test module for development", keyBind = 71)
public class TestModule extends Module {

    public TestModule() {

    }

    private final BooleanSetting movementDisabler = new BooleanSetting("Movement", this, true);
    private final BooleanSetting sprintDisabler = new BooleanSetting("Sprint", this, false);

    private static final Random rand = new Random();
    private final ConcurrentLinkedQueue<PlayerMoveC2SPacket> packetQueue = new ConcurrentLinkedQueue<>();
    private int tickCounter = 0;
    private boolean spoofed = false;

    @Override
    public void onEnable() {
        LOGGER.info("GrimDisabler Enabled");
        tickCounter = 0;
        spoofed = false;
        packetQueue.clear();
        super.onEnable();
    }

    @Override
    public void onDisable() {
        LOGGER.info("GrimDisabler Disabled");
        packetQueue.clear();
        super.onDisable();
    }

    @Subscribe
    public void tick(PlayerTickEvent event) {
        if (isNullCheck()) return;

        tickCounter++;

        if (movementDisabler.getValue() && tickCounter % 20 == 0) { // Every 1 second
            spoofMovement();
            spoofed = true;
        }

        if (sprintDisabler.getValue() && tickCounter % 2 == 0) { // Every 2 ticks
            spoofSprint();
        }

        // Release queued packets periodically
        if (tickCounter % 40 == 0 && !packetQueue.isEmpty()) {
            packetQueue.forEach(this::sendPacket);
            packetQueue.clear();
        }
    }

    private void spoofMovement() {
        double x = mc.player.getX();
        double y = mc.player.getY();
        double z = mc.player.getZ();
        boolean onGround = mc.player.isOnGround();

        // Verus-inspired sequence
        PlayerMoveC2SPacket p1 = new PlayerMoveC2SPacket.PositionAndOnGround(x, y, z, onGround);
        PlayerMoveC2SPacket p2 = new PlayerMoveC2SPacket.PositionAndOnGround(x, y - 0.015625, z, false);
        PlayerMoveC2SPacket p3 = new PlayerMoveC2SPacket.PositionAndOnGround(x, y, z, onGround);

        sendPacket(p1);
        packetQueue.add(p2); // Queue the offset packet
        sendPacket(p3);
    }

    private void spoofSprint() {
        ClientCommandC2SPacket packet = new ClientCommandC2SPacket(
                mc.player,
                tickCounter % 4 == 0 ? ClientCommandC2SPacket.Mode.START_SPRINTING : ClientCommandC2SPacket.Mode.STOP_SPRINTING
        );
        sendPacket(packet);
    }

    private void sendPacket(PlayerMoveC2SPacket packet) {
        if (mc.getNetworkHandler() != null) {
            mc.getNetworkHandler().sendPacket(packet);
        }
    }

}
