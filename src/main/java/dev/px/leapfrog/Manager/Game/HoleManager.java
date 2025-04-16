package dev.px.leapfrog.Manager.Game;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.World.WorldBlockBreakEvent;
import dev.px.leapfrog.Event.World.WorldChangeEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Hole.Hole;
import dev.px.leapfrog.Util.Hole.HoleType;
import dev.px.leapfrog.Util.Hole.HoleMaterial;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

/**
 * Manages the detection and tracking of holes in the world
 */
public class HoleManager extends ConcurrentHashMap<BlockPos, Hole> implements Global {

    private static final int SEARCH_RADIUS = 50;
    private static final long UPDATE_INTERVAL = 50L;

    private final AtomicBoolean isRunning;
    private ScheduledFuture<?> updateTask;
    private Future<?> searchTask;
    private final Set<BlockPos> processedPositions = Collections.synchronizedSet(new HashSet<>());
    private final Set<BlockPos> invalidationQueue = Collections.synchronizedSet(new HashSet<>());

    /**
     * Creates a new HoleManager and starts the hole search
     */
    public HoleManager() {
        this.isRunning = new AtomicBoolean(false);
        startHoleSearch();
    }

    /**
     * Starts the scheduled task for searching holes
     */
    private void startHoleSearch() {
        if (!isRunning.compareAndSet(false, true)) return;

        updateTask = Leapfrog.THREAD.scheduleAtFixedRate(
                this::update,
                0L,
                UPDATE_INTERVAL,
                TimeUnit.MILLISECONDS
        );
    }

    /**
     * Updates the hole map by searching for new holes and clearing invalid ones
     */
    private void update() {
        if (mc.player == null || mc.world == null) return;

        if (searchTask != null && !searchTask.isDone()) {
            searchTask.cancel(true);
        }

        searchTask = Leapfrog.THREAD.task()
                .pipeline(
                        () -> {
                            // Capture world state on game thread
                            BlockPos playerPos = mc.player.getBlockPos();
                            // Process invalidation queue from block changes
                            processInvalidationQueue();
                            return playerPos;
                        },
                        playerPos -> {
                            // Process on compute thread
                            clearInvalidHoles();
                            processedPositions.clear();
                            searchForHoles(playerPos);
                            return true;
                        },
                        result -> {
                            // No additional game thread work needed
                        }
                );
    }

    /**
     * Processes queued block positions that need validation
     */
    private void processInvalidationQueue() {
        if (invalidationQueue.isEmpty()) return;

        Set<BlockPos> toProcess = new HashSet<>(invalidationQueue);
        invalidationQueue.clear();

        for (BlockPos pos : toProcess) {
            // Check the block itself
            checkAndInvalidateHole(pos);

            // Check surrounding positions that might be affected
            for (Direction dir : Direction.values()) {
                checkAndInvalidateHole(pos.offset(dir));
            }
        }
    }

    /**
     * Checks if a position contains a hole and invalidates it if necessary
     */
    private void checkAndInvalidateHole(BlockPos pos) {
        Hole hole = get(pos);
        if (hole != null && !validateHole(hole)) {
            remove(pos);

            // For double holes, also remove the second position
            if (hole.getType() == HoleType.DOUBLE) {
                // Find and remove the other position in the double hole
                this.entrySet().removeIf(entry ->
                        entry.getValue() == hole && !entry.getKey().equals(pos));
            }
        }
    }

    /**
     * Validates a hole by checking its current state
     */
    private boolean validateHole(Hole hole) {
        if (mc.world == null) return false;

        BlockPos pos = hole.getPosition();
        HoleType type = hole.getType();

        // Check if hole position is still air
        if (!mc.world.getBlockState(pos).isAir() ||
                !mc.world.getBlockState(pos.up()).isAir()) {
            return false;
        }

        // Check floor
        if (mc.world.getBlockState(pos.down()).isAir()) {
            return false;
        }

        // For single holes, check walls
        if (type == HoleType.SINGLE) {
            for (Direction dir : Direction.Type.HORIZONTAL) {
                if (!isSolidBlock(pos.offset(dir))) {
                    return false;
                }
            }
            return true;
        }
        // For double holes, find second position and validate both
        else {
            BlockPos second = findSecondPositionInDoubleHole(pos);
            if (second == null) return false;

            // Check if second position is air
            if (!mc.world.getBlockState(second).isAir() ||
                    !mc.world.getBlockState(second.up()).isAir()) {
                return false;
            }

            // Check second position floor
            if (mc.world.getBlockState(second.down()).isAir()) {
                return false;
            }

            // Determine shared wall direction
            Direction sharedDir = null;
            for (Direction dir : Direction.Type.HORIZONTAL) {
                if (second.equals(pos.offset(dir))) {
                    sharedDir = dir;
                    break;
                }
            }
            if (sharedDir == null) return false;

            // Check walls for first position
            for (Direction dir : Direction.Type.HORIZONTAL) {
                if (dir == sharedDir) continue;
                if (!isSolidBlock(pos.offset(dir))) {
                    return false;
                }
            }

            // Check walls for second position
            for (Direction dir : Direction.Type.HORIZONTAL) {
                if (dir == sharedDir.getOpposite()) continue;
                if (!isSolidBlock(second.offset(dir))) {
                    return false;
                }
            }

            return true;
        }
    }

    /**
     * Finds the second position in a double hole
     */
    private BlockPos findSecondPositionInDoubleHole(BlockPos pos) {
        for (Direction dir : Direction.Type.HORIZONTAL) {
            BlockPos adjacent = pos.offset(dir);
            if (containsKey(adjacent) && get(adjacent) == get(pos)) {
                return adjacent;
            }
        }
        return null;
    }

    /**
     * Searches for holes around the player within the search radius
     */
    private void searchForHoles(BlockPos playerPos) {
        for (int x = -SEARCH_RADIUS; x <= SEARCH_RADIUS; x++) {
            for (int y = -4; y <= 4; y++) {
                for (int z = -SEARCH_RADIUS; z <= SEARCH_RADIUS; z++) {
                    BlockPos pos = playerPos.add(x, y, z);

                    if (processedPositions.contains(pos)) continue;
                    if (containsKey(pos)) continue; // Skip already identified holes

                    analyzeHole(pos);
                    processedPositions.add(pos);

                    if (Thread.interrupted()) {
                        return;
                    }
                }
            }
        }
    }

    /**
     * Analyzes a position to determine if it's a valid hole
     */
    private void analyzeHole(BlockPos pos) {
        if (!isValidHolePosition(pos)) return;

        Direction doubleDir = findDoubleHoleDirection(pos);
        if (doubleDir != null) {
            createDoubleHole(pos, doubleDir);
            return;
        }

        if (isSurroundedBySolidBlocks(pos)) {
            createSingleHole(pos);
        }
    }

    /**
     * Creates a single hole at the given position
     */
    private void createSingleHole(BlockPos pos) {
        HoleMaterial material = calculateMaterial(pos, null, HoleType.SINGLE);
        if (material != HoleMaterial.NONE) {
            this.put(pos, new Hole(pos, HoleType.SINGLE, material));
        }
    }

    /**
     * Creates a double hole starting at the given position and direction
     */
    private void createDoubleHole(BlockPos pos, Direction dir) {
        BlockPos second = pos.offset(dir);

        // Mark both positions as processed
        processedPositions.add(pos);
        processedPositions.add(second);

        HoleMaterial material = calculateMaterial(pos, second, HoleType.DOUBLE);
        if (material != HoleMaterial.NONE) {
            // Create the hole at the first position
            Hole hole = new Hole(pos, HoleType.DOUBLE, material);

            // Store it for both positions
            this.put(pos, hole);
            this.put(second, hole);
        }
    }

    /**
     * Finds the direction to the second part of a double hole, if one exists
     */
    private Direction findDoubleHoleDirection(BlockPos pos) {
        for (Direction dir : Direction.Type.HORIZONTAL) {
            BlockPos adjacent = pos.offset(dir);

            // Skip if not a valid hole position
            if (!isValidHolePosition(adjacent)) continue;

            // Check if the floor is solid for both positions
            if (!isSolidBlock(pos.down()) || !isSolidBlock(adjacent.down())) continue;

            boolean posValid = true;
            boolean adjValid = true;

            // Check if all sides of the first position are solid except toward the second
            for (Direction checkDir : Direction.Type.HORIZONTAL) {
                if (checkDir == dir) continue; // Skip shared wall direction

                if (!isSolidBlock(pos.offset(checkDir))) {
                    posValid = false;
                    break;
                }
            }

            if (!posValid) continue;

            // Check if all sides of the second position are solid except toward the first
            for (Direction checkDir : Direction.Type.HORIZONTAL) {
                if (checkDir == dir.getOpposite()) continue; // Skip shared wall direction

                if (!isSolidBlock(adjacent.offset(checkDir))) {
                    adjValid = false;
                    break;
                }
            }

            if (adjValid) {
                return dir; // Found a valid double hole
            }
        }

        return null; // No double hole found
    }

    /**
     * Checks if a block is solid (obsidian or bedrock)
     */
    private boolean isSolidBlock(BlockPos pos) {
        if (mc.world == null) return false;

        Block block = mc.world.getBlockState(pos).getBlock();
        return block == Blocks.BEDROCK || block == Blocks.OBSIDIAN ||
                block == Blocks.CRYING_OBSIDIAN || block == Blocks.ENDER_CHEST;
    }

    /**
     * Calculates the material of a hole
     */
    private HoleMaterial calculateMaterial(BlockPos first, BlockPos second, HoleType type) {
        List<BlockPos> toCheck = new ArrayList<>();

        // Check walls around first position
        for (Direction dir : Direction.Type.HORIZONTAL) {
            // For double holes, skip the shared wall
            if (type == HoleType.DOUBLE && second != null && first.offset(dir).equals(second)) {
                continue;
            }
            toCheck.add(first.offset(dir));
        }

        // Check floor of first position
        toCheck.add(first.down());

        // For double holes, check walls of second position
        if (type == HoleType.DOUBLE && second != null) {
            for (Direction dir : Direction.Type.HORIZONTAL) {
                // Skip the shared wall
                if (second.offset(dir).equals(first)) {
                    continue;
                }
                toCheck.add(second.offset(dir));
            }
            // Check floor of second position
            toCheck.add(second.down());
        }

        boolean hasBedrock = false;
        boolean hasObsidian = false;

        for (BlockPos check : toCheck) {
            Block block = mc.world.getBlockState(check).getBlock();
            if (block == Blocks.BEDROCK) {
                hasBedrock = true;
            } else if (block == Blocks.OBSIDIAN || block == Blocks.CRYING_OBSIDIAN || block == Blocks.ENDER_CHEST) {
                hasObsidian = true;
            } else {
                return HoleMaterial.NONE; // Not a valid hole
            }
        }

        if (hasBedrock && !hasObsidian) return HoleMaterial.BEDROCK;
        if (hasObsidian && !hasBedrock) return HoleMaterial.OBSIDIAN;
        if (hasObsidian && hasBedrock) return HoleMaterial.MIXED;

        return HoleMaterial.NONE;
    }

    /**
     * Checks if a position is valid for a hole
     */
    private boolean isValidHolePosition(BlockPos pos) {
        return mc.world != null &&
                mc.world.getBlockState(pos).isAir() &&
                mc.world.getBlockState(pos.up()).isAir() &&
                mc.world.getBlockState(pos.up(2)).isAir() &&
                !mc.world.getBlockState(pos.down()).isAir();
    }

    /**
     * Checks if a position is surrounded by solid blocks on all sides
     */
    private boolean isSurroundedBySolidBlocks(BlockPos pos) {
        if (!isSolidBlock(pos.down())) return false;

        for (Direction dir : Direction.Type.HORIZONTAL) {
            if (!isSolidBlock(pos.offset(dir))) {
                return false;
            }
        }
        return true;
    }

    /**
     * Removes invalid holes from the map
     */
    private void clearInvalidHoles() {
        this.entrySet().removeIf(entry -> !entry.getValue().isValid());
    }

    /**
     * Gets holes sorted by distance to the player
     */
    public List<Hole> getHolesSortedByDistance() {
        if (mc.player == null) return new ArrayList<>();

        Vec3d playerPos = mc.player.getPos();
        return this.values().stream()
                .distinct() // Remove duplicates (important for double holes)
                .sorted((h1, h2) -> {
                    double dist1 = h1.getPosition().getSquaredDistance(playerPos.x, playerPos.y, playerPos.z);
                    double dist2 = h2.getPosition().getSquaredDistance(playerPos.x, playerPos.y, playerPos.z);
                    return Double.compare(dist1, dist2);
                })
                .collect(Collectors.toList());
    }

    /**
     * Shuts down the hole manager
     */
    public void shutdown() {
        if (!isRunning.compareAndSet(true, false)) return;

        if (updateTask != null) {
            updateTask.cancel(true);
        }

        if (searchTask != null) {
            searchTask.cancel(true);
        }

        this.clear();
    }

    /**
     * Event handler for world changes
     */
    @Subscribe
    public void onWorldChange(WorldChangeEvent event) {
        this.clear();
        processedPositions.clear();
        invalidationQueue.clear();
        if (event.getWorld() == null) {
            this.shutdown();
        } else {
            this.startHoleSearch();
        }
    }

    /**
     * Event handler for block changes
     */
    @Subscribe
    public void onBlockChange(WorldBlockBreakEvent event) {
        if (!isRunning.get()) return;

        BlockPos pos = event.getBlock();
        if (pos == null) return;

        // Queue position and surrounding positions for validation
        invalidationQueue.add(pos);

        // Also check adjacent blocks as they might affect hole validity
        for (Direction dir : Direction.values()) {
            invalidationQueue.add(pos.offset(dir));
        }
    }

    /**
     * Checks if the hole manager is running
     */
    public boolean isRunning() {
        return isRunning.get();
    }
}