package dev.px. leapfrog.Module. Impl. Visual;

import com.google.common.eventbus.Subscribe;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px. leapfrog.Event. Render. Render3DEvent;
import dev.px.leapfrog. Leapfrog;
import dev. px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.SubType;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting. Impl.*;
import dev.px.leapfrog. Util.Math. MathUtil;
import dev.px.leapfrog.Util.Math.timer. Timer;
import dev.px.leapfrog. Util.Render.WorldRenderer. WorldRendererUtil;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.registry. RegistryKey;
import net. minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft. util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;

import java.awt.Color;
import java.util.*;
import java.util.concurrent. ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * @author Trouser Steak Client
 * @author Etinal
 */
@Module. ModuleInterface(name = "Portal ESP", type = Type.Visual, subType = SubType.ESP, description = "Highlights portal patterns and blocks")
public class PortalESP extends Module {

    // Notification settings
    private final BooleanSetting chatNotification = new BooleanSetting("Chat Notification", this, true);
    private final BooleanSetting displayCoords = new BooleanSetting("Display Coords", this, true,
            () -> ! chatNotification.getValue());

    // Portal type toggles
    private final BooleanSetting netherPortal = new BooleanSetting("Nether Portal", this, true);
    private final BooleanSetting endPortal = new BooleanSetting("End Portal", this, true);
    private final BooleanSetting endGateway = new BooleanSetting("End Gateway", this, true);

    // Render mode selection
    private final ModeSetting portalRenderMode = new ModeSetting("Portal Render Mode", this)
            .add(new SubMode("Patterns"), new SubMode("Blocks"), new SubMode("Both"))
            .setDefault("Both");

    // Pattern type selection
    private final ModeSetting patternType = new ModeSetting("Pattern Type", this,
            () -> portalRenderMode.getValue().getName().equals("Blocks"))
            .add(new SubMode("Active"), new SubMode("Broken"), new SubMode("Both"))
            .setDefault("Active");

    // Pattern matching settings
    private final BooleanSetting ignoreCorners = new BooleanSetting("Ignore Corner Blocks", this, true);
    private final NumberSetting portalWidth = new NumberSetting("Portal Width", this, 5, 4, 23, 0);
    private final NumberSetting portalHeight = new NumberSetting("Portal Height", this, 5, 5, 23, 0);

    // TrouserStreak-style validation settings
    private final BooleanSetting falsepositives1 = new BooleanSetting("False Positive Removal", this, true);
    private final NumberSetting nonAirPercent = new NumberSetting("Non-Air Percent", this, 20, 0, 100, 0);
    private final NumberSetting adjacentAirPercent = new NumberSetting("Adjacent Air Percent", this, 15, 0, 100, 0);

    // Render settings
    private final NumberSetting renderDistance = new NumberSetting("Render Distance", this, 75, 0, 350, 0);
    private final ModeSetting renderMode = new ModeSetting("Mode", this)
            .add(new SubMode("Fill"), new SubMode("Outline"), new SubMode("Both"))
            .setDefault("Both");
    private final NumberSetting outlineAmount = new NumberSetting("Outline Amount", this, 2f, 0.8, 2.5f, 1,
            () -> renderMode.getValue().getName().equals("Fill"));

    // Tracer settings
    private final BooleanSetting tracers = new BooleanSetting("Tracers", this, false);
    private final BooleanSetting tracerOnlyPatterns = new BooleanSetting("Tracers Only to Patterns", this, true,
            () -> !tracers.getValue() || portalRenderMode.getValue().getName().equals("Blocks"));
    private final NumberSetting tracerWidth = new NumberSetting("Tracer Width", this, 1.5f, 0.5f, 4.0f, 1,
            () -> !tracers.getValue());
    private final ColorSetting tracerColor = new ColorSetting("Tracer Color", this, new Color(255, 255, 255),
            () -> !tracers.getValue());
    private final ModeSetting tracerTarget = new ModeSetting("Tracer Target", this, () -> ! tracers.getValue())
            .add(new SubMode("Bottom"))
            .add(new SubMode("Center"))
            .add(new SubMode("Top"))
            .setDefault("Bottom");

    // Performance settings
    private final BooleanSetting fadeWithDistance = new BooleanSetting("Fade With Distance", this, true);
    private final NumberSetting minOpacity = new NumberSetting("Min Opacity", this, 0.2f, 0.1f, 1.0f, 1,
            () -> !fadeWithDistance.getValue());
    private final BooleanSetting alwaysRenderVisible = new BooleanSetting("Always Render", this, true);
    private final NumberSetting updateDelay = new NumberSetting("Update Delay (ms)", this, 500, 100, 2000, 0);

    // Individual portal colors
    private final ColorSetting netherPortalColor = new ColorSetting("Nether Portal Color", this,
            new Color(128, 0, 255, 120), () -> ! netherPortal.getValue());
    private final ColorSetting brokenPortalColor = new ColorSetting("Broken Portal Color", this,
            new Color(255, 128, 0, 120), () -> !netherPortal.getValue());
    private final ColorSetting endPortalColor = new ColorSetting("End Portal Color", this,
            new Color(0, 100, 100, 120), () -> !endPortal.getValue());
    private final ColorSetting endGatewayColor = new ColorSetting("End Gateway Color", this,
            new Color(255, 255, 0, 120), () -> !endGateway.getValue());

    // Internal tracking - Thread-safe collections
    private final Set<ChunkPos> scannedChunks = new CopyOnWriteArraySet<>();
    private final Set<PortalBox> detectedPortals = new CopyOnWriteArraySet<>();
    private final Map<ChunkPos, Set<PortalBlock>> portalBlocksPerChunk = new ConcurrentHashMap<>();
    private final List<PortalBox> sortedPatterns = new CopyOnWriteArrayList<>();

    private final Timer updateTimer = new Timer();
    private final AtomicBoolean isScanning = new AtomicBoolean(false);
    private final AtomicBoolean shouldStop = new AtomicBoolean(false);
    private final Set<String> notifiedPortals = new CopyOnWriteArraySet<>();

    // NEW: Dimension tracking
    private RegistryKey<World> lastDimension = null;

    public PortalESP() {
    }

    @Override
    protected void onEnable() {
        shouldStop.set(false);
        clearData();
        if (mc.world != null) {
            lastDimension = mc.world.getRegistryKey();
        }
        forceUpdate();
    }

    @Override
    protected void onDisable() {
        shouldStop.set(true);
        clearData();
        lastDimension = null;
    }

    private void clearData() {
        scannedChunks.clear();
        detectedPortals.clear();
        portalBlocksPerChunk.clear();
        sortedPatterns.clear();
        notifiedPortals.clear();
        isScanning.set(false);
    }

    private void forceUpdate() {
        if (! updateTimer.passed(updateDelay.getValue().longValue())) return;
        updateTimer.reset();

        Leapfrog. THREAD. task()
                .onGameThread()
                .execute(this::scanAllChunks);
    }

    @Subscribe
    public void onTick(PlayerTickEvent event) {
        if (isNullCheck()) return;

        // NEW: Check for dimension change
        if (mc.world != null && lastDimension != null) {
            RegistryKey<World> currentDimension = mc.world. getRegistryKey();
            if (! currentDimension.equals(lastDimension)) {
                // Dimension changed - clear all data and rescan
                clearData();
                lastDimension = currentDimension;
                forceUpdate();
                return;
            }
        } else if (mc.world != null) {
            lastDimension = mc.world. getRegistryKey();
        }

        // Periodic update check
        if (updateTimer.passed(updateDelay. getValue().longValue())) {
            updateTimer.reset();
            scanAllChunks();
        }
    }

    /**
     * Scans all loaded chunks in a separate thread
     */
    private void scanAllChunks() {
        if (shouldStop.get()) return;
        if (isScanning.get()) return;
        isScanning.set(true);

        Leapfrog.THREAD.task()
                .execute(() -> {
                    try {
                        if (shouldStop.get()) return;

                        List<WorldChunk> chunks = getLoadedChunks();
                        Set<ChunkPos> currentChunks = new HashSet<>();

                        for (WorldChunk chunk : chunks) {
                            if (shouldStop.get()) break;

                            if (chunk != null && ! chunk.isEmpty()) {
                                ChunkPos pos = chunk.getPos();
                                currentChunks.add(pos);

                                if (! scannedChunks.contains(pos)) {
                                    scanChunkForPortals(chunk);
                                    scannedChunks. add(pos);
                                }
                            }
                        }

                        if (!shouldStop.get()) {
                            cleanupOldData(currentChunks);
                            updateSortedPatterns();
                        }

                    } finally {
                        isScanning. set(false);
                    }
                });
    }

    private void cleanupOldData(Set<ChunkPos> currentChunks) {
        detectedPortals.removeIf(portal -> {
            ChunkPos chunkPos = new ChunkPos(new BlockPos((int) portal.box.getCenter().x, 0, (int) portal.box.getCenter().z));
            if (! currentChunks.contains(chunkPos)) {
                notifiedPortals.remove(getPortalHash(portal. box));
                return true;
            }
            return false;
        });

        scannedChunks.retainAll(currentChunks);
        portalBlocksPerChunk. keySet().retainAll(currentChunks);
    }

    private void updateSortedPatterns() {
        if (mc.player == null) return;

        List<PortalBox> patterns = new ArrayList<>(detectedPortals);
        Vec3d playerPos = mc.player.getPos();

        patterns.sort(Comparator.comparingDouble(p ->
                playerPos.squaredDistanceTo(p.box. getCenter())
        ));

        sortedPatterns.clear();
        sortedPatterns.addAll(patterns);
    }

    /**
     * Scans a chunk for portal blocks and patterns
     */
    private void scanChunkForPortals(WorldChunk chunk) {
        if (mc.world == null || shouldStop.get()) return;

        int minY = mc.world.getBottomY();
        int maxY = mc.world.getTopY();
        ChunkPos chunkPos = chunk. getPos();
        Set<PortalBlock> chunkPortalBlocks = new HashSet<>();
        Set<BlockPos> processedPositions = new HashSet<>();

        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                for (int y = minY; y < maxY; y++) {
                    if (shouldStop.get()) return;

                    BlockPos pos = new BlockPos(chunk.getPos().getStartX() + x, y, chunk.getPos().getStartZ() + z);

                    if (processedPositions.contains(pos)) continue;

                    BlockState state = chunk.getBlockState(pos);
                    Block block = state.getBlock();

                    // Check for portal blocks
                    if ((block == Blocks.NETHER_PORTAL && netherPortal.getValue()) ||
                            (block == Blocks.END_PORTAL && endPortal. getValue()) ||
                            (block == Blocks.END_GATEWAY && endGateway.getValue())) {

                        chunkPortalBlocks.add(new PortalBlock(pos, block));

                        String mode = portalRenderMode.getValue().getName();
                        if (mode.equals("Patterns") || mode.equals("Both")) {
                            if (block == Blocks.NETHER_PORTAL) {
                                String patType = patternType.getValue().getName();
                                if (patType.equals("Active") || patType.equals("Both")) {
                                    List<BlockPos> patternPos = findActiveNetherPortalPattern(pos, chunk, processedPositions);
                                    if (!patternPos.isEmpty()) {
                                        processedPositions.addAll(patternPos);
                                    }
                                }
                            } else {
                                findPortalPattern(pos, block);
                            }
                        }
                    }
                    // Check for BROKEN portal patterns
                    else if (block == Blocks.CAVE_AIR) {
                        String mode = portalRenderMode.getValue().getName();
                        String patType = patternType.getValue().getName();

                        if ((mode.equals("Patterns") || mode.equals("Both")) &&
                                (patType.equals("Broken") || patType.equals("Both"))) {
                            // Check if surrounding blocks qualify this as a portal candidate
                            if (isSurroundingBlockRegAir(pos)) {
                                findBrokenPortalPattern(pos, chunk, processedPositions);
                            }
                        }
                    }
                }
            }
        }

        if (!chunkPortalBlocks.isEmpty() && !shouldStop.get()) {
            portalBlocksPerChunk.put(chunkPos, chunkPortalBlocks);
        }
    }

    /**
     * Check if the cave air block has regular air adjacent with solid blocks beyond
     * This matches TrouserStreak's logic
     */
    private boolean isSurroundingBlockRegAir(BlockPos bPos) {
        if (mc.world == null) return false;

        BlockPos[] directions = {
                bPos.north(),
                bPos.south(),
                bPos.west(),
                bPos.east()
        };

        BlockPos[] blocksPastAir = {
                bPos. north().add(0, 0, -1),
                bPos.south().add(0, 0, 1),
                bPos.west().add(-1, 0, 0),
                bPos.east().add(1, 0, 0)
        };

        for (int i = 0; i < 4; i++) {
            Block airBlock = mc.world.getBlockState(directions[i]).getBlock();
            Block solidBlock = mc.world.getBlockState(blocksPastAir[i]).getBlock();

            if (airBlock == Blocks.AIR && solidBlock != Blocks. AIR) {
                return true;
            }
        }

        return false;
    }

    /**
     * Finds ACTIVE nether portal patterns (made of purple portal blocks)
     */
    private List<BlockPos> findActiveNetherPortalPattern(BlockPos startPos, WorldChunk chunk, Set<BlockPos> processedPositions) {
        if (mc.world == null || shouldStop.get()) return new ArrayList<>();

        List<BlockPos> patternPositions = new ArrayList<>();
        int maxWidth = portalWidth.getValue().intValue();
        int maxHeight = portalHeight.getValue().intValue();

        for (int width = 2; width <= maxWidth; width++) {
            for (int height = 3; height <= maxHeight; height++) {
                if (shouldStop.get()) return patternPositions;

                // Check X-axis orientation
                Box pattern = checkActivePortalShape(startPos, width, height, true);
                if (pattern != null && !overlapsExisting(pattern)) {
                    PortalBox portalBox = new PortalBox(pattern, Blocks.NETHER_PORTAL, false);
                    if (!detectedPortals.contains(portalBox)) {
                        detectedPortals.add(portalBox);
                        notifyPortalFound(pattern, Blocks.NETHER_PORTAL, false);
                    }

                    for (int w = 0; w < width; w++) {
                        for (int h = 0; h < height; h++) {
                            patternPositions.add(startPos.add(w, h, 0));
                        }
                    }
                    return patternPositions;
                }

                // Check Z-axis orientation
                pattern = checkActivePortalShape(startPos, width, height, false);
                if (pattern != null && !overlapsExisting(pattern)) {
                    PortalBox portalBox = new PortalBox(pattern, Blocks.NETHER_PORTAL, false);
                    if (! detectedPortals.contains(portalBox)) {
                        detectedPortals.add(portalBox);
                        notifyPortalFound(pattern, Blocks. NETHER_PORTAL, false);
                    }

                    for (int w = 0; w < width; w++) {
                        for (int h = 0; h < height; h++) {
                            patternPositions.add(startPos.add(0, h, w));
                        }
                    }
                    return patternPositions;
                }
            }
        }

        return patternPositions;
    }

    private Box checkActivePortalShape(BlockPos start, int width, int height, boolean xAxis) {
        if (mc.world == null) return null;

        for (int w = 0; w < width; w++) {
            for (int h = 0; h < height; h++) {
                BlockPos checkPos = xAxis ? start.add(w, h, 0) : start.add(0, h, w);
                Block block = mc.world.getBlockState(checkPos).getBlock();

                if (block != Blocks.NETHER_PORTAL) {
                    return null;
                }
            }
        }

        if (xAxis) {
            return new Box(
                    start.getX(), start.getY(), start.getZ(),
                    start.getX() + width, start.getY() + height, start.getZ() + 1
            );
        } else {
            return new Box(
                    start.getX(), start.getY(), start.getZ(),
                    start.getX() + 1, start.getY() + height, start.getZ() + width
            );
        }
    }

    /**
     * Matches TrouserStreak's broken portal detection logic
     */
    private void findBrokenPortalPattern(BlockPos startPos, WorldChunk chunk, Set<BlockPos> processedPositions) {
        if (mc.world == null || shouldStop.get()) return;

        int maxWidth = portalWidth.getValue().intValue();
        int maxHeight = portalHeight.getValue().intValue();
        int areaWidth = (maxWidth / 2) + 1;
        int areaHeight = (maxHeight / 2) + 1;

        // Check X-axis (West-East) orientation
        List<BlockPos> airBlockPatternWEast = new ArrayList<>();
        int airBlockPatternWEastREJECT = 0;
        int airBlockPatternWEastREJECT2 = 0;

        for (int x = -areaWidth; x <= areaWidth; x++) {
            for (int y = -areaHeight; y <= areaHeight; y++) {
                BlockPos bPos = new BlockPos(startPos.getX() + x, startPos.getY() + y, startPos.getZ());
                Block block = mc.world.getBlockState(bPos).getBlock();

                if (block == Blocks. AIR) {
                    int nonAirBlockOnSides = 0;
                    BlockPos[] surroundingPositions = new BlockPos[] {
                            bPos.north(),
                            bPos.south()
                    };
                    for (BlockPos posi : surroundingPositions) {
                        if (mc.world.getBlockState(posi).getBlock() != Blocks.AIR) {
                            nonAirBlockOnSides++;
                        }
                    }
                    if (nonAirBlockOnSides >= 2) {
                        airBlockPatternWEast.add(bPos);
                    } else {
                        airBlockPatternWEastREJECT++;
                        airBlockPatternWEast.add(bPos);
                    }
                } else if (block != Blocks.CAVE_AIR) {
                    airBlockPatternWEastREJECT2++;
                    airBlockPatternWEast. add(bPos);
                }
            }
        }

        // Validate and create portal if criteria match
        if (! airBlockPatternWEast. isEmpty() &&
                ((double) airBlockPatternWEastREJECT2 / (airBlockPatternWEast.size() - airBlockPatternWEastREJECT)) * 100 <= nonAirPercent.getValue().doubleValue() &&
                ((double) airBlockPatternWEastREJECT / airBlockPatternWEast.size()) * 100 <= adjacentAirPercent.getValue().doubleValue()) {

            for (int width = 4; width <= maxWidth; width++) {
                for (int height = 5; height <= maxHeight; height++) {
                    if (shouldStop.get()) return;

                    if (isValidWEastPortalShape(airBlockPatternWEast, startPos, width, height)) {
                        Box box = new Box(
                                startPos.getX(), startPos.getY(), startPos.getZ(),
                                startPos.getX() + width, startPos.getY() + height, startPos.getZ() + 1
                        );

                        if (falsepositives1.getValue() && hasAirAboveOrBelow(startPos, width, height, true)) {
                            continue;
                        }

                        if (!overlapsExisting(box)) {
                            PortalBox portalBox = new PortalBox(box, Blocks.NETHER_PORTAL, true);
                            if (!detectedPortals.contains(portalBox)) {
                                detectedPortals.add(portalBox);
                                notifyPortalFound(box, Blocks.NETHER_PORTAL, true);
                                return;
                            }
                        }
                    }
                }
            }
        }

        // Check Z-axis (North-South) orientation
        List<BlockPos> airBlockPatternNorth = new ArrayList<>();
        int airBlockPatternNorthREJECT = 0;
        int airBlockPatternNorthREJECT2 = 0;

        for (int z = -areaWidth; z <= areaWidth; z++) {
            for (int y = -areaHeight; y <= areaHeight; y++) {
                BlockPos bPos = new BlockPos(startPos.getX(), startPos.getY() + y, startPos.getZ() + z);
                Block block = mc.world.getBlockState(bPos).getBlock();

                if (block == Blocks. AIR) {
                    int nonAirBlockOnSides = 0;
                    BlockPos[] surroundingPositions = new BlockPos[] {
                            bPos.west(),
                            bPos.east()
                    };
                    for (BlockPos posi : surroundingPositions) {
                        if (mc.world.getBlockState(posi).getBlock() != Blocks.AIR) {
                            nonAirBlockOnSides++;
                        }
                    }
                    if (nonAirBlockOnSides >= 2) {
                        airBlockPatternNorth.add(bPos);
                    } else {
                        airBlockPatternNorthREJECT++;
                        airBlockPatternNorth.add(bPos);
                    }
                } else if (block != Blocks. CAVE_AIR) {
                    airBlockPatternNorthREJECT2++;
                    airBlockPatternNorth. add(bPos);
                }
            }
        }

        // Validate and create portal if criteria match
        if (!airBlockPatternNorth.isEmpty() &&
                ((double) airBlockPatternNorthREJECT2 / (airBlockPatternNorth.size() - airBlockPatternNorthREJECT)) * 100 <= nonAirPercent.getValue().doubleValue() &&
                ((double) airBlockPatternNorthREJECT / airBlockPatternNorth.size()) * 100 <= adjacentAirPercent.getValue().doubleValue()) {

            for (int width = 4; width <= maxWidth; width++) {
                for (int height = 5; height <= maxHeight; height++) {
                    if (shouldStop.get()) return;

                    if (isValidNorthPortalShape(airBlockPatternNorth, startPos, width, height)) {
                        Box box = new Box(
                                startPos.getX(), startPos.getY(), startPos.getZ(),
                                startPos.getX() + 1, startPos.getY() + height, startPos.getZ() + width
                        );

                        if (falsepositives1.getValue() && hasAirAboveOrBelow(startPos, width, height, false)) {
                            continue;
                        }

                        if (! overlapsExisting(box)) {
                            PortalBox portalBox = new PortalBox(box, Blocks.NETHER_PORTAL, true);
                            if (!detectedPortals.contains(portalBox)) {
                                detectedPortals. add(portalBox);
                                notifyPortalFound(box, Blocks.NETHER_PORTAL, true);
                                return;
                            }
                        }
                    }
                }
            }
        }
    }

    /**
     * Check for air above or below portal (false positive removal)
     */
    private boolean hasAirAboveOrBelow(BlockPos start, int width, int height, boolean xAxis) {
        if (mc.world == null) return false;

        // Check below
        for (int w = 0; w < width; w++) {
            BlockPos checkPos = xAxis ? start.add(w, -1, 0) : start.add(0, -1, w);
            if (mc.world.getBlockState(checkPos).getBlock() == Blocks.AIR) {
                return true;
            }
        }

        // Check above
        for (int w = 0; w < width; w++) {
            BlockPos checkPos = xAxis ? start.add(w, height, 0) : start.add(0, height, w);
            if (mc.world.getBlockState(checkPos).getBlock() == Blocks.AIR) {
                return true;
            }
        }

        return false;
    }

    /**
     * Validates West-East portal shape using TrouserStreak's logic
     */
    private boolean isValidWEastPortalShape(List<BlockPos> portalBlocks, BlockPos startBlock, int width, int height) {
        for (int dx = 0; dx < width; dx++) {
            for (int dy = 0; dy < height; dy++) {
                BlockPos checkPos = startBlock.add(dx, dy, 0);

                if (ignoreCorners.getValue() &&
                        ((dx == 0 && dy == 0) || (dx == width - 1 && dy == 0) ||
                                (dx == 0 && dy == height - 1) || (dx == width - 1 && dy == height - 1))) {
                    continue;
                }

                if (! portalBlocks.contains(checkPos)) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Validates North-South portal shape using TrouserStreak's logic
     */
    private boolean isValidNorthPortalShape(List<BlockPos> portalBlocks, BlockPos startBlock, int width, int height) {
        for (int dz = 0; dz < width; dz++) {
            for (int dy = 0; dy < height; dy++) {
                BlockPos checkPos = startBlock.add(0, dy, dz);

                if (ignoreCorners.getValue() &&
                        ((dz == 0 && dy == 0) || (dz == width - 1 && dy == 0) ||
                                (dz == 0 && dy == height - 1) || (dz == width - 1 && dy == height - 1))) {
                    continue;
                }

                if (! portalBlocks.contains(checkPos)) {
                    return false;
                }
            }
        }
        return true;
    }

    private void findPortalPattern(BlockPos pos, Block portalBlock) {
        if (portalBlock == Blocks.END_PORTAL || portalBlock == Blocks.END_GATEWAY) {
            Box box = new Box(pos);
            PortalBox portalBox = new PortalBox(box, portalBlock, false);

            if (!detectedPortals. contains(portalBox)) {
                detectedPortals.add(portalBox);
                notifyPortalFound(box, portalBlock, false);
            }
        }
    }

    private boolean overlapsExisting(Box newBox) {
        for (PortalBox existing : detectedPortals) {
            if (existing.box.intersects(newBox)) {
                return true;
            }
        }
        return false;
    }

    private String getPortalHash(Box box) {
        Vec3d center = box.getCenter();
        Vec3d size = new Vec3d(box.maxX - box.minX, box. maxY - box.minY, box.maxZ - box.minZ);
        return String.format("%d_%d_%d_%.1f_%.1f_%.1f",
                (int)center.x, (int)center.y, (int)center.z,
                size.x, size. y, size.z);
    }

    private void notifyPortalFound(Box box, Block portalType, boolean isBroken) {
        if (! chatNotification.getValue()) return;

        String portalHash = getPortalHash(box);

        if (notifiedPortals.contains(portalHash)) return;
        notifiedPortals.add(portalHash);

        Vec3d center = box.getCenter();
        String portalName = portalType == Blocks.NETHER_PORTAL ?
                (isBroken ? "Broken Nether Portal" : "Nether Portal") :
                portalType == Blocks.END_PORTAL ?  "End Portal" : "End Gateway";

        Leapfrog.THREAD.task()
                .onGameThread()
                .execute(() -> {
                    if (mc.player != null && ! shouldStop.get()) {
                        if (displayCoords.getValue()) {
                            mc.player.sendMessage(Text.of("§d" + portalName + " found at:  §f" +
                                    (int) center.x + ", " + (int) center.y + ", " + (int) center.z), false);
                        } else {
                            mc.player.sendMessage(Text.of("§d" + portalName + " found! "), false);
                        }
                    }
                });
    }

    @Subscribe
    public void onRender3d(Render3DEvent event) {
        if (isNullCheck()) return;

        MatrixStack stack = event.getMatrixStack();
        String mode = portalRenderMode.getValue().getName();

        setupRenderState();

        if (mode.equals("Patterns") || mode.equals("Both")) {
            renderPatterns(stack, event.getTickDelta());
        }

        if (mode.equals("Blocks") || mode.equals("Both")) {
            renderBlocks(stack, event.getTickDelta());
        }

        restoreRenderState();
    }

    private void renderPatterns(MatrixStack stack, float tickDelta) {
        if (mc.player == null) return;

        double maxDistSq = renderDistance.getValue().doubleValue() * renderDistance.getValue().doubleValue();
        Vec3d playerPos = mc.player.getPos();

        for (PortalBox portal : sortedPatterns) {
            double distSq = playerPos.squaredDistanceTo(portal.box.getCenter());
            if (distSq > maxDistSq) continue;

            Color color = portal.isBroken ? brokenPortalColor. getValue() : getColorForPortal(portal.portalType);

            if (fadeWithDistance.getValue()) {
                float alpha = getDistanceAlpha(distSq, maxDistSq);
                color = applyAlpha(color, alpha);
            }

            if (tracers.getValue()) {
                WorldRendererUtil.drawLine(
                        stack,
                        MathUtil.getInterpolatedEntityPosition(mc.player, tickDelta),
                        getTracerTargetVec(portal.box, tickDelta),
                        tracerColor.getValue(),
                        tracerWidth.getValue().floatValue());
            }

            renderPortalBox(stack, portal. box, color);
        }
    }

    private void renderBlocks(MatrixStack stack, float tickDelta) {
        if (mc.player == null) return;

        double maxDistSq = renderDistance. getValue().doubleValue() * renderDistance.getValue().doubleValue();
        Vec3d playerPos = mc.player.getPos();

        for (Map.Entry<ChunkPos, Set<PortalBlock>> entry : portalBlocksPerChunk.entrySet()) {
            ChunkPos chunkPos = entry.getKey();

            double chunkCenterX = chunkPos.getStartX() + 8;
            double chunkCenterZ = chunkPos.getStartZ() + 8;
            double chunkDistSq = playerPos.squaredDistanceTo(chunkCenterX, playerPos.y, chunkCenterZ);

            if (chunkDistSq > maxDistSq + 256) continue;

            Set<PortalBlock> blocks = entry.getValue();

            for (PortalBlock portalBlock : blocks) {
                double distSq = playerPos.squaredDistanceTo(Vec3d.ofCenter(portalBlock.pos));
                if (distSq > maxDistSq) continue;

                Color color = getColorForPortal(portalBlock.portalType);

                if (fadeWithDistance.getValue()) {
                    float alpha = getDistanceAlpha(distSq, maxDistSq);
                    color = applyAlpha(color, alpha);
                }

                Box box = new Box(portalBlock.pos);

                if (tracers.getValue() && ! tracerOnlyPatterns.getValue()) {
                    WorldRendererUtil.drawLine(
                            stack,
                            MathUtil.getInterpolatedEntityPosition(mc.player, tickDelta),
                            getTracerTargetVec(box, tickDelta),
                            tracerColor.getValue(),
                            tracerWidth.getValue().floatValue());
                }

                renderPortalBox(stack, box, color);
            }
        }
    }

    private void renderPortalBox(MatrixStack stack, Box box, Color color) {
        String mode = renderMode.getValue().getName();

        switch (mode) {
            case "Fill" -> WorldRendererUtil.drawFilledBox(stack, box, color);
            case "Outline" -> WorldRendererUtil.drawBoxOutline(stack, box, color,
                    outlineAmount.getValue().floatValue(), false);
            case "Both" -> {
                Color fillColor = new Color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha() / 2);
                WorldRendererUtil.drawFilledBox(stack, box, fillColor);
                WorldRendererUtil.drawBoxOutline(stack, box. expand(0.002), color,
                        outlineAmount.getValue().floatValue(), false);
            }
        }
    }

    private Color getColorForPortal(Block portalType) {
        if (portalType == Blocks.NETHER_PORTAL) return netherPortalColor.getValue();
        if (portalType == Blocks.END_PORTAL) return endPortalColor.getValue();
        if (portalType == Blocks. END_GATEWAY) return endGatewayColor.getValue();
        return new Color(255, 255, 255, 120);
    }

    private Vec3d getTracerTargetVec(Box box, float tickDelta) {
        Vec3d blockCenter = box.getCenter();
        return switch (tracerTarget.getValue().getName()) {
            case "Bottom" -> new Vec3d(blockCenter.x, box.minY, blockCenter.z);
            case "Top" -> new Vec3d(blockCenter.x, box.maxY, blockCenter. z);
            default -> blockCenter;
        };
    }

    private float getDistanceAlpha(double distSq, double maxDistSq) {
        float distFactor = (float) Math.sqrt(distSq / maxDistSq);
        float minAlpha = minOpacity.getValue().floatValue();
        return Math.max(minAlpha, 1.0f - distFactor);
    }

    private Color applyAlpha(Color color, float alphaFactor) {
        return new Color(
                color.getRed(),
                color.getGreen(),
                color.getBlue(),
                Math.max(20, (int) (color.getAlpha() * alphaFactor))
        );
    }

    private void setupRenderState() {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer:: getPositionColorProgram);
        RenderSystem.disableCull();

        if (alwaysRenderVisible.getValue()) {
            RenderSystem.disableDepthTest();
        }
    }

    private void restoreRenderState() {
        if (alwaysRenderVisible. getValue()) {
            RenderSystem.enableDepthTest();
        }

        RenderSystem.enableCull();
        RenderSystem. disableBlend();
    }

    private List<WorldChunk> getLoadedChunks() {
        if (mc.world == null || mc.player == null) return new ArrayList<>();

        List<WorldChunk> chunks = new ArrayList<>();
        int viewDist = mc.options.getViewDistance().getValue();

        for (int x = -viewDist; x <= viewDist; x++) {
            for (int z = -viewDist; z <= viewDist; z++) {
                WorldChunk chunk = mc.world.getChunkManager().getWorldChunk(
                        (int) mc.player.getX() / 16 + x,
                        (int) mc.player.getZ() / 16 + z);
                if (chunk != null) chunks.add(chunk);
            }
        }
        return chunks;
    }

    private static class PortalBox {
        public final Box box;
        public final Block portalType;
        public final boolean isBroken;

        public PortalBox(Box box, Block portalType, boolean isBroken) {
            this.box = box;
            this.portalType = portalType;
            this.isBroken = isBroken;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof PortalBox)) return false;
            PortalBox that = (PortalBox) o;
            return box.equals(that.box) && portalType == that.portalType && isBroken == that.isBroken;
        }

        @Override
        public int hashCode() {
            return Objects. hash(box, portalType, isBroken);
        }
    }

    private static class PortalBlock {
        public final BlockPos pos;
        public final Block portalType;

        public PortalBlock(BlockPos pos, Block portalType) {
            this.pos = pos;
            this.portalType = portalType;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof PortalBlock)) return false;
            PortalBlock that = (PortalBlock) o;
            return pos.equals(that.pos) && portalType == that.portalType;
        }

        @Override
        public int hashCode() {
            return pos.hashCode() * 31 + portalType.hashCode();
        }
    }
}

//made by etianl : D