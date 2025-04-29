package dev.px.leapfrog.Module.api;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Util.Math.Rotations.Rotation;

public class RotationModule extends Module {

    protected int rotation = 100;

    public RotationModule() {
        super();
    }

    public RotationModule(int rotation) {
        super();
        this.rotation = rotation;
    }

    public void setRotation(float yaw, float pitch) {
        Leapfrog.ROTATION.setRotation(new Rotation(getRotationPriority(), yaw, pitch));
    }

    protected void setRotationSilent(float yaw, float pitch) {
        Leapfrog.ROTATION.setRotationSilent(yaw, pitch, true);
    }

    /**
     * Sets client look yaw and pitch
     * @param yaw
     * @param pitch
     */
    protected void setRotationClient(float yaw, float pitch) {
        Leapfrog.ROTATION.setRotationClient(yaw, pitch);
    }

    protected boolean isRotationBlocked() {
        return Leapfrog.ROTATION.isRotationBlocked(getRotationPriority());
    }

    protected int getRotationPriority() {
        return rotation;
    }
}
