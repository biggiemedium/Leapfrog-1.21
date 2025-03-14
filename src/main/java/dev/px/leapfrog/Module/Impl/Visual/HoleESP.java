package dev.px.leapfrog.Module.Impl.Visual;

import com.google.common.eventbus.Subscribe;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.px.leapfrog.Event.Render.Render3DEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.*;
import dev.px.leapfrog.Util.Hole.Hole;
import dev.px.leapfrog.Util.Hole.HoleMaterial;
import dev.px.leapfrog.Util.Hole.HoleType;
import dev.px.leapfrog.Util.Render.WorldRenderer.WorldRendererUtil;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;

import java.awt.*;
import java.util.List;

@Module.ModuleInterface(name = "HoleESP", type = Type.Visual)
public class HoleESP extends Module {

    private final BooleanSetting renderBedrock = new BooleanSetting("RenderBedrock", this, true);
    private final BooleanSetting renderObsidian = new BooleanSetting("RenderObsidian", this, true);
    private final BooleanSetting renderMixed = new BooleanSetting("RenderMixed", this, true);

    private final ColorSetting bedrockColor = new ColorSetting("BedrockColor", this, new Color(103, 30, 243, 255));
    private final ColorSetting obsidianColor = new ColorSetting("ObsidianColor", this, new Color(34, 133, 241, 255));
    private final ColorSetting mixedColor = new ColorSetting("MixedColor", this, new Color(76, 180, 255, 255));

    private final ModeSetting renderMode = new ModeSetting("RenderMode", this)
            .add(new SubMode("Both"))
            .add(new SubMode("Outline"))
            .add(new SubMode("Fill"))
            .setDefault("Both");

    private final NumberSetting lineWidth = new NumberSetting("LineWidth", this, 1.5f, 0.5f, 5.0f, 1);
    private final NumberSetting height = new NumberSetting("Height", this, 1.0f, 0.3f, 2.0f, 1);
    private final NumberSetting range = new NumberSetting("RenderRange", this, 10f, 5f, 30f, 0);
    private final BooleanSetting showDouble = new BooleanSetting("ShowDoubleHoles", this, true);
    private final BooleanSetting fadeWithDistance = new BooleanSetting("FadeWithDistance", this, true);
    private final BooleanSetting hideInHole = new BooleanSetting("HideWhenInside", this, true);
    private final BooleanSetting alwaysRenderVisible = new BooleanSetting("AlwaysRender", this, true);
    private final NumberSetting minOpacity = new NumberSetting("MinOpacity", this, 0.2f, 0.1f, 1.0f, 1);
    private final NumberSetting maxHoles = new NumberSetting("MaxHoles", this, 16, 4, 64, 0);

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
        float minAlpha = minOpacity.getValue().floatValue();
        int renderedCount = 0;
        int maxToRender = maxHoles.getValue().intValue();

        setupRenderState();

        for (Hole hole : holes) {
            if (renderedCount >= maxToRender) break;

            BlockPos holePos = hole.getPosition();
            if (hideInHole.getValue() && playerPos.equals(holePos)) continue;
            if (hole.getType() == HoleType.DOUBLE && !showDouble.getValue()) continue;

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
            renderHole(matrixStack, box, color, mode, width);
            renderedCount++;
        }

        restoreRenderState();
    }

    private boolean shouldRenderMaterial(HoleMaterial material) {
        return switch (material) {
            case BEDROCK -> renderBedrock.getValue();
            case OBSIDIAN -> renderObsidian.getValue();
            case MIXED -> renderMixed.getValue();
            default -> false;
        };
    }

    private Color getColorForMaterial(HoleMaterial material) {
        return switch (material) {
            case BEDROCK -> bedrockColor.getValue();
            case OBSIDIAN -> obsidianColor.getValue();
            case MIXED -> mixedColor.getValue();
            default -> Color.WHITE; // Fallback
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

    private Box calculateHoleBox(Hole hole, float height) {
        Box box = hole.getBoundingBox();
        return new Box(
                box.minX,
                box.minY,
                box.minZ,
                box.maxX,
                box.minY + height,
                box.maxZ
        );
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

    private void renderHole(MatrixStack stack, Box box, Color color, String mode, float lineWidth) {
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
            WorldRendererUtil.drawBoxOutline(stack, expandedBox, outlineColor, lineWidth);
        }
    }
}