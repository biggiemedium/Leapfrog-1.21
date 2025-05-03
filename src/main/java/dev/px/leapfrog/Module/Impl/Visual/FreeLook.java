package dev.px.leapfrog.Module.Impl.Visual;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Input.InputMouseUpdateEvent;
import dev.px.leapfrog.Event.Render.Camera.RenderCameraDistanceEvent;
import dev.px.leapfrog.Event.Render.Camera.RenderCameraRotationEvent;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import net.minecraft.client.option.Perspective;

@Module.ModuleInterface(name = "FreeLook", type = Type.Visual, description = "Allows you to free look in 3rd person")
public class FreeLook extends Module {

    public FreeLook() {

    }

    private float cameraYaw;
    private float cameraPitch;
    private Perspective previousPerspective;
    private boolean wasInThirdPerson;

    private Animation zoomAnimation = new Animation(300, false, Easing.SINE_IN_OUT);

    private NumberSetting zoomDistance = new NumberSetting("Zoom distance", this, 4.0f, 2.0f, 10.0f, 0);

    @Override
    protected void onEnable() {
        if (isNullCheck()) return;

        this.cameraYaw = mc.player.getYaw();
        this.cameraPitch = mc.player.getPitch();

        this.previousPerspective = mc.options.getPerspective();
        this.wasInThirdPerson = previousPerspective != Perspective.FIRST_PERSON;

        if (!this.wasInThirdPerson) {
            mc.options.setPerspective(Perspective.THIRD_PERSON_BACK);
        }

        zoomAnimation.setState(true);
    }

    @Override
    protected void onDisable() {
        zoomAnimation.setState(false);

        if (!this.wasInThirdPerson) {
            mc.options.setPerspective(Perspective.FIRST_PERSON);
        }
    }

    @Subscribe
    public void onMouseUpdate(InputMouseUpdateEvent event) {
        float sensitivity = mc.options.getMouseSensitivity().getValue().floatValue() * 0.6F + 0.2F;
        float multiplier = sensitivity * sensitivity * sensitivity * 8.0F;

        cameraYaw += (float)(event.getDeltaX() * multiplier * 0.15);
        cameraPitch -= (float)(event.getDeltaY() * multiplier * 0.15);

        if (cameraPitch > 90.0F) cameraPitch = 90.0F;
        if (cameraPitch < -90.0F) cameraPitch = -90.0F;

        event.cancel();
    }

    @Subscribe
    public void onCamera(RenderCameraRotationEvent event) {
        if (mc.options.getPerspective() == Perspective.FIRST_PERSON) return;

        event.setYaw(cameraYaw);
        event.setPitch(cameraPitch);
        event.cancel();
    }

    @Subscribe
    public void onCameraDistance(RenderCameraDistanceEvent event) {
        float progress = (float)zoomAnimation.getAnimationFactor();
        float distance = this.zoomDistance.getValue().floatValue() * progress;
        event.setDistance(distance);
        event.cancel();
    }
}
