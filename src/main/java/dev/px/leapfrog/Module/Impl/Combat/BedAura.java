package dev.px.leapfrog. Module.Impl. Combat;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Player.PlayerUpdateEvent;
import dev.px.leapfrog. Event.Render. Render3DEvent;
import dev.px.leapfrog. Leapfrog;
import dev.px.leapfrog. Manager. Visuals.BlockRendererManager;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.BlockPlacementModule;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting. Impl.ModeSetting;
import dev.px.leapfrog.Setting. Impl.NumberSetting;
import dev.px.leapfrog.Setting.Impl.SubMode;
import dev.px.leapfrog. Util.ADT.Pair;
import dev. px.leapfrog. Util.Game.Block.BlockUtil;
import dev. px.leapfrog. Util.Game.Entity.CrystalUtil;
import dev.px.leapfrog. Util.Game.Entity.EntityUtil;
import dev.px. leapfrog.Util. Math.Rotations. RotationUtil;
import dev.px.leapfrog. Util.Release.Development;
import net.minecraft.block.BedBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net. minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft. item.BedItem;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet. c2s.play.HandSwingC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft. util.math.Direction;
import net.minecraft.util.math. Vec3d;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Module. ModuleInterface(name = "Bed Aura", type = Type.Combat, description = "Attempts to kill enemies with beds")
public class BedAura extends BlockPlacementModule {

    private final BooleanSetting players = new BooleanSetting("Players", this, true);
    private final BooleanSetting hostiles = new BooleanSetting("Hostiles", this, false);
    private final BooleanSetting passives = new BooleanSetting("Passives", this, false);

    private final ModeSetting mode = new ModeSetting("Mode", this)
            .add(new SubMode("Normal"))
            .add(new SubMode("Suicide"))
            .setDefault("Normal");

    private final BooleanSetting place = new BooleanSetting("Place", this, true);
    private final NumberSetting placeRange = new NumberSetting("Place Range", this, 4.0f, 0.1f, 5.0f, 1, () -> ! place.getValue());
    private final NumberSetting placeDelay = new NumberSetting("Place Delay", this, 1, 0, 20, 0, () -> !place.getValue());

    private final BooleanSetting _break = new BooleanSetting("Break", this, true);
    private final NumberSetting breakDelay = new NumberSetting("Break Delay", this, 1, 0, 20, 0, () -> !_break.getValue());

    private final BooleanSetting autoSwap = new BooleanSetting("Auto Swap", this, true);
    private final BooleanSetting swapBack = new BooleanSetting("Swap Back", this, false, () -> ! autoSwap.getValue());

    private final BooleanSetting rotate = new BooleanSetting("Rotate", this, true);
    private final BooleanSetting clientSwing = new BooleanSetting("Client Swing", this, false);

    private final NumberSetting targetRange = new NumberSetting("Target Range", this, 10.0f, 1.0f, 15.0f, 1);
    private final NumberSetting minDamage = new NumberSetting("Min Damage", this, 6.0f, 0.0f, 20.0f, 1);
    private final NumberSetting maxSelfDamage = new NumberSetting("Max Self Damage", this, 8.0f, 0.0f, 20.0f, 1,
            () -> mode.getValue().getName().equals("Suicide"));

    private LivingEntity currentTarget;
    private BedData bestBed;
    private BlockPos placedBed;
    private int lastBedSlot = -1;
    private int previousSlot = -1;
    private int placeTicks;
    private int breakTicks;

    @Override
    protected void onEnable() {
        if (mc.world == null) return;
        reset();
    }

    @Override
    protected void onDisable() {
        if (swapBack.getValue() && previousSlot != -1 && previousSlot != lastBedSlot) {
            Leapfrog.INVENTORY. setClientSlot(previousSlot);
        }
        reset();
    }

    @Subscribe
    public void onUpdate(PlayerUpdateEvent event) {
        if (isNullCheck()) return;

        if (_break.getValue() && placedBed != null && ++breakTicks >= breakDelay. getValue().intValue()) {
            if (isBedAt(placedBed)) {
                breakBed(placedBed);
            }
            placedBed = null;
            breakTicks = 0;
        }

        int bedSlot = findBedSlot();
        if (bedSlot == -1) {
            bestBed = null;
            return;
        }

        if (! isHoldingBed()) {
            if (! autoSwap.getValue()) return;
            if (previousSlot == -1) previousSlot = mc.player.getInventory().selectedSlot;
            Leapfrog. INVENTORY. setClientSlot(bedSlot);
            lastBedSlot = bedSlot;
        }

        if (bedSlotChanged(bedSlot) && autoSwap.getValue()) {
            Leapfrog. INVENTORY.setClientSlot(bedSlot);
            lastBedSlot = bedSlot;
        }

        updateTarget();
        if (currentTarget == null) {
            bestBed = null;
            return;
        }

        List<BlockPos> sphere = BlockUtil.getSphere(mc.player.getBlockPos(),
                placeRange.getValue().floatValue(),
                (int) placeRange.getValue().floatValue(),
                false, true, 0);

        bestBed = findBestBed(getPossibleBedSpots(sphere)).orElse(null);

        if (bestBed != null && place.getValue() && ++placeTicks >= placeDelay.getValue().intValue()) {
            if (placeBed(bestBed)) {
                placedBed = bestBed.getBedPosition().getKey();
                placeTicks = 0;
            }
        }
    }

    @Subscribe
    public void onRender3D(Render3DEvent event) {
        if (bestBed == null) return;
        BlockRendererManager renderer = Leapfrog.RENDERER;
        BlockPos pos1 = bestBed.getBedPosition().getKey();
        BlockPos pos2 = bestBed.getBedPosition().getValue();
        if (! renderer.isRendering(pos1)) renderer.addPlacement(pos1, 1000);
        if (!renderer.isRendering(pos2)) renderer.addPlacement(pos2, 1000);
    }

    private boolean placeBed(BedData bedData) {
        if (!isHoldingBed()) return false;
        return Leapfrog.INTERACTION. placeBlock(
                bedData.getBedPosition().getKey(),
                bedData.getDirection(),
                mc.player.getInventory().selectedSlot,
                clientSwing.getValue(),
                rotate.getValue() ? (state, angles) -> {
                    if (state) setRotation(angles[0], angles[1]);
                } : null
        );
    }

    private void breakBed(BlockPos pos) {
        if (rotate.getValue()) {
            float[] angles = RotationUtil.getRotationsTo(mc.player. getEyePos(), Vec3d.ofCenter(pos));
            setRotation(angles[0], angles[1]);
        }

        mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND,
                new net.minecraft.util.hit.BlockHitResult(
                        Vec3d.ofCenter(pos),
                        Direction.UP,
                        pos,
                        false
                ));

        if (clientSwing.getValue()) {
            mc.player.swingHand(Hand.MAIN_HAND);
        } else {
            mc.player.networkHandler.sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
        }
    }

    private boolean isBedAt(BlockPos pos) {
        if (mc.world. getBlockState(pos).getBlock() instanceof BedBlock) return true;
        for (Direction dir : Direction.Type. HORIZONTAL) {
            if (mc.world.getBlockState(pos.offset(dir)).getBlock() instanceof BedBlock) return true;
        }
        return false;
    }

    private boolean isHoldingBed() {
        return mc.player. getMainHandStack().getItem() instanceof BedItem;
    }

    private int findBedSlot() {
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getStack(i).getItem() instanceof BedItem) return i;
        }
        return -1;
    }

    private boolean bedSlotChanged(int current) {
        return lastBedSlot != -1 && current != lastBedSlot && current != -1;
    }

    private Optional<BedData> findBestBed(List<BedData> beds) {
        boolean isSuicide = mode.getValue().getName().equals("Suicide");
        return beds.stream()
                .filter(bed -> isSuicide || (bed.getSelfDamage() < mc.player.getHealth() + mc.player.getAbsorptionAmount()
                        && bed.getSelfDamage() <= maxSelfDamage.getValue().doubleValue()))
                .max(Comparator.comparingDouble(bed -> {
                    if (isSuicide) return bed.getEnemyDamage();
                    double ratio = bed.getSelfDamage() > 0 ? bed.getEnemyDamage() / bed.getSelfDamage() : bed.getEnemyDamage();
                    return bed.getEnemyDamage() * 2.0 + ratio;
                }));
    }

    private List<BedData> getPossibleBedSpots(List<BlockPos> positions) {
        List<BedData> bedSpots = new ArrayList<>();
        if (currentTarget == null) return bedSpots;

        for (BlockPos pos : positions) {
            if (mc.player.getPos().distanceTo(Vec3d.ofCenter(pos)) > placeRange.getValue().doubleValue()) continue;

            for (Direction dir : Direction.Type.HORIZONTAL) {
                BlockPos secondPos = pos.offset(dir);
                if (! isValidBedPlacement(pos, secondPos)) continue;

                Vec3d bedCenter = Vec3d.ofCenter(pos).add(Vec3d.ofCenter(secondPos)).multiply(0.5);
                double enemyDmg = CrystalUtil. getDamageTo(currentTarget, bedCenter, false);
                double selfDmg = CrystalUtil.getDamageTo(mc.player, bedCenter, false);

                if (enemyDmg >= minDamage.getValue().doubleValue()) {
                    bedSpots. add(new BedData(new Pair<>(pos, secondPos), dir, enemyDmg, selfDmg));
                }
            }
        }
        return bedSpots;
    }

    private boolean isValidBedPlacement(BlockPos pos1, BlockPos pos2) {
        if (! mc.world.getBlockState(pos1).isReplaceable() || !mc.world.getBlockState(pos2).isReplaceable()) return false;
        if (! mc.world.getBlockState(pos1.down()).isSolidBlock(mc.world, pos1.down())
                || !mc.world. getBlockState(pos2.down()).isSolidBlock(mc.world, pos2.down())) return false;

        double reach = placeRange.getValue().doubleValue();
        return mc.player.getEyePos().distanceTo(Vec3d.ofCenter(pos1)) <= reach
                && mc.player.getEyePos().distanceTo(Vec3d.ofCenter(pos2)) <= reach;
    }

    private void updateTarget() {
        List<LivingEntity> targets = new ArrayList<>();
        for (Entity entity : mc.world.getEntities()) {
            if (!(entity instanceof LivingEntity living) || entity == mc.player) continue;
            if (living. isDead() || living.getHealth() <= 0) continue;
            if (living.distanceTo(mc.player) > targetRange.getValue().floatValue()) continue;

            boolean valid = (entity instanceof PlayerEntity && players.getValue())
                    || (entity instanceof HostileEntity && hostiles.getValue())
                    || (entity instanceof PassiveEntity && passives. getValue());
            if (!valid) continue;

            if (entity instanceof PlayerEntity p && EntityUtil.isDev(p)) continue;
            targets.add(living);
        }

        currentTarget = targets.isEmpty() ? null : targets.stream()
                .min(Comparator.comparingDouble(e -> e.distanceTo(mc.player)))
                .orElse(null);
    }

    private void reset() {
        currentTarget = null;
        bestBed = null;
        placedBed = null;
        lastBedSlot = -1;
        previousSlot = -1;
        placeTicks = 0;
        breakTicks = 0;
    }

    @Override
    public String getMetaData() {
        if (currentTarget == null) return "None";
        String name = currentTarget instanceof PlayerEntity ? currentTarget.getName().getString() : "Mob";
        return name;
    }

    private static class BedData {
        private final Pair<BlockPos, BlockPos> bedPosition;
        private final Direction direction;
        private final double enemyDamage;
        private final double selfDamage;

        public BedData(Pair<BlockPos, BlockPos> bedPosition, Direction direction, double enemyDamage, double selfDamage) {
            this.bedPosition = bedPosition;
            this. direction = direction;
            this. enemyDamage = enemyDamage;
            this. selfDamage = selfDamage;
        }

        public Pair<BlockPos, BlockPos> getBedPosition() { return bedPosition; }
        public Direction getDirection() { return direction; }
        public double getEnemyDamage() { return enemyDamage; }
        public double getSelfDamage() { return selfDamage; }
    }
}