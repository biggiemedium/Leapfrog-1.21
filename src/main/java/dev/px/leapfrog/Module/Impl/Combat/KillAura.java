package dev.px.leapfrog.Module.Impl.Combat;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Network.DisconnectEvent;
import dev.px.leapfrog.Event.Network.Packet.PacketReceiveEvent;
import dev.px.leapfrog.Event.Network.Packet.PacketSendEvent;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Event.Player.PlayerUpdateEvent;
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
import dev.px.leapfrog.Util.Game.Entity.EntityUtil;
import dev.px.leapfrog.Util.Game.Entity.PlayerUtil;
import dev.px.leapfrog.Util.Interfaces.TargetProvider;
import dev.px.leapfrog.Util.Math.Rotations.RotationUtil;
import dev.px.leapfrog.Util.Math.timer.Timer;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;
import net.minecraft.network.packet.c2s.play.*;
import net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Module.ModuleInterface(name = "Kill Aura", type = Type.Combat, description = "Attacks entities")
public class KillAura extends RotationModule implements TargetProvider {

    private BooleanSetting players = new BooleanSetting("Players", this, true);
    private BooleanSetting hostiles = new BooleanSetting("Hostiles", this, false);
    private final BooleanSetting passives = new BooleanSetting("Passives", this, false);
    private ModeSetting targetMode = new ModeSetting("Target Mode", this)
            .add(new SubMode("Closest"))
            .add(new SubMode("Weak"))
            .add(new SubMode("Armor"))
            .add(new SubMode("Strong"))
            .setDefault("Closest");

    private final ModeSetting hitSpot = new ModeSetting("Target spot", this)
            .add(new SubMode("Head"))
            .add(new SubMode("Torso"))
            .add(new SubMode("Feet"))
            .setDefault("Feet");
    private final NumberSetting FOV = new NumberSetting("FOV Check", this, 180, 0, 180, 0);

    private final BooleanSetting walls = new BooleanSetting("Walls", this, true);
    private final NumberSetting wallRange = new NumberSetting("Wall Range", this, 1f, 4.5f, 6f, 1,
            () -> !walls.getValue());

    private final BooleanSetting sword = new BooleanSetting("Sword", this, true);
    private final BooleanSetting autoSwitch = new BooleanSetting("Auto Switch", this, false,
            () -> !sword.getValue());
    private final NumberSetting switchDelay = new NumberSetting("Switch Delay", this,  0.0f,0.0f, 10.0f, 1,
            () -> !autoSwitch.getValue() && !sword.getValue());

    private final BooleanSetting attackDelay = new BooleanSetting("Attack Delay", this, true);
    private final NumberSetting attackSpeed = new NumberSetting("Attack Speed", this, 20, 1, 20, 1,
            () -> !attackDelay.getValue());
    private final BooleanSetting tpsSync = new BooleanSetting("TPS Sync", this, true,
            () -> !attackDelay.getValue());
    private final BooleanSetting swing = new BooleanSetting("Swing", this, true);

    private final BooleanSetting awaitCrits = new BooleanSetting("Await Crits", this, true);
    private final BooleanSetting vanillaReach = new BooleanSetting("Vanilla Reach", this, true);
    private final NumberSetting range = new NumberSetting("Range", this, 4.5, 1.0, 6.0, 0.1,
            () -> vanillaReach.getValue());

    private BooleanSetting rotate = new BooleanSetting("Rotate", this, false);
    private BooleanSetting silentRotate = new BooleanSetting("Silent Rotate", this, false,
            () -> !rotate.getValue());
    private BooleanSetting strictRotate = new BooleanSetting("Strict Rotate", this, false,
            () -> !rotate.getValue());
    private NumberSetting rotateLimit = new NumberSetting("Yaw Step Limit", this, 180, 1, 180, 0,
            () -> !rotate.getValue() || !strictRotate.getValue());

    private final BooleanSetting stopSprint = new BooleanSetting("Stop Sprinting", this, false);
    private final BooleanSetting smartShield = new BooleanSetting("Smart Shield", this, true);
    private final BooleanSetting smartToggle = new BooleanSetting("Smart Toggle", this, true);

    /**
     * Current target entity
     */
    private LivingEntity currentTarget = null;
    private float[] silentRotations;
    private Timer switchTimer = new Timer();
    private Timer autoSwap = new Timer();
    private Timer attackTimer = new Timer();
    private Timer critTimer = new Timer();
    private boolean rotated;
    private long randomDelay = -1;

    private boolean shielding;
    private boolean sneaking;
    private boolean sprinting;

    public KillAura() {
        super(700);
    }

    @Override
    protected void onEnable() {
        super.onEnable();
        this.switchTimer.reset();
        this.autoSwap.reset();
        this.attackTimer.reset();
        this.critTimer.reset();
    }

    @Override
    protected void onDisable() {
        currentTarget = null;
        silentRotations = null;
    }

    @Subscribe
    public void onDisconnect(DisconnectEvent event) {
        if(smartToggle.getValue()) {
            this.toggle();
        }
    }

    @Subscribe
    public void onWorldChange(WorldChangeEvent event) {
        if(smartToggle.getValue()) {
            this.toggle();
        }
    }

    @Subscribe
    public void onUpdate(PlayerTickEvent event) {
        if(isNullCheck()) return;
        switch (event.getStage()) {
            case Pre -> {

                updateTarget();

                if(this.currentTarget == null || !this.currentTarget.isAlive() || !isInAttackRange(mc.player.getEyePos(), this.currentTarget)) {
                    return;
                }
                if(this.currentTarget == null || !switchTimer.passed(switchDelay.getValue().floatValue() * 25f)) {
                    silentRotations = null;
                    return;
                }

                if (mc.player.isUsingItem() && mc.player.getActiveHand() == Hand.MAIN_HAND
                        || mc.options.attackKey.isPressed() || PlayerUtil.isHotbarKeysPressed()) {
                    autoSwap.reset();
                }

                boolean sword = mc.player.getMainHandStack().getItem() instanceof SwordItem;
                if (autoSwitch.getValue() && autoSwap.passed(500) && !sword) {
                    int slot = getSwordSlot();
                    if (slot != -1) {
                        Leapfrog.INVENTORY.setClientSlot(slot);
                    }
                }

                if (!isHoldingSword()) {
                    return;
                }

                if (rotate.getValue()) {
                    float[] rotation = RotationUtil.getRotationsTo(mc.player.getEyePos(), getTargetSpot(currentTarget));
                    if (!silentRotate.getValue() && strictRotate.getValue()) {
                        float serverYaw = Leapfrog.ROTATION.getWrappedYaw();
                        float diff = serverYaw - rotation[0];
                        float diff1 = Math.abs(diff);
                        if (diff1 > 180.0f) {
                            diff += diff > 0.0f ? -360.0f : 360.0f;
                        }
                        int dir = diff > 0.0f ? -1 : 1;
                        float deltaYaw = dir * rotateLimit.getValue().floatValue();
                        float yaw;
                        if (diff1 > rotateLimit.getValue().floatValue()) {
                            yaw = serverYaw + deltaYaw;
                            rotated = false;
                        } else {
                            yaw = rotation[0];
                            rotated = true;
                        }
                        rotation[0] = yaw;
                    } else {
                        rotated = true;
                    }

                    if (silentRotate.getValue()) {
                        silentRotations = rotation;
                    }
                    else {
                        this.setRotation(rotation[0], rotation[1]);
                    }
                }
                if (isRotationBlocked() || !shouldWaitCrit() || !rotated && rotate.getValue() || !isInAttackRange(mc.player.getEyePos(), this.currentTarget)) {
                    return;
                }

                if (attackDelay.getValue()) {
                    float ticks = 20.0f - Leapfrog.TICK.getTickSync(tpsSync.getValue() ? TickManager.TickSync.CURRENT : TickManager.TickSync.NONE);
                    float progress = mc.player.getAttackCooldownProgress(ticks);
                    if (progress >= 1.0f && attackTarget(this.currentTarget)) {
                        mc.player.resetLastAttackedTicks();
                    }
                } else {
                    if (randomDelay < 0) {
                        randomDelay = (long) ThreadLocalRandom.current().nextFloat((0 * 10.0f) + 1.0f);
                    }
                    float delay = (attackSpeed.getValue().floatValue() * 50.0f) + randomDelay;
                    if (attackTimer.passed(1_000.0f - delay) && attackTarget(this.currentTarget)) {
                        randomDelay = -1;
                        attackTimer.reset();
                    }
                }

            }
            case Post -> {

            }
        }
    }

    @Subscribe
    public void onPacketSend(PacketReceiveEvent event) {
        if(isNullCheck()) return;
        if(event.getPacket() instanceof ScreenHandlerSlotUpdateS2CPacket) {
            this.switchTimer.reset();
        }
    }

    private boolean attackTarget(Entity entity) {

        preAttackTarget();

        if (silentRotate.getValue() && silentRotations != null) {
            setRotationSilent(silentRotations[0], silentRotations[1]);
        }

        PlayerInteractEntityC2SPacket packet = PlayerInteractEntityC2SPacket.attack(entity,
                mc.player.isSneaking());
        this.sendPacket(packet);
        postAttackTarget(entity);
        if (swing.getValue()) {
            mc.player.swingHand(Hand.MAIN_HAND);
        } else {
            this.sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
        }

        if (silentRotate.getValue()) {
            Leapfrog.ROTATION.setRotationSilentSync(true);
        }
        return true;
    }

    private void preAttackTarget() {
        final ItemStack offhand = mc.player.getOffHandStack();
        shielding = false;
        if (smartShield.getValue()) {
            shielding = offhand.getItem() == Items.SHIELD && mc.player.isBlocking();
            if (shielding) {
                this.sendPacket(new PlayerActionC2SPacket(PlayerActionC2SPacket.Action.RELEASE_USE_ITEM,
                        mc.player.getBlockPos(), Direction.getFacing(mc.player.getX(),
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

    private void postAttackTarget(Entity entity) {
        if (shielding) {
            this.sendSequencedPacket(s ->
                    new PlayerInteractItemC2SPacket(Hand.OFF_HAND, s, Leapfrog.ROTATION.getServerYaw(), Leapfrog.ROTATION.getServerPitch()));
        }
        if (sneaking) {
            this.sendPacket(new ClientCommandC2SPacket(mc.player,
                    ClientCommandC2SPacket.Mode.PRESS_SHIFT_KEY));
        }
        if (sprinting) {
            this.sendPacket(new ClientCommandC2SPacket(mc.player,
                    ClientCommandC2SPacket.Mode.START_SPRINTING));
        }
        if (Leapfrog.MODULE.isModuleToggled(Criticals.class) && critTimer.passed(500)) {
            if (!mc.player.isOnGround()
                    || mc.player.isRiding()
                    || mc.player.isSubmergedInWater()
                    || mc.player.isInLava()
                    || mc.player.isHoldingOntoLadder()
                    || mc.player.hasStatusEffect(StatusEffects.BLINDNESS)
                    || mc.player.input.jumping) {
                return;
            }

            sendPacket(new PlayerMoveC2SPacket.Full(mc.player.getX(), mc.player.getY(), mc.player.getZ(), mc.player.getYaw(), mc.player.getPitch(), mc.player.isOnGround()));
            critTimer.reset();
            mc.player.addCritParticles(entity);
        }
    }

    /**
     * Updates the current target based on settings
     */
    private void updateTarget() {
        List<LivingEntity> potentialTargets = new ArrayList<>();

        if (mc.world != null) {
            for (Entity entity : mc.world.getEntities()) {
                if (entity == null || entity == mc.player || !(entity instanceof LivingEntity livingEntity)) {
                    continue;
                }

                boolean isValidType = (entity instanceof PlayerEntity && players.getValue()) ||
                        (entity instanceof HostileEntity && hostiles.getValue()) ||
                        (entity instanceof PassiveEntity && passives.getValue());

                if (!isValidType || livingEntity.isDead() || livingEntity.getHealth() <= 0) {
                    continue;
                }

                if (!walls.getValue() && !mc.player.canSee(livingEntity)) {
                    continue;
                }

                if (livingEntity.distanceTo(mc.player) > Math.max(range.getValue().floatValue() * 1.5f, 10f)) {
                    continue;
                }

                if(currentTarget instanceof PlayerEntity p) { // can't attack a dev lmao
                    if (EntityUtil.isDev(p)) {
                        continue;
                    }
                }

                potentialTargets.add(livingEntity);
            }
        }

        if (!potentialTargets.isEmpty()) {
            switch (targetMode.getValue().getName()) {
                case "Closest":
                    potentialTargets.sort(Comparator.comparingDouble(entity -> entity.distanceTo(mc.player)));
                    break;
                case "Weak":
                    potentialTargets.sort(Comparator.comparingDouble(LivingEntity::getHealth));
                    break;
                case "Armor":
                    potentialTargets.sort(Comparator.comparingDouble(this::getArmorDurability));
                    break;
                case "Strong":
                    potentialTargets.sort(Comparator.comparingDouble(LivingEntity::getHealth).reversed());
                    break;
            }

            for (LivingEntity entity : potentialTargets) {
                if (isInAttackRange(mc.player.getEyePos(), entity)) {
                    currentTarget = entity;
                    return;
                }
            }
        }

        currentTarget = null;
    }

    private Vec3d getTargetSpot(Entity entity) {
        Vec3d feetPos = entity.getPos();
        if(hitSpot.getValue().getName().equalsIgnoreCase("Head")) {
            return entity.getEyePos();
        } else if (hitSpot.getValue().getName().equalsIgnoreCase("Torso")) {
            return feetPos.add(0.0, entity.getHeight() / 2.0f, 0.0);
        } else {
            return feetPos;
        }

    }

    private float getArmorDurability(LivingEntity e) {
        float edmg = 0.0f;
        float emax = 0.0f;
        for (ItemStack armor : e.getArmorItems()) {
            if (armor != null && !armor.isEmpty()) {
                edmg += armor.getDamage();
                emax += armor.getMaxDamage();
            }
        }
        return emax > 0 ? 100.0f - (edmg / emax) : 0f;
    }

    public boolean isHoldingSword() {
        return !sword.getValue() || mc.player.getMainHandStack().getItem() instanceof SwordItem
                || mc.player.getMainHandStack().getItem() instanceof AxeItem
                || mc.player.getMainHandStack().getItem() instanceof TridentItem;
    }

    private int getSwordSlot() {
        float sharp = 0.0f;
        int slot = -1;
        for (int i = 0; i < 9; i++) {
            final ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.getItem() instanceof SwordItem swordItem) {
                float f1 = swordItem.getComponents().get(DataComponentTypes.MAX_DAMAGE);
                f1 += EnchantmentHelper.getLevel(mc.world.getRegistryManager().get(Enchantments.SHARPNESS.getRegistryRef()).getEntry(Enchantments.SHARPNESS).get(), stack);
                if (f1 > sharp) {
                    sharp = f1;
                    slot = i;
                }
            } else if (stack.getItem() instanceof AxeItem axeItem) {
                float f1 = axeItem.getComponents().get(DataComponentTypes.MAX_DAMAGE);
                f1 += EnchantmentHelper.getLevel(mc.world.getRegistryManager().get(Enchantments.SHARPNESS.getRegistryRef()).getEntry(Enchantments.SHARPNESS).get(), stack);
                if (f1 > sharp) {
                    sharp = f1;
                    slot = i;
                }
            } else if (stack.getItem() instanceof TridentItem) {
                float sharpness = EnchantmentHelper.getLevel(
                        (RegistryEntry<Enchantment>) Enchantments.SHARPNESS, stack) * 0.5f + 0.5f;
                float dmg = TridentItem.ATTACK_DAMAGE + sharpness;
                if (dmg > sharp) {
                    sharp = dmg;
                    slot = i;
                }
            }
        }
        return slot;
    }

    public boolean isInAttackRange(Vec3d pos, Entity entity) {
        final Vec3d entityPos = getTargetSpot(entity);
        double dist = pos.distanceTo(entityPos);
        return isInAttackRange(dist, pos, entityPos);
    }

    /**
     * @param dist
     * @param pos

     * @return
     */
    public boolean isInAttackRange(double dist, Vec3d pos, Vec3d entityPos) {
        if (vanillaReach.getValue() && dist > 3.0f) {
            return false;
        }
        if (dist > range.getValue().floatValue()) {
            return false;
        }
        BlockHitResult result = mc.world.raycast(new RaycastContext(
                pos, entityPos,
                RaycastContext.ShapeType.COLLIDER,
                RaycastContext.FluidHandling.NONE, mc.player));
        if(!walls.getValue() && result != null) {
            return false;
        }
        if (result != null && dist > wallRange.getValue().floatValue()) {
            return false;
        }

        if (FOV.getValue().floatValue() != 180.0f) {
            float[] rots = RotationUtil.getRotationsTo(pos, entityPos);
            float diff = MathHelper.wrapDegrees(mc.player.getYaw()) - rots[0];
            float magnitude = Math.abs(diff);
            return magnitude <= FOV.getValue().floatValue();
        }
        return true;
    }

    public boolean shouldWaitCrit() {
        return !mc.player.isOnGround()
                && mc.player.fallDistance > 0
                && mc.player.fallDistance < 1
                && !mc.player.hasStatusEffect(StatusEffects.BLINDNESS)
                && !mc.player.isClimbing()
                && !mc.player.isTouchingWater()
                || !awaitCrits.getValue()
                || !mc.options.jumpKey.isPressed();
    }

    @Override
    public String getMetaData() {
        return this.currentTarget == null ? "None" : (this.currentTarget instanceof PlayerEntity ? currentTarget.getName().getString() : "Mob");
    }

    @Override
    public @Nullable LivingEntity getTarget() {
        return currentTarget;
    }
}