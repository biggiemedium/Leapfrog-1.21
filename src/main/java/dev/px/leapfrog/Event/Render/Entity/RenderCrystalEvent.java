package dev.px.leapfrog.Event.Render.Entity;

import dev.px.leapfrog.Event.Event;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.decoration.EndCrystalEntity;

public class RenderCrystalEvent extends Event {

    private EndCrystalEntity endCrystalEntity;
    private float f;
    private float g;
    private MatrixStack matrixStack;
    private int i;
    private ModelPart core;
    private ModelPart frame;
    private ModelPart bottom;

    public RenderCrystalEvent(EndCrystalEntity endCrystalEntity, float f, float g, MatrixStack matrixStack, int i, ModelPart core, ModelPart frame, ModelPart bottom) {
        this.endCrystalEntity = endCrystalEntity;
        this.f = f;
        this.g = g;
        this.matrixStack = matrixStack;
        this.i = i;
        this.core = core;
        this.frame = frame;
        this.bottom = bottom;
    }

    public EndCrystalEntity getEndCrystalEntity() {
        return endCrystalEntity;
    }

    public void setEndCrystalEntity(EndCrystalEntity endCrystalEntity) {
        this.endCrystalEntity = endCrystalEntity;
    }

    public float getF() {
        return f;
    }

    public void setF(float f) {
        this.f = f;
    }

    public float getG() {
        return g;
    }

    public void setG(float g) {
        this.g = g;
    }

    public MatrixStack getMatrixStack() {
        return matrixStack;
    }

    public void setMatrixStack(MatrixStack matrixStack) {
        this.matrixStack = matrixStack;
    }

    public int getI() {
        return i;
    }

    public void setI(int i) {
        this.i = i;
    }

    public ModelPart getCore() {
        return core;
    }

    public void setCore(ModelPart core) {
        this.core = core;
    }

    public ModelPart getFrame() {
        return frame;
    }

    public void setFrame(ModelPart frame) {
        this.frame = frame;
    }

    public ModelPart getBottom() {
        return bottom;
    }

    public void setBottom(ModelPart bottom) {
        this.bottom = bottom;
    }
}
