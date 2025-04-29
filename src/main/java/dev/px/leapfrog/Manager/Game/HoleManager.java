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
                            BlockPos playerPos = mc.player.getBlockPos();
                            processInvalidationQueue();
                            return playerPos;
                        },
                        playerPos -> {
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
    public void processInvalidationQueue() {
        if (invalidationQueue.isEmpty()) return;

        Set<BlockPos> toProcess = new HashSet<>(invalidationQueue);
        invalidationQueue.clear();

        // Process all positions in the queue
        for (BlockPos pos : toProcess) {
            // Check positions in a larger radius around the changed block
            for (int x = -2; x <= 2; x++) {
                for (int y = -2; y <= 2; y++) {
                    for (int z = -2; z <= 2; z++) {
                        BlockPos checkPos = pos.add(x, y, z);
                        // If this position is registered as a hole, validate it
                        if (containsKey(checkPos)) {
                            validateHolePosition(checkPos);
                        }
                    }
                }
            }
        }
    }

    /**
     * Validates and potentially removes a hole at the given position
     */
    private void validateHolePosition(BlockPos pos) {
        Hole hole = get(pos);
        if (hole == null) return;

        // For each hole type, perform specific validation
        if (hole.getType() == HoleType.SINGLE) {
            if (!validateSingleHole(pos)) {
                remove(pos);
            }
        } else if (hole.getType() == HoleType.DOUBLE) {
            if (!validateDoubleHole(hole, pos)) {
                // Remove all positions for this double hole
                removeDoubleHole(hole);
            }
        }
    }

    /**
     * Validates if a single hole is still valid
     */
    private boolean validateSingleHole(BlockPos pos) {
        // Basic checks
        if (!isAirBlock(pos) || !isAirBlock(pos.up()) || !isSolidBlock(pos.down())) {
            return false;
        }

        // Check all four sides
        for (Direction dir : Direction.Type.HORIZONTAL) {
            if (!isSolidBlock(pos.offset(dir))) {
                return false;
            }
        }

        return true;
    }

    /**
     * Validates if a double hole is still valid
     */
    private boolean validateDoubleHole(Hole hole, BlockPos pos) {
        // Find the second position
        BlockPos second = null;
        Direction sharedDir = null;

        for (Direction dir : Direction.Type.HORIZONTAL) {
            BlockPos adjacent = pos.offset(dir);
            if (containsKey(adjacent) && get(adjacent) == hole) {
                second = adjacent;
                sharedDir = dir;
                break;
            }
        }

        // If second position not found, hole is invalid
        if (second == null || sharedDir == null) {
            return false;
        }

        // Basic checks for both positions
        if (!isAirBlock(pos) || !isAirBlock(pos.up()) ||
                !isAirBlock(second) || !isAirBlock(second.up()) ||
                !isSolidBlock(pos.down()) || !isSolidBlock(second.down())) {
            return false;
        }

        // Check walls for first position (excluding shared wall)
        for (Direction dir : Direction.Type.HORIZONTAL) {
            if (dir == sharedDir) continue;
            if (!isSolidBlock(pos.offset(dir))) {
                return false;
            }
        }

        // Check walls for second position (excluding shared wall)
        for (Direction dir : Direction.Type.HORIZONTAL) {
            if (dir == sharedDir.getOpposite()) continue;
            if (!isSolidBlock(second.offset(dir))) {
                return false;
            }
        }

        return true;
    }

    /**
     * Helper to check if a block is air
     */
    private boolean isAirBlock(BlockPos pos) {
        return mc.world != null && mc.world.getBlockState(pos).isAir();
    }

    /**
     * Remove all positions associated with a double hole
     */
    private void removeDoubleHole(Hole hole) {
        // Create a snapshot of keys to avoid ConcurrentModificationException
        Set<BlockPos> keys = new HashSet<>(keySet());

        for (BlockPos key : keys) {
            if (get(key) == hole) {
                remove(key);
            }
        }
    }

    /**
     * Finds the second position in a double hole
     */
    private BlockPos findSecondPositionInDoubleHole(BlockPos pos) {
        Hole hole = get(pos);
        if (hole == null) return null;

        for (Direction dir : Direction.Type.HORIZONTAL) {
            BlockPos adjacent = pos.offset(dir);
            if (containsKey(adjacent) && get(adjacent) == hole) {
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
        this.entrySet().removeIf(entry -> !validateHole(entry.getKey(), entry.getValue()));
    }

    /**
     * Validates a hole based on its position and type
     */
    private boolean validateHole(BlockPos pos, Hole hole) {
        if (hole.getType() == HoleType.SINGLE) {
            return validateSingleHole(pos);
        } else {
            return validateDoubleHole(hole, pos);
        }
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
     * Force re-validation of all holes
     */
    public void validateAllHoles() {
        // Make a copy of the keys to avoid concurrent modification
        Set<BlockPos> positions = new HashSet<>(this.keySet());
        for (BlockPos pos : positions) {
            validateHolePosition(pos);
        }
    }

    /**
     * Rebuilds the entire hole map around the player
     */
    public void rebuildHoles() {
        if (mc.player == null || mc.world == null) return;

        Leapfrog.THREAD.task()
                .pipeline(
                        () -> {
                            // Capture player position on game thread
                            return mc.player.getBlockPos();
                        },
                        playerPos -> {
                            // Clear all existing holes
                            this.clear();
                            processedPositions.clear();

                            // Rebuild complete set of holes
                            searchForHoles(playerPos);
                            return true;
                        },
                        result -> {
                            // No additional game thread work needed
                        }
                );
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
        if (!isRunning.get() || mc.player == null || mc.world == null) return;

        BlockPos pos = event.getBlock();
        if (pos == null) return;

        // Add the broken block and all surrounding positions to the queue
        for (int x = -1; x <= 1; x++) {
            for (int y = -1; y <= 1; y++) {
                for (int z = -1; z <= 1; z++) {
                    invalidationQueue.add(pos.add(x, y, z));
                }
            }
        }

        // Force immediate processing
        final BlockPos changedPos = pos;
        Leapfrog.THREAD.task()
                .onGameThread()
                .execute(() -> {
                    // Process invalidations
                    processInvalidationQueue();

                    // For block breaks near player, rebuild holes completely
                    if (mc.player.getBlockPos().getSquaredDistance(changedPos) < 25) {
                        rebuildHoles();
                    }
                });
    }

    /**
     * Checks if the hole manager is running
     */
    public boolean isRunning() {
        return isRunning.get();
    }
}