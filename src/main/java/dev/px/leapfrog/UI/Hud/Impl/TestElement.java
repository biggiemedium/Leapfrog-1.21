package dev.px.leapfrog.UI.Hud.Impl;

import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Font.FontUtil;

@Element.ElementInterface(
        name = "Test",
        x = 5, y = 5,
        resizable = false,
        visible = true
)
public class TestElement extends Element {

    @Override
    public void render(Vec2d mousePos, float partialTicks) {

    }

}
