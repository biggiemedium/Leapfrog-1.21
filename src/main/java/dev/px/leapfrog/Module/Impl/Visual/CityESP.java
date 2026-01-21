package dev.px.leapfrog.Module. Impl. Visual;

import com.google.common.eventbus.Subscribe;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.px.leapfrog. Event.Render. Render3DEvent;
import dev.px.leapfrog. Leapfrog;
import dev.px.leapfrog. Module.Module;
import dev.px.leapfrog.Module.api.SubType;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting. Impl.*;
import dev.px.leapfrog. Util. Render.WorldRenderer. WorldRendererUtil;
import net.minecraft.block.Blocks;
import net. minecraft.client.render.GameRenderer;
import net. minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net. minecraft.util.math.BlockPos;
import net.minecraft. util.math.Box;
import net.minecraft.util.math. MathHelper;

import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream. Collectors;

@Module.ModuleInterface(name = "City ESP", type = Type.Visual, subType = SubType.ESP, description = "Highlights cityable blocks around players for crystal PvP")
public class CityESP extends Module {

    private final NumberSetting range = new NumberSetting("RenderRange", this, 8f, 3f, 20f, 1);
    private final NumberSetting maxBlocks = new NumberSetting("MaxBlocks", this, 6, 1, 24, 0);

    private final BooleanSetting onlyEnemies = new BooleanSetting("OnlyEnemies", this, true);
    private final BooleanSetting ignoreFriends = new BooleanSetting("IgnoreFriends", this, true);

    private final ModeSetting renderMode = new ModeSetting("RenderMode", this)
            .add(new SubMode("Outline"))
            .add(new SubMode("Fill"))
            .add(new SubMode("Both"))
            .add(new SubMode("Glow"))
            .setDefault("Both");

    private final NumberSetting lineWidth = new NumberSetting("LineWidth", this, 1.5f, 0.5f, 5f, 1,
            () -> renderMode.getValue().getName().equalsIgnoreCase("Fill"));

    private final NumberSetting height = new NumberSetting("Height", this, 1.0f, 0.3f, 2.0f, 1);

    private final NumberSetting glowHeight = new NumberSetting("GlowHeight", this, 0.5f, 0.1f, 1.0f, 1,
            () -> !renderMode.getValue().getName().equalsIgnoreCase("Glow"));

    private final ColorSetting obsidianColor = new ColorSetting("ObsidianColor", this, new Color(201, 28, 28, 255));

    private final BooleanSetting fadeWithDistance = new BooleanSetting("FadeWithDistance", this, true);
    private final NumberSetting minOpacity = new NumberSetting("MinOpacity", this, 0.2f, 0.1f, 1.0f, 1,
            () -> !fadeWithDistance.getValue());

    private final BooleanSetting alwaysRenderVisible = new BooleanSetting("AlwaysRender", this, true);

    private static final BlockPos[] SURROUND_OFFSETS = {
            new BlockPos(0, 0, -1),  // North
            new BlockPos(1, 0, 0),   // East
            new BlockPos(0, 0, 1),   // South
            new BlockPos(-1, 0, 0)   // West
    };

    public CityESP() {
    }

    @Subscribe
    public void onRender3D(Render3DEvent event) {
        if (mc.player == null || mc.world == null) return;

        MatrixStack matrixStack = event.getMatrixStack();
        float renderRange = range.getValue().floatValue();
        float renderRangeSq = renderRange * renderRange;

        // Get cityable blocks for all nearby players (Salhack logic)
        Map<PlayerEntity, List<BlockPos>> cityableBlocks = getPlayersReadyToBeCitied();
        if (cityableBlocks.isEmpty()) return;

        String mode = renderMode.getValue().getName();
        float width = lineWidth.getValue().floatValue();
        float boxHeight = height.getValue().floatValue();
        float gHeight = glowHeight.getValue().floatValue();
        float minAlpha = minOpacity.getValue().floatValue();

        setupRenderState();

        int renderedCount = 0;
        int maxToRender = maxBlocks.getValue().intValue();

        // Render cityable blocks
        for (Map.Entry<PlayerEntity, List<BlockPos>> entry : cityableBlocks.entrySet()) {
            List<BlockPos> blocks = entry.getValue();

            for (BlockPos pos : blocks) {
                if (renderedCount >= maxToRender) break;

                double distanceSq = mc.player.squaredDistanceTo(pos. getX() + 0.5, pos. getY() + 0.5, pos.getZ() + 0.5);
                if (distanceSq > renderRangeSq) continue;

                Color color = obsidianColor.getValue();

                if (fadeWithDistance.getValue()) {
                    float alpha = getDistanceAlpha(distanceSq, renderRangeSq, minAlpha);
                    color = applyAlpha(color, alpha);
                }

                Box box = new Box(
                        pos.getX(),
                        pos.getY(),
                        pos.getZ(),
                        pos.getX() + 1.0,
                        pos.getY() + boxHeight,
                        pos.getZ() + 1.0
                );

                renderCityBlock(matrixStack, box, color, mode, width, gHeight);
                renderedCount++;
            }

            if (renderedCount >= maxToRender) break;
        }

        restoreRenderState();
    }

    /**
     * Ported from Salhack - Gets all players ready to be citied with their cityable blocks
     * Fabric 1.21.0 compatible
     */
    private Map<PlayerEntity, List<BlockPos>> getPlayersReadyToBeCitied() {
        Map<PlayerEntity, List<BlockPos>> players = new HashMap<>();

        if (mc.world == null || mc.player == null) return players;

        // Stream filter players (Fabric 1.21.0 uses List<PlayerEntity>)
        List<PlayerEntity> filteredPlayers = mc.world. getPlayers().stream()
                .filter(player -> player != mc.player) // Exclude self
                .filter(player -> {
                    // Friend filter
                    if (ignoreFriends.getValue()) {
                        return ! Leapfrog.SOCIAL.isFriend(player.getGameProfile().getName());
                    }
                    return true;
                })
                .filter(player -> {
                    // Enemy filter
                    if (onlyEnemies.getValue()) {
                        return ! Leapfrog.SOCIAL.isFriend(player.getGameProfile().getName());
                    }
                    return true;
                })
                .collect(Collectors.toList());

        for (PlayerEntity entity : filteredPlayers) {
            List<BlockPos> positions = new ArrayList<>();

            // Check all 4 surround positions - EXACT Salhack logic
            for (int i = 0; i < 4; ++i) {
                // Get entity position + offset (Fabric 1.21.0)
                BlockPos entityPos = entity.getBlockPos();
                BlockPos o = entityPos.add(SURROUND_OFFSETS[i]);

                // Ignore if the surrounding block is not obsidian
                if (mc.world.getBlockState(o).getBlock() != Blocks.OBSIDIAN)
                    continue;

                boolean passCheck = false;

                // Check crystal placement in the direction (EXACT Salhack logic)
                switch (i) {
                    case 0: // North
                        passCheck = canPlaceCrystal(o.north(1).down());
                        break;
                    case 1: // East
                        passCheck = canPlaceCrystal(o.east(1).down());
                        break;
                    case 2: // South
                        passCheck = canPlaceCrystal(o.south(1).down());
                        break;
                    case 3: // West
                        passCheck = canPlaceCrystal(o.west(1).down());
                        break;
                }

                if (passCheck)
                    positions.add(o);
            }

            if (! positions.isEmpty())
                players. put(entity, positions);
        }

        return players;
    }

    /**
     * Ported from Salhack CrystalUtils - Checks if a crystal can be placed at position
     * Fabric 1.21.0 compatible
     */
    private boolean canPlaceCrystal(BlockPos pos) {
        if (mc.world == null) return false;

        // Check base block is obsidian or bedrock
        var baseBlock = mc.world.getBlockState(pos).getBlock();
        if (baseBlock != Blocks.OBSIDIAN && baseBlock != Blocks.BEDROCK) {
            return false;
        }

        // Check floor (1 block up) is air
        var floorBlock = mc.world.getBlockState(pos.up(1)).getBlock();
        // Check ceiling (2 blocks up) is air
        var ceilBlock = mc.world.getBlockState(pos.up(2)).getBlock();

        if (floorBlock != Blocks.AIR || ceilBlock != Blocks.AIR) {
            return false;
        }

        // Check no entities in the crystal placement area (Fabric 1.21.0)
        Box crystalBox = new Box(pos. up(1));
        List<Entity> entities = mc.world.getOtherEntities(null, crystalBox);

        return entities.isEmpty();
    }

    /**
     * Calculates alpha based on distance
     */
    private float getDistanceAlpha(double distanceSq, float maxDistanceSq, float minAlpha) {
        float distFactor = MathHelper.clamp((float) (Math.sqrt(distanceSq) / Math.sqrt(maxDistanceSq)), 0f, 1f);
        return MathHelper.lerp(distFactor, 1.0f, minAlpha);
    }

    /**
     * Applies alpha to a color
     */
    private Color applyAlpha(Color color, float alphaFactor) {
        return new Color(
                color.getRed(),
                color.getGreen(),
                color.getBlue(),
                Math.max(20, (int) (color.getAlpha() * alphaFactor))
        );
    }

    /**
     * Sets up OpenGL render state
     */
    private void setupRenderState() {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        RenderSystem. disableCull();

        if (alwaysRenderVisible.getValue()) {
            RenderSystem.disableDepthTest();
        }
    }

    /**
     * Restores OpenGL render state
     */
    private void restoreRenderState() {
        if (alwaysRenderVisible. getValue()) {
            RenderSystem.enableDepthTest();
        }

        RenderSystem.enableCull();
        RenderSystem. disableBlend();
    }

    /**
     * Renders a cityable block with the specified mode
     */
    private void renderCityBlock(MatrixStack stack, Box box, Color color, String mode, float lineWidth, float glowHeight) {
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