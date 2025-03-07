package dev.px.leapfrog.Module.Impl.Visual;

import com.google.common.eventbus.Subscribe;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.px.leapfrog.Event.Render.Render3DEvent;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ColorSetting;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Impl.SubMode;
import dev.px.leapfrog.Util.ADT.Triplet;
import dev.px.leapfrog.Util.Math.MathUtil;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import org.joml.Matrix4f;

import java.awt.*;

@Module.ModuleInterface(name = "Block Overlay", type = Type.Visual, description = "Highlights block currently selected")
public class BlockHighlight extends Module {

    private final MinecraftClient mc = MinecraftClient.getInstance();
    private BlockPos currentBlock;
    private BlockPos prevBlock;
    private Triplet<Double, Double, Double> animatedPos;
    private Animation positionAnimation;
    private static final float ANIMATION_DURATION = 150.0f;

    public BlockHighlight() {
        this.animatedPos = Triplet.of(0.0, 0.0, 0.0);
        this.positionAnimation = new Animation(ANIMATION_DURATION, false, Easing.CUBIC_OUT);
    }

    private ModeSetting shiftMode = new ModeSetting("Shift mode", this)
            .add(new SubMode("Slide"))
            .add(new SubMode("Static"))
            .setDefault("Slide");

    private ModeSetting mode = new ModeSetting("Mode", this)
            .add(new SubMode("Outline"))
            .add(new SubMode("Flat"))
            .add(new SubMode("Full"))
            .setDefault("Outline");

    private BooleanSetting clientColors = new BooleanSetting("Client Colors", this, true);
    private ColorSetting color = new ColorSetting("Color", this, new Color(0xFFFFFFFF), () -> clientColors.getValue());

    @Subscribe
    public void onRender3D(Render3DEvent event) {
        if (mc.player == null || mc.world == null) return;


    }

}