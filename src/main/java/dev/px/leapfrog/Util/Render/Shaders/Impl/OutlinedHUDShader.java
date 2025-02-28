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

public class OutlinedHUDShader implements Global {

    private Uniform2f uSize;
    private Uniform2f uLocation;
    private Uniform1f radius;
    private Uniform1f glowSize;
    private Uniform1f glowAlpha;
    private Uniform1f blendStrength;
    private Uniform4f color1;
    private Uniform4f color2;
    private Uniform4f color3;
    private Uniform4f color4;

    public static final ManagedCoreShader OUTLINED_HUD_SHADER = ShaderEffectManager.getInstance()
            .manageCoreShader(Identifier.of("leapfrog", "outlinedhud"), VertexFormats.POSITION);

    public OutlinedHUDShader() {
        setup();
    }

    public void setParameters(float x, float y, float width, float height, float cornerRadius,
                              float glow, float alpha, float blend, Color c1, Color c2, Color c3, Color c4) {
        float scaleFactor = (float) mc.getWindow().getScaleFactor();

        uLocation.set(x * scaleFactor,
                -y * scaleFactor + mc.getWindow().getScaledHeight() * scaleFactor - height * scaleFactor);
        uSize.set(width * scaleFactor, height * scaleFactor);
        radius.set(cornerRadius * scaleFactor);
        glowSize.set(glow);
        glowAlpha.set(alpha);
        blendStrength.set(blend);

        color1.set(c1.getRed() / 255f, c1.getGreen() / 255f, c1.getBlue() / 255f, c1.getAlpha() / 255f);
        color2.set(c2.getRed() / 255f, c2.getGreen() / 255f, c2.getBlue() / 255f, c2.getAlpha() / 255f);
        color3.set(c3.getRed() / 255f, c3.getGreen() / 255f, c3.getBlue() / 255f, c3.getAlpha() / 255f);
        color4.set(c4.getRed() / 255f, c4.getGreen() / 255f, c4.getBlue() / 255f, c4.getAlpha() / 255f);
    }

    public void use() {
        RenderSystem.setShader(OUTLINED_HUD_SHADER::getProgram);
    }

    protected void setup() {
        color1 = OUTLINED_HUD_SHADER.findUniform4f("color1");
        color2 = OUTLINED_HUD_SHADER.findUniform4f("color2");
        color3 = OUTLINED_HUD_SHADER.findUniform4f("color3");
        color4 = OUTLINED_HUD_SHADER.findUniform4f("color4");
        radius = OUTLINED_HUD_SHADER.findUniform1f("radius");
        glowSize = OUTLINED_HUD_SHADER.findUniform1f("glowSize");
        glowAlpha = OUTLINED_HUD_SHADER.findUniform1f("glowAlpha");
        blendStrength = OUTLINED_HUD_SHADER.findUniform1f("blendStrength");
        uLocation = OUTLINED_HUD_SHADER.findUniform2f("uLocation");
        uSize = OUTLINED_HUD_SHADER.findUniform2f("uSize");
    }
}