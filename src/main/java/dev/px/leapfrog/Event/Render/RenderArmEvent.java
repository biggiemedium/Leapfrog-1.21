package dev.px.leapfrog.Event.Render;

import dev.px.leapfrog.Event.Event;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Arm;

import java.awt.*;

/**
 * Event fired when rendering player arms
 */
public class RenderArmEvent extends Event {

    private final Arm arm;
    private final MatrixStack matrices;

    public RenderArmEvent(Arm arm, MatrixStack matrices) {
        this.arm = arm;
        this.matrices = matrices;
    }

    public Arm getArm() {
        return arm;
    }

    public MatrixStack getMatrices() {
        return matrices;
    }
}
