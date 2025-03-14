package dev.px.leapfrog.UI.Hud.Impl;

import dev.px.leapfrog.UI.Hud.API.Anchor;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Release.Development;
import dev.px.leapfrog.Util.Render.Font.FontUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;

import java.awt.*;

/**
 * @author PX
 * @created 2025-02-22
 */
@Element.ElementInterface(name = "Test Element", x = 10, y = 10, anchor = Anchor.TOP_LEFT)
@Development
public class TestElement extends Element {

    @Override
    public void render(MatrixStack matrices, double mouseX, double mouseY, float delta) {

    }
}