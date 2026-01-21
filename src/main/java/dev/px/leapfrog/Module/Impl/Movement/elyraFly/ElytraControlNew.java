package dev.px.leapfrog.Module.Impl.Movement.elyraFly;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Player.Movement.PlayerTravelEvent;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Impl.Movement.ElytraFly;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Setting.Mode;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * @author Shoreline
 */
public class ElytraControlNew extends Mode<ElytraFly> {

    /**
     * Constructs a new Mode with the given name and parent.
     *
     * @param name   The name of the mode.
     * @param parent The parent object or module associated with this mode.
     */
    public ElytraControlNew(String name, ElytraFly parent) {
        super(name, parent);
    }

    private NumberSetting speed = new NumberSetting("Speed", this, 2.5, 0.1, 8.0, 1);
    private NumberSetting vSpeed = new NumberSetting("Vertical Speed", this, 1, 0.1, 4.0, 1);

    @Subscribe
    public void onTick(PlayerTickEvent event) {
        float yaw = this.getSprintYaw(mc.player.getYaw());
        getParent().setRotation(yaw, getControlPitch());
    }

    @Subscribe
    public void onTravel(PlayerTravelEvent event) {
        if (!mc.player.isFallFlying()) {
            return;
        }
        event.cancel();
        float forward = mc.player.input.movementForward;
        float side = mc.player.input.movementSideways;
        float yaw = Leapfrog.ROTATION.isRotating() ? Leapfrog.ROTATION.getRotationYaw() : mc.player.getYaw();
        if (forward != 0.0f) {
            if (side > 0.0f) {
                yaw += forward > 0.0f ? -45.0f : 45.0f;
            }
            else if (side < 0.0f) {
                yaw += forward > 0.0f ? 45.0f : -45.0f;
            }
            side = 0.0f;
            if (forward > 0.0f) {
                forward = 1.0f;
            }
            else if (forward < 0.0f) {
                forward = -1.0f;
            }
        }
        final double sin = Math.sin(Math.toRadians(yaw + 90.0f));
        final double cos = Math.cos(Math.toRadians(yaw + 90.0f));
        final double rx = forward * speed.getValue().floatValue() * cos + side * speed.getValue().floatValue() * sin;
        final double rz = forward * speed.getValue().floatValue() * sin - side * speed.getValue().floatValue() * cos;
        if (forward == 0.0f && side == 0.0f) {
            mc.player.setVelocity(new Vec3d( 0, mc.player.getVelocity().y, 0));
        }
        else {
            mc.player.setVelocity(new Vec3d(rx, 0, rz));
        }
        mc.player.setVelocity(new Vec3d(mc.player.getVelocity().x, 0, mc.player.getVelocity().z));
        if (mc.options.jumpKey.isPressed()) {
            mc.player.setVelocity(new Vec3d(mc.player.getVelocity().x, vSpeed.getValue().floatValue(), mc.player.getVelocity().z));
        } else if (mc.options.sneakKey.isPressed()) {
            mc.player.setVelocity(new Vec3d(mc.player.getVelocity().x, -vSpeed.getValue().floatValue(), mc.player.getVelocity().z));
        }
    }

    public float getControlPitch() {
        if (mc.options.jumpKey.isPressed() && !mc.options.sneakKey.isPressed()) {
            return -50.0f;
        }
        else if (mc.options.sneakKey.isPressed() && !mc.options.jumpKey.isPressed()) {
            return 50.0f;
        }
        return 0.1f;
    }

    public float getSprintYaw(float yaw) {
        boolean forward = mc.options.forwardKey.isPressed();
        boolean backward = mc.options.backKey.isPressed();
        boolean left = mc.options.leftKey.isPressed();
        boolean right = mc.options.rightKey.isPressed();
        if (forward && !backward) {
            if (left && !right) {
                yaw -= 45.0f;
            }
            else if (right && !left) {
                yaw += 45.0f;
            }
        }
        else if (backward && !forward) {
            yaw += 180.0f;
            if (left && !right) {
                yaw += 45.0f;
            }
            else if (right && !left)
            {
                yaw -= 45.0f;
            }
        }
        else if (left && !right) {
            yaw -= 90.0f;
        }
        else if (right && !left) {
            yaw += 90.0f;
        }
        return MathHelper.wrapDegrees(yaw);
    }
}
