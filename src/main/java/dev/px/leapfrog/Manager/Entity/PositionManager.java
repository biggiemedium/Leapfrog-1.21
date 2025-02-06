package dev.px.leapfrog.Manager.Entity;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Player.PlayerMotionEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec3d;

public class PositionManager implements Global {

    private Vec3d position;
    private Vec2d rotations;
    private boolean onGround;

    public PositionManager() {
        Leapfrog.EVENT_BUS.register(this);
        this.position = new Vec3d(0, 0, 0);
        this.rotations = new Vec2d(0, 0);
        this.onGround = false;
    }

    @Subscribe
    public void onMotionUpdate(PlayerMotionEvent event) {
        if(mc.player == null || mc.world == null) return;

        this.update(event.x, event.y, event.z, event.getYaw(), event.getPitch(), event.isOnGround());
    }

    public void update(double x, double y, double z, float yaw, float pitch, boolean onGround) {
        this.position.x = x;
        this.position.y = y;
        this.position.z = z;
        this.rotations.x = yaw;
        this.rotations.y = pitch;
        this.onGround = onGround;
    }

}
