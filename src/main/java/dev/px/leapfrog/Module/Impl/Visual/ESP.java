package dev.px.leapfrog.Module.Impl.Visual;

import com.google.common.eventbus.Subscribe;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.px.leapfrog.Event.Render.Render2DEvent;
import dev.px.leapfrog.Event.Render.Render3DEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Impl.Visual.esp.BoxESP;
import dev.px.leapfrog.Module.Impl.Visual.esp.R6ESP;
import dev.px.leapfrog.Module.Impl.Visual.esp.SimsESP;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.*;
import dev.px.leapfrog.Util.Game.Block.BlockUtil;
import dev.px.leapfrog.Util.Math.MathUtil;
import dev.px.leapfrog.Util.Release.Beta;
import dev.px.leapfrog.Util.Render.WorldRenderer.WorldRendererUtil;
import net.minecraft.block.NetherPortalBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.*;
import net.minecraft.world.chunk.WorldChunk;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.awt.*;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Set;

@Module.ModuleInterface(name = "ESP", type = Type.Visual, description = "Allows you to see entities through walls")
public class ESP extends Module {

    private final ModeSetting mode = new ModeSetting("Mode", this)
            .add(new BoxESP("Box", this))
          //  .add(new R6ESP("R6", this)) // TODO: Fix
            .add(new SimsESP("Sims", this))
            .setDefault("Box");

    public final BooleanSetting tracers = new BooleanSetting("Tracers", this, false, () -> mode.getValue().getName().equalsIgnoreCase("R6"));
    private final NumberSetting tracerWidth = new NumberSetting("Tracer Width", this, 1.5f, 0.5f, 4.0f, 1,
            () -> !tracers.getValue() || mode.getValue().getName().equalsIgnoreCase("R6"));
    private final ColorSetting tracerColor = new ColorSetting("Tracer Color", this, new Color(255, 255, 255),
            () -> !tracers.getValue() || mode.getValue().getName().equalsIgnoreCase("R6"));
    private final ModeSetting tracerTarget = new ModeSetting("Tracer Target", this, () -> !tracers.getValue() || mode.getValue().getName().equalsIgnoreCase("R6"))
            .add(new SubMode("Feet"))
            .add(new SubMode("Torso"))
            .add(new SubMode("Head"))
            .setDefault("Feet");

    private final BooleanSetting players   = new BooleanSetting("Players", this, true);
    private final BooleanSetting monsters  = new BooleanSetting("Monsters", this, false);
    private final BooleanSetting neutrals  = new BooleanSetting("Neutrals", this, false);
    private final BooleanSetting animals   = new BooleanSetting("Animals", this, false);
    private final BooleanSetting invisibles = new BooleanSetting("Invisible", this, true);
    private final BooleanSetting friends   = new BooleanSetting("Friends", this, false);
  //  private final BooleanSetting portals   = new BooleanSetting("Portals", this, false);

    private final ColorSetting playerColor = new ColorSetting("Player Color", this, new Color(0x00FF00), () -> !players.getValue());
    private final ColorSetting friendColor = new ColorSetting("Friend Color", this, new Color(0x00B7FF), () -> !players.getValue() && !friends.getValue());
    private final ColorSetting monsterColor = new ColorSetting("Monster Color", this, new Color(0xFF5555), () -> !monsters.getValue());
    private final ColorSetting animalColor = new ColorSetting("Animal Color", this, new Color(0x55FF55), () -> !animals.getValue());
    private final ColorSetting neutralColor = new ColorSetting("Neutral Color", this, new Color(0xFFFF55), () -> !neutrals.getValue());
  //  private final ColorSetting portalColor = new ColorSetting("Portal Color", this, new Color(0x671EF3), () -> !neutrals.getValue());

    private NumberSetting distance = new NumberSetting("Distance", this, 75, 0, 300, 0);

    public ESP() {

    }

    @Subscribe
    public void onRender3D(Render3DEvent event) { // Holy shit im retarded... it didn't render because I had it as 2d event not 3d
        if(isNullCheck()) return;

        for (Entity e : mc.world.getEntities()) {
           if(e == null) {
               continue;
           }
           if(e == mc.player) {
               continue;
           }
           if(!(e instanceof PlayerEntity)) {
               continue;
           }

            if (tracers.getValue()) {
                WorldRendererUtil.drawLine(
                        event.getMatrixStack(),
                        MathUtil.getInterpolatedEntityPosition(mc.player, event.getTickDelta()),
                        getTracerTargetVec(e, event.getTickDelta()),
                        this.tracerColor.getValue(),
                        this.tracerWidth.getValue().floatValue());
            }
        }

        // TODO: MOVE TO THREAD THIS SHIT IS SO LAGGY
       // if(portals.getValue()) {
       //     renderPortals(event); // GREEDY ASS LOGIC BREAKS THE GAME
       // } // We will move this to multi threading system -> Multi thread and mark/exclude dirty chunks
    }

    private void renderPortals(Render3DEvent event) {
        Set<BlockPos> processedPortalBlocks = new HashSet<>();

        // Scan all loaded chunks for portal blocks
        for (WorldChunk chunk : BlockUtil.getLoadedChunks()) {
            if (chunk == null) continue;

            // Iterate through all block positions in the chunk
            BlockPos.Mutable mutablePos = new BlockPos.Mutable();

            for (int x = 0; x < 16; x++) {
                for (int z = 0; z < 16; z++) {
                    for (int y = chunk.getBottomY(); y < chunk.getTopY(); y++) {
                        mutablePos.set(chunk.getPos().getStartX() + x, y, chunk.getPos().getStartZ() + z);

                        // Skip if we've already processed this block as part of another portal
                        if (processedPortalBlocks.contains(mutablePos)) continue;

                        // Check if this is a portal block
                        if (chunk.getBlockState(mutablePos).getBlock() instanceof NetherPortalBlock) {
                            BlockPos portalPos = mutablePos.toImmutable();

                            // Check distance to player
                            double distanceToPlayer = mc.player.getPos().distanceTo(Vec3d.ofCenter(portalPos));
                            if (distanceToPlayer > distance.getValue().intValue()) {
                                continue;
                            }

                            // Find all connected portal blocks
                            Set<BlockPos> portalBlocks = findConnectedPortalBlocks(portalPos);
                            processedPortalBlocks.addAll(portalBlocks);

                            // Create and render bounding box
                            Box portalBox = createBoundingBoxFromBlocks(portalBlocks);
                            WorldRendererUtil.drawBoxOutline(event.getMatrixStack(), portalBox, new Color(112, 0, 194), 1.5f, true);
                        }
                    }
                }
            }
        }
    }

    private Set<BlockPos> findConnectedPortalBlocks(BlockPos startPos) {
        Set<BlockPos> portalBlocks = new HashSet<>();
        Queue<BlockPos> toVisit = new LinkedList<>();

        toVisit.add(startPos);
        portalBlocks.add(startPos);

        // Directions to check (6 directions: up, down, north, south, east, west)
        BlockPos[] directions = {
                new BlockPos(0, 1, 0),   // Up
                new BlockPos(0, -1, 0),  // Down
                new BlockPos(1, 0, 0),   // East
                new BlockPos(-1, 0, 0),  // West
                new BlockPos(0, 0, 1),   // South
                new BlockPos(0, 0, -1)   // North
        };

        while (!toVisit.isEmpty()) {
            BlockPos current = toVisit.poll();

            // Check all 6 adjacent positions
            for (BlockPos dir : directions) {
                BlockPos adjacent = current.add(dir);

                // Skip if already visited
                if (portalBlocks.contains(adjacent)) continue;

                // Check if this position is also a portal block
                if (mc.world.getBlockState(adjacent).getBlock() instanceof NetherPortalBlock) {
                    portalBlocks.add(adjacent);
                    toVisit.add(adjacent);
                }
            }
        }

        return portalBlocks;
    }

    // Method to create a bounding box from a set of block positions
    private Box createBoundingBoxFromBlocks(Set<BlockPos> blocks) {
        if (blocks.isEmpty()) {
            return new Box(0, 0, 0, 0, 0, 0);
        }

        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, minZ = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE, maxZ = Integer.MIN_VALUE;

        for (BlockPos pos : blocks) {
            minX = Math.min(minX, pos.getX());
            minY = Math.min(minY, pos.getY());
            minZ = Math.min(minZ, pos.getZ());

            maxX = Math.max(maxX, pos.getX());
            maxY = Math.max(maxY, pos.getY());
            maxZ = Math.max(maxZ, pos.getZ());
        }

        // Create box with proper bounds (add 1 to max coordinates since blocks are 1x1x1)
        return new Box(minX, minY, minZ, maxX + 1, maxY + 1, maxZ + 1);
    }

    private Vec3d getTracerTargetVec(Entity entity, float tickDelta) {
        Vec3d feetPos = MathUtil.getInterpolatedEntityPosition(entity, tickDelta);
        switch (this.tracerTarget.getValue().getName()) {
            case "Feet" -> {
                return feetPos;
            }
            case "Torso" -> {
                return feetPos.add(0.0, entity.getHeight() / 2.0f, 0.0);
            }
            case "Head" -> {
                return entity.getEyePos();
            }
        }
        return feetPos;
    }

    /**
     * Determines whether a given entity should be rendered by the ESP module.
     *
     * @param entity the entity to check
     * @return true if the entity should be rendered, false otherwise
     */
    public boolean shouldRender(Entity entity) {
        if (entity == null || entity == mc.player) return false;
        if (!(entity instanceof LivingEntity)) return false;

        double maxDist = distance.getValue().doubleValue();
        if (entity.squaredDistanceTo(mc.player) > MathUtil.squared(maxDist)) return false;

        if (entity.isInvisible() && !invisibles.getValue()) return false;

        if (!isValidEntityType(entity)) return false;

        if (!friends.getValue() && Leapfrog.SOCIAL.isFriend(entity.getName().getString())) return false;

        return true;
    }

    private boolean isValidEntityType(Entity entity) {
        if (entity instanceof PlayerEntity) {
            return players.getValue();
        }

        return switch (entity.getType().getSpawnGroup()) {
            case MONSTER -> monsters.getValue();
            case CREATURE -> animals.getValue();
            case AMBIENT, WATER_CREATURE, WATER_AMBIENT, UNDERGROUND_WATER_CREATURE -> neutrals.getValue();
            default -> neutrals.getValue(); // fallback for other mob types
        };
    }

    public Color getColorFor(Entity entity) {
        if (entity instanceof PlayerEntity) {
            return (friends.getValue() && Leapfrog.SOCIAL.isFriend(entity.getName().getLiteralString())) ? friendColor.getValue() : playerColor.getValue();
        }

        return switch (entity.getType().getSpawnGroup()) {
            case MONSTER -> monsterColor.getValue();
            case CREATURE -> animalColor.getValue();
            case AMBIENT, WATER_CREATURE, WATER_AMBIENT, UNDERGROUND_WATER_CREATURE -> neutralColor.getValue();
            default -> neutralColor.getValue();
        };
    }

}