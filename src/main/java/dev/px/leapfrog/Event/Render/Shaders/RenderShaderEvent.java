package dev.px.leapfrog.Event.Render.Shaders;

import dev.px.leapfrog.Event.Event;
import net.minecraft.client.gl.PostEffectProcessor;
import org.ladysnake.satin.api.managed.ManagedShaderEffect;

public class RenderShaderEvent extends Event {

    private final ManagedShaderEffect shader;
    private final String shaderName;
    private final float tickDelta;
    private final PostEffectProcessor processor;

    public RenderShaderEvent(ManagedShaderEffect shader, String shaderName, float tickDelta) {
        this.shader = shader;
        this.shaderName = shaderName;
        this.tickDelta = tickDelta;
        this.processor = shader.getShaderEffect();
    }

    /**
     * Gets the shader effect being rendered
     */
    public ManagedShaderEffect getShader() {
        return shader;
    }

    /**
     * Gets the shader name
     */
    public String getShaderName() {
        return shaderName;
    }

    /**
     * Gets the tick delta
     */
    public float getTickDelta() {
        return tickDelta;
    }

    /**
     * Gets the post effect processor
     */
    public PostEffectProcessor getProcessor() {
        return processor;
    }

}
