package dev.px.leapfrog.Module.Impl.Movement;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.RotationModule;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Setting.Impl.SubMode;
import net.minecraft.util.math.MathHelper;

@Module.ModuleInterface(name = "Anti Aim", type = Type.Movement, description = "Makes you spin")
public class AntiAim extends RotationModule {

    private float yaw;
    private float pitch;

    private float prevYaw, prevPitch;

    public AntiAim() {
        super(50);
    }

    private ModeSetting yawMode = new ModeSetting("Yaw", this)
            .add(new SubMode("Off"))
            .add(new SubMode("Static"))
            .add(new SubMode("Zero"))
            .add(new SubMode("Spin"))
            .add(new SubMode("Jitter"))
            .setDefault("Spin");

    private NumberSetting yawAdd = new NumberSetting("Yaw Add", this, -180.0f, 20.0f, 180.0f, 2,
            () -> !yawMode.getValue().getName().equals("Static") && !yawMode.getValue().getName().equals("Jitter"));

    private NumberSetting spinSpeed = new NumberSetting("Spin Speed", this, 1.0f, 16.0f, 40.0f, 1,
            () -> !yawMode.getValue().getName().equals("Spin"));

    private ModeSetting pitchMode = new ModeSetting("Pitch", this)
            .add(new SubMode("Off"))
            .add(new SubMode("Static"))
            .add(new SubMode("Zero"))
            .add(new SubMode("Up"))
            .add(new SubMode("Down"))
            .add(new SubMode("Jitter"))
            .setDefault("Down");

    private NumberSetting pitchAdd = new NumberSetting("Custom Pitch", this, -90.0f, 20.0f, 90.0f, 2,
            () -> !pitchMode.getValue().getName().equals("Static"));

    private NumberSetting flipTicks = new NumberSetting("Flip Ticks", this, 2, 2, 20, 0,
            () -> !yawMode.getValue().getName().equals("Jitter") && !pitchMode.getValue().getName().equals("Jitter"));

    /**
     * Store initial rotations when enabled
     */
    @Override
    protected void onEnable() {
        if (isNullCheck()) return;

        prevYaw = mc.player.getYaw();
        prevPitch = mc.player.getPitch();
        yaw = prevYaw;
        pitch = prevPitch;
    }

    /**
     * Process rotations on each player tick
     */
    @Subscribe
    public void onTick(PlayerTickEvent event) {
        if (isNullCheck()) return;

        if (mc.options.attackKey.isPressed() || mc.options.useKey.isPressed()) {
            return;
        }

        calculateYaw();
        calculatePitch();

        setRotation(yaw, pitch);
    }

    /**
     * Calculate yaw based on selected mode
     */
    private void calculateYaw() {
        String mode = yawMode.getValue().getName();

        switch (mode) {
            case "Off":
                yaw = mc.player.getYaw();
                break;
            case "Static":
                yaw = mc.player.getYaw() + yawAdd.getValue().floatValue();
                break;
            case "Zero":
                yaw = prevYaw;
                break;
            case "Spin":
                yaw += spinSpeed.getValue().floatValue();
                if (yaw > 360.0f) {
                    yaw -= 360.0f;
                }
                yaw = MathHelper.wrapDegrees(yaw);
                break;
            case "Jitter":
                boolean flip = mc.player.age % flipTicks.getValue().intValue() == 0;
                yaw = mc.player.getYaw() + (flip ? yawAdd.getValue().floatValue() : -yawAdd.getValue().floatValue());
                break;
        }
    }

    /**
     * Calculate pitch based on selected mode
     */
    private void calculatePitch() {
        String mode = pitchMode.getValue().getName();

        switch (mode) {
            case "Off":
                pitch = mc.player.getPitch();
                break;
            case "Static":
                pitch = pitchAdd.getValue().floatValue();
                break;
            case "Zero":
                pitch = prevPitch;
                break;
            case "Up":
                pitch = -90.0f;
                break;
            case "Down":
                pitch = 90.0f;
                break;
            case "Jitter":
                pitch += 30.0f;
                if (pitch > 90.0f) {
                    pitch = -90.0f;
                }
                if (pitch < -90.0f) {
                    pitch = 90.0f;
                }
                break;
        }
    }
}
