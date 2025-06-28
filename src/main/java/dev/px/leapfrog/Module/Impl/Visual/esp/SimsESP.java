package dev.px.leapfrog.Module.Impl.Visual.esp;

import com.google.common.eventbus.Subscribe;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.px.leapfrog.Event.Render.Render3DEvent;
import dev.px.leapfrog.Module.Impl.Visual.ESP;
import dev.px.leapfrog.Setting.Mode;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.awt.*;

public class SimsESP extends Mode<ESP> {
    /**
     * Constructs a new Mode with the given name and parent.
     *
     * @param name   The name of the mode.
     * @param parent The parent object or module associated with this mode.
     */
    public SimsESP(String name, ESP parent) {
        super(name, parent);
    }

    /**
     * This is a port from my old 1.12 client so we won't be calling on utility classes
     *
     * @param event
     */
    @Subscribe
    public void onRender3d(Render3DEvent event) {
        if(isNullCheck()) return;

        Camera camera = mc.gameRenderer.getCamera();
        double camX = camera.getPos().x;
        double camY = camera.getPos().y;
        double camZ = camera.getPos().z;

        // Setup rendering state
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.disableCull();

        // Get matrix for transformations
        Matrix4f positionMatrix = event.getMatrixStack().peek().getPositionMatrix();

        // Start building vertices
        BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLES, VertexFormats.POSITION_COLOR);

        int playerIndex = 0;

        // Iterate through all players in the world
        for (PlayerEntity player : mc.world.getPlayers()) {
            if (player == mc.player) continue;
            if(!getParent().shouldRender(player)) { continue; }

            playerIndex++;

            // Determine color based on player state
            Color color = Color.GREEN;
            if (player.hurtTime > 0) {
                color = Color.RED;
            }

            // Interpolate
            double lerpX = player.prevX + (player.getX() - player.prevX) * event.getTickDelta();
            double lerpY = player.prevY + (player.getY() - player.prevY) * event.getTickDelta();
            double lerpZ = player.prevZ + (player.getZ() - player.prevZ) * event.getTickDelta();

            float x = (float) (lerpX - camX);
            float y = (float) (lerpY - camY + player.getEyeHeight(player.getPose()) + 0.4 +
                    Math.sin((System.currentTimeMillis() % 1000000) / 333f + playerIndex) / 10);
            float z = (float) (lerpZ - camZ);

            // Extract color components
            int r = color.getRed();
            int g = color.getGreen();
            int b = color.getBlue();
            int a = 255; // Full opacity

            // Darker color for base vertices
            Color darkerColor = color.darker().darker();
            int darkR = darkerColor.getRed();
            int darkG = darkerColor.getGreen();
            int darkB = darkerColor.getBlue();

            // Even darker color for some vertices
            Color darkestColor = darkerColor.darker();
            int darkestR = darkestColor.getRed();
            int darkestG = darkestColor.getGreen();
            int darkestB = darkestColor.getBlue();

            // Create the ESP triangular shape (converted from triangle strip to individual triangles)
            // Triangle 1
            buffer.vertex(positionMatrix, x, y, z).color(darkR, darkG, darkB, a);
            buffer.vertex(positionMatrix, x - 0.1f, y + 0.3f, z - 0.1f).color(darkR, darkG, darkB, a);
            buffer.vertex(positionMatrix, x - 0.1f, y + 0.3f, z + 0.1f).color(darkR, darkG, darkB, a);

            // Triangle 2
            buffer.vertex(positionMatrix, x - 0.1f, y + 0.3f, z - 0.1f).color(darkR, darkG, darkB, a);
            buffer.vertex(positionMatrix, x + 0.1f, y + 0.3f, z).color(r, g, b, a);
            buffer.vertex(positionMatrix, x - 0.1f, y + 0.3f, z + 0.1f).color(darkR, darkG, darkB, a);

            // Triangle 3
            buffer.vertex(positionMatrix, x - 0.1f, y + 0.3f, z + 0.1f).color(darkR, darkG, darkB, a);
            buffer.vertex(positionMatrix, x + 0.1f, y + 0.3f, z).color(r, g, b, a);
            buffer.vertex(positionMatrix, x, y, z).color(darkR, darkG, darkB, a);

            // Triangle 4
            buffer.vertex(positionMatrix, x, y, z).color(darkR, darkG, darkB, a);
            buffer.vertex(positionMatrix, x + 0.1f, y + 0.3f, z).color(darkestR, darkestG, darkestB, a);
            buffer.vertex(positionMatrix, x - 0.1f, y + 0.3f, z - 0.1f).color(darkestR, darkestG, darkestB, a);
        }

        // Draw all the buffered vertices
        BufferRenderer.drawWithGlobalProgram(buffer.end());

        // Restore rendering state
        RenderSystem.enableDepthTest();
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }
}
