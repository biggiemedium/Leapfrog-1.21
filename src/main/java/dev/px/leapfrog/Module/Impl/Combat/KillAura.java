package dev.px.leapfrog.Module.Impl.Combat;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Network.DisconnectEvent;
import dev.px.leapfrog.Event.Network.Packet.PacketSendEvent;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Event.Render.Render3DEvent;
import dev.px.leapfrog.Event.World.WorldChangeEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Manager.Game.TickManager;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.RotationModule;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Setting.Impl.SubMode;
import dev.px.leapfrog.Util.Math.MathUtil;
import dev.px.leapfrog.Util.Math.Rotation;
import dev.px.leapfrog.Util.Math.Timer;
import dev.px.leapfrog.Util.Render.Color.ColorUtil;
import dev.px.leapfrog.Util.Render.WorldRenderer.WorldRendererUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;
import net.minecraft.network.packet.c2s.play.*;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

import java.util.Comparator;
import java.util.Random;
import java.util.stream.Stream;

import static net.minecraft.command.EntitySelectorReader.RANDOM;

/**
 * Yes taken from shoreline again
 *
 * Im on a schedule and im one dev
 */
@Module.ModuleInterface(name = "Kill Aura", type = Type.Combat, description = "Attacks targets with sword or axe")
public class KillAura extends RotationModule {

    public KillAura() {
        super(700);
    }

    /**
     * Target Settings
     */
    private ModeSetting targetPriority = new ModeSetting("Target Priority", this)
            .add(new SubMode("Health"))
            .add(new SubMode("Distance"))
            .setDefault("Health");
    private BooleanSetting playersOnly = new BooleanSetting("Players Only", this, true);
    private NumberSetting range = new NumberSetting("Range", this, 4.5, 1.0, 6.0, 1);
    private BooleanSetting throughWalls = new BooleanSetting("Through Walls", this, false);

    /**
     * Rotation Settings
     */
    private ModeSetting targetMode = new ModeSetting("Target Mode", this)
            .add(new SubMode("Head"))
            .add(new SubMode("Body"))
            .add(new SubMode("Feet"))
            .setDefault("Head");
    private BooleanSetting rotate = new BooleanSetting("Rotate before attacking", this, true);
    private BooleanSetting silentRotate = new BooleanSetting("Silent rotate", this, false, () -> !rotate.getValue());

    /**
     * Attack Settings
     */
    private BooleanSetting weaponOnly = new BooleanSetting("Weapon Only", this, true);
    private NumberSetting swapDelay = new NumberSetting("Swap delay", this, 0.0f, 0.0f, 10.0f, 1);
    private BooleanSetting tpsSync = new BooleanSetting("TPS Sync", this, true);

    /**
     * Interaction Settings
     */
    private ModeSetting swingMode = new ModeSetting("Swing Mode", this)
            .add(new SubMode("Normal"))
            .add(new SubMode("Packet"))
            .setDefault("Normal");
    private BooleanSetting stopShield = new BooleanSetting("Stop Shield", this, true);
    private BooleanSetting stopSprint = new BooleanSetting("Stop Sprint", this, true);

    /**
     * Misc Settings
     */
    private BooleanSetting smartToggle = new BooleanSetting("Smart Toggle", this, true);

    private Entity target;
    private float[] silentRotations;
    private boolean rotating;
    private boolean shielding;
    private boolean sneaking;
    private boolean sprinting;
    private long randomDelay = -1;

    private final Timer attackTimer = new Timer();
    private final Timer critTimer = new Timer();
    private final Timer autoSwapTimer = new Timer();
    private final Timer switchTimer = new Timer();


    @Override
    protected void onEnable() {
        super.onEnable();
        target = null;
        Leapfrog.TARGET.setTargetRange(range.getValue().floatValue());

    }

    @Override
    protected void onDisable() {
        super.onDisable();
        target = null;
    }

    @Subscribe
    public void onTick(PlayerTickEvent event) {
        if(isNullCheck()) return;
        switch (event.getStage()) {
            case Pre -> {
                updateTarget();
                if(target == null) return;
                if(weaponOnly.getValue() && !hasWeapon()) return;
                if (!switchTimer.passed(swapDelay.getValue().floatValue() * 25.0f)) {
                    silentRotations = null;
                    return;
                }

                if(rotate.getValue()) {
                    float[] rotation = MathUtil.getRotationsTo(mc.player.getEyePos(), getAttackRotateVec(target));

                    if (silentRotate.getValue()) {
                        silentRotations = rotation;
                        rotating = true;
                    }
                    else {
                        this.setRotation(rotation[0], rotation[1]);
                        rotating = !this.isRotationBlocked();
                    }
                } else {
                    rotating = true;
                }

                if(!rotating) {
                    return;
                }


                float ticks = 20.0f - Leapfrog.TICK.getTickSync(tpsSync.getValue() ? TickManager.TickSync.CURRENT : TickManager.TickSync.NONE);
                float progress = mc.player.getAttackCooldownProgress(ticks);
                if (progress >= 1.0f && attackTarget(target)) {
                    mc.player.resetLastAttackedTicks();
                }

            }
        }
    }

    @Subscribe
    public void onPacket(PacketSendEvent event) {
        if(isNullCheck()) return;
        if (event.getPacket() instanceof UpdateSelectedSlotC2SPacket) {
            switchTimer.reset();
        }
    }

    @Subscribe
    public void onRender3D(Render3DEvent event) {
        if(target != null) {
            WorldRendererUtil.drawCircle(event.getMatrixStack(), target, 1,
                    ColorUtil.interpolateColor(Leapfrog.COLOR.getClientColor().getMainColor(), Leapfrog.COLOR.getClientColor().getAlternativeColor(), 15),
                    true);
        }
    }

    @Subscribe
    public void onWorldChange(WorldChangeEvent event) {
        if(this.smartToggle.getValue()) {
            this.toggle();
        }
    }

    @Subscribe
    public void onDisconnect(DisconnectEvent event) {
        if(this.smartToggle.getValue()) {
            this.toggle();
        }
    }

    /**
     * Updates the current target using TargetManager or distance-based target
     */
    private void updateTarget() {
        if (isNullCheck()) return;

        Leapfrog.TARGET.setTargetRange(range.getValue().floatValue());

        if(playersOnly.getValue()) {
            Leapfrog.TARGET.setPlayers(true);
            Leapfrog.TARGET.setAnimals(false);
            Leapfrog.TARGET.setMobs(false);
        }

        if (targetPriority.getValue().getName().equalsIgnoreCase("Health")) {
            target = Leapfrog.TARGET.getCurrentTarget();
        } else {
            target = findClosestTarget();
        }

        if (target != null && !isValidTarget((LivingEntity) target)) {
            target = null;
        }
    }

    /**
     * Find the closest target from available entities
     */
    private LivingEntity findClosestTarget() {
        if (isNullCheck()) return null;

        LivingEntity closestEntity = null;
        double closestDistance = range.getValue().floatValue();

        for (LivingEntity entity : Leapfrog.TARGET) {
            if (!isValidTarget(entity)) continue;

            double distance = mc.player.distanceTo(entity);
            if (distance < closestDistance) {
                closestDistance = distance;
                closestEntity = entity;
            }
        }

        return closestEntity;
    }

    /**
     * Checks if an entity is valid for targeting
     */
    private boolean isValidTarget(LivingEntity entity) {
        if (entity == null || entity == mc.player) return false;
        if (entity.isRemoved() || !entity.isAlive()) return false;

        if (playersOnly.getValue() && !(entity instanceof PlayerEntity)) return false;

        double distance = mc.player.distanceTo(entity);
        if (distance > range.getValue().floatValue()) return false;

        if (!throughWalls.getValue() && !mc.player.canSee(entity)) return false;

        return true;
    }

    /**
     * Checks if the player is holding a weapon
     */
    private boolean hasWeapon() {
        Item item = mc.player.getMainHandStack().getItem();
        return item instanceof SwordItem || item instanceof AxeItem;
    }

    /**
     * Gets the appropriate position to aim at based on target mode
     */
    private Vec3d getAttackRotateVec(Entity entity) {
        Vec3d feetPos = entity.getPos();
        return switch (targetMode.getValue().getName()) {
            case "Feet" -> feetPos;
            case "Body" -> feetPos.add(0.0, entity.getHeight() / 2.0f, 0.0);
            case "Head" -> entity.getEyePos();
            default -> {
                Vec3d torsoPos = feetPos.add(0.0, entity.getHeight() / 2.0f, 0.0);
                Vec3d eyesPos = entity.getEyePos();
                yield Stream.of(feetPos, torsoPos, eyesPos)
                        .min(Comparator.comparing(b -> mc.player.getEyePos().squaredDistanceTo(b)))
                        .orElse(eyesPos);
            }
        };
    }

    /**
     * Prepare for attacking a target
     */
    private void preAttackTarget() {
        final ItemStack offhand = mc.player.getOffHandStack();
        shielding = false;
        if (stopShield.getValue()) {
            shielding = offhand.getItem() == Items.SHIELD && mc.player.isBlocking();
            if (shielding) {
                this.sendPacket(new PlayerActionC2SPacket(PlayerActionC2SPacket.Action.RELEASE_USE_ITEM,
                        BlockPos.ofFloored(mc.player.getPos()), Direction.getFacing(mc.player.getX(),
                        mc.player.getY(), mc.player.getZ())));
            }
        }
        sneaking = false;
        sprinting = false;
        if (stopSprint.getValue()) {
            sneaking = mc.player.isSneaking();
            if (sneaking) {
                this.sendPacket(new ClientCommandC2SPacket(mc.player,
                        ClientCommandC2SPacket.Mode.RELEASE_SHIFT_KEY));
            }
            sprinting = mc.player.isSprinting();
            if (sprinting) {
                this.sendPacket(new ClientCommandC2SPacket(mc.player,
                        ClientCommandC2SPacket.Mode.STOP_SPRINTING));
            }
        }
    }

    /**
     * Restore player state after attack
     */
    private void postAttackTarget(Entity entity) {
        if (shielding) {
            this.sendSequencedPacket(s ->
                    new PlayerInteractItemC2SPacket(Hand.OFF_HAND, s, mc.player.getYaw(), mc.player.getPitch()));
        }
        if (sneaking) {
            this.sendPacket(new ClientCommandC2SPacket(mc.player,
                    ClientCommandC2SPacket.Mode.PRESS_SHIFT_KEY));
        }
        if (sprinting) {
            this.sendPacket(new ClientCommandC2SPacket(mc.player,
                    ClientCommandC2SPacket.Mode.START_SPRINTING));
        }
    }

    /**
     * Execute attack on target
     */
    private boolean attackTarget(Entity entity) {
        preAttackTarget();

        if (silentRotate.getValue() && silentRotations != null) {
            Leapfrog.ROTATION.setRotationSilent(silentRotations[0], silentRotations[1], true);
        }

        PlayerInteractEntityC2SPacket packet = PlayerInteractEntityC2SPacket.attack(entity,
                mc.player.isSneaking());
        this.sendPacket(packet);
        postAttackTarget(entity);

        if (swingMode.getValue().getName().equalsIgnoreCase("Normal")) {
            mc.player.swingHand(Hand.MAIN_HAND);
        } else {
            this.sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
        }

        if (silentRotate.getValue()) {
            Leapfrog.ROTATION.setRotationSilentSync(true);
        }
        return true;
    }
}
