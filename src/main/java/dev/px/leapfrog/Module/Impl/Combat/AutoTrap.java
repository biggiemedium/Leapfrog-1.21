package dev.px.leapfrog.Module.Impl.Combat;

import com.google.common.collect.Lists;
import com.google.common.eventbus.Subscribe;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.px.leapfrog.Event.Network.DisconnectEvent;
import dev.px.leapfrog.Event.Network.Packet.PacketReceiveEvent;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Event.Render.Render3DEvent;
import dev.px.leapfrog.Event.World.WorldAddEntityEvent;
import dev.px.leapfrog.Event.World.WorldChangeEvent;
import dev.px.leapfrog.Event.World.WorldRemoveEntityEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Manager.Visuals.BlockRendererManager;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.BlockPlacementModule;
import dev.px.leapfrog.Module.api.SubType;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Util.Game.Block.BlockUtil;
import dev.px.leapfrog.Util.Game.Entity.PlayerUtil;
import dev.px.leapfrog.Util.Interfaces.TargetProvider;
import dev.px.leapfrog.Util.Math.MathUtil;
import dev.px.leapfrog.Util.Network.PacketUtil;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.BundleS2CPacket;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.math.*;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

import static dev.px.leapfrog.Util.Math.MathUtil.getAllInBox;

/**
 * @author Shoreline
 */
@Module.ModuleInterface(name = "Auto Trap", type = Type.Combat, subType = SubType.OFFENSE, description = "Traps Players in Obsidian")
public class AutoTrap extends BlockPlacementModule implements TargetProvider {

    public AutoTrap() {

    }

    private BooleanSetting multiTask = new BooleanSetting("MultiTask", this, true);
    private BooleanSetting smartToggle = new BooleanSetting("Smart Toggle", this, true);
    private final NumberSetting placeRange = new NumberSetting("PlaceRange", this, 4.0f, 0.0f, 5.0f, 1);
    private final BooleanSetting rotate = new BooleanSetting("Rotate", this, false);
    private final BooleanSetting strictDirection = new BooleanSetting("Strict Direction", this, false, () -> !rotate.getValue());
    private final BooleanSetting antiStep = new BooleanSetting("Anti Step", this, false);
    private final BooleanSetting attack = new BooleanSetting("Attack", this, true);
    private final BooleanSetting extend = new BooleanSetting("Extend", this, true);
    private final BooleanSetting support = new BooleanSetting("Support", this, false);
    private final BooleanSetting head = new BooleanSetting("Head", this, true);
    private final NumberSetting shiftTicks = new NumberSetting("ShiftTicks", this, 2, 1, 5, 0);
    private final NumberSetting shiftDelaySetting = new NumberSetting("ShiftDelay", this, 1, 0, 5, 0);
    private final BooleanSetting render = new BooleanSetting("Render", this, false);
    private final NumberSetting fadeTime = new NumberSetting("Fade-Time", this, 250, 0, 1000, 0, () -> !render.getValue());

    private List<BlockPos> surround = new ArrayList<>();
    private List<BlockPos> placements = new ArrayList<>();
    private final Map<BlockPos, Long> packets = new HashMap<>();

    private int blocksPlaced;

    @Override
    protected void onEnable() {
        if(isNullCheck()) return;
    }

    @Override
    protected void onDisable() {
        surround.clear();
        placements.clear();
        packets.clear();

        Leapfrog.INVENTORY.syncToClient();
    }

    @Subscribe
    public void onEntityRemove(WorldRemoveEntityEvent event) {
        if(event.getEntity() == mc.player) { // on death
            this.toggle();
        }
    }

    @Subscribe
    public void onDisconnect(DisconnectEvent event) {
        this.toggle();
    }

    @Subscribe
    public void onWorldChange(WorldChangeEvent event) {
        this.toggle();
    }

    @Subscribe
    public void onTick(PlayerTickEvent event) {

        // Do we need this check?? Surround is always highest prio
        blocksPlaced = 0;

        if (!multiTask.getValue() && mc.player.isUsingItem()) {
            surround.clear();
            placements.clear();
            return;
        }

        final int slot = getBlockResistantSlot();
        if (slot == -1) {
            surround.clear();
            placements.clear();
            return;
        }
        PlayerEntity target = (PlayerEntity) getTarget();

        if (target == null) {
            surround.clear();
            placements.clear();
            return;
        }

        // move down here -> no point in wasting memory to check if were not using
        BlockPos pos = PlayerUtil.getRoundedBlockPos(target.getX(), target.getY(), target.getZ());
        surround = getSurround(pos, target);
        if (surround.isEmpty()) {
            return;
        }

        if (attack.getValue()) {
            attackBlockingCrystals(surround);
        }

        placements = getPlacementsFromSurround(surround);

        if (placements.isEmpty()) {
            if(smartToggle.getValue()) {
                this.toggle();
            }
            return;
        }

        if(support.getValue()) {
            for (BlockPos block : new ArrayList<>(placements)) {
                if (block.getY() > pos.getY()) {
                    continue;
                }
                Direction direction = Leapfrog.INTERACTION.getInteractDirectionInternal(block, strictDirection.getValue());
                if (direction == null) {
                    placements.add(block.down());
                }
            }
        }
        placements.sort(Comparator.comparingInt(Vec3i::getY));

        while (blocksPlaced < shiftTicks.getValue().intValue()) {
            if (blocksPlaced >= placements.size()) {
                break;
            }
            BlockPos targetPos = placements.get(blocksPlaced);
            blocksPlaced++;
           // shiftDelay = 0;
            // All rotations for shift ticks must send extra packet
            // This may not work on all servers
            placeBlock(targetPos, slot);
        }

        if(rotate.getValue()) {
            Leapfrog.ROTATION.setRotationSilentSync(true);
        }
    }

    @Subscribe
    public void onPacketReceive(PacketReceiveEvent event) {
        if(isNullCheck()) return;
        if (event.getPacket() instanceof BundleS2CPacket packet) {
            for (Packet<?> packet1 : packet.getPackets()) {
                handlePackets(packet1);
            }
        }
        else {
            handlePackets(event.getPacket());
        }
    }

    @Subscribe
    public void onRender3D(Render3DEvent event) {
        if(!render.getValue() || placements.isEmpty()) return;

        BlockRendererManager renderer = Leapfrog.RENDERER;
        int customFadeTime = fadeTime.getValue().intValue();

        for (BlockPos pos : placements) {
            if (!renderer.isRendering(pos)) {
                renderer.addPlacement(pos, customFadeTime);
            }
        }
    }

    private void handlePackets(Packet<?> serverPacket) {
        if (serverPacket instanceof BlockUpdateS2CPacket packet) {
            final BlockState blockState = packet.getState();
            final BlockPos targetPos = packet.getPos();
            if (surround.contains(targetPos)) {
                if (blockState.isReplaceable() && mc.world.canPlace(Blocks.OBSIDIAN.getDefaultState(), targetPos, ShapeContext.absent())) {
                    final int slot = getBlockResistantSlot();
                    if (slot == -1) {
                        return;
                    }
                    placeBlock(targetPos, slot);
                }
                else if (BlockUtil.isBlastResistant(blockState)) {
                    packets.remove(targetPos);
                }
            }
        }
    }


    private void placeBlock(BlockPos pos, int slot) {
        Leapfrog.INTERACTION.placeBlock(pos, slot, strictDirection.getValue(), false, true, (state, angles) -> {
            if (rotate.getValue() && state) {
                Leapfrog.ROTATION.setRotationSilent(angles[0], angles[1], true);
            }
        });
        packets.put(pos, System.currentTimeMillis());
    }

    public void attackBlockingCrystals(List<BlockPos> posList) {
        for (BlockPos pos : posList) {
            Entity crystalEntity = mc.world.getOtherEntities(null, new Box(pos))
                    .stream()
                    .filter(e -> e instanceof EndCrystalEntity)
                    .findFirst()
                    .orElse(null);

            if (crystalEntity == null) {
                continue;
            }
            PacketUtil.sendPacket(PlayerInteractEntityC2SPacket.attack(crystalEntity, mc.player.isSneaking()));
            PacketUtil.sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
            return;
        }
    }

    public List<BlockPos> getPlacementsFromSurround(List<BlockPos> surround) {
        List<BlockPos> placements = new ArrayList<>();
        for (BlockPos surroundPos : surround) {
            Long placed = packets.get(surroundPos);
            if (shiftDelaySetting.getValue().floatValue() > 0.0f && placed != null && System.currentTimeMillis() - placed < shiftDelaySetting.getValue().floatValue() * 50.0f) {
                continue;
            }
            if (!mc.world.getBlockState(surroundPos).isReplaceable()) {
                continue;
            }
            double dist = mc.player.squaredDistanceTo(surroundPos.toCenterPos());

            if (dist > ((placeRange.getValue().floatValue() * placeRange.getValue().floatValue()))) {
                continue;
            }

            if (mc.world.canPlace(Blocks.OBSERVER.getDefaultState(), surroundPos, ShapeContext.absent())) {
                placements.add(surroundPos);
            }
        }
        return placements;
    }
    public List<BlockPos> getSurround(BlockPos playerPos, PlayerEntity player) {
        List<BlockPos> surroundBlocks = new ArrayList<>();
        List<BlockPos> playerBlocks = getPlayerBlocks(playerPos, player);
        for (BlockPos pos : playerBlocks) {
            for (Direction dir : Direction.values()) {
                if (!dir.getAxis().isHorizontal()) {
                    continue;
                }
                BlockPos pos1 = pos.offset(dir);
                if (surroundBlocks.contains(pos1) || playerBlocks.contains(pos1)) {
                    continue;
                }

                surroundBlocks.add(pos1);
                surroundBlocks.add(pos1.up());
            }
        }
        if (head.getValue()) {
            boolean support = false;
            final List<BlockPos> headBlocks = new ArrayList<>();
            for (BlockPos pos : playerBlocks) {
                BlockPos headPos = pos.offset(Direction.UP, 2);
                if (!mc.world.getBlockState(headPos).isReplaceable()) {
                    support = true;
                }
                headBlocks.add(headPos);
                if (antiStep.getValue()) {
                    BlockPos antiStepPos = pos.offset(Direction.UP, 3);
                    headBlocks.add(antiStepPos);
                }
            }

            surroundBlocks.addAll(headBlocks);
        }
        return surroundBlocks;
    }

    public List<BlockPos> getPlayerBlocks(BlockPos playerPos, PlayerEntity entity) {
        final List<BlockPos> playerBlocks = new ArrayList<>();
        if (extend.getValue()) {
            playerBlocks.addAll(MathUtil.getAllInBox(entity.getBoundingBox(), playerPos));
        }
        else {
            playerBlocks.add(playerPos);
        }
        return playerBlocks;
    }

    @Override
    public @Nullable LivingEntity getTarget() {
        final List<Entity> entities = Lists.newArrayList(mc.world.getEntities());
        return (PlayerEntity) entities.stream()
                .filter((entity) -> entity instanceof PlayerEntity && entity.isAlive() && !mc.player.equals(entity) && !Leapfrog.SOCIAL.isFriend(() -> entity.getName().getString()))
                .filter((entity) -> mc.player.squaredDistanceTo(entity) <= (MathHelper.square(placeRange.getValue().doubleValue())))
                .min(Comparator.comparingDouble((entity) -> mc.player.squaredDistanceTo(entity)))
                .orElse(null);
    }
}
