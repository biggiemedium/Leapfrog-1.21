package dev.px.leapfrog.Util.Render.Shaders;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Render.Shaders.RenderEntityOutlineEvent;
import dev.px.leapfrog.Event.Render.Shaders.RenderShaderEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Impl.Visual.Shaders;
import dev.px.leapfrog.Util.Global;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.ladysnake.satin.api.managed.ManagedShaderEffect;
import org.ladysnake.satin.api.managed.uniform.Uniform1f;
import org.ladysnake.satin.api.managed.uniform.Uniform1i;
import org.ladysnake.satin.api.managed.uniform.Uniform4f;

import java.awt.*;

public class Shader implements Global {


}