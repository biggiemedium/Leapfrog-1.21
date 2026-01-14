package dev.px.leapfrog.Event.Render.Shaders;

import dev.px.leapfrog.Event.Event;
import net.minecraft.client.gl.PostEffectProcessor;
import net.minecraft.client.util.math.MatrixStack;
import org.ladysnake.satin.api.managed.ManagedShaderEffect;

public class RenderShaderEvent extends Event {

    private final MatrixStack matrices;
    private final float tickDelta;

    /**
     * @param matrices
     */
    public RenderShaderEvent(MatrixStack matrices, float tickDelta) {
        this.matrices = matrices;
        this.tickDelta = tickDelta;
    }

    /**
     * @return
     */
    public MatrixStack getMatrices() {
        return matrices;
    }

    /**
     * @return
     */
    public float getTickDelta() {
        return tickDelta;
    }

    public static class BlockEntities extends RenderShaderEvent {
        /**
         * @param matrices
         * @param tickDelta
         */
        public BlockEntities(MatrixStack matrices, float tickDelta)
        {
            super(matrices, tickDelta);
        }
    }

}
