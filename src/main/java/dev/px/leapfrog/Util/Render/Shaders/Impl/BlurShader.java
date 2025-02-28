package dev.px.leapfrog.Util.Render.Shaders.Impl;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.px.leapfrog.Util.Global;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import org.ladysnake.satin.api.managed.ManagedCoreShader;
import org.ladysnake.satin.api.managed.ShaderEffectManager;
import org.ladysnake.satin.api.managed.uniform.Uniform1f;
import org.ladysnake.satin.api.managed.uniform.Uniform2f;
import org.ladysnake.satin.api.managed.uniform.Uniform4f;

import java.awt.Color;

public class BlurShader implements Global {

    private Uniform2f uSize;
    private Uniform2f uLocation;
    private Uniform2f inputResolution;
    private Uniform1f radius;
    private Uniform1f quality;
    private Uniform1f brightness;
    private Uniform4f color1;

    public static final ManagedCoreShader BLUR_SHADER = ShaderEffectManager.getInstance()
            .manageCoreShader(Identifier.of("leapfrog", "blur"), VertexFormats.POSITION);

    public BlurShader() {
        setup();
    }

    public void setParameters(float x, float y, float width, float height, float r, float alpha, float blurQuality, float blurBrightness) {
        float scaleFactor = (float) mc.getWindow().getScaleFactor();

        // Set location and size
        radius.set(r * scaleFactor);
        uLocation.set(x * scaleFactor, -y * scaleFactor + mc.getWindow().getScaledHeight() * scaleFactor - height * scaleFactor);
        uSize.set(width * scaleFactor, height * scaleFactor);

        // Set blur specific parameters
        quality.set(blurQuality);
        brightness.set(blurBrightness);
        inputResolution.set(mc.getWindow().getWidth(), mc.getWindow().getHeight());

        // Set color (can be used for tinting the blur)
        color1.set(1.0f, 1.0f, 1.0f, alpha);
    }

    public void setParameters(float x, float y, float width, float height, float r, float alpha, float blurQuality, float blurBrightness, Color tint) {
        float scaleFactor = (float) mc.getWindow().getScaleFactor();

        // Set location and size
        radius.set(r * scaleFactor);
        uLocation.set(x * scaleFactor, -y * scaleFactor + mc.getWindow().getScaledHeight() * scaleFactor - height * scaleFactor);
        uSize.set(width * scaleFactor, height * scaleFactor);

        // Set blur specific parameters
        quality.set(blurQuality);
        brightness.set(blurBrightness);
        inputResolution.set(mc.getWindow().getWidth(), mc.getWindow().getHeight());

        // Set color with custom tint
        color1.set(
                tint.getRed() / 255f,
                tint.getGreen() / 255f,
                tint.getBlue() / 255f,
                alpha
        );
    }

    public void use() {
        RenderSystem.setShader(BLUR_SHADER::getProgram);
    }

    protected void setup() {
        // Initialize all uniforms
        color1 = BLUR_SHADER.findUniform4f("color1");
        radius = BLUR_SHADER.findUniform1f("radius");
        uLocation = BLUR_SHADER.findUniform2f("uLocation");
        uSize = BLUR_SHADER.findUniform2f("uSize");
        quality = BLUR_SHADER.findUniform1f("Quality");
        brightness = BLUR_SHADER.findUniform1f("Brightness");
        inputResolution = BLUR_SHADER.findUniform2f("InputResolution");
    }
}