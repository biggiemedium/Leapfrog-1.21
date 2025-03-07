package dev.px.leapfrog.UI.Hud.Impl;

import dev.px.leapfrog.Setting.Impl.*;
import dev.px.leapfrog.UI.Hud.API.Anchor;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.RenderUtil;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import dev.px.leapfrog.Util.Render.Color.ColorUtil;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Module;
import net.minecraft.client.util.math.MatrixStack;

import java.awt.Color;
import java.util.*;

@Element.ElementInterface(name = "Module List", description = "Shows all active modules", x = 5, y = 5, anchor = Anchor.TOP_RIGHT)
public class ArrayListElement extends Element {


    @Override
    public void render(MatrixStack matrices, double mouseX, double mouseY, float delta) {

    }
}