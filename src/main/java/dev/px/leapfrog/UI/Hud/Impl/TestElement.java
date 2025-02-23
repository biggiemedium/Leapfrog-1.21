package dev.px.leapfrog.UI.Hud.Impl;

import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Font.FontUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;

import java.awt.*;

/**
 * @author PX
 * @created 2025-02-22
 */
@Element.ElementInterface(name = "FPS", description = "Shows FPS", x = 10, y = 10)
public class TestElement extends Element {



    @Override
    public void render(MatrixStack context, double mouseX, double mouseY, float delta) {
        String fps = "FPS: " + mc.getCurrentFps();
        HUDFont.drawString(
                context,
                fps,
                getPosition().x,
                getPosition().y,
                Color.WHITE.getRGB()
        );
        setSize(new Vec2d(HUDFont.getStringWidth(fps), HUDFont.getFontHeight(fps)));
    }
}