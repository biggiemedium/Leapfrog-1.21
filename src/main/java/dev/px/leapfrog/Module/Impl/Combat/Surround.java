package dev.px.leapfrog.Module.Impl.Combat;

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
import dev.px.leapfrog.Util.Math.MathUtil;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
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

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * @author Shoreline Client
 *
 * I don't even care anymore im just skidding
 * This client has been in development for so fucking long im just rushing the modules
 */
@Module.ModuleInterface(name = "Surround", type = Type.Combat, subType = SubType.DEFENSE, description = "Places obsidian around player to prevent crystal damage")
public class Surround extends BlockPlacementModule {

    public Surround() {
        super(950);
    }

    private NumberSetting placeRange = new NumberSetting("Place range", this, 4.0f, 1.0f, 5.0f, 1);
    private BooleanSetting centre = new BooleanSetting("Centre on enable", this, false);
    private BooleanSetting attack = new BooleanSetting("Attack Crystals", this, true);
    private BooleanSetting rotate = new BooleanSetting("Rotate", this, false);
    public BooleanSetting strictDirection = new BooleanSetting("Strict Direction", this, false, () -> !rotate.getValue());
    public BooleanSetting grim = new BooleanSetting("Grim", this, false, () -> !rotate.getValue());
    private BooleanSetting support = new BooleanSetting("Create Floor", this, false);
    private BooleanSetting extendFloor = new BooleanSetting("Expand Pos", this, true);
    private NumberSetting shiftTick = new NumberSetting("Tick Delay", this, 2, 1, 5, 0);
    private BooleanSetting jumpDisable = new BooleanSetting("Jump Disable", this, true);
    private NumberSetting shiftDelaySetting = new NumberSetting("Shift Delay", this, 1, 0, 5, 0);
    private NumberSetting fadeTime = new NumberSetting("Fade Time (MS)", this, 250, 0, 1000, 0);
    private BooleanSetting syncSlot = new BooleanSetting("Sync Slot", this, true);

    private List<BlockPos> surround = new ArrayList<>();
    private List<BlockPos> placements = new ArrayList<>();

    private int blocksPlaced;
    private int shiftDelay;

    private double prevY;

    @Override
    protected void onEnable() {
        if(isNullCheck()) return;

        if (centre.getValue()) {
            double x = Math.floor(mc.player.getX()) + 0.5;
            double z = Math.floor(mc.player.getZ()) + 0.5;
            mc.player.setVelocity((x - mc.player.getX()) / 2.0, mc.player.getVelocity().y, (z - mc.player.getZ()) / 2.0);
        }
        prevY = mc.player.getY();
    }

    @Override
    protected void onDisable() {
        if(syncSlot.getValue()) {
            // If client is desynced -> sync
            Leapfrog.INVENTORY.syncToClient();
        }
    }

    @Subscribe
    public void onTick(PlayerTickEvent event) {
        blocksPlaced = 0;
        if (jumpDisable.getValue() && Math.abs(mc.player.getY() - prevY) > 0.5) {
            this.toggle();
            return;
        }
        BlockPos pos = MathUtil.getClientRoundedPosition(mc.player.getX(), mc.player.getY(), mc.player.getZ());
        if (shiftDelay < shiftDelaySetting.getValue().intValue()) {
            shiftDelay++;
            return;
        }

        // Don't calculate surround positions if no resistant block is in your hotbar
        final int slot = getBlockResistantSlot();
        if (slot == -1)
        {
            return;
        }

        surround = getSurroundPositions(pos);
        placements = surround.stream().filter(blockPos -> mc.world.getBlockState(blockPos).isReplaceable()).toList();
        // We should not be doing anything if we have nothing to place
        if (placements.isEmpty())
        {
            return;
        }
        final int shiftTicks = shiftTick.getValue().intValue();
        while (blocksPlaced < shiftTicks && !placements.isEmpty()) {
            if (blocksPlaced >= placements.size()) {
                break;
            }
            BlockPos targetPos = placements.get(blocksPlaced);
            blocksPlaced++;
            shiftDelay = 0;
            // All rotations for shift ticks must send extra packet
            // This may not work on all servers
            attackPlace(targetPos, slot);
        }

    }

    private void attackPlace(BlockPos targetPos) {
        final int slot = getBlockResistantSlot();
        if (slot == -1)
        {
            return;
        }
        attackPlace(targetPos, slot);
    }

    private void attackPlace(BlockPos targetPos, int slot) {
        if (attack.getValue()) {
            List<Entity> entities = mc.world.getOtherEntities(null, new Box(targetPos)).stream().filter(e -> e instanceof EndCrystalEntity).toList();
            for (Entity entity : entities) {
                attack(entity);
            }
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

    private void attack(Entity entity) {
        this.sendPacket(PlayerInteractEntityC2SPacket.attack(entity, mc.player.isSneaking()));
        this.sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
    }

    public List<BlockPos> getSurroundPositions(BlockPos pos) {
        List<BlockPos> entities = getSurroundEntities(pos);
        List<BlockPos> blocks = new CopyOnWriteArrayList<>();
        for (BlockPos epos : entities) {
            for (Direction dir2 : Direction.values()) {
                if (!dir2.getAxis().isHorizontal()) {
                    continue;
                }
                BlockPos pos2 = epos.add(dir2.getVector());
                if (entities.contains(pos2) || blocks.contains(pos2)) {
                    continue;
                }
                double dist = mc.player.squaredDistanceTo(pos2.toCenterPos());
                if (dist > MathHelper.square(this.placeRange.getValue().doubleValue())) {
                    continue;
                }
                blocks.add(pos2);
            }
        }
        if (support.getValue()) {
            for (BlockPos block : blocks) {
                Direction direction = Leapfrog.INTERACTION.getInteractDirection(block, strictDirection.getValue());
                if (direction == null) {
                    blocks.add(block.down());
                }
            }
        }
        for (BlockPos entityPos : entities) {
            if (entityPos == pos) {
                continue;
            }
            blocks.add(entityPos.down());
        }
        Collections.reverse(blocks);
        return blocks;
    }

    public List<BlockPos> getSurroundEntities(Entity entity) {
        List<BlockPos> entities = new LinkedList<>();
        entities.add(entity.getBlockPos());
        if (extendFloor.getValue()) {
            for (Direction dir : Direction.values()) {
                if (!dir.getAxis().isHorizontal()) {
                    continue;
                }
                entities.addAll(MathUtil.getAllInBox(entity.getBoundingBox(), entity.getBlockPos()));
            }
        }
        return entities;
    }

    public List<BlockPos> getSurroundEntities(BlockPos pos) {
        List<BlockPos> entities = new LinkedList<>();
        entities.add(pos);
        if (extendFloor.getValue()) {
            for (Direction dir : Direction.values()) {
                if (!dir.getAxis().isHorizontal()) {
                    continue;
                }
                BlockPos pos1 = pos.add(dir.getVector());
                List<Entity> box = mc.world.getOtherEntities(null, new Box(pos1))
                        .stream().filter(e -> !isEntityBlockingSurround(e)).toList();
                if (box.isEmpty()) {
                    continue;
                }
                for (Entity entity : box) {
                    entities.addAll(MathUtil.getAllInBox(entity.getBoundingBox(), pos));
                }
            }
        }
        return entities;
    }

    public List<BlockPos> getEntitySurroundNoSupport(Entity entity) {
        List<BlockPos> entities = getSurroundEntities(entity);
        List<BlockPos> blocks = new CopyOnWriteArrayList<>();
        for (BlockPos epos : entities) {
            for (Direction dir2 : Direction.values()) {
                if (!dir2.getAxis().isHorizontal()) {
                    continue;
                }
                BlockPos pos2 = epos.add(dir2.getVector());
                if (entities.contains(pos2) || blocks.contains(pos2)) {
                    continue;
                }
                double dist = mc.player.squaredDistanceTo(pos2.toCenterPos());
                if (dist > MathHelper.square(this.placeRange.getValue().doubleValue())) {
                    continue;
                }
                blocks.add(pos2);
            }
        }
        return blocks;
    }

    private boolean isEntityBlockingSurround(Entity entity) {
        return entity instanceof ItemEntity || entity instanceof ExperienceOrbEntity
                || (entity instanceof EndCrystalEntity && attack.getValue());
    }

    @Subscribe
    public void onEntityAdded(WorldAddEntityEvent event) {
        if (!(event.getEntity() instanceof EndCrystalEntity crystalEntity) || !attack.getValue()) {
            return;
        }
        for (BlockPos blockPos : surround) {
            if (crystalEntity.getBlockPos() == blockPos) {
                this.sendPacket(PlayerInteractEntityC2SPacket.attack(crystalEntity, mc.player.isSneaking()));
                this.sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
                break;
            }
        }
    }

    @Subscribe
    public void onRender3D(Render3DEvent event) {
        if(placements.isEmpty()) return;

        BlockRendererManager renderer = Leapfrog.RENDERER;
        int customFadeTime = fadeTime.getValue().intValue();

        for (BlockPos pos : placements) {
            if (!renderer.isRendering(pos)) {
                renderer.addPlacement(pos, customFadeTime);
            }
        }

    }

    @Subscribe
    public void onPacketRecieve(PacketReceiveEvent event) {
        if (mc.player == null) {
            return;
        }
        if (event.getPacket() instanceof BlockUpdateS2CPacket packet) {
            final BlockState state = packet.getState();
            final BlockPos targetPos = packet.getPos();
            if (surround.contains(targetPos) && state.isReplaceable()) {
                blocksPlaced++;
                RenderSystem.recordRenderCall(() -> attackPlace(targetPos));
            }
        } else if (event.getPacket() instanceof PlaySoundS2CPacket packet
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

}
