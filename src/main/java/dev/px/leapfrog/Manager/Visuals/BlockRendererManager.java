package dev.px.leapfrog.Manager.Visuals;

import dev.px.leapfrog.Event.Render.Render3DEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import dev.px.leapfrog.Util.Render.Color.ColorUtil;
import dev.px.leapfrog.Util.Render.WorldRenderer.WorldRendererUtil;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import com.google.common.eventbus.Subscribe;

import java.awt.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class BlockRendererManager implements Global {

    private final Map<BlockPos, Animation> fadeBoxes = new ConcurrentHashMap<>();
    private final Map<BlockPos, Animation> fadeLines = new ConcurrentHashMap<>();
    private final Set<BlockPos> pendingPlacements = Collections.synchronizedSet(new HashSet<>());
    private final Map<BlockPos, Long> animationStartTimes = new ConcurrentHashMap<>();
    private final Set<BlockPos> permanentPlacements = Collections.synchronizedSet(new HashSet<>());

    private final int DEFAULT_BOX_ALPHA = 100;
    private final int DEFAULT_LINE_ALPHA = 250;
    private final int DEFAULT_FADE_TIME = 500;
    private final int DISPLAY_TIME = 250;

    public BlockRendererManager() {
        Leapfrog.EVENT_BUS.register(this);
    }

    /**
     * Adds a temporary placement that will fade after the display time
     * @param pos The position to render
     */
    public void addPlacement(BlockPos pos) {
        addPlacement(pos, DEFAULT_FADE_TIME);
    }

    /**
     * Adds a temporary placement with custom fade time
     * @param pos The position to render
     * @param fadeTime Time for animation in ms
     */
    public void addPlacement(BlockPos pos, int fadeTime) {
        if (isPositionRegistered(pos)) {
            return;
        }

        pendingPlacements.add(pos);

        Animation boxAnimation = new Animation(fadeTime, true, Easing.LINEAR);
        Animation lineAnimation = new Animation(fadeTime, true, Easing.LINEAR);

        fadeBoxes.put(pos, boxAnimation);
        fadeLines.put(pos, lineAnimation);
        animationStartTimes.put(pos, System.currentTimeMillis());
    }

    /**
     * Adds a permanent placement that will remain until explicitly removed
     * @param pos The position to render
     */
    public void addPermanentPlacement(BlockPos pos) {
        if (isPositionRegistered(pos)) {
            return;
        }

        permanentPlacements.add(pos);

        Animation boxAnimation = new Animation(DEFAULT_FADE_TIME, true, Easing.LINEAR);
        Animation lineAnimation = new Animation(DEFAULT_FADE_TIME, true, Easing.LINEAR);

        fadeBoxes.put(pos, boxAnimation);
        fadeLines.put(pos, lineAnimation);
    }

    /**
     * Removes a specific permanent placement and animates its removal
     * @param pos The position to remove
     */
    public void removePermanentPlacement(BlockPos pos) {
        if (permanentPlacements.contains(pos)) {
            permanentPlacements.remove(pos);

            Animation boxAnimation = fadeBoxes.get(pos);
            Animation lineAnimation = fadeLines.get(pos);

            if (boxAnimation != null) {
                boxAnimation.setState(false);
            }

            if (lineAnimation != null) {
                lineAnimation.setState(false);
            }
        }
    }

    /**
     * Checks if a position is already registered for rendering
     * @param pos The position to check
     * @return True if the position is already registered
     */
    private boolean isPositionRegistered(BlockPos pos) {
        return fadeBoxes.containsKey(pos) || fadeLines.containsKey(pos) ||
                pendingPlacements.contains(pos) || permanentPlacements.contains(pos);
    }

    /**
     * Clears all current placements including permanent ones
     */
    public void clearPlacements() {
        fadeBoxes.clear();
        fadeLines.clear();
        pendingPlacements.clear();
        animationStartTimes.clear();
        permanentPlacements.clear();
    }

    /**
     * Clears only temporary placements, keeps permanent ones
     */
    public void clearTemporaryPlacements() {
        Set<BlockPos> toKeep = new HashSet<>(permanentPlacements);

        fadeBoxes.keySet().removeIf(pos -> !toKeep.contains(pos));
        fadeLines.keySet().removeIf(pos -> !toKeep.contains(pos));
        pendingPlacements.removeIf(pos -> !toKeep.contains(pos));
        animationStartTimes.keySet().removeIf(pos -> !toKeep.contains(pos));
    }

    @Subscribe
    public void onRender(Render3DEvent event) {
        if (isNullCheck()) return;

        long currentTime = System.currentTimeMillis();

        // Process box animations
        fadeBoxes.entrySet().removeIf(entry -> {
            BlockPos pos = entry.getKey();
            Animation animation = entry.getValue();

            // Determine if this box should start fading
            boolean isPermanent = permanentPlacements.contains(pos);
            boolean shouldFade = !isPermanent &&
                    currentTime - animationStartTimes.getOrDefault(pos, 0L) > DISPLAY_TIME;

            if (shouldFade) {
                animation.setState(false);
            }

            double factor = animation.getAnimationFactor() * DEFAULT_BOX_ALPHA;
            if (factor <= 0 && !isPermanent) {
                // Animation finished for non-permanent placement
                Animation lineAnimation = fadeLines.get(pos);
                if (lineAnimation == null || lineAnimation.getAnimationFactor() * DEFAULT_LINE_ALPHA <= 0) {
                    pendingPlacements.remove(pos);
                    animationStartTimes.remove(pos);
                }
                return true;
            }

            Color color = ColorUtil.getClientColor(90, (int)factor);
            WorldRendererUtil.drawFilledBox(event.getMatrixStack(), new Box(pos), color);
            return false;
        });

        // Process line animations
        fadeLines.entrySet().removeIf(entry -> {
            BlockPos pos = entry.getKey();
            Animation animation = entry.getValue();

            // Determine if this line should start fading
            boolean isPermanent = permanentPlacements.contains(pos);
            boolean shouldFade = !isPermanent &&
                    currentTime - animationStartTimes.getOrDefault(pos, 0L) > DISPLAY_TIME;

            if (shouldFade) {
                animation.setState(false);
            }

            double factor = animation.getAnimationFactor() * DEFAULT_LINE_ALPHA;
            if (factor <= 0 && !isPermanent) {
                // Animation finished for non-permanent placement
                Animation boxAnimation = fadeBoxes.get(pos);
                if (boxAnimation == null || boxAnimation.getAnimationFactor() * DEFAULT_BOX_ALPHA <= 0) {
                    pendingPlacements.remove(pos);
                    animationStartTimes.remove(pos);
                }
                return true;
            }

            Color color = ColorUtil.getClientColor(90, (int) factor);
            WorldRendererUtil.drawBoxOutline(event.getMatrixStack(), new Box(pos), color, 1.5f, true);
            return false;
        });
    }

    /**
     * Checks if a block position is currently being rendered
     * @param pos The position to check
     * @return True if the position is being rendered, false otherwise
     */
    public boolean isRendering(BlockPos pos) {
        return fadeBoxes.containsKey(pos) || fadeLines.containsKey(pos) ||
                pendingPlacements.contains(pos) || permanentPlacements.contains(pos);
    }

    /**
     * Checks if a block position is a permanent placement
     * @param pos The position to check
     * @return True if the position is a permanent placement
     */
    public boolean isPermanent(BlockPos pos) {
        return permanentPlacements.contains(pos);
    }
}