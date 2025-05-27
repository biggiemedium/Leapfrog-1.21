package dev.px.leapfrog.UI;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import dev.px.leapfrog.Util.Render.NanoVG.Components.GlassPanel;
import dev.px.leapfrog.Util.Render.NanoVG.NanoUI;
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

        try (var canvas = NanoUI.begin()) {
            if (canvas == null) return;

            // Title
            NanoUI.text("Advanced NanoVG Rendering")
                    .pos(width / 2, 30)
                    .size(24)
                    .color(Color.WHITE)
                    .centered()
                    .render();

            // 1. Blurry Rectangle
            NanoUI.text("Blurry Rectangle")
                    .pos(120, 80)
                    .size(16)
                    .color(Color.WHITE)
                    .centered()
                    .render();

            NanoUI.shape()
                    .rect(70, 100, 100, 60)
                    .fill(new Color(255, 0, 0, 150))
                    .blur(5)
                    .render();

            // 2. Rounded Rectangle with Outline
            NanoUI.text("Rounded Rectangle with Outline")
                    .pos(270, 80)
                    .size(16)
                    .color(Color.WHITE)
                    .centered()
                    .render();

            NanoUI.shape()
                    .roundedRect(220, 100, 100, 60, 10)
                    .fill(new Color(0, 255, 0, 150))
                    .stroke(Color.GREEN, 2)
                    .render();

            // 3. Shadow Effect
            NanoUI.text("Shadow Effect")
                    .pos(120, 200)
                    .size(16)
                    .color(Color.WHITE)
                    .centered()
                    .render();

            NanoUI.shape()
                    .rect(70, 220, 100, 60)
                    .fill(new Color(0, 0, 255, 200))
                    .shadow(new Color(0, 0, 0, 150), 8, 8, 15)
                    .render();

            // 4. Gradient Effect
            NanoUI.text("Gradient Effect")
                    .pos(270, 200)
                    .size(16)
                    .color(Color.WHITE)
                    .centered()
                    .render();

            NanoUI.shape()
                    .rect(220, 220, 100, 60)
                    .horizontalGradient(
                            new Color(255, 0, 0, 200),
                            new Color(0, 0, 255, 200)
                    )
                    .render();

            // 5. Glow Effect
            NanoUI.text("Glow Effect")
                    .pos(120, 320)
                    .size(16)
                    .color(Color.WHITE)
                    .centered()
                    .render();

            NanoUI.shape()
                    .circle(120, 360, 30)
                    .fill(new Color(255, 255, 0, 220))
                    .glow(new Color(255, 255, 0, 170), 15)
                    .render();

            // 6. Glass Panel
            NanoUI.text("Glass Panel")
                    .pos(270, 320)
                    .size(16)
                    .color(Color.WHITE)
                    .centered()
                    .render();

            new GlassPanel(220, 340, 100, 60)
                    .transparency(5)
                    .blur(8)
                    .cornerRadius(12)
                    .border(new Color(19, 15, 15, 80), 1)
                    .shadow(new Color(0, 0, 0, 70), true)
                    .shadowProperties(5, 5, 15)
                    .render();

            // 7. Scale Animation Example
            NanoUI.text("Scale Animation")
                    .pos(120, 440)
                    .size(16)
                    .color(Color.WHITE)
                    .centered()
                    .render();

            // Calculate scale factor using our animation system
            double scaleFactor = scaleAnimation.getAnimationFactor();
            float scale = 0.5f + (float)(scaleFactor * 1.0); // Scale between 0.5 and 1.5

            long vg = NanoVGRenderer.getContext();

            // Save state, apply transformations, restore state pattern
            NanoVGRenderer.save(vg);

            // Center point for scaling
            float centerX = 120;
            float centerY = 480;

            // Apply scale transformation from center point
            NanoVGRenderer.translate(vg, centerX, centerY);
            NanoVGRenderer.scale(vg, scale, scale);
            NanoVGRenderer.translate(vg, -centerX, -centerY);

            // Draw a star shape that scales
            drawStar(vg, centerX, centerY, 30, 15, 5, new Color(100, 200, 255, 220));

            NanoVGRenderer.gradientRoundedRectClientColor(vg, 2, 2, 50, 50, 4, 255);

            NanoVGRenderer.restore(vg);

            // Display current scale value
            NanoUI.text(String.format("Scale: %.2f", scale))
                    .pos(120, 520)
                    .size(14)
                    .color(Color.WHITE)
                    .centered()
                    .render();
        }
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
