package dev.px.leapfrog.Manager.Game;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.World.WorldChangeEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Hole.Hole;
import dev.px.leapfrog.Util.Hole.HoleType;
import dev.px.leapfrog.Util.Hole.HoleMaterial;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

public class HoleManager extends ConcurrentHashMap<BlockPos, Hole> implements Global {

    private static final int SEARCH_RADIUS = 10;
    private static final long UPDATE_INTERVAL = 50L;

    private final AtomicBoolean isRunning;
    private ScheduledFuture<?> updateTask;
    private Future<?> searchTask;

    public HoleManager() {
        this.isRunning = new AtomicBoolean(false);
        startHoleSearch();
    }

    private void startHoleSearch() {
        if (!isRunning.compareAndSet(false, true)) return;

        updateTask = Leapfrog.THREAD.scheduleAtFixedRate(
                this::update,
                0L,
                UPDATE_INTERVAL,
                TimeUnit.MILLISECONDS
        );
    }

    private void update() {
        if (mc.player == null || mc.world == null) return;

        if (searchTask != null && !searchTask.isDone()) {
            searchTask.cancel(true);
        }

        searchTask = Leapfrog.THREAD.getComputeManager().submitComputeTask(() -> {
            clearInvalidHoles();
            searchForHoles();
            return null;
        });
    }

    private void searchForHoles() {
        if (mc.player == null || mc.world == null) return;

        BlockPos playerPos = mc.player.getBlockPos();

        for (int x = -SEARCH_RADIUS; x <= SEARCH_RADIUS; x++) {
            if (Thread.interrupted()) return;

            for (int y = -4; y <= 4; y++) {
                for (int z = -SEARCH_RADIUS; z <= SEARCH_RADIUS; z++) {
                    BlockPos pos = playerPos.add(x, y, z);

                    if (this.containsKey(pos)) continue;

                    analyzeHole(pos);
                }
            }
        }
    }

    /**
     * Analyzes a position to determine if it is a valid hole
     * @param pos Position to analyze
     */
    private void analyzeHole(BlockPos pos) {
        if (!isValidHolePosition(pos)) return;

        HoleType type = getHoleType(pos);
        if (type == null) return;

        HoleMaterial material = getHoleMaterial(pos, type);
        if (material != HoleMaterial.NONE) {
            this.put(pos, new Hole(pos, type, material));  // Pass the material directly
        }
    }



    private HoleType getHoleType(BlockPos pos) {
        if (isSingleHole(pos)) {
            return HoleType.SINGLE;
        }

        if (isDoubleHole(pos)) {
            return HoleType.DOUBLE;
        }

        return null;
    }

    private boolean isSingleHole(BlockPos pos) {
        return isValidHolePosition(pos) &&
                isSurroundedBySolidBlocks(pos);
    }

    private boolean isDoubleHole(BlockPos pos) {
        for (BlockPos adjacent : getHorizontalOffsets(pos)) {
            if (isValidHolePosition(adjacent) &&
                    isSurroundedBySolidBlocks(pos) &&
                    isSurroundedBySolidBlocks(adjacent)) {
                return true;
            }
        }
        return false;
    }

    private HoleMaterial getHoleMaterial(BlockPos pos, HoleType type) {
        List<BlockPos> toCheck = new ArrayList<>();
        toCheck.addAll(getSurroundingBlocks(pos));

        if (type == HoleType.DOUBLE) {
            BlockPos second = getSecondHolePos(pos);
            if (second != null) {
                toCheck.addAll(getSurroundingBlocks(second));
            }
        }

        boolean hasObsidian = false;
        boolean hasBedrock = false;

        for (BlockPos check : toCheck) {
            Block block = mc.world.getBlockState(check).getBlock();
            if (block == Blocks.OBSIDIAN) hasObsidian = true;
            else if (block == Blocks.BEDROCK) hasBedrock = true;
            else return HoleMaterial.NONE;
        }

        if (hasBedrock && !hasObsidian) return HoleMaterial.BEDROCK;
        if (hasObsidian && !hasBedrock) return HoleMaterial.OBSIDIAN;
        if (hasObsidian && hasBedrock) return HoleMaterial.MIXED;

        return HoleMaterial.NONE;
    }

    private BlockPos getSecondHolePos(BlockPos pos) {
        for (BlockPos adjacent : getHorizontalOffsets(pos)) {
            if (isValidHolePosition(adjacent) && isSurroundedBySolidBlocks(adjacent)) {
                return adjacent;
            }
        }
        return null;
    }

    private List<BlockPos> getHorizontalOffsets(BlockPos pos) {
        List<BlockPos> offsets = new ArrayList<>();
        offsets.add(pos.north());
        offsets.add(pos.south());
        offsets.add(pos.east());
        offsets.add(pos.west());
        return offsets;
    }

    /**
     * Checks if a position is valid for a hole
     * @param pos Position to check
     * @return True if the position is valid
     */
    private boolean isValidHolePosition(BlockPos pos) {
        return mc.world.getBlockState(pos).isAir() &&
                mc.world.getBlockState(pos.up()).isAir() &&
                mc.world.getBlockState(pos.up(2)).isAir() &&
                !mc.world.getBlockState(pos.down()).isAir(); // Check that there's a floor
    }

    private boolean isSurroundedBySolidBlocks(BlockPos pos) {
        for (BlockPos offset : getSurroundingBlocks(pos)) {
            Block block = mc.world.getBlockState(offset).getBlock();
            if (block != Blocks.OBSIDIAN && block != Blocks.BEDROCK) {
                return false;
            }
        }
        return true;
    }

    private List<BlockPos> getSurroundingBlocks(BlockPos pos) {
        List<BlockPos> positions = new ArrayList<>();
        positions.add(pos.north());
        positions.add(pos.south());
        positions.add(pos.east());
        positions.add(pos.west());
        positions.add(pos.down());
        return positions;
    }

    private void clearInvalidHoles() {
        this.entrySet().removeIf(entry -> !entry.getValue().isValid());
    }

    public List<Hole> getHolesSortedByDistance() {
        if (mc.player == null) return new ArrayList<>();

        Vec3d playerPos = mc.player.getPos();
        return this.values().stream()
                .sorted((h1, h2) -> {
                    double dist1 = h1.getPosition().getSquaredDistance(playerPos.x, playerPos.y, playerPos.z);
                    double dist2 = h2.getPosition().getSquaredDistance(playerPos.x, playerPos.y, playerPos.z);
                    return Double.compare(dist1, dist2);
                })
                .collect(Collectors.toList());
    }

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

    @Subscribe
    public void onWorldChange(WorldChangeEvent event) {
        this.clear();
        if (event.getWorld() == null) {
            this.shutdown();
        } else {
            this.startHoleSearch();
        }
    }

    public boolean isRunning() {
        return isRunning.get();
    }
}