package dev.px.leapfrog.UI.Game.DeathScreen;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Render.Camera.RenderCameraDistanceEvent;
import dev.px.leapfrog.Event.Render.Camera.RenderCameraRotationEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Impl.Utility.DeathAdjustments;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import dev.px.leapfrog.Util.Render.Font.FontUtil;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.option.Perspective;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.awt.*;
import java.util.Random;

/**
 * @see net.minecraft.client.gui.screen.DeathScreen
 */
public class R6DeathScreen extends Screen {

    public R6DeathScreen() {
        super(Text.literal("R6 Death Screen"));
        Leapfrog.EVENT_BUS.register(this);
    }

    private Animation zoomOut = new Animation(5_000, false, Easing.SINE_IN);

    private int deathTicks = 0; // im the game you can't press a button to respawn until like 3 seconds
    private boolean canRespawn = false;

    private final Random random = new Random();


    @Override
    protected void init() {
        this.deathTicks = 0;
        MinecraftClient.getInstance().player.playSound(Leapfrog.SOUND.RAINBOW_SIX_GAME_OVER_SOUND_EVENT, 1.0F, 1.0F);
        assert client != null;
        client.options.setPerspective(Perspective.THIRD_PERSON_BACK);
        zoomOut.setState(true);

        DeathAdjustments da = ((DeathAdjustments) Leapfrog.MODULE.getModule(DeathAdjustments.class));

        if(da.announcerVoice.getValue()) {
            String soundKey = da.getRandomEnabledDeathSound();
            if (soundKey != null) {
                SoundEvent sound = Leapfrog.SOUND.getSound(() -> soundKey);
                if (sound != null) {
                    MinecraftClient.getInstance().player.playSound(sound, 8.0F, 1.0F);
                }
            }
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
     //  super.render(context, mouseX, mouseY, delta);

       // Theres only blur not darkening in r6
        this.applyBlur(delta);

        FontUtil.regular_bold46.drawString(context.getMatrices(),"You Died",
                (this.width / 2) - (FontUtil.regular_bold46.getStringWidth("You Died") / 2),
                ((height / 4) + 10) / 2 - (FontUtil.regular_bold46.getStringHeight("You Died") / 2),
                1f, 1f, 1f, 1f);

        context.drawText(MinecraftClient.getInstance().textRenderer,
                "Press any key to continue...",
                (int) (this.width / 2) - (MinecraftClient.getInstance().textRenderer.getWidth("Press any key to continue...") / 2),
                (int) height - 25,
                new Color(255, 255, 255).getRGB(),
                true
        );
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {

        // In the game spacebar respawns you even while in the replay

        if(canRespawn) {
            this.client.player.requestRespawn();
            this.close();
            MinecraftClient.getInstance().setScreen(null);
            return true;
        }

        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Subscribe
    public void onCameraDistance(RenderCameraDistanceEvent event) {
        float zoom = 3.0f; // keep at 3 ? you don't even zoom out that far in r6
        float factor = (float) zoomOut.getAnimationFactor();
        event.setDistance(1 + (zoom * factor)); // keep as 1 so it doesn't start in the players head
        event.cancel();
    }

    @Subscribe
    public void onCamera(RenderCameraRotationEvent event) {
        // we want to look down on our player at a 45 degree angle

        float targetPitch = 45.0f;
        float newPitch = event.getPitch() + (float)zoomOut.getAnimationFactor() * (targetPitch - event.getPitch());

        event.setPitch(newPitch);

        event.cancel();
    }

    public void tick() {
        super.tick();
        ++this.deathTicks;
        if (this.deathTicks == 20) {
            canRespawn = true;
        }

    }

    @Override
    public void close() {
        assert client != null;
        client.options.setPerspective(Perspective.FIRST_PERSON);
        Leapfrog.EVENT_BUS.unregister(this); // fixes yaw -> we don't want to keep adjusting yaw after death
    }
}
