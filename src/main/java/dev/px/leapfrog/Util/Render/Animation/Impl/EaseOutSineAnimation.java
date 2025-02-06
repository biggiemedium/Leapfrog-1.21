package dev.px.leapfrog.Util.Render.Animation.Impl;

import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Direction;

public class EaseOutSineAnimation extends Animation {

    public EaseOutSineAnimation(int ms, double endPoint) {
        super(ms, endPoint);
    }

    public EaseOutSineAnimation(int ms, double endPoint, Direction direction) {
        super(ms, endPoint, direction);
    }

    @Override
    protected boolean correctOutput() {
        return true;
    }

    @Override
    protected double getEquation(double x) {
        return Math.sin(x * (Math.PI / 2));
    }

}
