package dev.px.leapfrog.Module.Impl.Visual;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Event.Render.Render3DEvent;
import dev.px.leapfrog.Event.Render.RenderBlockOutlineEvent;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.*;
import dev.px.leapfrog.Util.Render.WorldRenderer.WorldRendererUtil;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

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
    private float interpProgress = 1.0f;
    private Box interpBox = null;
    private long lastFrameTime = System.nanoTime();
    private Direction currentSide = null;

    /**
     * Handle player tick events for block targeting and interpolation
     */
    @Subscribe
    public void onTick(PlayerTickEvent event) {
        if (mc.player == null) return;

        long currentTime = System.nanoTime();
        float deltaTime = (currentTime - lastFrameTime) / 1_000_000_000.0f;
        lastFrameTime = currentTime;

        HitResult hit = mc.crosshairTarget;
        if (hit != null && hit.getType() == HitResult.Type.BLOCK) {
            BlockPos hitPos = ((BlockHitResult) hit).getBlockPos();
            currentSide = ((BlockHitResult) hit).getSide();

            if (currentBlock == null || !currentBlock.equals(hitPos)) {
                previousBlock = currentBlock;
                currentBlock = hitPos;
                interpProgress = 0.0f;

                if (previousBlock == null) {
                    previousBlock = currentBlock;
                    interpProgress = 1.0f;
                }
            }
        } else {
            previousBlock = currentBlock;
            currentBlock = null;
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
            } else if (currentBlock != null && interpBox == null) {
                interpBox = createBoxForBlock(currentBlock);
            }
        } else {
            if (currentBlock != null) {
                interpBox = createBoxForBlock(currentBlock);
                interpProgress = 1.0f;
            } else {
                interpBox = null;
            }
        }
    }

    /**
     * Updates the interpolation box based on current progress
     */
    private void updateInterpBox() {
        if (currentBlock != null && previousBlock != null) {
            Box fromBox = createBoxForBlock(previousBlock);
            Box toBox = createBoxForBlock(currentBlock);

            float smoothedProgress = smoothStep(interpProgress);
            interpBox = interpolateBox(fromBox, toBox, smoothedProgress);
        } else if (currentBlock != null) {
            interpBox = createBoxForBlock(currentBlock);
        } else {
            interpBox = null;
        }
    }

    /**
     * Creates a box for a block position with proper dimensions
     */
    private Box createBoxForBlock(BlockPos pos) {
        if (pos == null) return null;
        return new Box(
                pos.getX(), pos.getY(), pos.getZ(),
                pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1
        );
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
        if (mc.player == null || mc.interactionManager == null) return;
        if (currentBlock == null && interpBox == null) return;

        MatrixStack matrixStack = event.getMatrixStack();
        Color blockColor = color.getValue();
        float expandAmount = outlineExpand.getValue().floatValue();

        Vec3d camera = mc.gameRenderer.getCamera().getPos();
        Box boxToRender = interpBox != null ? interpBox : createBoxForBlock(currentBlock);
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
                ), lineWidth.getValue().floatValue());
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
                ), lineWidth.getValue().floatValue());
                break;

            case "BothSide":
                if (currentSide != null && currentBlock != null) {
                    Box sideBox = createSideBox(currentBlock, currentSide);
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
                break;

            case "FilledSide":
                if (currentSide != null && currentBlock != null) {
                    Box sideBox = createSideBox(currentBlock, currentSide);
                    // Draw filled side only
                    WorldRendererUtil.drawFilledSide(matrixStack, sideBox, blockColor, currentSide);
                }
                break;

            case "OutlinedSide":
                if (currentSide != null && currentBlock != null) {
                    Box sideBox = createSideBox(currentBlock, currentSide);
                    // Draw side outline only
                    WorldRendererUtil.drawSideOutline(matrixStack, sideBox.expand(expandAmount), new Color(
                            blockColor.getRed(), blockColor.getGreen(), blockColor.getBlue(),
                            blockColor.getAlpha()
                    ), lineWidth.getValue().floatValue(), currentSide);
                }
                break;
        }
    }

    /**
     * Creates a box representing just one face of a block
     * @param pos The block position
     * @param side The side to create the box for
     * @return A box representing the specified face
     */
    private Box createSideBox(BlockPos pos, Direction side) {
        double offset = 0.005;
        double x = pos.getX();
        double y = pos.getY();
        double z = pos.getZ();

        return switch (side) {
            case DOWN -> new Box(x, y, z, x + 1, y + offset, z + 1);
            case UP -> new Box(x, y + 1 - offset, z, x + 1, y + 1, z + 1);
            case NORTH -> new Box(x, y, z, x + 1, y + 1, z + offset);
            case SOUTH -> new Box(x, y, z + 1 - offset, x + 1, y + 1, z + 1);
            case WEST -> new Box(x, y, z, x + offset, y + 1, z + 1);
            case EAST -> new Box(x + 1 - offset, y, z, x + 1, y + 1, z + 1);
        };
    }

    /**
     * Called when the module is disabled
     */
    @Override
    public void onDisable() {
        currentBlock = null;
        previousBlock = null;
        interpBox = null;
        currentSide = null;
    }

    @Subscribe
    public void onBlockOutline(RenderBlockOutlineEvent event) {
        event.cancel();
    }
}