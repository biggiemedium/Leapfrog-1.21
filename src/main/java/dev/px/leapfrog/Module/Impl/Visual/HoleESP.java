package dev.px.leapfrog.Module.Impl.Visual;

import com.google.common.eventbus.Subscribe;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.px.leapfrog.Event.Render.Render3DEvent;
import dev.px.leapfrog.Event.World.WorldBlockBreakEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.SubType;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.*;
import dev.px.leapfrog.Util.Hole.Hole;
import dev.px.leapfrog.Util.Hole.HoleMaterial;
import dev.px.leapfrog.Util.Hole.HoleType;
import dev.px.leapfrog.Util.Math.timer.Timer;
import dev.px.leapfrog.Util.Render.Font.FontRenderer;
import dev.px.leapfrog.Util.Render.Font.FontUtil;
import dev.px.leapfrog.Util.Render.WorldRenderer.WorldRendererUtil;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.*;

import java.awt.*;
import java.util.List;
import java.util.Set;
import java.util.HashSet;

@Module.ModuleInterface(name = "HoleESP", type = Type.Visual, subType = SubType.ESP, description = "Displays holes that can reduce explosion damage")
public class HoleESP extends Module {


    private final BooleanSetting showESP = new BooleanSetting("ShowESP", this, true);
    private final BooleanSetting renderBedrock = new BooleanSetting("RenderBedrock", this, true,
            () -> !showESP.getValue());
    private final BooleanSetting renderObsidian = new BooleanSetting("RenderObsidian", this, true,
            () -> !showESP.getValue());
    private final BooleanSetting renderMixed = new BooleanSetting("RenderMixed", this, true,
            () -> !showESP.getValue());

    private final ColorSetting bedrockColor = new ColorSetting("BedrockColor", this, new Color(61, 229, 42, 255),
            () -> !showESP.getValue() || !renderBedrock.getValue());
    private final ColorSetting obsidianColor = new ColorSetting("ObsidianColor", this, new Color(165, 72, 215, 255),
            () -> !showESP.getValue() || !renderObsidian.getValue());
    private final ColorSetting mixedColor = new ColorSetting("MixedColor", this, new Color(34, 133, 241, 255),
            () -> !showESP.getValue() || !renderMixed.getValue());

    private final ModeSetting renderMode = new ModeSetting("RenderMode", this, () -> !showESP.getValue())
            .add(new SubMode("Glow"))
            .add(new SubMode("Outline"))
            .add(new SubMode("Both"))
            .add(new SubMode("Fill"))
            .setDefault("Glow");

    private final NumberSetting lineWidth = new NumberSetting("LineWidth", this, 1.5f, 0.5f, 5.0f, 1,
            () -> !showESP.getValue() || renderMode.getValue().getName().equalsIgnoreCase("Glow"));
    private final NumberSetting height = new NumberSetting("Height", this, 1.0f, 0.3f, 2.0f, 1, () -> !showESP.getValue());
    private final NumberSetting glowHeight = new NumberSetting("GlowHeight", this, 0.5f, 0.1f, 1.0f, 1,
            () -> !showESP.getValue() || !renderMode.getValue().getName().equalsIgnoreCase("Glow"));
    private final NumberSetting range = new NumberSetting("RenderRange", this, 10f, 5f, 30f, 0);
    private final BooleanSetting showDouble = new BooleanSetting("ShowDoubleHoles", this, true);
    private final BooleanSetting fadeWithDistance = new BooleanSetting("FadeWithDistance", this, true);
    private final BooleanSetting hideInHole = new BooleanSetting("HideWhenInside", this, true);
    private final BooleanSetting alwaysRenderVisible = new BooleanSetting("AlwaysRender", this, true);
    private final NumberSetting minOpacity = new NumberSetting("MinOpacity", this, 0.2f, 0.1f, 1.0f, 1);
    private final NumberSetting maxHoles = new NumberSetting("MaxHoles", this, 16, 4, 64, 0);

    private final BooleanSetting showText = new BooleanSetting("ShowText", this, false);
    private final ColorSetting textColor = new ColorSetting("TextColor", this, new Color(255, 255, 255, 255), () -> !showText.getValue());
    private final NumberSetting textYOffset = new NumberSetting("TextYOffset", this, 0.6f, 0.0f, 1.5f, 2, () -> !showText.getValue());

    private final Set<BlockPos> renderedPositions = new HashSet<>();
    private final Timer updateTimer = new Timer();

    /**
     * Handle block breaking events to immediately update hole visuals
     */
    @Subscribe
    public void onBlockBreak(WorldBlockBreakEvent event) {
        if (isNullCheck()) return;

        if (!updateTimer.passed(50)) return;
        updateTimer.reset();

        Leapfrog.THREAD.task()
                .onGameThread()
                .execute(() -> {
                    if (Leapfrog.HOLE != null && Leapfrog.HOLE.isRunning()) {
                        Leapfrog.HOLE.rebuildHoles();
                    }
                });
    }

    /**
     * Called when module is enabled
     */
    @Override
    public void onEnable() {
        super.onEnable();
        forceHoleUpdate();
    }

    /**
     * Force holes to update
     */
    private void forceHoleUpdate() {
        Leapfrog.THREAD.task()
                .onGameThread()
                .execute(() -> {
                    if (Leapfrog.HOLE != null && Leapfrog.HOLE.isRunning()) {
                        Leapfrog.HOLE.rebuildHoles();
                    }
                });
    }

    @Subscribe
    public void onRender3D(Render3DEvent event) {
        if (mc.player == null || mc.world == null || !Leapfrog.HOLE.isRunning()) return;

        MatrixStack matrixStack = event.getMatrixStack();
        BlockPos playerPos = mc.player.getBlockPos();
        float renderRangeSq = range.getValue().floatValue() * range.getValue().floatValue();

        List<Hole> holes = Leapfrog.HOLE.getHolesSortedByDistance();
        if (holes.isEmpty()) return;

        String mode = renderMode.getValue().getName();
        float width = lineWidth.getValue().floatValue();
        float boxHeight = height.getValue().floatValue();
        float gHeight = glowHeight.getValue().floatValue();
        float minAlpha = minOpacity.getValue().floatValue();
        int renderedCount = 0;
        int maxToRender = maxHoles.getValue().intValue();

        setupRenderState();
        renderedPositions.clear();

        for (Hole hole : holes) {
            if (renderedCount >= maxToRender) break;

            HoleType holeType = hole.getType();
            if (holeType == HoleType.DOUBLE && !showDouble.getValue()) continue;

            BlockPos holePos = hole.getPosition();

            if (renderedPositions.contains(holePos)) continue;
            renderedPositions.add(holePos);

            if (hideInHole.getValue() && isPlayerInHole(hole, playerPos)) continue;

            double distanceSq = holePos.getSquaredDistance(mc.player.getPos());
            if (distanceSq > renderRangeSq) continue;

            HoleMaterial material = hole.getMaterial();
            if (!shouldRenderMaterial(material)) continue;

            Color color = getColorForMaterial(material);
            if (fadeWithDistance.getValue()) {
                float alpha = getDistanceAlpha(distanceSq, renderRangeSq, minAlpha);
                color = applyAlpha(color, alpha);
            }

            Box box = calculateHoleBox(hole, boxHeight);

            if (showESP.getValue()) {
                renderHole(matrixStack, box, color, mode, width, gHeight);
            }

            if (showText.getValue()) {
                renderHoleText(matrixStack, hole, textColor.getValue());
            }

            renderedCount++;
        }

        restoreRenderState();
    }

    /**
     * Checks if player is in any part of the hole
     */
    private boolean isPlayerInHole(Hole hole, BlockPos playerPos) {
        BlockPos holePos = hole.getPosition();

        if (playerPos.equals(holePos)) return true;

        if (hole.getType() == HoleType.DOUBLE) {
            BlockPos secondPos = findSecondHolePos(holePos);
            if (secondPos != null && playerPos.equals(secondPos)) {
                return true;
            }
        }

        return false;
    }

    private boolean shouldRenderMaterial(HoleMaterial material) {
        return switch (material) {
            case BEDROCK -> renderBedrock.getValue();
            case OBSIDIAN -> renderObsidian.getValue();
            case MIXED -> renderMixed.getValue();
            default -> false;
        };
    }

    private void renderHoleText(MatrixStack stack, Hole hole, Color color) {
        BlockPos pos = hole.getPosition();
        String text = hole.getType() == HoleType.SINGLE ? "Single" : "Double";

        Vec3d holeCenter;
        if (hole.getType() == HoleType.SINGLE) {
            holeCenter = new Vec3d(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
        } else {
            Box box = hole.getBoundingBox();
            if (box != null) {
                holeCenter = new Vec3d(
                        (box.minX + box.maxX) / 2,
                        box.minY,
                        (box.minZ + box.maxZ) / 2
                );
            } else {
                BlockPos second = findSecondHolePos(pos);
                if (second != null) {
                    holeCenter = new Vec3d(
                            (pos.getX() + second.getX()) / 2.0 + 0.5,
                            pos.getY(),
                            (pos.getZ() + second.getZ()) / 2.0 + 0.5
                    );
                } else {
                    holeCenter = new Vec3d(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
                }
            }
        }

        float yOffset = textYOffset.getValue().floatValue();

        FontRenderer fontRenderer = FontUtil.regular_bold14;
        if (fontRenderer != null) {
            WorldRendererUtil.drawTextIn3D(
                    text,
                    holeCenter,
                    0,
                    yOffset,
                    0,
                    color,
                    fontRenderer
            );
        }
    }

    private Color getColorForMaterial(HoleMaterial material) {
        return switch (material) {
            case BEDROCK -> bedrockColor.getValue();
            case OBSIDIAN -> obsidianColor.getValue();
            case MIXED -> mixedColor.getValue();
            default -> Color.WHITE;
        };
    }

    private void setupRenderState() {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        RenderSystem.disableCull();

        if (alwaysRenderVisible.getValue()) {
            RenderSystem.disableDepthTest();
        }
    }

    private void restoreRenderState() {
        if (alwaysRenderVisible.getValue()) {
            RenderSystem.enableDepthTest();
        }

        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    /**
     * Calculates the bounding box for a hole
     */
    private Box calculateHoleBox(Hole hole, float height) {
        BlockPos pos = hole.getPosition();

        if (hole.getType() == HoleType.SINGLE) {
            return new Box(
                    pos.getX(),
                    pos.getY(),
                    pos.getZ(),
                    pos.getX() + 1.0,
                    pos.getY() + height,
                    pos.getZ() + 1.0
            );
        } else {
            BlockPos second = findSecondHolePos(pos);
            if (second != null) {
                renderedPositions.add(second);

                return new Box(
                        Math.min(pos.getX(), second.getX()),
                        pos.getY(),
                        Math.min(pos.getZ(), second.getZ()),
                        Math.max(pos.getX(), second.getX()) + 1.0,
                        pos.getY() + height,
                        Math.max(pos.getZ(), second.getZ()) + 1.0
                );
            } else {
                for (Direction dir : Direction.Type.HORIZONTAL) {
                    BlockPos adjacent = pos.offset(dir);
                    if (mc.world.getBlockState(adjacent).isAir() &&
                            mc.world.getBlockState(adjacent.up()).isAir()) {

                        renderedPositions.add(adjacent);

                        return new Box(
                                Math.min(pos.getX(), adjacent.getX()),
                                pos.getY(),
                                Math.min(pos.getZ(), adjacent.getZ()),
                                Math.max(pos.getX(), adjacent.getX()) + 1.0,
                                pos.getY() + height,
                                Math.max(pos.getZ(), adjacent.getZ()) + 1.0
                        );
                    }
                }
            }

            return new Box(
                    pos.getX(),
                    pos.getY(),
                    pos.getZ(),
                    pos.getX() + 1.0,
                    pos.getY() + height,
                    pos.getZ() + 1.0
            );
        }
    }

    /**
     * Finds the second position of a double hole
     */
    private BlockPos findSecondHolePos(BlockPos pos) {
        if (mc.world == null) return null;

        Hole firstHole = Leapfrog.HOLE.get(pos);
        if (firstHole == null || firstHole.getType() != HoleType.DOUBLE) {
            return null;
        }

        for (Direction dir : Direction.Type.HORIZONTAL) {
            BlockPos adjacent = pos.offset(dir);

            if (Leapfrog.HOLE.containsKey(adjacent)) {
                Hole adjacentHole = Leapfrog.HOLE.get(adjacent);
                if (adjacentHole == firstHole) {
                    return adjacent;
                }
            }
        }
        return null;
    }

    private float getDistanceAlpha(double distanceSq, float maxDistanceSq, float minAlpha) {
        float distFactor = MathHelper.clamp((float)(Math.sqrt(distanceSq) / Math.sqrt(maxDistanceSq)), 0f, 1f);
        return MathHelper.lerp(distFactor, 1.0f, minAlpha);
    }

    private Color applyAlpha(Color color, float alphaFactor) {
        return new Color(
                color.getRed(),
                color.getGreen(),
                color.getBlue(),
                Math.max(20, (int)(color.getAlpha() * alphaFactor))
        );
    }

    private void renderHole(MatrixStack stack, Box box, Color color, String mode, float lineWidth, float glowHeight) {
        if (mode.equals("Glow")) {
            Color topColor = new Color(color.getRed(), color.getGreen(), color.getBlue(), 0);
            WorldRendererUtil.drawGlowingBox(stack, box, glowHeight, color, topColor);
            return;
        }

        if (mode.equals("Both") || mode.equals("Fill")) {
            Color fillColor = new Color(
                    color.getRed(),
                    color.getGreen(),
                    color.getBlue(),
                    color.getAlpha() / 2
            );
            WorldRendererUtil.drawFilledBox(stack, box, fillColor);
        }

        if (mode.equals("Both") || mode.equals("Outline")) {
            Box expandedBox = box.expand(0.002);
            Color outlineColor = new Color(
                    Math.min(color.getRed() + 30, 255),
                    Math.min(color.getGreen() + 30, 255),
                    Math.min(color.getBlue() + 30, 255),
                    Math.min(color.getAlpha() + 50, 255)
            );
            WorldRendererUtil.drawBoxOutline(stack, expandedBox, outlineColor, lineWidth, false);
        }
    }
}