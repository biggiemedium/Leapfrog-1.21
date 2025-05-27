package dev.px.leapfrog.Module.Impl.Visual;

import com.google.common.eventbus.Subscribe;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.px.leapfrog.Event.Render.Render2DEvent;
import dev.px.leapfrog.Event.Render.Render3DEvent;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ColorSetting;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Impl.SubMode;
import dev.px.leapfrog.Util.Release.Beta;
import dev.px.leapfrog.Util.Render.ESP.Impl.EntityESP;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.joml.Vector4f;

import java.awt.*;

@Beta
@Module.ModuleInterface(name = "ESP", type = Type.Visual, description = "Allows you to see entities through walls")
public class ESP extends Module {

    private final EntityESP entityESP = new EntityESP();

    private BooleanSetting highlightClientTarget = new BooleanSetting("Client Target", this, true);

    public ESP() {

    }

    @Subscribe
    public void onRender2D(Render2DEvent event) {

    }

    public void onRender3d(Render3DEvent event) {

    }

}