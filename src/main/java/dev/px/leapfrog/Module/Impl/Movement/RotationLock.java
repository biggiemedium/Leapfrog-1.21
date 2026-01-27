package dev.px.leapfrog.Module.Impl.Movement;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Entity.Camera.EntityCameraRotationEvent;
import dev.px.leapfrog.Event.Input.InputMouseUpdateEvent;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Impl.Visual.FreeCam;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.RotationModule;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Setting.Impl.SubMode;
import dev.px.leapfrog.Setting.SettingGroup;
import dev.px.leapfrog.Util.Math.MathUtil;
import net.minecraft.client.option.Perspective;
import net.minecraft.util.math.MathHelper;

@Module.ModuleInterface(name = "Rotation Lock", type = Type.Movement, description = "Locks Yaw And pitch in place")
public class RotationLock extends RotationModule {

    private float lockedYaw, lockedPitch;

    private BooleanSetting yaw = new BooleanSetting("Yaw", this, true);

    // Yaw settings
    private SettingGroup yawGroup = new SettingGroup("Yaw Settings", this, () -> !yaw.getValue());
    private ModeSetting yawMode = new ModeSetting("Yaw Mode", yawGroup, () -> !yaw.getValue())
            .add(new SubMode("Cardinal")) // snaps to nearest 45 degrees ((rotationYaw + 1.0f) / 45.0f) * 45.0f
            .add(new SubMode("Lock"))
            .setDefault("Cardinal");
    private NumberSetting yawLock = new NumberSetting("Yaw Lock", yawGroup, 0, -180, 180, 0,
            () -> !yaw.getValue() || !yawMode.getValue().getName().equalsIgnoreCase("Lock"));


    // Pitch settings
    private BooleanSetting pitch = new BooleanSetting("Pitch", this, true);
    private SettingGroup pitchGroup = new SettingGroup("Pitch Settings", this, () -> !pitch.getValue());
    private ModeSetting pitchMode = new ModeSetting("Pitch Mode", pitchGroup, () -> !pitch.getValue())
            .add(new SubMode("Cardinal")) // snaps to nearest 30 degrees ((rotationYaw + 1.0f) / 30.0f) * 30.0f
            .add(new SubMode("Lock"))
            .setDefault("Cardinal");
    private NumberSetting pitchLock = new NumberSetting("Pitch Lock", pitchGroup, 0, -180, 180, 0,
            () -> !pitch.getValue() || !pitchMode.getValue().getName().equalsIgnoreCase("Lock"));

    @Override
    protected void onEnable() {
        if(isNullCheck()) return;

        this.lockedYaw = mc.player.getYaw();
        this.lockedPitch = mc.player.getPitch();
    }

    @Subscribe
    public void onTick(PlayerTickEvent event) {
        if(yaw.getValue()) {
            switch (yawMode.getValue().getName()) {
                case "Cardinal" -> {
                    this.lockedYaw = Math.round((mc.player.getYaw() + 1f) / 45f) * 45f;
                }
                case "Lock" -> {
                    this.lockedYaw = yawLock.getValue().floatValue();
                }
            }
        }

        if(pitch.getValue()) {
            switch (pitchMode.getValue().getName()) {
                case "Cardinal" -> {
                    this.lockedPitch = Math.round((mc.player.getYaw() + 1f) / 30f) * 30f;
                }
                case "Lock" -> {
                    this.lockedPitch = pitchLock.getValue().floatValue();
                }
            }
        }

        setRotation(lockedYaw, lockedPitch);
    }
}