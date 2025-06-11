package dev.px.leapfrog.UI;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import dev.px.leapfrog.Util.Render.NanoVG.NanoVGRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;

import java.awt.*;

/**
 * Test screen to verify NanoVG rendering functionality
 *
 * @author px
 * @version 1.0
 * @date 2025-05-07
 */
public class TestNanoVG extends Screen implements Global {

    private static final String SCREEN_TITLE = "NanoVG Test Screen";
    private Animation scaleAnimation;

    public TestNanoVG() {
        super(Text.of(SCREEN_TITLE));
        this.scaleAnimation = new Animation(1500, true, Easing.SINE_IN_OUT);
    }

    @Override
    protected void init() {
        super.init();
        this.scaleAnimation.setState(true);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);


    }

    /**
     * Draws a star shape with the specified parameters
     */
    private void drawStar(long vg, float cx, float cy, float outerRadius, float innerRadius, int nPoints, Color color) {
        NanoVGRenderer.beginPath(vg);

        double theta = -Math.PI / 2; // Start at top
        double dTheta = Math.PI / nPoints;

        for (int i = 0; i < nPoints * 2; i++) {
            float r = (i % 2 == 0) ? outerRadius : innerRadius;
            float x = cx + (float) (Math.cos(theta) * r);
            float y = cy + (float) (Math.sin(theta) * r);

            if (i == 0) {
                NanoVGRenderer.moveTo(vg, x, y);
            } else {
                NanoVGRenderer.lineTo(vg, x, y);
            }

            theta += dTheta;
        }

        NanoVGRenderer.closePath(vg);
        NanoVGRenderer.setFillColor(vg, color);
        NanoVGRenderer.fill(vg);
    }

    /**
     * Ensures NanoVG states are properly cleaned up when the screen is closed
     */
    @Override
    public void removed() {
        super.removed();

        // Force cleanup of any lingering NanoVG state
        if (Leapfrog.NANOVG != null && Leapfrog.NANOVG.isInitialized()) {
            // Save and restore state to ensure proper cleanup
            Leapfrog.NANOVG.saveState();
            Leapfrog.NANOVG.restoreState();
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
