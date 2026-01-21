package dev.px.leapfrog.Module.Impl.Combat;

import com.google.common.eventbus.Subscribe;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.px.leapfrog.Event.Network.DisconnectEvent;
import dev.px.leapfrog.Event.Network.Packet.PacketReceiveEvent;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Event.Render.Render3DEvent;
import dev.px.leapfrog.Event.World.WorldAddEntityEvent;
import dev.px.leapfrog.Event.World.WorldRemoveEntityEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Manager.Visuals.BlockRendererManager;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.BlockPlacementModule;
import dev.px.leapfrog.Module.api.SubType;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Util.Game.Entity.PlayerUtil;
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
import java.util.stream.Collectors;

import static dev.px.leapfrog.Util.Math.MathUtil.getAllInBox;

/**
 * Automated obsidian placement system for player protection
 * Creates a defensive barrier around the player's position
 */
@Module.ModuleInterface(name = "Self Trap", type = Type.Combat, subType = SubType.DEFENSE, description = "Traps you in Obsidian")
public class SelfTrap extends BlockPlacementModule {

    private final NumberSetting blockRange = new NumberSetting("PlaceRange", this, 4.0f, 0.0f, 5.0f, 1);
    private final BooleanSetting enableRotation = new BooleanSetting("Rotate", this, false);
    private final BooleanSetting crystalDestroy = new BooleanSetting("Attack", this, true);
    private final BooleanSetting playerCenter = new BooleanSetting("Center", this, false);

    private final BooleanSetting expandPlacement = new BooleanSetting("Extend", this, true);
    private final BooleanSetting floorSupport = new BooleanSetting("Support", this, false);
    private final BooleanSetting strictPlacement = new BooleanSetting("Strict Direction", this, false);
    private final BooleanSetting grimCompatibility = new BooleanSetting("Grim", this, false);
    private final BooleanSetting protectHead = new BooleanSetting("Head", this, true);

    private final NumberSetting ticksPerPlace = new NumberSetting("ShiftTicks", this, 2, 1, 5, 0);
    private final NumberSetting placementDelay = new NumberSetting("ShiftDelay", this, 1, 0, 5, 0);
    private final BooleanSetting disableOnMove = new BooleanSetting("AutoDisable", this, true);

    private final BooleanSetting showPlacement = new BooleanSetting("Render", this, false);
    private final NumberSetting visualDuration = new NumberSetting("Fade-Time", this, 250, 0, 1000, 0, () -> !showPlacement.getValue());

    // Internal state tracking
    private final List<BlockPos> trapPositions = new ArrayList<>();
    private final List<BlockPos> pendingPlacements = new ArrayList<>();

    private int currentPlacementCount;
    private int delayCounter;
    private double initialYPosition;

    public SelfTrap() {
        super(900);
    }

    @Override
    protected void onEnable() {
        if (nullCheck()) return;

        if (playerCenter.getValue()) {
            centerPlayerPosition();
        }

        initialYPosition = mc.player.getY();
    }

    @Subscribe
    public void onDisconnect(DisconnectEvent event) {
        this.toggle();
    }

    @Subscribe
    public void onEntityRemove(WorldRemoveEntityEvent event) {
        if (nullCheck()) return;

        if (event.getEntity() == mc.player) {
            this.toggle();
        }
    }

    @Subscribe
    public void onEntityAdd(WorldAddEntityEvent event) {
        if (!crystalDestroy.getValue() || !(event.getEntity() instanceof EndCrystalEntity crystal)) {
            return;
        }

        handleCrystalInTrap(crystal);
    }

    @Subscribe
    public void onRecieve(PacketReceiveEvent event) {
        if (nullCheck()) return;

        if (event.getPacket() instanceof BlockUpdateS2CPacket updatePacket) {
            processBlockUpdate(updatePacket);
        } else if (event.getPacket() instanceof PlaySoundS2CPacket soundPacket) {
            processExplosionSound(soundPacket);
        }
    }

    @Subscribe
    public void onTick(PlayerTickEvent event) {
        resetPlacementCounter();

        if (shouldDisableFromMovement()) {
            this.toggle();
            return;
        }

        if (!isDelayComplete()) {
            delayCounter++;
            return;
        }

        updateTrapPositions();

        if (pendingPlacements.isEmpty()) {
            return;
        }

        executePlacementCycle();
    }

    @Subscribe
    public void onRender3d(Render3DEvent event) {
        if (pendingPlacements.isEmpty() || !showPlacement.getValue()) return;

        renderPendingPlacements();
    }

    /**
     * Centers the player in their current block position
     */
    private void centerPlayerPosition() {
        double centerX = Math.floor(mc.player.getX()) + 0.5;
        double centerZ = Math.floor(mc.player.getZ()) + 0.5;
        double velocityX = (centerX - mc.player.getX()) / 2.0;
        double velocityZ = (centerZ - mc.player.getZ()) / 2.0;

        mc.player.setVelocity(velocityX, mc.player.getVelocity().y, velocityZ);
    }

    /**
     * Handles crystal entities found within trap boundaries
     */
    private void handleCrystalInTrap(EndCrystalEntity crystal) {
        for (BlockPos position : trapPositions) {
            if (crystal.getBlockPos().equals(position)) {
                destroyEntity(crystal);
                break;
            }
        }
    }

    /**
     * Processes block update packets for trap maintenance
     */
    private void processBlockUpdate(BlockUpdateS2CPacket packet) {
        final BlockState state = packet.getState();
        final BlockPos targetPosition = packet.getPos();

        if (trapPositions.contains(targetPosition) && state.isReplaceable()) {
            currentPlacementCount++;
            RenderSystem.recordRenderCall(() -> executeAttackAndPlace(targetPosition));
        }
    }

    /**
     * Processes explosion sound packets for rapid replacement
     */
    private void processExplosionSound(PlaySoundS2CPacket packet) {
        if (packet.getCategory() != SoundCategory.BLOCKS ||
                !packet.getSound().value().equals(SoundEvents.ENTITY_GENERIC_EXPLODE.value())) {
            return;
        }

        BlockPos explosionPos = BlockPos.ofFloored(packet.getX(), packet.getY(), packet.getZ());
        if (trapPositions.contains(explosionPos)) {
            currentPlacementCount++;
            RenderSystem.recordRenderCall(() -> executeAttackAndPlace(explosionPos));
        }
    }

    /**
     * Resets the placement counter for the current tick
     */
    private void resetPlacementCounter() {
        currentPlacementCount = 0;
    }

    /**
     * Checks if module should disable due to player movement
     */
    private boolean shouldDisableFromMovement() {
        return disableOnMove.getValue() &&
                Math.abs(mc.player.getY() - initialYPosition) > 0.5;
    }

    /**
     * Checks if the placement delay has completed
     */
    private boolean isDelayComplete() {
        return delayCounter >= placementDelay.getValue().intValue();
    }

    /**
     * Updates trap positions and pending placements
     */
    private void updateTrapPositions() {
        BlockPos playerPos = PlayerUtil.getRoundedBlockPos(
                mc.player.getX(), mc.player.getY(), mc.player.getZ());

        trapPositions.clear();
        trapPositions.addAll(calculateTrapPositions(playerPos));

        pendingPlacements.clear();
        pendingPlacements.addAll(
                trapPositions.stream()
                        .filter(pos -> mc.world.getBlockState(pos).isReplaceable())
                        .collect(Collectors.toList())
        );
    }

    /**
     * Executes the placement cycle for the current tick
     */
    private void executePlacementCycle() {
        final int maxPlacementsPerTick = ticksPerPlace.getValue().intValue();

        while (currentPlacementCount < maxPlacementsPerTick && !pendingPlacements.isEmpty()) {
            if (currentPlacementCount >= pendingPlacements.size()) {
                break;
            }

            BlockPos targetPosition = pendingPlacements.get(currentPlacementCount);
            currentPlacementCount++;
            delayCounter = 0;

            executeAttackAndPlace(targetPosition);
        }
    }

    /**
     * Renders pending placement positions
     */
    private void renderPendingPlacements() {
        BlockRendererManager renderer = Leapfrog.RENDERER;
        int fadeTime = visualDuration.getValue().intValue();

        for (BlockPos position : pendingPlacements) {
            if (!renderer.isRendering(position)) {
                renderer.addPlacement(position, fadeTime);
            }
        }
    }

    /**
     * Determines if an entity should block trap placement
     */
    private boolean shouldIgnoreEntity(Entity entity) {
        return entity instanceof ItemEntity ||
                entity instanceof ExperienceOrbEntity ||
                (entity instanceof EndCrystalEntity && crystalDestroy.getValue());
    }

    /**
     * Calculates all required trap positions around the player
     */
    public List<BlockPos> calculateTrapPositions(BlockPos playerPosition) {
        List<BlockPos> entityPositions = new LinkedList<>();
        entityPositions.add(playerPosition);

        if (expandPlacement.getValue()) {
            entityPositions.addAll(findExtendedPositions(playerPosition));
        }

        List<BlockPos> blockPositions = calculateSurroundingBlocks(entityPositions);

        if (floorSupport.getValue()) {
            addSupportBlocks(blockPositions);
        }

        addFloorBlocks(entityPositions, blockPositions);
        addCeilingBlocks(blockPositions, entityPositions);

        if (protectHead.getValue()) {
            addHeadProtection(playerPosition, blockPositions);
        }

        optimizeBlockOrder(blockPositions);

        return blockPositions;
    }

    /**
     * Finds extended positions based on nearby entities
     */
    private List<BlockPos> findExtendedPositions(BlockPos basePosition) {
        List<BlockPos> extendedPositions = new ArrayList<>();

        for (Direction direction : Direction.values()) {
            if (!direction.getAxis().isHorizontal()) {
                continue;
            }

            BlockPos checkPosition = basePosition.add(direction.getVector());
            List<Entity> nearbyEntities = mc.world.getOtherEntities(null, new Box(checkPosition))
                    .stream()
                    .filter(entity -> !shouldIgnoreEntity(entity))
                    .collect(Collectors.toList());

            if (!nearbyEntities.isEmpty()) {
                for (Entity entity : nearbyEntities) {
                    extendedPositions.addAll(getAllInBox(entity.getBoundingBox(), basePosition));
                }
            }
        }

        return extendedPositions;
    }

    /**
     * Calculates surrounding block positions for all entity positions
     */
    private List<BlockPos> calculateSurroundingBlocks(List<BlockPos> entityPositions) {
        List<BlockPos> blockPositions = new CopyOnWriteArrayList<>();

        for (BlockPos entityPos : entityPositions) {
            for (Direction direction : Direction.values()) {
                if (!direction.getAxis().isHorizontal()) {
                    continue;
                }

                BlockPos candidatePos = entityPos.add(direction.getVector());

                if (entityPositions.contains(candidatePos) || blockPositions.contains(candidatePos)) {
                    continue;
                }

                double distance = mc.player.squaredDistanceTo(candidatePos.toCenterPos());
                if (distance <= MathHelper.square(blockRange.getValue().doubleValue())) {
                    blockPositions.add(candidatePos);
                }
            }
        }

        return blockPositions;
    }

    /**
     * Adds support blocks where needed
     */
    private void addSupportBlocks(List<BlockPos> blockPositions) {
        List<BlockPos> supportBlocks = new ArrayList<>();

        for (BlockPos block : blockPositions) {
            Direction interactDirection = Leapfrog.INTERACTION.getInteractDirection(block, strictPlacement.getValue());
            if (interactDirection == null) {
                supportBlocks.add(block.down());
            }
        }

        blockPositions.addAll(supportBlocks);
    }

    /**
     * Adds floor blocks for entity positions
     */
    private void addFloorBlocks(List<BlockPos> entityPositions, List<BlockPos> blockPositions) {
        for (BlockPos entityPos : entityPositions) {
            blockPositions.add(entityPos.down());
        }
    }

    /**
     * Adds ceiling blocks above the surround
     */
    private void addCeilingBlocks(List<BlockPos> blockPositions, List<BlockPos> entityPositions) {
        List<BlockPos> ceilingBlocks = new ArrayList<>();

        for (BlockPos blockPos : new ArrayList<>(blockPositions)) {
            BlockPos ceilingPos = blockPos.up();

            if (entityPositions.contains(blockPos) || entityPositions.contains(ceilingPos)) {
                continue;
            }

            double distance = ceilingPos.getSquaredDistance(
                    mc.player.getX(), mc.player.getY(), mc.player.getZ());

            if (distance <= MathHelper.square(blockRange.getValue().doubleValue())) {
                ceilingBlocks.add(ceilingPos);
            }
        }

        blockPositions.addAll(ceilingBlocks);
    }

    /**
     * Adds head protection block
     */
    private void addHeadProtection(BlockPos playerPosition, List<BlockPos> blockPositions) {
        BlockPos headPos = PlayerUtil.getRoundedBlockPos(
                mc.player.getX(), mc.player.getY(), mc.player.getZ()).up(2);

        Direction interactDirection = Leapfrog.INTERACTION.getInteractDirection(
                headPos, strictPlacement.getValue());

        if (interactDirection != null) {
            blockPositions.add(headPos);
        }
    }

    /**
     * Optimizes block placement order for efficiency
     */
    private void optimizeBlockOrder(List<BlockPos> blockPositions) {
        blockPositions.sort(Comparator.comparingDouble((blockPos) ->
                -mc.player.squaredDistanceTo(blockPos.getX(), blockPos.getY(), blockPos.getZ())));

        Collections.reverse(blockPositions);
    }

    /**
     * Destroys a target entity
     */
    private void destroyEntity(Entity target) {
        this.sendPacket(PlayerInteractEntityC2SPacket.attack(target, mc.player.isSneaking()));
        this.sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
    }

    /**
     * Executes attack and placement sequence for a position
     */
    private void executeAttackAndPlace(BlockPos targetPosition) {
        if (crystalDestroy.getValue()) {
            List<Entity> crystalsAtPosition = mc.world.getOtherEntities(null, new Box(targetPosition))
                    .stream()
                    .filter(entity -> entity instanceof EndCrystalEntity)
                    .collect(Collectors.toList());

            for (Entity crystal : crystalsAtPosition) {
                destroyEntity(crystal);
            }
        }

        final int blockSlot = getBlockResistantSlot();
        if (blockSlot == -1) {
            return;
        }

        Leapfrog.INTERACTION.placeBlock(targetPosition, blockSlot, strictPlacement.getValue(), false,
                (state, angles) -> {
                    if (enableRotation.getValue()) {
                        if (state) {
                            Leapfrog.ROTATION.setRotationSilent(angles[0], angles[1], grimCompatibility.getValue());
                        } else {
                            Leapfrog.ROTATION.setRotationSilentSync(grimCompatibility.getValue());
                        }
                    }
                });
    }

    /**
     * Performs null check with more descriptive name
     */
    private boolean nullCheck() {
        return isNullCheck();
    }
}