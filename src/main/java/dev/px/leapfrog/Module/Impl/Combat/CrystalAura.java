package dev.px.leapfrog.Module.Impl.Combat;

import com.google.common.collect.EvictingQueue;
import com.google.common.collect.Lists;
import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Network.DisconnectEvent;
import dev.px.leapfrog.Event.Network.Packet.PacketReceiveEvent;
import dev.px.leapfrog.Event.Network.Packet.PacketSendEvent;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Event.Render.Render2DEvent;
import dev.px.leapfrog.Event.Render.Render3DEvent;
import dev.px.leapfrog.Event.World.WorldAddEntityEvent;
import dev.px.leapfrog.Event.World.WorldChangeEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.RotationModule;
import dev.px.leapfrog.Module.api.SubType;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Setting.Impl.SubMode;
import dev.px.leapfrog.Util.ADT.CircularQueue;
import dev.px.leapfrog.Util.Game.Entity.CrystalUtil;
import dev.px.leapfrog.Util.Game.Entity.EntityUtil;
import dev.px.leapfrog.Util.Game.Entity.PlayerUtil;
import dev.px.leapfrog.Util.Interfaces.TargetProvider;
import dev.px.leapfrog.Util.Math.Rotations.RotationUtil;
import dev.px.leapfrog.Util.Math.timer.AbstractTimer;
import dev.px.leapfrog.Util.Math.timer.Impl.StartTimer;
import dev.px.leapfrog.Util.Release.Beta;
import dev.px.leapfrog.Util.Render.Font.FontUtil;
import dev.px.leapfrog.Util.Render.RenderUtil;
import dev.px.leapfrog.Util.Render.WorldRenderer.WorldRendererUtil;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.AmbientEntity;
import net.minecraft.entity.mob.Angerable;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.passive.SquidEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;
import net.minecraft.network.packet.c2s.play.*;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.*;
import net.minecraft.world.RaycastContext;
import org.jetbrains.annotations.Nullable;

import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * TODO: REWRITE THIS SHITTY SKID
 *
 * I swear im not a bad dev I don't usually skid :(
 */
@Module.ModuleInterface(name = "Crystal Aura", type = Type.Combat, subType = SubType.OFFENSE, description = "Automatically places and breaks end crystals to attack enemies")
public class CrystalAura extends RotationModule implements TargetProvider {

    public CrystalAura() {
        super(1_000);
    }

    /**
     * General settings
     */
    private final BooleanSetting manual = new BooleanSetting("Manual Crystal", this, false);
    private final NumberSetting minDamage = new NumberSetting("Min Damage", this, 4.0f, 1.0f, 10.0f, 1);
    private final BooleanSetting armorBreaker = new BooleanSetting("Armor Breaker", this, true);
    private final NumberSetting armorScale = new NumberSetting("Armor Scale", this, 5.0f, 1.0f, 20.0f, 0, () -> !armorBreaker.getValue());
    private final NumberSetting lethalMultiplier = new NumberSetting("Lethal Multiplier", this, 1.5f, 0.0f, 4.0f, 1);
    private final BooleanSetting lethalDamageTick = new BooleanSetting("Lethal Damage Tick", this, false);

    /**
     * Multitask settings
     */
    private final BooleanSetting multitask = new BooleanSetting("Multitask", this, false);
    private final BooleanSetting whileMining = new BooleanSetting("While Mining", this, false);
    private final NumberSetting targetRange = new NumberSetting("Enemy Range", this, 10.0f, 1.0f, 13.0f, 1);

    /**
     * Instant settings
     */
    private final BooleanSetting instant = new BooleanSetting("Instant", this, false);
    private final BooleanSetting instantCalc = new BooleanSetting("Instant Calc", this, false, () -> !instant.getValue());
    private final NumberSetting instantDamage = new NumberSetting("Instant Damage", this, 6.0f, 1.0f, 10.0f, 1, () -> !(instant.getValue() && instantCalc.getValue()));
    private final BooleanSetting instantMax = new BooleanSetting("Instant Max", this, true, () -> !instant.getValue());

    /**
     * Interaction settings
     */
    private final BooleanSetting raytrace = new BooleanSetting("Raytrace", this, true);
    private final BooleanSetting swing = new BooleanSetting("Swing", this, true);

    /**
     * Rotation settings
     */
    private final BooleanSetting rotate = new BooleanSetting("Rotate", this, false);
    private final ModeSetting yawStep = new ModeSetting("Yaw Step", this, () -> !rotate.getValue())
            .add(new SubMode("Off"), new SubMode("Normal"), new SubMode("Limit"))
            .setDefault("Off");
    private final NumberSetting rotateLimit = new NumberSetting("Yaw Step Limit", this, 180, 1, 180, 0,
            () -> !(rotate.getValue() && !yawStep.getValue().getName().equals("Off")));

    /**
     * Entity targeting settings
     */
    private final BooleanSetting players = new BooleanSetting("Players", this, true);
    private final BooleanSetting monsters = new BooleanSetting("Monsters", this, false);
    private final BooleanSetting neutrals = new BooleanSetting("Neutrals", this, false);
    private final BooleanSetting animals = new BooleanSetting("Animals", this, false);

    /**
     * Break settings
     */
    private final NumberSetting breakSpeed = new NumberSetting("Break Speed", this, 18.0f, 0.1f, 20.0f, 1);
    private final NumberSetting attackDelay = new NumberSetting("Attack Delay", this, 0.0f, 0.0f, 5.0f, 1);
    private final NumberSetting attackFactor = new NumberSetting("Attack Factor", this, 0, 0, 3, 0, () -> !(attackDelay.getValue().floatValue() > 0.0f));
    private final BooleanSetting breakDelay = new BooleanSetting("Break Delay", this, false);
    private final NumberSetting breakTimeout = new NumberSetting("Break Timeout", this, 3.0f, 0.0f, 10.0f, 1, () -> !breakDelay.getValue());
    private final NumberSetting minTimeout = new NumberSetting("Min Timeout", this, 5.0f, 0.0f, 20.0f, 1, () -> !breakDelay.getValue());
    private final NumberSetting ticksExisted = new NumberSetting("Ticks Existed", this, 0, 0, 10, 0);
    private final NumberSetting breakRange = new NumberSetting("Break Range", this, 4.0f, 0.1f, 5.0f, 1);
    private final NumberSetting maxYOffset = new NumberSetting("Max Y Offset", this, 5.0f, 1.0f, 10.0f, 1);
    private final NumberSetting breakWallRange = new NumberSetting("Break Wall Range", this, 4.0f, 0.1f, 5.0f, 1);

    private final ModeSetting antiWeakness = new ModeSetting("Anti Weakness", this)
            .add(new SubMode("Off"), new SubMode("Normal"), new SubMode("Silent"), new SubMode("Silent Alt"))
            .setDefault("Off");

    private final NumberSetting swapDelay = new NumberSetting("Swap Penalty", this, 0.0f, 0.0f, 10.0f, 1);
    private final BooleanSetting inhibit = new BooleanSetting("Inhibit", this, true);

    /**
     * Placement settings
     */
    private final BooleanSetting place = new BooleanSetting("Place", this, true);
    private final NumberSetting placeSpeed = new NumberSetting("Place Speed", this, 18.0f, 0.1f, 20.0f, 1, () -> !place.getValue());
    private final NumberSetting placeRange = new NumberSetting("Place Range", this, 4.0f, 0.1f, 5.0f, 1, () -> !place.getValue());
    private final NumberSetting placeWallRange = new NumberSetting("Place Wall Range", this, 4.0f, 0.1f, 5.0f, 1, () -> !place.getValue());
    private final BooleanSetting placeRangeEye = new BooleanSetting("Place Range Eye", this, false, () -> !place.getValue());
    private final BooleanSetting placeRangeCenter = new BooleanSetting("Place Range Center", this, true, () -> !place.getValue());

    private final ModeSetting autoSwap = new ModeSetting("Swap", this, () -> !place.getValue())
            .add(new SubMode("Off"), new SubMode("Normal"), new SubMode("Silent"), new SubMode("Silent Alt"))
            .setDefault("Off");

    private final BooleanSetting antiSurround = new BooleanSetting("Anti Surround", this, false, () -> !place.getValue());
    private final BooleanSetting breakValid = new BooleanSetting("Strict", this, false, () -> !place.getValue());
    private final BooleanSetting strictDirection = new BooleanSetting("Strict Direction", this, true, () -> !place.getValue());
    private final BooleanSetting exposedDirection = new BooleanSetting("Strict Direction Exposed", this, false,
            () -> !(place.getValue() && strictDirection.getValue()));

    private final ModeSetting placements = new ModeSetting("Placements", this, () -> !place.getValue())
            .add(new SubMode("Native"), new SubMode("Strict"), new SubMode("Protocol"))
            .setDefault("Native");

    /**
     * Safety settings
     */
    private final BooleanSetting safety = new BooleanSetting("Safety", this, true);
    private final BooleanSetting safetyOverride = new BooleanSetting("Safety Override", this, false);
    private final NumberSetting maxLocalDamage = new NumberSetting("Max Local Damage", this, 12.0f, 4.0f, 20.0f, 1);
    private final BooleanSetting blockDestruction = new BooleanSetting("Block Destruction", this, false);

    /**
     * Render settings
     */
    private final BooleanSetting render = new BooleanSetting("Render", this, true);
    private final NumberSetting fadeTime = new NumberSetting("Fade Time", this, 250, 0, 1000, 0, () -> !(render.getValue()));
    private final BooleanSetting damageNametag = new BooleanSetting("Text Damage", this, false, () -> !render.getValue());

    private BooleanSetting smartToggle = new BooleanSetting("Smart Toggle", this, true);

    private Entity currentTarget;

    private DamageData<EndCrystalEntity> attackCrystal;
    private DamageData<BlockPos> placeCrystal;

    private BlockPos renderPos;
    private BlockPos renderSpawnPos;

    private Vec3d crystalRotation;
    private boolean attackRotate;
    private boolean rotated;
    private float[] silentRotations;

    private static final Box FULL_CRYSTAL_BB = new Box(0.0, 0.0, 0.0, 1.0, 2.0, 1.0);
    private static final Box HALF_CRYSTAL_BB = new Box(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
    private final AbstractTimer lastAttackTimer = new StartTimer();
    private final AbstractTimer lastPlaceTimer = new StartTimer();
    private final AbstractTimer lastSwapTimer = new StartTimer();
    private final AbstractTimer autoSwapTimer = new StartTimer();
    //
    private final CircularQueue<Long> attackLatency = new CircularQueue<>(20);
    private final List<BlockPos> manualCrystals = new ArrayList<>();
    private final Map<Integer, Long> attackPackets =
            Collections.synchronizedMap(new ConcurrentHashMap<>());
    private final Map<BlockPos, Long> placePackets =
            Collections.synchronizedMap(new ConcurrentHashMap<>());

    @Override
    protected void onDisable() {
        renderPos = null;
        attackCrystal = null;
        placeCrystal = null;
        crystalRotation = null;
        silentRotations = null;
        attackPackets.clear();
        placePackets.clear();
    }

    @Override
    protected void onEnable() {
        super.onEnable();
    }

    @Subscribe
    public void onTick(PlayerTickEvent event) {
        if(isNullCheck()) return;

        Leapfrog.THREAD.task().onGameThread().execute(() -> {
            if (mc.player == null || attackDelay.getValue().floatValue() <= 0.0) {
                return;
            }
            float attackFactor = 50.0f / Math.max(1.0f, this.attackFactor.getValue().floatValue());
            if (attackCrystal != null && lastAttackTimer.passed(attackDelay.getValue().floatValue() * attackFactor)) {
                attackCrystal(attackCrystal.getDamageData(), getCrystalHand());
                lastAttackTimer.reset();
            }
        });

        if (mc.player.isUsingItem() && mc.player.getActiveHand() == Hand.MAIN_HAND
                || mc.options.attackKey.isPressed() || PlayerUtil.isHotbarKeysPressed()) {
            autoSwapTimer.reset();
        }
        renderPos = null;
        ArrayList<Entity> entities = Lists.newArrayList(mc.world.getEntities());
        List<BlockPos> blocks = getSphere(mc.player.getPos());
        attackCrystal = calculateAttackCrystal(entities);
        if (place.getValue()) {
            placeCrystal = calculatePlaceCrystal(blocks, entities);
        }
        float breakDelay = 1000.0f - breakSpeed.getValue().floatValue() * 50.0f;
        if (this.breakDelay.getValue()) {
            breakDelay = Math.max(minTimeout.getValue().floatValue() * 50.0f, getBreakMs() + breakTimeout.getValue().floatValue() * 50.0f);
        }
        attackRotate = attackCrystal != null && attackDelay.getValue().floatValue() <= 0.0 && lastAttackTimer.passed(breakDelay);
        if (attackCrystal != null) {
            crystalRotation = attackCrystal.damageData.getPos();
        } else if (placeCrystal != null) {
            crystalRotation = placeCrystal.damageData.toCenterPos().add(0.0, 0.5, 0.0);
        }
        if (rotate.getValue() && crystalRotation != null && (placeCrystal == null || canHoldCrystal())) {
            float[] rotations = RotationUtil.getRotationsTo(mc.player.getEyePos(), crystalRotation);
            if (yawStep.getValue().getName().equalsIgnoreCase("Full") || yawStep.getValue().getName().equalsIgnoreCase("semi") && attackRotate) {
                float yaw;
                float serverYaw = Leapfrog.ROTATION.getWrappedYaw();
                float diff = serverYaw - rotations[0];
                float diff1 = Math.abs(diff);
                if (diff1 > 180.0f) {
                    diff += diff > 0.0f ? -360.0f : 360.0f;
                }
                int dir = diff > 0.0f ? -1 : 1;
                float deltaYaw = dir * rotateLimit.getValue().floatValue();
                if (diff1 > rotateLimit.getValue().floatValue()) {
                    yaw = serverYaw + deltaYaw;
                    rotated = false;
                } else {
                    yaw = rotations[0];
                    rotated = true;
                    crystalRotation = null;
                }
                rotations[0] = yaw;
            } else {
                rotated = true;
                crystalRotation = null;
            }
            setRotation(rotations[0], rotations[1]);
        } else {
            silentRotations = null;
        }
        if (isRotationBlocked() || !rotated && rotate.getValue()) {
            return;
        }
//        if (rotateSilentConfig.getValue() && silentRotations != null) {
//            setRotationSilent(silentRotations[0], silentRotations[1]);
//        }
        final Hand hand = getCrystalHand();
        if (attackCrystal != null) {
            // ChatUtil.clientSendMessage("yaw: " + rotations[0] + ", pitch: " + rotations[1]);
            if (attackRotate) {
                this.attackCrystal(attackCrystal.getDamageData(), hand);
                //setStage("ATTACKING");
                lastAttackTimer.reset();
            }
        }
        if (placeCrystal != null) {
            renderPos = placeCrystal.getDamageData();
            if (lastPlaceTimer.passed(1000.0f - placeSpeed.getValue().floatValue() * 50.0f)) {
                placeCrystal(placeCrystal.getDamageData(), hand);
                //setStage("PLACING");
                lastPlaceTimer.reset();
            }
        }

    }

    @Subscribe
    public void onPacketRecieve(PacketReceiveEvent event) {
        if(isNullCheck()) return;
        if (event.getPacket() instanceof PlaySoundS2CPacket packet && packet.getCategory() == SoundCategory.BLOCKS
                && packet.getSound().value() == SoundEvents.ENTITY_GENERIC_EXPLODE.value()) {
            for (Entity entity : Lists.newArrayList(mc.world.getEntities())) {
                if (entity instanceof EndCrystalEntity && entity.squaredDistanceTo(packet.getX(), packet.getY(), packet.getZ()) < 144.0) {
                    mc.executeSync(() -> {
                        mc.world.removeEntity(entity.getId(), Entity.RemovalReason.KILLED);
                    });
                }
            }
        }
    }

    @Subscribe
    public void onWorldAddEntity(WorldAddEntityEvent event) {
        if (!(event.getEntity() instanceof EndCrystalEntity crystalEntity)) {
            return;
        }
        Vec3d crystalPos = crystalEntity.getPos();
        BlockPos blockPos = BlockPos.ofFloored(crystalPos.add(0.0, -1.0, 0.0));
        boolean manualPos = manualCrystals.contains(blockPos);
        if (!instant.getValue() && !(manualPos && manual.getValue())) {
            return;
        }
        renderSpawnPos = blockPos;
        Long time = placePackets.remove(blockPos);
        attackRotate = time != null;
        if (attackRotate || manualPos) {
            attackInternal(crystalEntity, getCrystalHand());

            lastAttackTimer.reset();
        } else if (instantCalc.getValue()) {
            if (attackRangeCheck(crystalPos)) {
                return;
            }
            double selfDamage = CrystalUtil.getDamageTo(mc.player,
                    crystalPos, blockDestruction.getValue());
            if (playerDamageCheck(selfDamage)) {
                return;
            }
            for (Entity entity : mc.world.getEntities()) {
                if (entity == null || !entity.isAlive() || entity == mc.player
                        || !isValidTarget(entity)
                        || entity.getDisplayName() != null && Leapfrog.SOCIAL.isFriend(() -> entity.getDisplayName().getString())) {
                    continue;
                }
                double crystalDist = crystalPos.squaredDistanceTo(entity.getPos());
                if (crystalDist > 144.0f) {
                    continue;
                }
                double dist = mc.player.squaredDistanceTo(entity);
                if (dist > targetRange.getValue().floatValue() * targetRange.getValue().floatValue()) {
                    continue;
                }
                double damage = CrystalUtil.getDamageTo(entity,
                        crystalPos, blockDestruction.getValue());
                // TODO: Test this
                DamageData<EndCrystalEntity> data = new DamageData<>(crystalEntity,
                        entity, damage, selfDamage, crystalEntity.getBlockPos().down());
                attackRotate = damage > instantDamage.getValue().floatValue() || attackCrystal != null
                        && damage >= attackCrystal.getDamage() && instantMax.getValue()
                        || entity instanceof LivingEntity entity1 && isCrystalLethalTo(data, entity1);
                if (attackRotate) {
                    attackInternal(crystalEntity, getCrystalHand());
                    lastAttackTimer.reset();
                    break;
                }
            }
        }
    }

    private void attackInternal(EndCrystalEntity crystalEntity, Hand hand) {
        hand = hand != null ? hand : Hand.MAIN_HAND;
        // ((AccessorPlayerInteractEntityC2SPacket) packet).hookSetEntityId(id);
        this.sendPacket(PlayerInteractEntityC2SPacket.attack(crystalEntity, mc.player.isSneaking()));
        attackPackets.put(crystalEntity.getId(), System.currentTimeMillis());
        if (swing.getValue()) {
            mc.player.swingHand(hand);
        } else {
            this.sendPacket(new HandSwingC2SPacket(hand));
        }
    }

    @Subscribe
    public void onPacketSent(PacketSendEvent event) {
        if(isNullCheck()) return;
        if (event.getPacket() instanceof UpdateSelectedSlotC2SPacket) {
            lastSwapTimer.reset();
        } else if (event.getPacket() instanceof PlayerInteractBlockC2SPacket packet //&& !event.isClientPacket()
                && mc.player.getStackInHand(packet.getHand()).getItem() instanceof EndCrystalItem && manual.getValue()) {
            BlockHitResult result = packet.getBlockHitResult();
            manualCrystals.add(result.getBlockPos());
        } else if (event.getPacket() instanceof PlayerActionC2SPacket packet && packet.getAction() == PlayerActionC2SPacket.Action.START_DESTROY_BLOCK
                && antiSurround.getValue() && canUseCrystalOnBlock(packet.getPos())) {
//            Vec3d crystalPos = crystalDamageVec(packet.getPos());
//            for (Entity entity : mc.world.getEntities()) {
//                if (entity == null || !entity.isAlive() || entity == mc.player
//                        || !isValidTarget(entity)
//                        || Managers.SOCIAL.isFriend(entity.getUuid())) {
//                    continue;
//                }
//                double crystalDist = crystalPos.squaredDistanceTo(entity.getPos());
//                if (crystalDist > 144.0f) {
//                    continue;
//                }
//                double dist = mc.player.squaredDistanceTo(entity);
//                if (dist > targetRangeConfig.getValue() * targetRangeConfig.getValue()) {
//                    continue;
//                }
//                double damage = EndCrystalUtil.getDamageTo(entity,
//                        crystalPos, blockDestructionConfig.getValue());
//                if (!targetDamageCheck(damage, entity)) {
//                    placeCrystal(packet.getPos(), getCrystalHand());
//                    break;
//                }
//            }
        }
    }

    public void attackCrystal(EndCrystalEntity entity, Hand hand) {
        if (attackCheckPre(hand)) {
            return;
        }
        StatusEffectInstance weakness = mc.player.getStatusEffect(StatusEffects.WEAKNESS);
        StatusEffectInstance strength = mc.player.getStatusEffect(StatusEffects.STRENGTH);
        if (weakness != null && (strength == null || weakness.getAmplifier() > strength.getAmplifier())) {
            int slot = -1;
            for (int i = 0; i < 9; ++i) {
                ItemStack stack = mc.player.getInventory().getStack(i);
                if (!stack.isEmpty() && (stack.getItem() instanceof SwordItem
                        || stack.getItem() instanceof AxeItem
                        || stack.getItem() instanceof PickaxeItem)) {
                    slot = i;
                    break;
                }
            }
            if (slot != -1) {
                boolean canSwap = !antiWeakness.getValue().getName().equalsIgnoreCase("Normal") || autoSwapTimer.passed(500);
                if (!antiWeakness.getValue().getName().equalsIgnoreCase("Off") && canSwap) {
                    if (antiWeakness.getValue().getName().equalsIgnoreCase("Silent Alt")) {
                        mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId,
                                slot + 36, mc.player.getInventory().selectedSlot, SlotActionType.SWAP, mc.player);
                    } else if (antiWeakness.getValue().getName().equalsIgnoreCase("Silent")) {
                        Leapfrog.INVENTORY.setSlot(slot);
                    } else {
                        Leapfrog.INVENTORY.setClientSlot(slot);
                    }
                }
                attackInternal(entity, Hand.MAIN_HAND);
                if (canSwap) {
                    if (antiWeakness.getValue().getName().equalsIgnoreCase("Silent Alt")) {
                        mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId,
                                slot + 36, mc.player.getInventory().selectedSlot, SlotActionType.SWAP, mc.player);
                    } else if (antiWeakness.getValue().getName().equalsIgnoreCase("Silent")) {
                        Leapfrog.INVENTORY.syncToClient();
                    }
                }
            }
        } else {
            attackInternal(entity, hand);
        }
    }

    private void placeCrystal(BlockPos blockPos, Hand hand) {
        if (checkMultitask()) {
            return;
        }
        Direction sidePlace = getPlaceDirection(blockPos);
        // Vec3d vec3d = mc.player.getCameraPosVec(1.0f);
        // Vec3d vec3d1 = RotationUtil.getRotationVector();
        // Vec3d vec3d3 = vec3d.add(vec3d1.x * placeRangeConfig.getValue(),
        //        vec3d1.y * placeRangeConfig.getValue(), vec3d1.z * placeRangeConfig.getValue());
        // HitResult hitResult = mc.world.raycast(new RaycastContext(vec3d, vec3d3,
        //        RaycastContext.ShapeType.OUTLINE,
        //        RaycastContext.FluidHandling.NONE, mc.player));
        BlockHitResult result = new BlockHitResult(blockPos.toCenterPos(), sidePlace, blockPos, false);
        if (!autoSwap.getValue().getName().equalsIgnoreCase("Off") && hand != Hand.OFF_HAND && getCrystalHand() == null) {
            if ((autoSwap.getValue().getName().equalsIgnoreCase("Silent") || autoSwap.getValue().getName().equalsIgnoreCase("Silent Alt"))
                    && Leapfrog.INVENTORY.count(Items.END_CRYSTAL) == 0) {
                return;
            }
            int crystalSlot = getCrystalSlot();
            if (crystalSlot != -1) {
                boolean canSwap = !autoSwap.getValue().getName().equalsIgnoreCase("Normal") || autoSwapTimer.passed(500);
                if (canSwap) {
                    if (autoSwap.getValue().getName().equalsIgnoreCase("Silent Alt")) {
                        mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId,
                                crystalSlot + 36, mc.player.getInventory().selectedSlot, SlotActionType.SWAP, mc.player);
                    } else if (autoSwap.getValue().getName().equalsIgnoreCase("silent")) {
                        Leapfrog.INVENTORY.setSlot(crystalSlot);
                    } else {
                        Leapfrog.INVENTORY.setClientSlot(crystalSlot);
                    }
                }
                placeInternal(result, Hand.MAIN_HAND);
                placePackets.put(blockPos, System.currentTimeMillis());
                if (canSwap) {
                    if (autoSwap.getValue().getName().equalsIgnoreCase("silent alt")) {
                        mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId,
                                crystalSlot + 36, mc.player.getInventory().selectedSlot, SlotActionType.SWAP, mc.player);
                    } else if (autoSwap.getValue().getName().equalsIgnoreCase("silent")) {
                        Leapfrog.INVENTORY.syncToClient();
                    }
                }
            }
        } else if (isHoldingCrystal()) {
            placeInternal(result, hand);
            placePackets.put(blockPos, System.currentTimeMillis());
        }
    }


    private DamageData<EndCrystalEntity> calculateAttackCrystal(List<Entity> entities) {
        if (entities.isEmpty()) {
            return null;
        }
        DamageData<EndCrystalEntity> data = null;
        for (Entity crystal : entities) {
            if (!(crystal instanceof EndCrystalEntity crystal1) || !crystal.isAlive()) {
                continue;
            }
            Long time = attackPackets.get(crystal.getId());
            boolean attacked = time != null && time < getBreakMs();
            if ((crystal.age < ticksExisted.getValue().intValue() || attacked) && inhibit.getValue()) {
                continue;
            }
            if (attackRangeCheck(crystal1)) {
                continue;
            }
            double selfDamage = CrystalUtil.getDamageTo(mc.player,
                    crystal.getPos(), blockDestruction.getValue());
            boolean unsafeToPlayer = playerDamageCheck(selfDamage);
            if (unsafeToPlayer && !safetyOverride.getValue()) {
                continue;
            }
            for (Entity entity : entities) {
                if (entity == null || !entity.isAlive() || entity == mc.player
                        || !isValidTarget(entity)
                        || entity.getDisplayName() != null && Leapfrog.SOCIAL.isFriend(() -> entity.getDisplayName().getString())) {
                    continue;
                }
                double crystalDist = crystal.squaredDistanceTo(entity);
                if (crystalDist > 144.0f) {
                    continue;
                }
                double dist = mc.player.squaredDistanceTo(entity);
                if (dist > targetRange.getValue().floatValue() * targetRange.getValue().floatValue()) {
                    continue;
                }
                double damage = CrystalUtil.getDamageTo(entity,
                        crystal.getPos(), blockDestruction.getValue());
                if (checkOverrideSafety(unsafeToPlayer, damage, entity)) {
                    continue;
                }
                if (data == null || damage > data.getDamage()) {
                    this.currentTarget = entity;
                    data = new DamageData<>(crystal1, entity,
                            damage, selfDamage, crystal1.getBlockPos().down());
                }
            }
        }
        if (data == null || targetDamageCheck(data)) {
            return null;
        }
        return data;
    }

    private boolean canHoldCrystal() {
        return isHoldingCrystal() || !autoSwap.getValue().getName().equalsIgnoreCase("off") && getCrystalSlot() != -1;
    }

    private DamageData<BlockPos> calculatePlaceCrystal(List<BlockPos> placeBlocks, List<Entity> entities) {
        if (placeBlocks.isEmpty() || entities.isEmpty()) {
            return null;
        }
        DamageData<BlockPos> data = null;
        for (BlockPos pos : placeBlocks) {
            if (!canUseCrystalOnBlock(pos) || placeRangeCheck(pos)) {
                continue;
            }
            double selfDamage = CrystalUtil.getDamageTo(mc.player,
                    crystalDamageVec(pos), blockDestruction.getValue());
            boolean unsafeToPlayer = playerDamageCheck(selfDamage);
            if (unsafeToPlayer && !safetyOverride.getValue()) {
                continue;
            }
            for (Entity entity : entities) {
                if (entity == null || !entity.isAlive() || entity == mc.player
                        || !isValidTarget(entity)
                        || entity.getDisplayName() != null && Leapfrog.SOCIAL.isFriend(() -> entity.getDisplayName().getString())) {
                    continue;
                }
                double blockDist = pos.getSquaredDistance(entity.getPos());
                if (blockDist > 144.0f) {
                    continue;
                }
                double dist = mc.player.squaredDistanceTo(entity);
                if (dist > targetRange.getValue().floatValue() * targetRange.getValue().floatValue()) {
                    continue;
                }
                double damage = CrystalUtil.getDamageTo(entity,
                        crystalDamageVec(pos), blockDestruction.getValue());
                if (checkOverrideSafety(unsafeToPlayer, damage, entity)) {
                    continue;
                }
                if (data == null || damage > data.getDamage()) {
                    this.currentTarget = entity;
                    data = new DamageData<>(pos, entity, damage, selfDamage);
                }
            }
        }
        if (data == null || targetDamageCheck(data)) {
            return null;
        }
        return data;
    }

    /**
     * Returns <tt>true</tt> if an {@link EndCrystalItem} can be used on the
     * param {@link BlockPos}.
     *
     * @param p The block pos
     * @return Returns <tt>true</tt> if the crystal item can be placed on the
     * block
     */
    public boolean canUseCrystalOnBlock(BlockPos p) {
        BlockState state = mc.world.getBlockState(p);
        if (!state.isOf(Blocks.OBSIDIAN) && !state.isOf(Blocks.BEDROCK)) {
            return false;
        }
        BlockPos p2 = p.up();
        BlockState state2 = mc.world.getBlockState(p2);
        // ver 1.12.2 and below
        if (placements.getValue().getName().equalsIgnoreCase("Protocol") && !mc.world.isAir(p2.up())) {
            return false;
        }
        if (!mc.world.isAir(p2) && !state2.isOf(Blocks.FIRE)) {
            return false;
        } else {
            final Box bb = FULL_CRYSTAL_BB;
            double d = p2.getX();
            double e = p2.getY();
            double f = p2.getZ();
            List<Entity> list = getEntitiesBlockingCrystal(new Box(d, e, f,
                    d + bb.maxX, e + bb.maxY, f + bb.maxZ));
            return list.isEmpty();
        }
    }

    /**
     * @param pos
     * @return
     */
    private boolean placeRangeCheck(BlockPos pos) {
        Vec3d player = placeRangeEye.getValue() ? mc.player.getEyePos() : mc.player.getPos();
        double dist = placeRangeCenter.getValue() ?
                player.squaredDistanceTo(pos.toCenterPos()) : pos.getSquaredDistance(player.x, player.y, player.z);
        if (dist > placeRange.getValue().doubleValue() * placeRange.getValue().doubleValue()) {
            return true;
        }
        Vec3d raytrace = Vec3d.of(pos).add(0.0, this.raytrace.getValue() ? 2.700000047683716 : 1.0, 0.0);
        BlockHitResult result = mc.world.raycast(new RaycastContext(
                mc.player.getEyePos(), raytrace,
                RaycastContext.ShapeType.COLLIDER,
                RaycastContext.FluidHandling.NONE, mc.player));
        float maxDist = breakRange.getValue().floatValue() * breakRange.getValue().floatValue();
        if (result != null && result.getType() == HitResult.Type.BLOCK && result.getBlockPos() != pos) {
            maxDist = breakWallRange.getValue().floatValue() * breakWallRange.getValue().floatValue();
            if (dist > placeWallRange.getValue().floatValue() * placeWallRange.getValue().floatValue()) {
                return true;
            }
        }
        return breakValid.getValue() && dist > maxDist;
    }

    private List<Entity> getEntitiesBlockingCrystal(Box box) {
        List<Entity> entities = new CopyOnWriteArrayList<>(
                mc.world.getOtherEntities(null, box));
        //
        for (Entity entity : entities) {
            if (entity == null || !entity.isAlive()
                    || entity instanceof ExperienceOrbEntity) {
                entities.remove(entity);
            } else if (entity instanceof EndCrystalEntity entity1
                    // && !intersectingCrystalCheck(entity1) // TODO: More advanced check for intersecting crystals
                    && entity1.getBoundingBox().intersects(box) || attackPackets.containsKey(entity.getId()) && entity.age < ticksExisted.getValue().intValue()) {
                entities.remove(entity);
            }
        }
        return entities;
    }

    private boolean targetDamageCheck(DamageData<?> crystal) {
        double minDmg = minDamage.getValue().doubleValue();
        if (crystal.getAttackTarget() instanceof LivingEntity entity && isCrystalLethalTo(crystal, entity)) {
            minDmg = 2.0f;
        }
        return crystal.getDamage() < minDmg;
    }

    private boolean attackRangeCheck(EndCrystalEntity entity) {
        return attackRangeCheck(entity.getPos());
    }

    private boolean checkOverrideSafety(boolean unsafeToPlayer, double damage, Entity entity) {
        return safetyOverride.getValue() && unsafeToPlayer && damage < EntityUtil.getHealth(entity) + 0.5;
    }

    private int getCrystalSlot() {
        int slot = -1;
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.getItem() instanceof EndCrystalItem) {
                slot = i;
                break;
            }
        }
        return slot;
    }

    private boolean isHoldingCrystal() {
        if (!checkMultitask() && (this.autoSwap.getValue().getName().equalsIgnoreCase("Silent") || this.autoSwap.getValue().getName().equalsIgnoreCase("Silent Alt"))) {
            return true;
        }
        return getCrystalHand() != null;
    }

    private Vec3d crystalDamageVec(BlockPos pos) {
        return Vec3d.of(pos).add(0.5, 1.0, 0.5);
    }

    private void placeInternal(BlockHitResult result, Hand hand) {
        if (hand == null) {
            return;
        }
        this.sendSequencedPacket(id -> new PlayerInteractBlockC2SPacket(hand, result, id));
        if (swing.getValue()) {
            mc.player.swingHand(hand);
        } else {
            this.sendPacket(new HandSwingC2SPacket(hand));
        }
    }


    /**
     * Returns <tt>true</tt> if the {@link Entity} is a valid enemy to attack.
     *
     * @param e The potential enemy entity
     * @return <tt>true</tt> if the entity is an enemy
     */
    private boolean isValidTarget(Entity e) {
        return (e instanceof PlayerEntity p && players.getValue() && !EntityUtil.isDev(p))
                || e instanceof Monster && monsters.getValue()
                || e instanceof Angerable && !((Angerable) e).hasAngerTime() && neutrals.getValue()
                || e instanceof PassiveEntity || e instanceof AmbientEntity
                || e instanceof SquidEntity && animals.getValue();
    }


    private boolean playerDamageCheck(double playerDamage) {
        if (!mc.player.isCreative()) {
            float health = mc.player.getHealth() + mc.player.getAbsorptionAmount();
            if (safety.getValue() && playerDamage >= health + 0.5f) {
                return true;
            }
            return playerDamage > maxLocalDamage.getValue().floatValue();
        }
        return false;
    }

    /**
     * @param entityPos
     * @return
     */
    private boolean attackRangeCheck(Vec3d entityPos) {
        Vec3d playerPos = mc.player.getEyePos();
        double dist = playerPos.squaredDistanceTo(entityPos);
        if (dist > breakRange.getValue().doubleValue() * breakRange.getValue().doubleValue()) {
            return true;
        }
        double yOff = Math.abs(entityPos.getY() - mc.player.getY());
        if (yOff > maxYOffset.getValue().doubleValue()) {
            return true;
        }
        BlockHitResult result = mc.world.raycast(new RaycastContext(
                playerPos, entityPos, RaycastContext.ShapeType.COLLIDER,
                RaycastContext.FluidHandling.NONE, mc.player));
        return result.getType() != HitResult.Type.MISS
                && dist > breakWallRange.getValue().doubleValue() * breakWallRange.getValue().doubleValue();
    }

    private Direction getPlaceDirection(BlockPos blockPos) {
        int x = blockPos.getX();
        int y = blockPos.getY();
        int z = blockPos.getZ();
        if (strictDirection.getValue()) {
            if (mc.player.getY() >= blockPos.getY()) {
                return Direction.UP;
            }
            BlockHitResult result = mc.world.raycast(new RaycastContext(
                    mc.player.getEyePos(), new Vec3d(x + 0.5, y + 0.5, z + 0.5),
                    RaycastContext.ShapeType.OUTLINE,
                    RaycastContext.FluidHandling.NONE, mc.player));
            if (result != null && result.getType() == HitResult.Type.BLOCK) {
                Direction direction = result.getSide();
                if (!exposedDirection.getValue() || mc.world.isAir(blockPos.offset(direction))) {
                    return direction;
                }
            }
        } else {
            if (mc.world.isInBuildLimit(blockPos)) {
                return Direction.DOWN;
            }
            BlockHitResult result = mc.world.raycast(new RaycastContext(
                    mc.player.getEyePos(), new Vec3d(x + 0.5, y + 0.5, z + 0.5),
                    RaycastContext.ShapeType.OUTLINE,
                    RaycastContext.FluidHandling.NONE, mc.player));
            if (result != null && result.getType() == HitResult.Type.BLOCK) {
                return result.getSide();
            }
        }
        return Direction.UP;
    }

    private boolean isFeetSurrounded(LivingEntity entity) {
        BlockPos pos1 = entity.getBlockPos();
        if (!mc.world.getBlockState(pos1).isReplaceable()) {
            return true;
        }
        for (Direction direction : Direction.values()) {
            if (!direction.getAxis().isHorizontal()) {
                continue;
            }
            BlockPos pos2 = pos1.offset(direction);
            if (mc.world.getBlockState(pos2).isReplaceable()) {
                return false;
            }
        }
        return true;
    }

    public boolean isCrystalLethalTo(DamageData<?> crystal, LivingEntity entity) {
        if (!isFeetSurrounded(entity)) {
            return false;
        }
        if (lethalDamageTick.getValue()) {
            return lastAttackTimer.passed(500);
        }
        float health = entity.getHealth() + entity.getAbsorptionAmount();
        if (crystal.getDamage() * (1.0f + lethalMultiplier.getValue().floatValue()) >= health + 0.5f) {
            return true;
        }
        if (armorBreaker.getValue()) {
            for (ItemStack armorStack : entity.getArmorItems()) {
                int n = armorStack.getDamage();
                int n1 = armorStack.getMaxDamage();
                float durability = ((n1 - n) / (float) n1) * 100.0f;
                if (durability < armorScale.getValue().floatValue()) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean attackCheckPre(Hand hand) {
        if (!lastSwapTimer.passed(swapDelay.getValue().floatValue() * 25.0f)) {
            return true;
        }
        if (hand == Hand.MAIN_HAND) {
            return checkMultitask();
        }
        return false;
    }

    private boolean checkMultitask() {
        return !multitask.getValue() && mc.player.isUsingItem()
                || !whileMining.getValue() && mc.interactionManager.isBreakingBlock();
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

    private List<BlockPos> getSphere(Vec3d origin) {
        List<BlockPos> sphere = new ArrayList<>();
        double rad = Math.ceil(placeRange.getValue().doubleValue());
        for (double x = -rad; x <= rad; ++x) {
            for (double y = -rad; y <= rad; ++y) {
                for (double z = -rad; z <= rad; ++z) {
                    Vec3i pos = new Vec3i((int) (origin.getX() + x),
                            (int) (origin.getY() + y), (int) (origin.getZ() + z));
                    final BlockPos p = new BlockPos(pos);
                    sphere.add(p);
                }
            }
        }
        return sphere;
    }

    @Subscribe
    public void onRender3d(Render3DEvent event) {
        if(isNullCheck()) return;
        if(!render.getValue()) return;

        if(renderPos != null && isHoldingCrystal()) {
            Leapfrog.RENDERER.addPlacement(renderPos, fadeTime.getValue().intValue());
            if(damageNametag.getValue() && placeCrystal != null) {
                WorldRendererUtil.drawTextIn3D(
                        String.valueOf(placeCrystal.getDamage()),
                        new Vec3d(renderPos.getX() + 0.5, renderPos.getY() + 0.5, renderPos.getZ() + 0.5),
                        0,
                        0,
                        0,
                        new Color(255, 255, 255), FontUtil.regular14);
            }

        }
    }

    /*
    @Subscribe
    public void onRender2D(Render2DEvent event) {
        int y = 5;
        int x = 5;

        // Basic module state
        event.getContext().drawText(mc.textRenderer, "Place Crystal: " + (renderPos != null ? "Yes" : "No"), x, y, 0xFFFFFFFF, true);
        y += 12;

        event.getContext().drawText(mc.textRenderer, "Crystal Hand: " + (getCrystalHand() != null ? getCrystalHand().toString() : "None"), x, y, 0xFFFFFFFF, true);
        y += 12;

        event.getContext().drawText(mc.textRenderer, "Holding Crystal: " + isHoldingCrystal(), x, y, 0xFFFFFFFF, true);
        y += 12;

        // Placement timing info
        long placeDelay = (long)(1000.0f - placeSpeed.getValue().floatValue() * 50.0f);
        boolean placeTimePassed = lastPlaceTimer.passed(placeDelay);
        event.getContext().drawText(mc.textRenderer, "Place Delay: " + placeDelay + "ms (Passed: " + placeTimePassed + ")", x, y, placeTimePassed ? 0xFF00FF00 : 0xFFFF0000, true);
        y += 12;

        // Auto swap info
        event.getContext().drawText(mc.textRenderer, "Auto Swap: " + autoSwap.getValue().getName(), x, y, 0xFFFFFFFF, true);
        y += 12;

        if (autoSwap.getValue().getName().equalsIgnoreCase("Silent") || autoSwap.getValue().getName().equalsIgnoreCase("Silent Alt")) {
            event.getContext().drawText(mc.textRenderer, "Inventory Crystal Count: " + Leapfrog.INVENTORY.count(Items.END_CRYSTAL), x, y, 0xFFFFFFFF, true);
            y += 12;
        }

        int crystalSlot = getCrystalSlot();
        event.getContext().drawText(mc.textRenderer, "Crystal Slot: " + crystalSlot, x, y, crystalSlot != -1 ? 0xFF00FF00 : 0xFFFF0000, true);
        y += 12;

        // Multitask checks
        boolean multitaskBlocked = checkMultitask();
        event.getContext().drawText(mc.textRenderer, "Multitask Blocked: " + multitaskBlocked, x, y, multitaskBlocked ? 0xFFFF0000 : 0xFF00FF00, true);
        y += 12;

        // Swap timing
        boolean swapTimePassed = autoSwapTimer.passed(500);
        event.getContext().drawText(mc.textRenderer, "Swap Timer Passed: " + swapTimePassed, x, y, swapTimePassed ? 0xFF00FF00 : 0xFFFF0000, true);
        y += 24;

        // If we have a valid place position
        if (placeCrystal != null) {
            BlockPos pos = placeCrystal.getDamageData();
            event.getContext().drawText(mc.textRenderer, "Place Pos: " + pos.getX() + "," + pos.getY() + "," + pos.getZ(), x, y, 0xFFFFFFFF, true);
            y += 12;

            boolean canPlace = canUseCrystalOnBlock(pos);
            event.getContext().drawText(mc.textRenderer, "Can Place: " + canPlace, x, y, canPlace ? 0xFF00FF00 : 0xFFFF0000, true);
            y += 12;

            boolean inRange = !placeRangeCheck(pos);
            event.getContext().drawText(mc.textRenderer, "In Range: " + inRange, x, y, inRange ? 0xFF00FF00 : 0xFFFF0000, true);
            y += 12;

            event.getContext().drawText(mc.textRenderer, "Damage: " + String.format("%.1f", placeCrystal.getDamage()), x, y, 0xFFFFFFFF, true);
            y += 12;

            event.getContext().drawText(mc.textRenderer, "Self Damage: " + String.format("%.1f", placeCrystal.getSelfDamage()), x, y, 0xFFFFFFFF, true);
        }
    }
     */

    @Override
    public @Nullable LivingEntity getTarget() {
        if(placeCrystal != null && placeCrystal.attackTarget != null) {
            if (this.placeCrystal.attackTarget instanceof LivingEntity) {
                return (LivingEntity) currentTarget;
            }
        }

        return null;
    }

    /**
     *
     * @return
     */
    public int getBreakMs() {
        float avg = 0.0f;
        // fix ConcurrentModificationException
        ArrayList<Long> latencyCopy = Lists.newArrayList(attackLatency);
        if (!latencyCopy.isEmpty()) {
            for (float t : latencyCopy) {
                avg += t;
            }
            avg /= latencyCopy.size();
        }
        return (int) avg;
    }

    public boolean isAttacking() {
        return attackCrystal != null;
    }

    public boolean isPlacing() {
        return placeCrystal != null;
    }

    @Override
    public String getMetaData() {
        if(getTarget() instanceof PlayerEntity) {
            return getTarget().getName().getString() + " | " + getBreakMs();
        }
        return "" + getBreakMs();
    }

    private Hand getCrystalHand() {
        final ItemStack offhand = mc.player.getOffHandStack();
        final ItemStack mainhand = mc.player.getMainHandStack();
        if (offhand.getItem() instanceof EndCrystalItem) {
            return Hand.OFF_HAND;
        } else if (mainhand.getItem() instanceof EndCrystalItem) {
            return Hand.MAIN_HAND;
        }
        return null;
    }

    private static class DamageData<T> {

        private final List<String> tags = new ArrayList<>();
        private T damageData;
        private Entity attackTarget;
        private BlockPos blockPos;
        private double damage, selfDamage;

        public DamageData() {

        }

        public DamageData(BlockPos damageData, Entity attackTarget, double damage, double selfDamage) {
            this.damageData = (T) damageData;
            this.attackTarget = attackTarget;
            this.damage = damage;
            this.selfDamage = selfDamage;
            this.blockPos = damageData;
        }

        public DamageData(T damageData, Entity attackTarget, double damage, double selfDamage, BlockPos blockPos) {
            this.damageData = damageData;
            this.attackTarget = attackTarget;
            this.damage = damage;
            this.selfDamage = selfDamage;
            this.blockPos = blockPos;
        }

        //
        public void addTag(String tag) {
            tags.add(tag);
        }

        public void setDamageData(T damageData, Entity attackTarget, double damage, double selfDamage) {
            this.damageData = damageData;
            this.attackTarget = attackTarget;
            this.damage = damage;
            this.selfDamage = selfDamage;
        }

        public T getDamageData() {
            return damageData;
        }

        public Entity getAttackTarget() {
            return attackTarget;
        }

        public double getDamage() {
            return damage;
        }

        public double getSelfDamage() {
            return selfDamage;
        }

        public BlockPos getBlockPos() {
            return blockPos;
        }
    }

    private class AttackCrystalTask implements Callable<DamageData<EndCrystalEntity>> {
        private final List<Entity> threadSafeEntities;

        public AttackCrystalTask(List<Entity> threadSafeEntities) {
            this.threadSafeEntities = threadSafeEntities;
        }

        @Override
        public DamageData<EndCrystalEntity> call() throws Exception {
            return calculateAttackCrystal(threadSafeEntities);
        }
    }

    private class PlaceCrystalTask implements Callable<DamageData<BlockPos>> {
        private final List<BlockPos> threadSafeBlocks;
        private final List<Entity> threadSafeEntities;

        public PlaceCrystalTask(List<BlockPos> threadSafeBlocks,
                                List<Entity> threadSafeEntities) {
            this.threadSafeBlocks = threadSafeBlocks;
            this.threadSafeEntities = threadSafeEntities;
        }

        @Override
        public DamageData<BlockPos> call() throws Exception {
            return calculatePlaceCrystal(threadSafeBlocks, threadSafeEntities);
        }
    }
}
