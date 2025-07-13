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
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Util.Game.Entity.PlayerUtil;
import dev.px.leapfrog.Util.Interfaces.TargetProvider;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

import static dev.px.leapfrog.Util.Math.MathUtil.getAllInBox;

@Module.ModuleInterface(name = "Auto Trap", type = Type.Combat, description = "Traps Players in Obsidian")
public class AutoTrap extends BlockPlacementModule implements TargetProvider {

    public AutoTrap() {

    }

    private final NumberSetting placeRange = new NumberSetting("PlaceRange", this, 4.0f, 0.0f, 5.0f, 1);
    private final BooleanSetting rotate = new BooleanSetting("Rotate", this, false);
    private final BooleanSetting strictDirection = new BooleanSetting("Strict Direction", this, false, () -> !rotate.getValue());
    private final BooleanSetting grim = new BooleanSetting("Grim", this, false, () -> !rotate.getValue());
    private final BooleanSetting attack = new BooleanSetting("Attack", this, true);
    private final BooleanSetting extend = new BooleanSetting("Extend", this, true);
    private final BooleanSetting support = new BooleanSetting("Support", this, false);
    private final BooleanSetting head = new BooleanSetting("Head", this, true);
    private final BooleanSetting city = new BooleanSetting("City", this, true);
    private final NumberSetting shiftTicks = new NumberSetting("ShiftTicks", this, 2, 1, 5, 0);
    private final NumberSetting shiftDelaySetting = new NumberSetting("ShiftDelay", this, 1, 0, 5, 0);
    private final BooleanSetting render = new BooleanSetting("Render", this, false);
    private final NumberSetting fadeTime = new NumberSetting("Fade-Time", this, 250, 0, 1000, 0, () -> !render.getValue());

    private List<BlockPos> surround = new ArrayList<>();
    private List<BlockPos> placements = new ArrayList<>();

    private int blocksPlaced;
    private int shiftDelay;

    private double prevY;

    @Override
    protected void onEnable() {
        if(isNullCheck()) return;
        prevY = mc.player.getY();
    }

    @Override
    protected void onDisable() {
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
        final PlayerEntity target = (PlayerEntity) getTarget();
        if (target == null)
        {
            return;
        }

        // Do we need this check?? Surround is always highest prio
        blocksPlaced = 0;
        BlockPos pos = PlayerUtil.getRoundedBlockPos(target.getX(), target.getY(), target.getZ());
        if (shiftDelay < shiftDelaySetting.getValue().intValue())
        {
            shiftDelay++;
            return;
        }
        surround = getAutoTrapPositions(pos);
        placements = surround.stream().filter(blockPos -> mc.world.getBlockState(blockPos).isReplaceable()).toList();

        if (placements.isEmpty())
        {
            return;
        }

        final int shiftTicks = shiftDelaySetting.getValue().intValue();
        while (blocksPlaced < shiftTicks && !placements.isEmpty())
        {
            if (blocksPlaced >= placements.size())
            {
                break;
            }
            BlockPos targetPos = placements.get(blocksPlaced);
            blocksPlaced++;
            shiftDelay = 0;
            // All rotations for shift ticks must send extra packet
            // This may not work on all servers
            attackPlace(targetPos);
        }
    }

    @Subscribe
    public void onWOrldAdd(WorldAddEntityEvent event) {
        if (!(event.getEntity() instanceof EndCrystalEntity crystalEntity) || !attack.getValue()) {
            return;
        }
        for (BlockPos blockPos : surround)
        {
            if (crystalEntity.getBlockPos() == blockPos)
            {
                this.sendPacket(PlayerInteractEntityC2SPacket.attack(crystalEntity, mc.player.isSneaking()));
                this.sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
                break;
            }
        }
    }

    @Subscribe
    public void onPacketReceive(PacketReceiveEvent event) {
        if(isNullCheck()) return;
        if (event.getPacket() instanceof BlockUpdateS2CPacket packet) {
            final BlockState state = packet.getState();
            final BlockPos targetPos = packet.getPos();
            if (surround.contains(targetPos) && state.isReplaceable()) {
                blocksPlaced++;
                RenderSystem.recordRenderCall(() -> attackPlace(targetPos));
            }
        }
        else if (event.getPacket() instanceof PlaySoundS2CPacket packet
                && packet.getCategory() == SoundCategory.BLOCKS
                && packet.getSound().value() == SoundEvents.ENTITY_GENERIC_EXPLODE.value()) {
            BlockPos targetPos = BlockPos.ofFloored(packet.getX(), packet.getY(), packet.getZ());
            if (surround.contains(targetPos)) {
                blocksPlaced++;
                RenderSystem.recordRenderCall(() -> attackPlace(targetPos));
            }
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

    private void attack(Entity entity)
    {
        this.sendPacket(PlayerInteractEntityC2SPacket.attack(entity, mc.player.isSneaking()));
        this.sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
    }

    private void attackPlace(BlockPos targetPos) {
        if (attack.getValue()) {
            List<Entity> entities = mc.world.getOtherEntities(null, new Box(targetPos)).stream().filter(e -> e instanceof EndCrystalEntity).toList();
            for (Entity entity : entities) {
                attack(entity);
            }
        }

        final int slot = getBlockResistantSlot();
        if (slot == -1)
        {
            return;
        }
        Leapfrog.INTERACTION.placeBlock(targetPos, slot, strictDirection.getValue(), false, (state, angles) -> {
            if (rotate.getValue()) {
                if (state) {
                    Leapfrog.ROTATION.setRotationSilent(angles[0], angles[1], grim.getValue());
                }
                else {
                    Leapfrog.ROTATION.setRotationSilentSync(grim.getValue());
                }
            }
        });
    }

    public List<BlockPos> getAutoTrapPositions(BlockPos pos)
    {
        List<BlockPos> entities = new LinkedList<>();
        entities.add(pos);
        if (extend.getValue())
        {
            for (Direction dir : Direction.values())
            {
                if (!dir.getAxis().isHorizontal())
                {
                    continue;
                }
                BlockPos pos1 = pos.add(dir.getVector());
                List<Entity> box = mc.world.getOtherEntities(null, new Box(pos1))
                        .stream().filter(e -> !isEntityBlockingTrap(e)).toList();
                if (box.isEmpty())
                {
                    continue;
                }
                for (Entity entity : box)
                {
                    entities.addAll(getAllInBox(entity.getBoundingBox(), pos));
                }
            }
        }
        List<BlockPos> blocks = new CopyOnWriteArrayList<>();
        for (BlockPos epos : entities)
        {
            for (Direction dir2 : Direction.values())
            {
                if (!dir2.getAxis().isHorizontal())
                {
                    continue;
                }
                BlockPos pos2 = epos.add(dir2.getVector());
                if (entities.contains(pos2) || blocks.contains(pos2))
                {
                    continue;
                }
                double dist = mc.player.squaredDistanceTo(pos2.toCenterPos());
                if (dist > (MathHelper.square(this.placeRange.getValue().doubleValue())))
                {
                    continue;
                }
                blocks.add(pos2);
            }
        }
        if (support.getValue())
        {
            for (BlockPos block : blocks)
            {
                Direction direction = Leapfrog.INTERACTION.getInteractDirection(block, strictDirection.getValue());
                if (direction == null)
                {
                    blocks.add(block.down());
                }
            }
        }
        for (BlockPos entityPos : entities)
        {
            blocks.add(entityPos.down());
        }

        final Set<BlockPos> trapBlocks = new HashSet<>();
        // We now just need to go up one every block pos
        for (final BlockPos blockPos : blocks)
        {
            final BlockPos trapBlockPos = blockPos.up();
            if (entities.contains(blockPos) || entities.contains(trapBlockPos) || isOutOfEyeRange(trapBlockPos))
            {
                continue;
            }
            // Check if we are still in bounds to place
            final double distance = trapBlockPos.getSquaredDistance(mc.player.getX(), mc.player.getY(), mc.player.getZ());
            if (distance > (MathHelper.square(placeRange.getValue().doubleValue())))
            {
                continue;
            }
            // Insane!? (probably should rewrite this part, kinda autistic)
            if (city.getValue() && Leapfrog.MODULE.isModuleToggled(() -> CrystalAura.class) && !mc.world.getBlockState(trapBlockPos).isAir())
            {
                blocks.remove(blockPos);
                continue;
            }
            trapBlocks.add(trapBlockPos);
            blocks.add(trapBlockPos);
        }

        // Sort from furthest from the player first
        blocks.sort(Comparator.comparingDouble((blockPos)
                -> -mc.player.squaredDistanceTo(blockPos.getX(), blockPos.getY(), blockPos.getZ())));

        // This should be the absolute LAST thing to do, since placing around is a higher priority
        final BlockPos headBlockPos = pos.up(2);
        if (head.getValue() && !trapBlocks.isEmpty() && mc.world.getBlockState(headBlockPos).isAir() && !isOutOfEyeRange(headBlockPos))
        {
            searchForSupport:
            {

                for (final Direction direction : Direction.values())
                {
                    final BlockPos neighbor = headBlockPos.offset(direction);
                    if (entities.contains(neighbor.down()) || isOutOfEyeRange(neighbor))
                    {
                        continue;
                    }

                    final Direction neighboringDirection = Leapfrog.INTERACTION.getInteractDirection(
                            neighbor, strictDirection.getValue());
                    if (neighboringDirection != null)
                    {
                        // We need to assure that the head block would have a visible side to place on
                        // with this getInteractionDirection result
                        // TODO: more elegant way to do this? the code also doesnt look like it'd work, but for whatever reason it does
                        if (strictDirection.getValue() && Leapfrog.INTERACTION.getPlaceDirectionsNCP(
                                mc.player.getEyePos(), neighbor.toCenterPos()).contains(direction))
                        {
                            continue;
                        }

                        blocks.add(neighbor);
                        blocks.add(headBlockPos);
                        break;
                    }
                }
            }
        }

        Collections.reverse(blocks);
        return blocks;
    }

    private boolean isOutOfEyeRange(final BlockPos pos) {
        return strictDirection.getValue() && Leapfrog.INTERACTION.isInEyeRange(pos);
    }

    private boolean isEntityBlockingTrap(Entity entity) {
        return entity instanceof ItemEntity || entity instanceof ExperienceOrbEntity
                || (entity instanceof EndCrystalEntity && attack.getValue());
    }

    @Override
    public @Nullable LivingEntity getTarget() {
        final List<Entity> entities = Lists.newArrayList(mc.world.getEntities());
        return (PlayerEntity) entities.stream()
                .filter((entity) -> entity instanceof PlayerEntity && entity.isAlive() && !mc.player.equals(entity))
                .filter((entity) -> mc.player.squaredDistanceTo(entity) <= (MathHelper.square(placeRange.getValue().doubleValue())))
                .min(Comparator.comparingDouble((entity) -> mc.player.squaredDistanceTo(entity)))
                .orElse(null);
    }
}
