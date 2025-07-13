package dev.px.leapfrog.Module.Impl.Movement.scaffold.tower;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Event;
import dev.px.leapfrog.Event.Player.Movement.PlayerMotionEvent;
import dev.px.leapfrog.Module.Impl.Movement.Scaffold;
import dev.px.leapfrog.Setting.Mode;
import dev.px.leapfrog.Util.Game.Entity.PlayerUtil;
import net.minecraft.util.math.Vec3d;

public class AirTower extends Mode<Scaffold> {

    /**
     * Constructs a new Mode with the given name and parent.
     *
     * @param name   The name of the mode.
     * @param parent The parent object or module associated with this mode.
     */
    public AirTower(String name, Scaffold parent) {
        super(name, parent);
    }

    @Subscribe
    public void onMotion(PlayerMotionEvent event) {
        if (isNullCheck()) return;
        if (event.getStage() == Event.Stage.Pre) {
            if (mc.options.jumpKey.isPressed() && mc.player.isOnGround() && (mc.player.age % 2 == 0) && PlayerUtil.blockNear(2)) {
                final Vec3d velocity = mc.player.getVelocity();
                mc.player.setVelocity(velocity.x, 0.42f, velocity.z);
                event.setOnGround(true);
                //  mc.player.jump();
            }
        }
    }
}
