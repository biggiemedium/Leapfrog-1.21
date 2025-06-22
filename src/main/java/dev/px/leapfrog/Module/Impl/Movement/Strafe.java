package dev.px.leapfrog.Module.Impl.Movement;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Player.Movement.PlayerStrafeEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Impl.Combat.Velocity;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Setting.Mode;
import dev.px.leapfrog.Util.Math.MovementUtil;
import net.minecraft.util.math.MathHelper;

@Module.ModuleInterface(name = "Strafe", type = Type.Movement, description = "Lets you have better control over movement")
public class Strafe extends Module {

    private NumberSetting slowdownMultiplier = new NumberSetting("Multiplier", this, 1, 0.8, 1.1, 2);

    @Subscribe
    public void onVelocityUpdate(PlayerStrafeEvent event) {
        if(isNullCheck()) return;
        if(Leapfrog.MODULE.isModuleToggled(Speed.class)) return;
        this.strafe(this.speed() * slowdownMultiplier.getValue().floatValue());
    }

    public void strafe(final double speed) {
        if (!MovementUtil.isMoving()) {
            return;
        }

        final double yaw = MovementUtil.direction();
        MovementUtil.setMotionXYZ(-MathHelper.sin((float) yaw) * speed, MathHelper.cos((float) yaw) * speed);
    }

    public double speed() {
        return Math.hypot(mc.player.getVelocity().x, mc.player.getVelocity().z);
    }
}
