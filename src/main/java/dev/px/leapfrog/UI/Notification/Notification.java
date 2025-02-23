package dev.px.leapfrog.UI.Notification;

import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;

public class Notification {

    private String name;
    private String content;
    private NotificationType type;

    private Vec2d position;
    private Vec2d size;
    private Animation slideAnimation;
    private boolean demo;


    public Notification withName(String name) {
        this.name = name;
        return this;
    }

    public Notification withContent(String content) {
        this.content = content;
        return this;
    }

    public Notification withType(NotificationType type) {
        this.type = type;
        return this;
    }

    public Notification isDemo(boolean value) {
        this.demo = demo;
        return this;
    }

    public Notification build() {
        this.slideAnimation = new Animation(200, false, Easing.SINE_OUT);
        this.position = new Vec2d(0, 0);
        this.size = new Vec2d(0, 0);
        return this;
    }
}
