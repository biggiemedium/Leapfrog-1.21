package dev.px.leapfrog.Util.Render.Shaders.Impl;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Render.Color.ColorUtil;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import org.ladysnake.satin.api.managed.ManagedCoreShader;
import org.ladysnake.satin.api.managed.ShaderEffectManager;
import org.ladysnake.satin.api.managed.uniform.Uniform1f;
import org.ladysnake.satin.api.managed.uniform.Uniform2f;
import org.ladysnake.satin.api.managed.uniform.Uniform4f;

import java.awt.Color;

public class HUDShader implements Global {

    private Uniform2f uSize;
    private Uniform2f uSize2;
    private Uniform2f uLocation;
    private Uniform1f radius;
    private Uniform1f blend;
    private Uniform1f alpha;
    private Uniform1f outline;
    private Uniform1f glow;
    private Uniform4f color1;
    private Uniform4f color2;
    private Uniform4f color3;
    private Uniform4f color4;

    public static final ManagedCoreShader HUD_SHADER = ShaderEffectManager.getInstance()
            .manageCoreShader(Identifier.of("leapfrog", "hud"), VertexFormats.POSITION);

    public HUDShader() {
        setup();
    }

    public void setParameters(float x, float y, float width, float height, float width2, float height2,
                              float r, float blendAmount, float alphaAmount, float outlineWidth, float glowAmount,
                              Color c1, Color c2, Color c3, Color c4) {
        float scaleFactor = (float) mc.getWindow().getScaleFactor();

        // Set location and sizes
        radius.set(r * scaleFactor);
        uLocation.set(x * scaleFactor, -y * scaleFactor + mc.getWindow().getScaledHeight() * scaleFactor - height * scaleFactor);
        uSize.set(width * scaleFactor, height * scaleFactor);
        uSize2.set(width2 * scaleFactor, height2 * scaleFactor);

        // Set effect parameters
        blend.set(blendAmount);
        alpha.set(alphaAmount);
        outline.set(outlineWidth);
        glow.set(glowAmount);

        // Set colors
        color1.set(c1.getRed() / 255f, c1.getGreen() / 255f, c1.getBlue() / 255f, c1.getAlpha() / 255f);
        color2.set(c2.getRed() / 255f, c2.getGreen() / 255f, c2.getBlue() / 255f, c2.getAlpha() / 255f);
        color3.set(c3.getRed() / 255f, c3.getGreen() / 255f, c3.getBlue() / 255f, c3.getAlpha() / 255f);
        color4.set(c4.getRed() / 255f, c4.getGreen() / 255f, c4.getBlue() / 255f, c4.getAlpha() / 255f);
    }

    public void setParameters(float x, float y, float width, float height, float r, float alpha) {
        Color[] colors = ColorUtil.getClientColorInterpolation();
        setParameters(x, y, width, height, width, height, r, 1.5f, alpha, 1.0f, 0.5f,
                colors[0], colors[1], colors[2], colors[3]);
    }

    public void use() {
        RenderSystem.setShader(HUD_SHADER::getProgram);
    }

    protected void setup() {
        color1 = HUD_SHADER.findUniform4f("color1");
        color2 = HUD_SHADER.findUniform4f("color2");
        color3 = HUD_SHADER.findUniform4f("color3");
        color4 = HUD_SHADER.findUniform4f("color4");
        radius = HUD_SHADER.findUniform1f("radius");
        uLocation = HUD_SHADER.findUniform2f("uLocation");
        uSize = HUD_SHADER.findUniform2f("uSize");
        uSize2 = HUD_SHADER.findUniform2f("uSize2");
        blend = HUD_SHADER.findUniform1f("blend");
        alpha = HUD_SHADER.findUniform1f("alpha");
        outline = HUD_SHADER.findUniform1f("outline");
        glow = HUD_SHADER.findUniform1f("glow");
    }

}
