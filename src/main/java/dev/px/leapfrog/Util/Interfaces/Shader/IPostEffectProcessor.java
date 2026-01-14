package dev.px.leapfrog.Util.Interfaces.Shader;

import net.minecraft.client.gl.Framebuffer;

/**
 * @author Shoreline Client
 */
public interface IPostEffectProcessor {

    void overwriteBuffer(String name, Framebuffer buffer);

}
