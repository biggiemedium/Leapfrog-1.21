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

    private static final int DEFAULT_BOX_FADE_TIME = 80;
    private static final int DEFAULT_LINE_FADE_TIME = 140;

    public BlockRendererManager() {
        Leapfrog.EVENT_BUS.register(this);
    }

    /**
     * Adds a placement to be rendered with default animation settings
     * @param pos The position to render
     */
    public void addPlacement(BlockPos pos) {
        addPlacement(pos, DEFAULT_BOX_FADE_TIME, DEFAULT_LINE_FADE_TIME);
    }

    /**
     * Adds a placement to be rendered with custom animation times
     * @param pos The position to render
     * @param boxFadeTime Time for box animation in ms
     * @param lineFadeTime Time for outline animation in ms
     */
    public void addPlacement(BlockPos pos, int boxFadeTime, int lineFadeTime) {
        pendingPlacements.add(pos);

        Animation boxAnimation = new Animation(boxFadeTime, true, Easing.LINEAR);
        Animation lineAnimation = new Animation(lineFadeTime, true, Easing.LINEAR);

        fadeBoxes.put(pos, boxAnimation);
        fadeLines.put(pos, lineAnimation);
    }

    /**
     * Clears all current placements
     */
    public void clearPlacements() {
        fadeBoxes.clear();
        fadeLines.clear();
        pendingPlacements.clear();
    }

    @Subscribe
    public void onRender(Render3DEvent event) {
        if (isNullCheck()) return;

        // Process box animations
        fadeBoxes.entrySet().removeIf(entry -> {
            Animation animation = entry.getValue();
            animation.setState(false);

            int alpha = (int) animation.getAnimationFactor();
            if (alpha <= 0) return true;

            Color color = ColorUtil.getClientColor(90, alpha);
            WorldRendererUtil.drawFilledBox(event.getMatrixStack(), new Box(entry.getKey()), color);
            return false;
        });

        // Process line animations
        fadeLines.entrySet().removeIf(entry -> {
            Animation animation = entry.getValue();
            animation.setState(false);

            int alpha = (int) animation.getAnimationFactor();
            if (alpha <= 0) return true;

            Color color = ColorUtil.getClientColor(90, alpha);
            WorldRendererUtil.drawBoxOutline(event.getMatrixStack(), new Box(entry.getKey()), color, 1.5f);
            return false;
        });

        // Clear completed placements
        pendingPlacements.clear();
    }

}
