package dev.px.leapfrog.Util.Render.Shaders;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gl.Framebuffer;

/**
 * @author Shoreline Client
 */
public class ShaderFrameBuffer extends Framebuffer {

    public ShaderFrameBuffer(int width, int height) {
        super(false);
        RenderSystem.assertOnRenderThreadOrInit();
        resize(width, height, true);
        setClearColor(0.0f, 0.0f, 0.0f, 0.0f);
    }

}
