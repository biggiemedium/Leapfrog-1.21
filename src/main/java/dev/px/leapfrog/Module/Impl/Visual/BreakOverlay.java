package dev.px.leapfrog.Module.Impl.Visual;

import com.google.common.eventbus.Subscribe;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Event.Render.Render3DEvent;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ColorSetting;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Setting.Impl.SubMode;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Math.MathUtil;
import dev.px.leapfrog.Util.Render.Color.ColorUtil;
import dev.px.leapfrog.Util.Render.Font.FontUtil;
import dev.px.leapfrog.Util.Render.WorldRenderer.WorldRendererUtil;
import dev.px.leapfrog.mixin.Accessor.IMixinWorldRenderer;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.BlockBreakingInfo;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.awt.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Environment(EnvType.CLIENT)
@Module.ModuleInterface(name = "Break Overlay", type = Type.Visual, description = "Highlights block if its being mined")
public class BreakOverlay extends Module implements Global {

    private final ModeSetting mode = new ModeSetting("Mode", this)
            .add(new SubMode("Grow"))
            .add(new SubMode("Shrink"))
            .setDefault("Grow");

    private final BooleanSetting text = new BooleanSetting("Text", this, true);
    private final ColorSetting color = new ColorSetting("Color", this, new Color(255, 0, 0, 127));
    private final ColorSetting color2 = new ColorSetting("Color2", this, new Color(24, 215, 15, 127));
    private final ColorSetting outlineColor = new ColorSetting("OutlineColor", this, new Color(255, 0, 0, 200));
    private final ColorSetting outlineColor2 = new ColorSetting("OutlineColor2", this, new Color(14, 232, 33, 200));
    private final ColorSetting textColor = new ColorSetting("TextColor", this, Color.WHITE);

    private final NumberSetting lineWidth = new NumberSetting("LineWidth", this, 1.5f, 0.1f, 5.0f, 1);
    private final BooleanSetting showOtherPlayers = new BooleanSetting("ShowOthers", this, true);

    private float prevProgress = 0.0f;
    private BlockPos lastBreakingPos = null;
    private final Map<BlockPos, Float> otherPlayerProgress = new HashMap<>();

    @Subscribe
    public void onTick(PlayerTickEvent event) {
        if (mc.world == null || mc.player == null) return;

        /**
         * Track block breaking positions and progress
         */
        if (mc.interactionManager != null && mc.interactionManager.isBreakingBlock() &&
                mc.crosshairTarget instanceof BlockHitResult bhr &&
                !mc.world.isAir(bhr.getBlockPos())) {

            BlockPos currentPos = bhr.getBlockPos();

            /**
             * Reset animation when starting to break a new block
             */
            if (lastBreakingPos == null || !Objects.equals(lastBreakingPos, currentPos)) {
                prevProgress = 0.0f;
                lastBreakingPos = currentPos;
            }
        } else {
            lastBreakingPos = null;
        }

        /**
         * Track other players' breaking progress
         */
        if (showOtherPlayers.getValue() && mc.worldRenderer != null) {
            IMixinWorldRenderer worldRendererAccessor = (IMixinWorldRenderer) mc.worldRenderer;
            Int2ObjectMap<BlockBreakingInfo> breakingInfos = worldRendererAccessor.getBlockBreakingInfos();

            Map<BlockPos, Float> currentBreaking = new HashMap<>();

            for (BlockBreakingInfo info : breakingInfos.values()) {
                int actorId = info.getActorId();
                if (actorId != mc.player.getId()) {
                    BlockPos pos = info.getPos();
                    float stage = info.getStage() / 10.0f;
                    currentBreaking.put(pos, stage);
                }
            }

            /**
             * Initialize progress for new breaking positions
             */
            for (BlockPos pos : currentBreaking.keySet()) {
                if (!otherPlayerProgress.containsKey(pos)) {
                    otherPlayerProgress.put(pos, 0.0f);
                }
            }

            /**
             * Clean up old positions
             */
            otherPlayerProgress.keySet().removeIf(pos -> !currentBreaking.containsKey(pos));
        }
    }

    @Subscribe
    public void onRender3D(Render3DEvent event) {
        if (mc.world == null || mc.player == null) return;

        MatrixStack stack = event.getMatrixStack();
        float partialTicks = event.getTickDelta();

        /**
         * Render player's own breaking block
         */
        if (mc.interactionManager != null && mc.interactionManager.isBreakingBlock() &&
                mc.crosshairTarget instanceof BlockHitResult bhr &&
                !mc.world.isAir(bhr.getBlockPos())) {

            BlockPos pos = bhr.getBlockPos();
            float currentProgress = mc.interactionManager.currentBreakingProgress;

            /**
             * Calculate animation progress
             */
            float noom; // The shrink/grow factor

            switch (mode.getValue().getName()) {
                case "Grow":
                    noom = MathUtil.interpolateFloat(prevProgress, currentProgress, partialTicks);
                    break;
                case "Shrink":
                    noom = 1.0f - MathUtil.interpolateFloat(prevProgress, currentProgress, partialTicks);
                    break;
                default: // Static
                    noom = 0.5f;
                    break;
            }

            /**
             * Create render box based on progress
             */
            renderBreakingBlock(stack, pos, noom, null);
            prevProgress = currentProgress;
        }

        /**
         * Render other players' breaking blocks
         */
        if (showOtherPlayers.getValue() && mc.worldRenderer != null) {
            IMixinWorldRenderer worldRendererAccessor = (IMixinWorldRenderer) mc.worldRenderer;
            Int2ObjectMap<BlockBreakingInfo> breakingInfos = worldRendererAccessor.getBlockBreakingInfos();

            for (BlockBreakingInfo info : breakingInfos.values()) {
                int actorId = info.getActorId();

                /**
                 * Skip player's own breaking
                 */
                if (actorId == mc.player.getId()) continue;

                BlockPos pos = info.getPos();
                Entity breaker = mc.world.getEntityById(actorId);
                float stage = info.getStage() / 10.0f;

                /**
                 * Update the progress with smooth interpolation
                 */
                float oldProgress = otherPlayerProgress.getOrDefault(pos, 0.0f);
                float interpolated = MathUtil.interpolateFloat(oldProgress, stage, 0.1f);
                otherPlayerProgress.put(pos, interpolated);

                /**
                 * Calculate animation progress
                 */
                float noom; // The shrink/grow factor
                switch (mode.getValue().getName()) {
                    case "Grow":
                        noom = interpolated;
                        break;
                    case "Shrink":
                        noom = 1.0f - interpolated;
                        break;
                    default: // Static
                        noom = 0.5f;
                        break;
                }

                /**
                 * Render the breaking block
                 */
                renderBreakingBlock(stack, pos, noom, breaker);
            }
        }
    }

    /**
     * Renders a breaking block with proper animation
     * @param stack Matrix stack for rendering
     * @param pos Block position
     * @param progress Animation progress (0.0-1.0)
     * @param breaker Entity breaking the block, or null for player
     */
    private void renderBreakingBlock(MatrixStack stack, BlockPos pos, float progress, Entity breaker) {
        /**
         * Create render box based on progress
         */
        Box renderBox = new Box(pos.getX(), pos.getY(), pos.getZ(), pos.getX(), pos.getY(), pos.getZ())
                .shrink(progress, progress, progress)
                .offset(0.5 + progress * 0.5, 0.5 + progress * 0.5, 0.5 + progress * 0.5);

        /**
         * Interpolate colors based on progress
         */
        Color fillColor = ColorUtil.interpolateColorC(color.getValue(), color2.getValue(), progress);
        Color lineColor = ColorUtil.interpolateColorC(outlineColor.getValue(), outlineColor2.getValue(), progress);

        /**
         * Setup rendering state
         */
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        RenderSystem.disableCull();
        RenderSystem.disableDepthTest();

        /**
         * Render filled box and outline
         */
        WorldRendererUtil.drawFilledBox(stack, renderBox, fillColor);
        WorldRendererUtil.drawBoxOutline(stack, renderBox, lineColor, lineWidth.getValue().floatValue(), false);

        /**
         * Show text information
         */
        if (text.getValue()) {
            Vec3d textPos = pos.toCenterPos().add(0, 0.5f, 0);

            if (breaker != null) {
                /**
                 * Draw name for other players
                 */
                WorldRendererUtil.drawTextIn3D(
                        breaker.getName().getString(),
                        textPos,
                        0, 0, 1.0f,
                        textColor.getValue(),
                        FontUtil.regular_bold14
                );

                textPos = textPos.add(0, 0.3f, 0);
            }

            /**
             * Draw time estimate
             */
            long timeLeft = (long)(2000.0f * (1.0f - (breaker == null ? mc.interactionManager.currentBreakingProgress : progress)));
            if (timeLeft > 0) {
                String timeText = String.format("%.1fs", Math.max(0, timeLeft / 1000.0f));

                WorldRendererUtil.drawTextIn3D(
                        timeText,
                        textPos,
                        0, 0, 1.0f,
                        textColor.getValue(),
                        FontUtil.regular_bold14
                );
            }
        }

        /**
         * Restore rendering state
         */
        RenderSystem.enableDepthTest();
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    @Override
    public void onDisable() {
        prevProgress = 0.0f;
        lastBreakingPos = null;
        otherPlayerProgress.clear();
        super.onDisable();
    }
}