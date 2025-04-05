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

@Module.ModuleInterface(name = "Anti Aim", type = Type.Movement, description = "Makes you spin")
public class AntiAim extends RotationModule {

    private float yaw;
    private float pitch;

    private float prevYaw, prevPitch;

    public AntiAim() {
        super(50);
    }

    private BooleanSetting yawSetting = new BooleanSetting("Yaw", this, true);
    private ModeSetting yawMode = new ModeSetting("Yaw Mode", this, () -> !yawSetting.getValue())
            .add(new SubMode("Static"))
            .add(new SubMode("Zero"))
            .add(new SubMode("Spin"))
            .add(new SubMode("Jitter"))
            .setDefault("Static");
    private NumberSetting yawAdd = new NumberSetting("Yaw Add", this, 0.0, -180, 180, 2, 
            () -> !yawSetting.getValue() ||  !yawMode.getValue().getName().equalsIgnoreCase("Static") || !yawMode.getValue().getName().equalsIgnoreCase("Jitter"));
    private NumberSetting spinSpeed = new NumberSetting("Spin Speed", this, 16, 0, 30, 0, () -> !yawMode.getValue().getName().equalsIgnoreCase("Spin") || !yawSetting.getValue());

    private BooleanSetting pitchSetting = new BooleanSetting("Pitch", this, false);
    private ModeSetting pitchMode = new ModeSetting("Pitch Mode", this, () -> !pitchSetting.getValue())
            .add(new SubMode("Static"))
            .add(new SubMode("Zero"))
            .add(new SubMode("Up"))
            .add(new SubMode("Down"))
            .add(new SubMode("Jitter"))
            .setDefault("Static");
    private NumberSetting pitchAdd = new NumberSetting("Yaw Add", this, 0.0, -180, 180, 2, () -> !pitchSetting.getValue());
    private NumberSetting flipTicks = new NumberSetting("Flip Ticks", this, 2, 2, 20, 0,
            () -> !yawMode.getValue().getName().equalsIgnoreCase("Jitter") || !pitchSetting.getValue());

    @Override
    protected void onEnable() {
        if(isNullCheck()) return;
        prevYaw = mc.player.getYaw();
        prevPitch = mc.player.getPitch();
    }

    @Subscribe
    public void onTick(PlayerTickEvent event) {
        if(isNullCheck()) return;
        if (mc.options.attackKey.isPressed() || mc.options.useKey.isPressed()) {
            return;
        }
        if(yawSetting.getValue()) {
            yaw = switch (yawMode.getValue().getName()) {
                case "Static" -> mc.player.getYaw() + yawAdd.getValue().floatValue();
                case "Zero" -> prevYaw;
                case "Spin" -> {
                    float spin = yaw + spinSpeed.getValue().floatValue();
                    if (spin > 360.0f) {
                        yield spin - 360.0f;
                    }
                    yield spin;
                }
                case "Jitter" -> mc.player.getYaw() + ((mc.player.age % flipTicks.getValue().intValue() == 0) ?
                        yawAdd.getValue().floatValue() : -yawAdd.getValue().floatValue());
                default -> throw new IllegalStateException("Unexpected value: " + yawMode.getValue().getName());
            };
        }

        if(pitchSetting.getValue()) {
            pitch = switch (pitchMode.getValue().getName()) {
                case "Static" -> pitchAdd.getValue().floatValue();
                case "Zero" -> prevPitch;
                case "UP" -> -90.0f;
                case "Down" -> 90.0f;
                case "Jitter" -> {
                    float jitter = pitch + 30.0f;
                    if (jitter > 90.0f) {
                        yield -90.0f;
                    }
                    if (jitter < -90.0f) {
                        yield 90.0f;
                    }
                    yield jitter;
                }
                default -> throw new IllegalStateException("Unexpected value: " + pitchMode.getValue().getName());
            };
        }

        setRotation(yaw, pitch);
    }

}
