package dev.px.leapfrog.Module.Impl.Combat;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Event;
import dev.px.leapfrog.Event.Network.Packet.PacketSendEvent;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Impl.SubMode;
import dev.px.leapfrog.Util.Game.Entity.EntityUtil;
import dev.px.leapfrog.Util.Math.timer.Timer;
import dev.px.leapfrog.Util.Interfaces.IMixinPlayerInteractEntityC2SPacket;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.Hand;

import java.util.concurrent.ThreadLocalRandom;

/**
 * @author xgraza
 * @since 1.0
 */
@Module.ModuleInterface(name = "Criticals", type = Type.Combat, description = "Spoofs so that server thinks player did critcal damage")
public class Criticals extends Module {

    public Criticals() {

    }

    protected PlayerInteractEntityC2SPacket attackPacket;
    protected HandSwingC2SPacket swingPacket;
    private final Timer attackTimer = new Timer();

    public ModeSetting mode = new ModeSetting("Mode", this)
            .add(new SubMode("Grim"))
            .add(new SubMode("Packet"))
            .add(new SubMode("Vanilla"))
            .add(new SubMode("Low Hop"))
            .add(new SubMode("Packet Strict"))
            .setDefault("Packet");

    public BooleanSetting tickSync = new BooleanSetting("TickSync", this, true);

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
        if(Leapfrog.MODULE.isModuleToggled(() -> KillAura.class)) {
            return;
        }

        if (event.getPacket() instanceof IMixinPlayerInteractEntityC2SPacket packet
                && packet.getType() == PlayerInteractEntityC2SPacket.InteractType.ATTACK) {
            if (this.mode.getValue().getName().equalsIgnoreCase("Grim")) {
                if (!mc.player.isOnGround()) {
                    double x = mc.player.getX();
                    double y = mc.player.getY();
                    double z = mc.player.getZ();
                    this.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(
                            x, y - 0.000001, z, false));
                }
                return;
            }
            if (!mc.player.isOnGround()
                    || mc.player.isRiding()
                    || mc.player.isFallFlying()
                    || mc.player.isTouchingWater()
                    || mc.player.isInLava()
                    || mc.player.isHoldingOntoLadder()
                    || mc.player.hasStatusEffect(StatusEffects.BLINDNESS)
                    || mc.player.input.jumping
                    ) {
                return;
            }
            // Attacked entity
            final Entity e = packet.getEntity();
            if (e == null || !e.isAlive() || e instanceof EndCrystalEntity) {
                return;
            }
            if (attackTimer.passed(500)) {
                event.cancel();
                if (EntityUtil.isVehicle(e)) {
                    if (mode.getValue().getName().equalsIgnoreCase("Packet")) {
                        for (int i = 0; i < 5; ++i) {
                            this.sendPacket(PlayerInteractEntityC2SPacket.attack(e,
                                    mc.player.isSneaking()));
                            this.sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
                        }
                    }
                    return;
                }
                attackPacket = PlayerInteractEntityC2SPacket.attack(e, mc.player.isSneaking());
                if (!tickSync.getValue()) {
                    this.sendPacket(attackPacket);
                }
                preAttackPacket();
                mc.player.addCritParticles(e);
                attackTimer.reset();
            }
        } else if (event.getPacket() instanceof HandSwingC2SPacket packet) {
            if (tickSync.getValue() && attackPacket != null) {
                event.cancel();
                swingPacket = packet;
            }
        }

    }

    /**
     * Callback method for pre attack stage, must be called before the attack
     * packet or else the movements will not be registered
     *
     */
    public void preAttackPacket() {
        double x = mc.player.getX();
        double y = mc.player.getY();
        double z = mc.player.getZ();
        switch (mode.getValue().getName()) {
            case "Vanilla" -> {
                double d = 1.0e-7 + 1.0e-7 * (1.0 + ThreadLocalRandom.current().nextInt(ThreadLocalRandom.current().nextBoolean() ? 34 : 43));
                this.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(
                        x, y + 0.1016f + d * 3.0f, z, false));
                this.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(
                        x, y + 0.0202f + d * 2.0f, z, false));
                this.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(
                        x, y + 3.239e-4 + d, z, false));
            }
            case "Packet" -> {
                this.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(
                        x, y + 0.05f, z, false));
                this.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(
                        x, y, z, false));
                this.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(
                        x, y + 0.03f, z, false));
                this.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(
                        x, y, z, false));
            }
            case "Packet Strick" -> {
                this.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(
                        x, y + 0.11f, z, false));
                this.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(
                        x, y + 0.1100013579f, z, false));
                this.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(
                        x, y + 0.0000013579f, z, false));
            }
            case "Low Hop" -> {
                // mc.player.jump();

                mc.player.setVelocity(mc.player.getVelocity().x, 0.3425, mc.player.getVelocity().z);
            }
        }
    }


}
