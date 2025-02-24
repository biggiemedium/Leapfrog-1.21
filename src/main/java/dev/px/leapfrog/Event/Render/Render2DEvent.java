package dev.px.leapfrog.Event.Render;

import dev.px.leapfrog.Event.Event;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;

public class Render2DEvent extends Event {

    private DrawContext context;
    private float delta;

    public Render2DEvent(DrawContext context, float partialTicks) {
        this.context = context;
        this.delta = partialTicks;
    }

    public DrawContext getContext() {
        return context;
    }

    public void setContext(DrawContext context) {
        this.context = context;
    }

    public float getDelta() {
        return delta;
    }

    public void setDelta(float delta) {
        this.delta = delta;
    }
}