package dev.px.leapfrog.Event.Render.Camera;

import dev.px.leapfrog.Event.Event;
import net.minecraft.util.math.Vec3d;

public class RenderCameraPositionEvent extends Event {

    private double lastTickDelta;
    private Vec3d position;

    public RenderCameraPositionEvent(double lastTickDelta, net.minecraft.util.math.Vec3d position) {
        this.lastTickDelta = lastTickDelta;
        this.position = position;
    }

    public double getLastTickDelta() {
        return lastTickDelta;
    }

    public void setLastTickDelta(double lastTickDelta) {
        this.lastTickDelta = lastTickDelta;
    }

    public net.minecraft.util.math.Vec3d getPosition() {
        return position;
    }

    public void setPosition(net.minecraft.util.math.Vec3d position) {
        this.position = position;
    }
}
