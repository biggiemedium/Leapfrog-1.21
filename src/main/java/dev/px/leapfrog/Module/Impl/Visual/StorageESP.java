package dev.px.leapfrog.Module.Impl.Visual;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Render.Render2DEvent;
import dev.px.leapfrog.Event.Render.Render3DEvent;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.*;
import dev.px.leapfrog.Util.Math.MathUtil;
import dev.px.leapfrog.Util.Render.WorldRenderer.WorldRendererUtil;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.*;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.WorldChunk;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

@Module.ModuleInterface(name = "Storage ESP", type = Type.Visual, description = "Displays storage containers")
public class StorageESP extends Module {

    // Tracer settings
    private final BooleanSetting tracers = new BooleanSetting("Tracers", this, false);
    private final NumberSetting tracerWidth = new NumberSetting("Tracer Width", this, 1.5f, 0.5f, 4.0f, 1,
            () -> !tracers.getValue());
    private final ColorSetting tracerColor = new ColorSetting("Tracer Color", this, new Color(255, 255, 255),
            () -> !tracers.getValue());
    private final ModeSetting tracerTarget = new ModeSetting("Tracer Target", this, () -> !tracers.getValue())
            .add(new SubMode("Bottom"))
            .add(new SubMode("Center"))
            .add(new SubMode("Top"))
            .setDefault("Bottom");

    // Storage type toggles
    private final BooleanSetting chests     = new BooleanSetting("Chests",  this, true);
    private final BooleanSetting enderChest = new BooleanSetting("Ender Chest", this, false);
    private final BooleanSetting barrels    = new BooleanSetting("Barrels", this, true);
    private final BooleanSetting shulkers   = new BooleanSetting("Shulkers", this, true);

    // Individual storage colors
    private final ColorSetting chestColor        = new ColorSetting("Chest Color", this, new Color(255, 200, 0, 120), () -> !chests.getValue());
    private final ColorSetting enderChestColor   = new ColorSetting("Ender Chest Color", this, new Color(181, 38, 232, 120), () -> !enderChest.getValue());
    private final ColorSetting barrelColor       = new ColorSetting("Barrel Color", this, new Color(160, 100, 40, 120), () -> !barrels.getValue());
    private final ColorSetting shulkerColor      = new ColorSetting("Shulker Color", this, new Color(83, 177, 252, 120), () -> !shulkers.getValue());

    private NumberSetting distance = new NumberSetting("Distance", this, 75, 0, 350, 0);

    private ModeSetting renderMode = new ModeSetting("Mode", this)
            .add(new SubMode("Fill"), new SubMode("Outline"), new SubMode("Glow"))
            .setDefault("Glow");

    private NumberSetting outlineAmount = new NumberSetting("Outline Amount", this, 2f, 0.8, 2.5f, 1,
            () -> !renderMode.getValue().getName().equalsIgnoreCase("Outline"));
    private NumberSetting glowHeight = new NumberSetting("Glow Height", this, 1.0f, 0.1, 1.0f, 1,
            () -> !renderMode.getValue().getName().equalsIgnoreCase("Glow"));

    public StorageESP() {

    }

    @Subscribe
    public void onRender3d(Render3DEvent event) {
        if(isNullCheck()) return;

        for (BlockEntity blockEntity : getBlockEntities()) {
            if(blockEntity == null) {
                continue;
            }
            if(!withinRange(blockEntity)) {
                continue;
            }
            if(!checkStorage(blockEntity)) {
                continue;
            }

            // Draw tracers
            if (tracers.getValue()) {
                WorldRendererUtil.drawLine(
                        event.getMatrixStack(),
                        MathUtil.getInterpolatedEntityPosition(mc.player, event.getTickDelta()),
                        getTracerTargetVec(blockEntity, event.getTickDelta()),
                        this.tracerColor.getValue(),
                        this.tracerWidth.getValue().floatValue());
            }

            Box chestbox = new Box(
                    blockEntity.getPos().getX() + 0.06,
                    blockEntity.getPos().getY(),
                    blockEntity.getPos().getZ() + 0.06,
                    (blockEntity.getPos().getX() + 0.94),
                    (blockEntity.getPos().getY() - 0.125 + 1),
                    (blockEntity.getPos().getZ() + 0.94)
            );

            switch (renderMode.getValue().getName()) {
                case "Fill" -> {
                    if (blockEntity instanceof ChestBlockEntity) {
                        WorldRendererUtil.drawFilledBox(event.getMatrixStack(), chestbox, chestColor.getValue());
                    } else if (blockEntity instanceof EnderChestBlockEntity) {
                        WorldRendererUtil.drawFilledBox(event.getMatrixStack(), chestbox, enderChestColor.getValue());
                    } else if (blockEntity instanceof BarrelBlockEntity barrel) {
                        WorldRendererUtil.drawFilledBox(event.getMatrixStack(), new Box(barrel.getPos()), barrelColor.getValue());
                    } else if (blockEntity instanceof ShulkerBoxBlockEntity shulker) {
                        WorldRendererUtil.drawFilledBox(event.getMatrixStack(), new Box(shulker.getPos()), shulkerColor.getValue());
                    }

                }
                case "Outline" -> {
                    if (blockEntity instanceof ChestBlockEntity) {
                        WorldRendererUtil.drawBoxOutline(event.getMatrixStack(), chestbox, chestColor.getValue(), outlineAmount.getValue().floatValue(), true);
                    } else if(blockEntity instanceof EnderChestBlockEntity) {
                        WorldRendererUtil.drawBoxOutline(event.getMatrixStack(), chestbox, enderChestColor.getValue(), outlineAmount.getValue().floatValue(), true);
                    } else if (blockEntity instanceof BarrelBlockEntity barrel) {
                        WorldRendererUtil.drawBoxOutline(event.getMatrixStack(), new Box(barrel.getPos()), barrelColor.getValue(), outlineAmount.getValue().floatValue(), true);
                    } else if (blockEntity instanceof ShulkerBoxBlockEntity shulker) {
                        WorldRendererUtil.drawBoxOutline(event.getMatrixStack(), new Box(shulker.getPos()), shulkerColor.getValue(), outlineAmount.getValue().floatValue(), true);
                    }
                }
                case "Glow" -> {
                    if (blockEntity instanceof ChestBlockEntity) {
                        WorldRendererUtil.drawBlockGlow(event.getMatrixStack(), chestbox, glowHeight.getValue().floatValue(), chestColor.getValue());
                    } else if (blockEntity instanceof EnderChestBlockEntity) {
                        WorldRendererUtil.drawBlockGlow(event.getMatrixStack(), chestbox, glowHeight.getValue().floatValue(), enderChestColor.getValue());
                    } else if (blockEntity instanceof BarrelBlockEntity barrel) {
                        WorldRendererUtil.drawBlockGlow(event.getMatrixStack(), new Box(barrel.getPos()), glowHeight.getValue().floatValue(), barrelColor.getValue());
                    } else if (blockEntity instanceof ShulkerBoxBlockEntity shulker) {
                        WorldRendererUtil.drawBlockGlow(event.getMatrixStack(), new Box(shulker.getPos()), glowHeight.getValue().floatValue(), shulkerColor.getValue());
                    }
                }
            }

        }
    }

    private Vec3d getTracerTargetVec(BlockEntity blockEntity, float tickDelta) {
        Vec3d blockCenter = Vec3d.ofCenter(blockEntity.getPos());
        switch (this.tracerTarget.getValue().getName()) {
            case "Bottom" -> {
                return new Vec3d(blockCenter.x, blockEntity.getPos().getY(), blockCenter.z);
            }
            case "Center" -> {
                return blockCenter;
            }
            case "Top" -> {
                return new Vec3d(blockCenter.x, blockEntity.getPos().getY() + 1.0, blockCenter.z);
            }
        }
        return blockCenter;
    }

    private boolean checkStorage(BlockEntity blockEntity) {
        if (blockEntity instanceof ChestBlockEntity && chests.getValue()) {
            return true;
        }
        if (blockEntity instanceof BarrelBlockEntity && barrels.getValue()) {
            return true;
        }
        if(blockEntity instanceof EnderChestBlockEntity && enderChest.getValue()) {
            return true;
        }
        if (blockEntity instanceof ShulkerBoxBlockEntity && shulkers.getValue()) {
            return true;
        }
        return false;
    }

    public static java.util.List<BlockEntity> getBlockEntities() { // this new implementation is so gay
        List<BlockEntity> list = new ArrayList<>();
        for (WorldChunk chunk : getLoadedChunks())
            list.addAll(chunk.getBlockEntities().values());

        return list;
    }

    private boolean withinRange(BlockEntity be) {
        double max = distance.getValue().doubleValue();
        double maxSq = max * max;                         // distance² threshold
        Vec3d target = Vec3d.ofCenter(be.getPos());

        return mc.player.squaredDistanceTo(target) <= maxSq;
    }

    public static List<WorldChunk> getLoadedChunks() {
        List<WorldChunk> chunks = new ArrayList<>();
        int viewDist = mc.options.getViewDistance().getValue();
        for (int x = -viewDist; x <= viewDist; x++) {
            for (int z = -viewDist; z <= viewDist; z++) {
                WorldChunk chunk = mc.world.getChunkManager().getWorldChunk((int) mc.player.getX() / 16 + x, (int) mc.player.getZ() / 16 + z);

                if (chunk != null) chunks.add(chunk);
            }
        }
        return chunks;
    }
}