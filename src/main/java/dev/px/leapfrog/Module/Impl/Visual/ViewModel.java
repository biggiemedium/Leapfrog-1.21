package dev.px.leapfrog.Module.Impl.Visual;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Render.Entity.RenderHandEvent;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;

/**
 * Adjusts the model view of held items by modifying position, rotation, and scale.
 * Provides separate configuration for main hand and off hand.
 */
@Module.ModuleInterface(name = "View Model", type = Type.Visual, description = "Adjust the way items look")
public class ViewModel extends Module {

    public static float lastMainHandXRotation = 0.0f;
    public static float lastMainHandYRotation = 0.0f;
    public static float lastOffHandXRotation = 0.0f;
    public static float lastOffHandYRotation = 0.0f;

    private final BooleanSetting separateHands = new BooleanSetting("Separate Hands", this, true);

    /**
     * Main hand settings
     */
    private final NumberSetting mainX = new NumberSetting("Main X", this, 1.2f, -3.0f, 6.0f, 2);
    private final NumberSetting mainY = new NumberSetting("Main Y", this, -0.95f, -3.0f, 3.0f, 2);
    private final NumberSetting mainZ = new NumberSetting("Main Z", this, -1.45f, -5.0f, 5.0f, 2);

    private final NumberSetting mainXRotation = new NumberSetting("Main X Rotation", this, 0.0f, 0.0f, 360.0f, 2);
    private final NumberSetting mainYRotation = new NumberSetting("Main Y Rotation", this, 0.0f, 0.0f, 360.0f, 2);
    private final NumberSetting mainZRotation = new NumberSetting("Main Z Rotation", this, 0.0f, 0.0f, 360.0f, 2);

    private final NumberSetting mainScaleX = new NumberSetting("Main Scale X", this, 1.0f, 0.1f, 3.0f, 2);
    private final NumberSetting mainScaleY = new NumberSetting("Main Scale Y", this, 1.0f, 0.1f, 3.0f, 2);
    private final NumberSetting mainScaleZ = new NumberSetting("Main Scale Z", this, 1.0f, 0.1f, 3.0f, 2);

    /**
     * Off hand settings - hidden when separate hands is disabled
     */
    private final NumberSetting offX = new NumberSetting("Off X", this, 1.2f, -3.0f, 6.0f, 2,
            () -> !separateHands.getValue());
    private final NumberSetting offY = new NumberSetting("Off Y", this, -0.95f, -3.0f, 3.0f, 2,
            () -> !separateHands.getValue());
    private final NumberSetting offZ = new NumberSetting("Off Z", this, -1.45f, -5.0f, 5.0f, 2,
            () -> !separateHands.getValue());

    private final NumberSetting offXRotation = new NumberSetting("Off X Rotation", this, 0.0f, 0.0f, 360.0f, 2,
            () -> !separateHands.getValue());
    private final NumberSetting offYRotation = new NumberSetting("Off Y Rotation", this, 0.0f, 0.0f, 360.0f, 2,
            () -> !separateHands.getValue());
    private final NumberSetting offZRotation = new NumberSetting("Off Z Rotation", this, 0.0f, 0.0f, 360.0f, 2,
            () -> !separateHands.getValue());

    private final NumberSetting offScaleX = new NumberSetting("Off Scale X", this, 1.0f, 0.1f, 3.0f, 2,
            () -> !separateHands.getValue());
    private final NumberSetting offScaleY = new NumberSetting("Off Scale Y", this, 1.0f, 0.1f, 3.0f, 2,
            () -> !separateHands.getValue());
    private final NumberSetting offScaleZ = new NumberSetting("Off Scale Z", this, 1.0f, 0.1f, 3.0f, 2,
            () -> !separateHands.getValue());

    @Subscribe
    public void onRenderHandItem(RenderHandEvent event) {
        if (isNullCheck()) return;
        if (event.isPlayerActive()) return;

        if (separateHands.getValue()) {
            if (event.isMainHand()) {
                applyMainHandSettings(event);
            } else {
                applyOffHandSettings(event);
            }
        } else {
            applyMainHandSettings(event);
        }
    }

    /**
     * Applies main hand settings to the event
     */
    private void applyMainHandSettings(RenderHandEvent event) {
        event.setXOffset(mainX.getValue().floatValue());
        event.setYOffset(mainY.getValue().floatValue());
        event.setZOffset(mainZ.getValue().floatValue());

        event.setRotationPointX(0.0f);
        event.setRotationPointY(0.0f);
        event.setRotationPointZ(0.0f);

        lastMainHandXRotation = mainXRotation.getValue().floatValue();
        lastMainHandYRotation = mainYRotation.getValue().floatValue();
        event.setAngle(mainZRotation.getValue().floatValue());

        event.setScaleX(mainScaleX.getValue().floatValue());
        event.setScaleY(mainScaleY.getValue().floatValue());
        event.setScaleZ(mainScaleZ.getValue().floatValue());
    }

    /**
     * Applies off hand settings to the event
     */
    private void applyOffHandSettings(RenderHandEvent event) {
        event.setXOffset(offX.getValue().floatValue());
        event.setYOffset(offY.getValue().floatValue());
        event.setZOffset(offZ.getValue().floatValue());

        event.setRotationPointX(0.0f);
        event.setRotationPointY(0.0f);
        event.setRotationPointZ(0.0f);

        lastOffHandXRotation = offXRotation.getValue().floatValue();
        lastOffHandYRotation = offYRotation.getValue().floatValue();
        event.setAngle(offZRotation.getValue().floatValue());

        event.setScaleX(offScaleX.getValue().floatValue());
        event.setScaleY(offScaleY.getValue().floatValue());
        event.setScaleZ(offScaleZ.getValue().floatValue());
    }
}