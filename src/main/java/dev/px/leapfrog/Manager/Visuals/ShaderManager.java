package dev.px.leapfrog.Manager.Visuals;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Render.Render3DEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Render.Shaders.API.ShaderEffect;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;

import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;


/**
 * Manager for shader effects
 */
public class ShaderManager extends ArrayList<ShaderEffect> implements Global {

    private final Map<String, ShaderEffect> shaderLookup = new HashMap<>();

    /**
     * Creates the shader manager and registers shaders
     */
    public ShaderManager() {
        Leapfrog.EVENT_BUS.register(this);

        register(new ShaderEffect("Outline", "outline.json"));
        register(new ShaderEffect("Galaxy", "galaxy.json"));
        register(new ShaderEffect("Rainbow", "rainbow.json"));

        LOGGER.info("Initialized ShaderManager with " + this.size() + " shaders");
    }

    /**
     * Registers a shader with the manager
     */
    public void register(ShaderEffect shader) {
        if (shader == null) {
            throw new IllegalArgumentException("Shader cannot be null");
        }

        if (this.shaderLookup.containsKey(shader.getName().toLowerCase())) {
            throw new IllegalArgumentException("Shader already registered: " + shader.getName());
        }

        this.add(shader);
        this.shaderLookup.put(shader.getName().toLowerCase(), shader);
        LOGGER.info("Registered shader: " + shader.getName() + (shader.isLoaded() ? " (loaded)" : " (failed to load)"));
    }

    /**
     * Event handler for render ticks to update shader time
     */
    @Subscribe
    public void onRenderTick(Render3DEvent event) {
        for (ShaderEffect shader : this) {
            shader.incrementTime(0.008f);
        }
    }

    /**
     * Gets a shader by its name
     */
    public ShaderEffect getShaderByName(String name) {
        if (name == null) return null;
        return shaderLookup.get(name.toLowerCase());
    }

    /**
     * Gets a shader using a name supplier
     */
    public ShaderEffect getShaderByName(Supplier<String> name) {
        return name == null ? null : getShaderByName(name.get());
    }

    /**
     * Applies a shader by name
     */
    public void applyShader(String name, float tickDelta) {
        ShaderEffect shader = getShaderByName(name);
        if (shader != null && shader.isLoaded()) {
            LOGGER.info("Applying shader: " + name);
            shader.render(tickDelta);
        } else if (shader != null) {
            LOGGER.debug("Skipping unloaded shader: " + name);
        } else {
            LOGGER.error("Failed to find shader: " + name);
        }
    }

    /**
     * Applies a shader using a name supplier
     */
    public void applyShader(Supplier<String> name, float tickDelta) {
        applyShader(name.get(), tickDelta);
    }
}