package dev.px.leapfrog.Module.Impl.Visual;

import com.google.common.eventbus.Subscribe;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.px.leapfrog.Event.Render.Render2DEvent;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ColorSetting;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Impl.SubMode;
import dev.px.leapfrog.Util.Render.ESP.Impl.EntityESP;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.joml.Vector4f;

import java.awt.*;

@Module.ModuleInterface(name = "ESP", type = Type.Visual, description = "Allows you to see entities through walls")
public class ESP extends Module {

    private final EntityESP entityESP = new EntityESP();

    private final ColorSetting playerColor = new ColorSetting("Player Color", this, new Color(255, 0, 0, 100));
    private final ModeSetting mode = new ModeSetting("Mode", this)
            .add(new SubMode("Box"))
            .setDefault("Box");
    private final BooleanSetting showPlayers = new BooleanSetting("Players", this, true);

    /**
     * Renders ESP around visible entities
     */
    @Subscribe
    public void onRender2D(Render2DEvent event) {
        if (isNullCheck()) return;

        for (Entity entity : mc.world.getEntities()) {
            if (shouldRenderEntity(entity) && entityESP.isInView(entity)) {
                Vector4f pos = entityESP.getEntityPositionsOn2D(entity);
                renderBox2D(pos);
            }
        }
    }

    /**
     * Determines if an entity should be rendered with ESP
     */
    private boolean shouldRenderEntity(Entity entity) {
        if (entity == mc.player) return false;

        if (entity instanceof PlayerEntity && showPlayers.getValue()) {
            return true;
        }

        return false;
    }

    /**
     * Renders a 2D box around the entity using the projected coordinates
     */
    private void renderBox2D(Vector4f pos) {
        // Skip invalid positions
        if (pos == null || pos.x == Float.MAX_VALUE || pos.y == Float.MAX_VALUE) return;

        float x = pos.x;
        float y = pos.y;
        float width = pos.z - pos.x;
        float height = pos.w - pos.y;

        // Draw outline rectangle using standard rendering
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);

        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.disableDepthTest();
        RenderSystem.lineWidth(2.0f);

        Color color = playerColor.getValue();
        int r = color.getRed();
        int g = color.getGreen();
        int b = color.getBlue();
        int a = color.getAlpha();

        // Top line
        bufferBuilder.vertex(x, y, 0).color(r, g, b, a);
        bufferBuilder.vertex(x + width, y, 0).color(r, g, b, a);

        // Right line
        bufferBuilder.vertex(x + width, y, 0).color(r, g, b, a);
        bufferBuilder.vertex(x + width, y + height, 0).color(r, g, b, a);

        // Bottom line
        bufferBuilder.vertex(x + width, y + height, 0).color(r, g, b, a);
        bufferBuilder.vertex(x, y + height, 0).color(r, g, b, a);

        // Left line
        bufferBuilder.vertex(x, y + height, 0).color(r, g, b, a);
        bufferBuilder.vertex(x, y, 0).color(r, g, b, a);

        BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());

        // Restore render state
        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
        RenderSystem.lineWidth(1.0f);
    }

}