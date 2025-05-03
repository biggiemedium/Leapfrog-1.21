package dev.px.leapfrog.Util.Render.Shaders.API;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.px.leapfrog.Util.Global;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.PostEffectProcessor;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import org.ladysnake.satin.api.managed.ManagedShaderEffect;
import org.ladysnake.satin.api.managed.ShaderEffectManager;
import org.ladysnake.satin.api.managed.uniform.Uniform1f;
import org.ladysnake.satin.api.managed.uniform.Uniform1i;
import org.ladysnake.satin.api.managed.uniform.Uniform2f;
import org.ladysnake.satin.api.managed.uniform.Uniform4f;
import org.lwjgl.opengl.GL30C;

import java.awt.*;

/**
 * Represents a shader effect that can be applied
 */
public class ShaderEffect implements Global {
    private final String name;
    private final String fileName;
    private final ManagedShaderEffect shader;
    private final boolean loaded;

    private Color primaryColor = Color.WHITE;
    private Color secondaryColor = Color.WHITE;
    private int quality = 3;
    private int lineWidth = 2;
    private float alpha = 1.0f;
    private float time = 0.0f;

    /**
     * Creates a new shader effect
     */
    public ShaderEffect(String name, String fileName) {
        this.name = name;
        this.fileName = fileName;

        ManagedShaderEffect tempShader = null;
        boolean tempLoaded = false;

        try {
            tempShader = ShaderEffectManager.getInstance()
                    .manage(Identifier.of("leapfrog", "shaders/program/" + fileName));
            tempLoaded = true;
            LOGGER.info("Loaded shader: " + name);
        } catch (Exception e) {
            LOGGER.error("Failed to load shader: " + name, e);
        }

        this.shader = tempShader;
        this.loaded = tempLoaded;
    }

    /**
     * Gets the name of this shader
     */
    public String getName() {
        return name;
    }

    /**
     * Gets the filename of this shader
     */
    public String getFileName() {
        return fileName;
    }

    /**
     * Checks if this shader was loaded successfully
     */
    public boolean isLoaded() {
        return loaded;
    }

    /**
     * Gets the primary color
     */
    public Color getPrimaryColor() {
        return primaryColor;
    }

    /**
     * Sets the primary color
     */
    public void setPrimaryColor(Color primaryColor) {
        this.primaryColor = primaryColor;
    }

    /**
     * Gets the secondary color
     */
    public Color getSecondaryColor() {
        return secondaryColor;
    }

    /**
     * Sets the secondary color
     */
    public void setSecondaryColor(Color secondaryColor) {
        this.secondaryColor = secondaryColor;
    }

    /**
     * Gets the quality setting
     */
    public int getQuality() {
        return quality;
    }

    /**
     * Sets the quality setting
     */
    public void setQuality(int quality) {
        this.quality = quality;
    }

    /**
     * Gets the line width
     */
    public int getLineWidth() {
        return lineWidth;
    }

    /**
     * Sets the line width
     */
    public void setLineWidth(int lineWidth) {
        this.lineWidth = lineWidth;
    }

    /**
     * Gets the alpha value
     */
    public float getAlpha() {
        return alpha;
    }

    /**
     * Sets the alpha value
     */
    public void setAlpha(float alpha) {
        this.alpha = alpha;
    }

    /**
     * Increments the shader time
     */
    public void incrementTime(float delta) {
        this.time += delta;
        if (this.time > 10000) {
            this.time = 0;
        }
    }

    /**
     * Updates all uniforms for this shader
     */
    public void updateUniforms() {
        if (!loaded || shader == null) return;

        updateUniformFloat("Time", time);

        updateUniformColor("color", primaryColor);
        updateUniformColor("outlinecolor", secondaryColor);

        updateUniformInt("quality", quality);
        updateUniformInt("lineWidth", lineWidth);
        updateUniformFloat("alpha0", alpha);
    }

    /**
     * Updates a float uniform if it exists
     */
    private void updateUniformFloat(String name, float value) {
        if (!loaded || shader == null) return;

        try {
            Uniform1f uniform = shader.findUniform1f(name);
            if (uniform != null) {
                uniform.set(value);
            }
        } catch (Exception e) {
            /* Ignore missing uniforms */
        }
    }

    /**
     * Updates an integer uniform if it exists
     */
    private void updateUniformInt(String name, int value) {
        if (!loaded || shader == null) return;

        try {
            Uniform1i uniform = shader.findUniform1i(name);
            if (uniform != null) {
                uniform.set(value);
            }
        } catch (Exception e) {
            /* Ignore missing uniforms */
        }
    }

    /**
     * Updates a color uniform if it exists
     */
    private void updateUniformColor(String name, Color color) {
        if (!loaded || shader == null) return;

        try {
            Uniform4f uniform = shader.findUniform4f(name);
            if (uniform != null) {
                uniform.set(
                        color.getRed() / 255.0f,
                        color.getGreen() / 255.0f,
                        color.getBlue() / 255.0f,
                        color.getAlpha() / 255.0f
                );
            }
        } catch (Exception e) {
            /* Ignore missing uniforms */
        }
    }

    /**
     * Renders the shader with the current settings
     */
    public void render(float tickDelta) {
        if (!loaded || shader == null) return;

        updateUniforms();

        try {
            shader.render(tickDelta);
        } catch (Exception e) {
            LOGGER.error("Error rendering shader: " + name, e);
        }
    }
}