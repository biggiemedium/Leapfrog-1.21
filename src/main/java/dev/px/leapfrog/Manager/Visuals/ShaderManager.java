package dev.px.leapfrog.Manager.Visuals;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Render.Render3DEvent;
import dev.px.leapfrog.Event.Render.Shaders.RenderEntityOutlineEvent;
import dev.px.leapfrog.Event.Render.Shaders.RenderShaderEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Impl.Visual.Shaders;
import dev.px.leapfrog.Util.Global;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import org.ladysnake.satin.api.event.ShaderEffectRenderCallback;
import org.ladysnake.satin.api.managed.ManagedCoreShader;
import org.ladysnake.satin.api.managed.ManagedFramebuffer;
import org.ladysnake.satin.api.managed.ManagedShaderEffect;
import org.ladysnake.satin.api.managed.ShaderEffectManager;
import org.ladysnake.satin.api.managed.uniform.Uniform1f;
import org.ladysnake.satin.api.managed.uniform.Uniform4f;

import java.awt.Color;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

/**
 * Manager for shader effects using Satin API
 */
public class ShaderManager implements Global {

    private HashMap<String, ManagedShaderEffect> shaderEffectMap = new HashMap<>();
    private HashMap<String, ManagedCoreShader> coreShaderHashMap = new HashMap<>();

    public ShaderManager() {

    }

    public void renderPostProcesses() {

    }

    @Subscribe
    public void onRender3D(Render3DEvent event) {

    }
}