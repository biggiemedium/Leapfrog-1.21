package dev.px.leapfrog.UI;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Render.NanoVG.Components.GlassPanel;
import dev.px.leapfrog.Util.Render.NanoVG.NanoUI;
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

    public TestNanoVG() {
        super(Text.of(SCREEN_TITLE));
    }


    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);

// Using try-with-resources to ensure proper cleanup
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
                    .transparency(5)  // Very low transparency for true glass look
                    .blur(8)
                    .cornerRadius(12)
                    .border(new Color(19, 15, 15, 80), 1)
                    .shadow(new Color(0, 0, 0, 70), true)
                    .shadowProperties(5, 5, 15)
                    .render();
        }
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
