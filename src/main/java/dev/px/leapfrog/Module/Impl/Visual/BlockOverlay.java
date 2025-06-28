package dev.px.leapfrog.Module.Impl.Visual;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Event.Render.Render3DEvent;
import dev.px.leapfrog.Event.Render.RenderBlockOutlineEvent;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.*;
import dev.px.leapfrog.Util.Render.WorldRenderer.WorldRendererUtil;
import net.minecraft.block.BlockState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;

import java.awt.*;

/**
 * BlockOverlay module that renders a highlight over the block the player is looking at
 * Uses Minecraft's built-in debug rendering capabilities
 */
@Module.ModuleInterface(name = "Block Overlay", type = Type.Visual)
public class BlockOverlay extends Module {

    private final ModeSetting renderMode = new ModeSetting("Mode", this)
            .add(new SubMode("Both"))
            .add(new SubMode("Outline"))
            .add(new SubMode("Fill"))
            .add(new SubMode("BothSide"))
            .add(new SubMode("FilledSide"))
            .add(new SubMode("OutlinedSide"))
            .setDefault("Both");

    private final ColorSetting color = new ColorSetting("Color", this, new Color(253, 253, 253, 255));
    private final NumberSetting lineWidth = new NumberSetting("Line Width", this, 3f, 1f, 5.0f, 2);
    private final NumberSetting outlineExpand = new NumberSetting("Outline Expand", this, 0.003f, 0.001f, 0.006f, 3);
    private final BooleanSetting interpolate = new BooleanSetting("Interpolate", this, true);
    private final NumberSetting interpSpeed = new NumberSetting("InterpSpeed", this, 10f, 5f, 15.0f, 2, () -> !interpolate.getValue());

    private BlockPos currentBlock = null;
    private BlockPos previousBlock = null;
    private Box currentBox = null;
    private Box previousBox = null;
    private float interpProgress = 1.0f;
    private Box interpBox = null;
    private long lastFrameTime = System.nanoTime();
    private Direction currentSide = null;

    /**
     * Handle player tick events for block targeting and interpolation
     */
    @Subscribe
    public void onTick(PlayerTickEvent event) {
        if (mc.player == null || mc.world == null) return;

        long currentTime = System.nanoTime();
        float deltaTime = (currentTime - lastFrameTime) / 1_000_000_000.0f;
        lastFrameTime = currentTime;

        HitResult hit = mc.crosshairTarget;
        if (hit != null && hit.getType() == HitResult.Type.BLOCK) {
            BlockPos hitPos = ((BlockHitResult) hit).getBlockPos();
            currentSide = ((BlockHitResult) hit).getSide();

            if (currentBlock == null || !currentBlock.equals(hitPos)) {
                previousBlock = currentBlock;
                previousBox = currentBox;
                currentBlock = hitPos;
                currentBox = getBlockBoundingBox(hitPos);
                interpProgress = 0.0f;

                if (previousBlock == null) {
                    previousBlock = currentBlock;
                    previousBox = currentBox;
                    interpProgress = 1.0f;
                }
            }
        } else {
            previousBlock = currentBlock;
            previousBox = currentBox;
            currentBlock = null;
            currentBox = null;
            currentSide = null;
            interpProgress = 0.0f;
        }

        if (interpolate.getValue()) {
            if (interpProgress < 1.0f) {
                float baseSpeed = interpSpeed.getValue().floatValue();
                float normalizedSpeed = 0.05f + (baseSpeed / 10.0f) * 0.1f;
                interpProgress += normalizedSpeed;

                if (interpProgress > 1.0f) {
                    interpProgress = 1.0f;
                }

                updateInterpBox();
            } else if (currentBox != null && interpBox == null) {
                interpBox = currentBox;
            }
        } else {
            if (currentBox != null) {
                interpBox = currentBox;
                interpProgress = 1.0f;
            } else {
                interpBox = null;
            }
        }
    }

    /**
     * Gets the actual bounding box for a block at the given position
     * @param pos The block position
     * @return The block's bounding box, offset to world coordinates
     */
    private Box getBlockBoundingBox(BlockPos pos) {
        if (pos == null || mc.world == null) return null;

        BlockState blockState = mc.world.getBlockState(pos);
        if (blockState.isAir()) return null;

        VoxelShape shape = blockState.getOutlineShape(mc.world, pos);
        if (shape.isEmpty()) {
            // Fallback to full block if no outline shape
            return new Box(pos.getX(), pos.getY(), pos.getZ(),
                    pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1);
        }

        Box boundingBox = shape.getBoundingBox();
        // Offset the bounding box to world coordinates
        return boundingBox.offset(pos.getX(), pos.getY(), pos.getZ());
    }

    /**
     * Updates the interpolation box based on current progress
     */
    private void updateInterpBox() {
        if (currentBox != null && previousBox != null) {
            float smoothedProgress = smoothStep(interpProgress);
            interpBox = interpolateBox(previousBox, currentBox, smoothedProgress);
        } else if (currentBox != null) {
            interpBox = currentBox;
        } else {
            interpBox = null;
        }
    }

    /**
     * Interpolates between two boxes based on a delta value
     */
    private Box interpolateBox(Box from, Box to, float delta) {
        double minX = from.minX + (to.minX - from.minX) * delta;
        double minY = from.minY + (to.minY - from.minY) * delta;
        double minZ = from.minZ + (to.minZ - from.minZ) * delta;
        double maxX = from.maxX + (to.maxX - from.maxX) * delta;
        double maxY = from.maxY + (to.maxY - from.maxY) * delta;
        double maxZ = from.maxZ + (to.maxZ - from.maxZ) * delta;
        return new Box(minX, minY, minZ, maxX, maxY, maxZ);
    }

    /**
     * Applies smoothstep function to create more natural easing
     */
    private float smoothStep(float x) {
        x = Math.max(0.0f, Math.min(1.0f, x));
        return x * x * (3 - 2 * x);
    }

    @Subscribe
    public void onRender(Render3DEvent event) {
        if (mc.player == null || mc.interactionManager == null || mc.world == null) return;
        if (currentBlock == null && interpBox == null) return;

        MatrixStack matrixStack = event.getMatrixStack();
        Color blockColor = color.getValue();
        float expandAmount = outlineExpand.getValue().floatValue();

        Box boxToRender = interpBox != null ? interpBox : currentBox;
        if (boxToRender == null) return;

        String mode = renderMode.getValue().getName();
        switch (mode) {
            case "Both":
                // Draw filled box first, then outline
                WorldRendererUtil.drawFilledBox(matrixStack, boxToRender, new Color(
                        blockColor.getRed(), blockColor.getGreen(), blockColor.getBlue(),
                        blockColor.getAlpha() / 2
                ));
                WorldRendererUtil.drawBoxOutline(matrixStack, boxToRender.expand(expandAmount), new Color(
                        blockColor.getRed(), blockColor.getGreen(), (int)(blockColor.getBlue() * 0.8),
                        blockColor.getAlpha()
                ), lineWidth.getValue().floatValue(), false);
                break;

            case "Fill":
                // Just draw the filled box
                WorldRendererUtil.drawFilledBox(matrixStack, boxToRender, blockColor);
                break;

            case "Outline":
                // Just draw the outline with more expansion
                WorldRendererUtil.drawBoxOutline(matrixStack, boxToRender.expand(expandAmount), new Color(
                        blockColor.getRed(), blockColor.getGreen(), blockColor.getBlue(),
                        blockColor.getAlpha()
                ), lineWidth.getValue().floatValue(), false);
                break;

            case "BothSide":
                if (currentSide != null && currentBlock != null) {
                    Box sideBox = createSideBox(currentBlock, currentSide);
                    if (sideBox != null) {
                        // Draw filled side
                        WorldRendererUtil.drawFilledSide(matrixStack, sideBox, new Color(
                                blockColor.getRed(), blockColor.getGreen(), blockColor.getBlue(),
                                (int)(blockColor.getAlpha() * 0.7)
                        ), currentSide);
                        // Draw side outline
                        WorldRendererUtil.drawSideOutline(matrixStack, sideBox.expand(expandAmount), new Color(
                                blockColor.getRed(), blockColor.getGreen(), blockColor.getBlue(),
                                blockColor.getAlpha()
                        ), lineWidth.getValue().floatValue(), currentSide);
                    }
                }
                break;

            case "FilledSide":
                if (currentSide != null && currentBlock != null) {
                    Box sideBox = createSideBox(currentBlock, currentSide);
                    if (sideBox != null) {
                        // Draw filled side only
                        WorldRendererUtil.drawFilledSide(matrixStack, sideBox, blockColor, currentSide);
                    }
                }
                break;

            case "OutlinedSide":
                if (currentSide != null && currentBlock != null) {
                    Box sideBox = createSideBox(currentBlock, currentSide);
                    if (sideBox != null) {
                        // Draw side outline only
                        WorldRendererUtil.drawSideOutline(matrixStack, sideBox.expand(expandAmount), new Color(
                                blockColor.getRed(), blockColor.getGreen(), blockColor.getBlue(),
                                blockColor.getAlpha()
                        ), lineWidth.getValue().floatValue(), currentSide);
                    }
                }
                break;
        }
    }

    /**
     * Creates a box representing just one face of a block using the actual block bounds
     * @param pos The block position
     * @param side The side to create the box for
     * @return A box representing the specified face
     */
    private Box createSideBox(BlockPos pos, Direction side) {
        Box blockBox = getBlockBoundingBox(pos);
        if (blockBox == null) return null;

        double offset = 0.005;
        double minX = blockBox.minX;
        double minY = blockBox.minY;
        double minZ = blockBox.minZ;
        double maxX = blockBox.maxX;
        double maxY = blockBox.maxY;
        double maxZ = blockBox.maxZ;

        return switch (side) {
            case DOWN -> new Box(minX, minY, minZ, maxX, minY + offset, maxZ);
            case UP -> new Box(minX, maxY - offset, minZ, maxX, maxY, maxZ);
            case NORTH -> new Box(minX, minY, minZ, maxX, maxY, minZ + offset);
            case SOUTH -> new Box(minX, minY, maxZ - offset, maxX, maxY, maxZ);
            case WEST -> new Box(minX, minY, minZ, minX + offset, maxY, maxZ);
            case EAST -> new Box(maxX - offset, minY, minZ, maxX, maxY, maxZ);
        };
    }

    /**
     * Called when the module is disabled
     */
    @Override
    public void onDisable() {
        currentBlock = null;
        previousBlock = null;
        currentBox = null;
        previousBox = null;
        interpBox = null;
        currentSide = null;
    }

    @Subscribe
    public void onBlockOutline(RenderBlockOutlineEvent event) {
        event.cancel();
    }
}