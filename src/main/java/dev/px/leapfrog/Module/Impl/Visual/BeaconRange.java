package dev.px.leapfrog.Module.Impl.Visual;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Render.Render3DEvent;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ColorSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Util.Release.Beta;
import dev.px.leapfrog.Util.Render.WorldRenderer.WorldRendererUtil;
import dev.px.leapfrog.mixin.Accessor.Entity.IMixinBeaconBlockEntity;
import net.minecraft.block.entity.BeaconBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.chunk.WorldChunk;

import java.awt.*;

/**
 * Module that renders a visible outline showing the effect range of beacons
 * in the world. This is useful for determining where beacon effects will
 * apply to players.
 * <p>
 * Beacons have different ranges based on their pyramid level (1-4).
 * This module visualizes those ranges as boxes centered on the beacon block.
 */
@Beta
@Module.ModuleInterface(name = "Beacon Range", type = Type.Visual, description = "Makes a box outline around where beacon effects are")
public class BeaconRange extends Module {

    private final ColorSetting boxColor = new ColorSetting("Color", this, new Color(0, 120, 255, 100));
    private final NumberSetting lineWidth = new NumberSetting("Line Width", this, 1.5f, 0.1f, 5.0f, 1);
    private final BooleanSetting filled = new BooleanSetting("Filled", this, false);
    private final BooleanSetting showVertical = new BooleanSetting("Show Vertical", this, false);
    private final NumberSetting verticalLimit = new NumberSetting("Vertical Limit", this, 10, 0, 50, 0, () -> !showVertical.getValue());


    public BeaconRange() {

    }

    /**
     * Renders boxes around beacon blocks showing their effect range.
     * <p>
     * This method iterates through all loaded chunks within the player's render distance
     * by calculating chunk coordinates and using the getChunk method. For each chunk, it
     * processes all block entities to find beacons, then renders a box representing the
     * effect range based on the beacon's level.
     *
     * @param event The 3D render event containing the matrix stack and camera
     */
    @Subscribe
    public void onRender(Render3DEvent event) {
        if(isNullCheck()) return;

        MatrixStack matrixStack = event.getMatrixStack();

        int renderDistance = mc.options.getViewDistance().getValue();
        int playerChunkX = mc.player.getBlockPos().getX() >> 4;
        int playerChunkZ = mc.player.getBlockPos().getZ() >> 4;

        for (int chunkX = playerChunkX - renderDistance; chunkX <= playerChunkX + renderDistance; chunkX++) {
            for (int chunkZ = playerChunkZ - renderDistance; chunkZ <= playerChunkZ + renderDistance; chunkZ++) {
                WorldChunk chunk = mc.world.getChunk(chunkX, chunkZ);
                if (chunk == null) continue;

                for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
                    if (!(blockEntity instanceof BeaconBlockEntity beaconEntity)) continue;

                    BlockPos beaconPos = beaconEntity.getPos();

                    int level = ((IMixinBeaconBlockEntity) beaconEntity).getBeaconLevel();
                    if (level <= 0) continue;

                    int range = getBeaconRange(level);

                    int verticalRange = showVertical.getValue() ?
                            Math.min(range, verticalLimit.getValue().intValue()) : 0;

                    Box rangeBox = new Box(
                            beaconPos.getX() - range,
                            beaconPos.getY() - (showVertical.getValue() ? verticalRange : 0),
                            beaconPos.getZ() - range,
                            beaconPos.getX() + range + 1,
                            beaconPos.getY() + (showVertical.getValue() ? verticalRange : 0) + 1,
                            beaconPos.getZ() + range + 1
                    );

                    WorldRendererUtil.drawBoxOutline(
                            matrixStack,
                            rangeBox,
                            boxColor.getValue(),
                            lineWidth.getValue().floatValue()
                    );

                    if (filled.getValue()) {
                        Color fillColor = new Color(
                                boxColor.getValue().getRed(),
                                boxColor.getValue().getGreen(),
                                boxColor.getValue().getBlue(),
                                boxColor.getValue().getAlpha() / 2
                        );

                        WorldRendererUtil.drawFilledBox(
                                matrixStack,
                                rangeBox,
                                fillColor
                        );
                    }
                }
            }
        }
    }

    /**
     * Get the range of a beacon based on its level
     * @param level The beacon pyramid level (1-4)
     * @return The range in blocks
     */
    private int getBeaconRange(int level) {
        switch (level) {
            case 1: return 20;
            case 2: return 30;
            case 3: return 40;
            case 4: return 50;
            default: return 0;
        }
    }
}
