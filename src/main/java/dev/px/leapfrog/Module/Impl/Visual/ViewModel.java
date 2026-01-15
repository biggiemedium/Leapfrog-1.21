package dev.px.leapfrog.Module.Impl.Visual;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;

/**
 * Adjusts the model view of held items by modifying position, rotation, and scale.
 * When separate hands is enabled, provides individual control for each hand.
 * When disabled, one set of controls affects both hands.
 */
@Module.ModuleInterface(name = "View Model", type = Type.Visual, description = "Adjust the way items look")
public class ViewModel extends Module {

    private final BooleanSetting separateHands = new BooleanSetting("Separate Hands", this, false);

    /**
     * Swing settings that affect the natural swinging motion of held items
     */
    private final NumberSetting swingSpeed = new NumberSetting("Swing Speed", this, 1.0f, 0.1f, 5.0f, 2);
    private final NumberSetting swingRotation = new NumberSetting("Swing Rotation", this, 1.0f, 0.0f, 3.0f, 2);

    /**
     * Main hand / Both hands position settings (when separate hands is disabled, these control both hands)
     */
    private final NumberSetting mainX = new NumberSetting("X", this, 0.0f, -3.0f, 6.0f, 2);
    private final NumberSetting mainY = new NumberSetting("Y", this, 0.0f, -3.0f, 3.0f, 2);
    private final NumberSetting mainZ = new NumberSetting("Z", this, 0.0f, -5.0f, 5.0f, 2);

    /**
     * Main hand / Both hands rotation settings
     */
    private final NumberSetting mainXRotation = new NumberSetting("X Rotation", this, 0.0f, -180.0f, 180.0f, 2);
    private final NumberSetting mainYRotation = new NumberSetting("Y Rotation", this, 0.0f, -180.0f, 180.0f, 2);
    private final NumberSetting mainZRotation = new NumberSetting("Z Rotation", this, 0.0f, -180.0f, 180.0f, 2);

    /**
     * Main hand / Both hands scale settings
     */
    private final NumberSetting mainScaleX = new NumberSetting("Scale X", this, 1.0f, 0.1f, 3.0f, 2);
    private final NumberSetting mainScaleY = new NumberSetting("Scale Y", this, 1.0f, 0.1f, 3.0f, 2);
    private final NumberSetting mainScaleZ = new NumberSetting("Scale Z", this, 1.0f, 0.1f, 3.0f, 2);

    /**
     * Off hand specific position settings - only visible when separate hands is enabled
     */
    private final NumberSetting offX = new NumberSetting("Off X", this, 0.0f, -3.0f, 6.0f, 2,
            () -> !separateHands.getValue());
    private final NumberSetting offY = new NumberSetting("Off Y", this, 0.0f, -3.0f, 3.0f, 2,
            () -> !separateHands.getValue());
    private final NumberSetting offZ = new NumberSetting("Off Z", this, 0.0f, -5.0f, 5.0f, 2,
            () -> !separateHands.getValue());

    /**
     * Off hand specific rotation settings - only visible when separate hands is enabled
     */
    private final NumberSetting offXRotation = new NumberSetting("Off X Rotation", this, 0.0f, -180.0f, 180.0f, 2,
            () -> !separateHands.getValue());
    private final NumberSetting offYRotation = new NumberSetting("Off Y Rotation", this, 0.0f, -180.0f, 180.0f, 2,
            () -> !separateHands.getValue());
    private final NumberSetting offZRotation = new NumberSetting("Off Z Rotation", this, 0.0f, -180.0f, 180.0f, 2,
            () -> !separateHands.getValue());

    /**
     * Off hand specific scale settings - only visible when separate hands is enabled
     */
    private final NumberSetting offScaleX = new NumberSetting("Off Scale X", this, 1.0f, 0.1f, 3.0f, 2,
            () -> !separateHands.getValue());
    private final NumberSetting offScaleY = new NumberSetting("Off Scale Y", this, 1.0f, 0.1f, 3.0f, 2,
            () -> !separateHands.getValue());
    private final NumberSetting offScaleZ = new NumberSetting("Off Scale Z", this, 1.0f, 0.1f, 3.0f, 2,
            () -> !separateHands.getValue());

    /**
     * Gets the translation values for the specified hand
     * If separate hands is disabled, both hands use the main hand values
     */
    public float[] getTranslation(boolean isMainHand) {
        if (!this.isToggled()) return new float[]{0f, 0f, 0f};

        if (separateHands.getValue() && !isMainHand) {
            return new float[]{
                    offX.getValue().floatValue(),
                    offY.getValue().floatValue(),
                    offZ.getValue().floatValue()
            };
        }
        return new float[]{
                mainX.getValue().floatValue(),
                mainY.getValue().floatValue(),
                mainZ.getValue().floatValue()
        };
    }

    /**
     * Gets the rotation values for the specified hand
     * If separate hands is disabled, both hands use the main hand values
     */
    public float[] getRotation(boolean isMainHand) {
        if (!this.isToggled()) return new float[]{0f, 0f, 0f};

        if (separateHands.getValue() && !isMainHand) {
            return new float[]{
                    offXRotation.getValue().floatValue(),
                    offYRotation.getValue().floatValue(),
                    offZRotation.getValue().floatValue()
            };
        }
        return new float[]{
                mainXRotation.getValue().floatValue(),
                mainYRotation.getValue().floatValue(),
                mainZRotation.getValue().floatValue()
        };
    }

    /**
     * Gets the scale values for the specified hand
     * If separate hands is disabled, both hands use the main hand values
     */
    public float[] getScale(boolean isMainHand) {
        if (!this.isToggled()) return new float[]{1f, 1f, 1f};

        if (separateHands.getValue() && !isMainHand) {
            return new float[]{
                    offScaleX.getValue().floatValue(),
                    offScaleY.getValue().floatValue(),
                    offScaleZ.getValue().floatValue()
            };
        }
        return new float[]{
                mainScaleX.getValue().floatValue(),
                mainScaleY.getValue().floatValue(),
                mainScaleZ.getValue().floatValue()
        };
    }

    /**
     * Gets the swing speed multiplier
     */
    public float getSwingSpeed() {
        return this.isToggled() ? swingSpeed.getValue().floatValue() : 1.0f;
    }

    /**
     * Gets the swing rotation multiplier
     */
    public float getSwingRotation() {
        return this.isToggled() ? swingRotation.getValue().floatValue() : 1.0f;
    }
}