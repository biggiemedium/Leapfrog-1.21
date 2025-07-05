package dev.px.leapfrog.UI.Game;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import dev.px.leapfrog.Util.Render.Font.FontUtil;
import dev.px.leapfrog.Util.Render.NanoVG.NanoVGRenderer;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Drawable;
import net.minecraft.client.gui.screen.*;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.nanovg.NanoVG;

import java.awt.*;
import java.util.Iterator;
import java.util.function.Supplier;

/**
 * {@link DeathScreen}
 *
 * Reference
 * <a href="https://www.google.com/search?q=zelda+death+screen&sca_esv=d9b002ab81e66d10&rlz=1C1GEWG_enCA1109CA1109&udm=2&biw=1378&bih=608&sxsrf=AE3TifOSHj-r-ODKoPa_a0D08PPdE_w0fA%3A1751667470162&ei=DlNoaNmuCa-pptQP7uHcmAY&ved=0ahUKEwjZ7crqnaSOAxWvlIkEHe4wF2MQ4dUDCBE&uact=5&oq=zelda+death+screen&gs_lp=EgNpbWciEnplbGRhIGRlYXRoIHNjcmVlbjIHECMYJxjJAjIEEAAYHjIGEAAYBRgeMgYQABgIGB4yBhAAGAgYHjIGEAAYCBgeSJAIUN8BWPQFcAJ4AJABAJgBQKABfqoBATK4AQPIAQD4AQGYAgKgAowBmAMAiAYBkgcBMqAHmAeyBwEyuAeMAcIHAzItMsgHDA&sclient=img#vhid=pzAgOIlR52voMM&vssid=mosaic">...</a>
 *
 * https://www.youtube.com/watch?v=2LEAyCLLDaY&ab_channel=C0ndy
 */
public class ZeldaDeathScreen extends Screen {

    private Animation fadeToBlack = new Animation(3_000, false, Easing.LINEAR); // 3 second

    private Animation buttonFadeIn = new Animation(1_000, false, Easing.LINEAR); // 1 second
    private boolean buttonFadeInStarted = false;

    // although your already in 3rd person in zelda I thought it would be nice to zoom out of our body
    private Animation zoomOut = new Animation(2_000, false, Easing.LINEAR);



    // Zelda's game only has 2 buttons -> Continue and Quit
    private ZeldaButton currentButton; // Add up down button to change selected button -> on enter do action
    private ZeldaButton[] zeldaButtons;

    // straight from the game -> Size is 18, 541 x 2, 677 px
    private final Identifier GAME_OVER_TEXT = Identifier.of("leapfrog", "textures/zeldagameovertext.png");

    public ZeldaDeathScreen() {
        super(Text.literal("Zelda Death screen"));

    }

    protected void init() {
        this.fadeToBlack.setState(true); // start on init
        this.zoomOut.setState(true);

        assert MinecraftClient.getInstance().player != null;
        MinecraftClient.getInstance().player.playSound(Leapfrog.SOUND.ZELDA_GAME_OVER_SOUND_EVENT, 1.0F, 1.0F);

        // Clear previous children just in case
        this.clearChildren();

        // Set selected first one
        zeldaButtons = new ZeldaButton[] {
                new ZeldaButton(
                        width / 2 - 100, height / 2 + 10, 200, 30,
                        Text.literal("Continue"),
                        b -> this.client.player.requestRespawn(),
                        new ZeldaNarration()
                ),
                new ZeldaButton(
                        width / 2 - 100, height / 2 + 50, 200, 30,
                        Text.literal("Quit"),
                        b -> quitLevel(),
                        new ZeldaNarration()
                )
        };

        for (ZeldaButton b : zeldaButtons) {
            addDrawableChild(b);
        }

    }

    /**
     * Fades to black
     *
     * @param context
     * @param mouseX
     * @param mouseY
     * @param delta
     */
    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {


        // Fade to black
        RenderUtil.drawRect(context.getMatrices(), 0, 0, this.width, this.height, new Color(0, 0, 0, (int) (255 * this.fadeToBlack.getAnimationFactor())).getRGB());

        context.getMatrices().push();
        // TODO: GLOW EFFECT
        FontUtil.regular_bold46.drawString(
                context.getMatrices(),
                "GAME OVER",
                (this.width / 2) - (FontUtil.regular_bold46.getStringWidth("GAME OVER") / 2),
                ((height / 2) + 10) / 2 - (FontUtil.regular_bold46.getStringHeight("GAME OVER") / 2),
                1f, 0f, 0f, (float) this.fadeToBlack.getAnimationFactor()
        );
        context.getMatrices().pop();

        context.getMatrices().push();

        if (buttonFadeInStarted) {
            float alpha = (float) buttonFadeIn.getAnimationFactor();
            if (alpha > 0.01f) {
                context.drawText(
                        MinecraftClient.getInstance().textRenderer,
                        "Continue From last save.",
                        this.width / 2 - (MinecraftClient.getInstance().textRenderer.getWidth("Continue From last save.") / 2),
                        zeldaButtons[1].getY() + zeldaButtons[1].getHeight() + 20,
                        new Color(255, 255, 255, (int) (180 * buttonFadeIn.getAnimationFactor())).getRGB(),
                        true
                );
            }
        }

        context.getMatrices().pop();

        // Keep here? replace render since it has draw background calls we don't want
       // super.render(context, mouseX, mouseY, delta);

        // Wait to fade in
        if (!buttonFadeInStarted && fadeToBlack.getAnimationFactor() >= 1.0f) {
            buttonFadeIn.setState(true);
            buttonFadeInStarted = true;
        }

        // Render buttons with alpha modulated by buttonFadeIn animation factor
        double buttonAlpha = buttonFadeInStarted ? buttonFadeIn.getAnimationFactor() : 0f;
        buttonAlpha = Math.min(1f, Math.max(0f, buttonAlpha)); // Clamp 0-1

        for (ZeldaButton button : zeldaButtons) {
            button.setAlpha((float) buttonAlpha);
            button.render(context, mouseX, mouseY, delta);
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void onTitleScreenButtonClicked() {
        this.client.setScreen(new TitleScreen());
    }

    /**
     * @see DeathScreen#quitLevel()
     */
    private void quitLevel() {
        if (this.client.world != null) {
            this.client.world.disconnect();
        }

        this.client.disconnect(new MessageScreen(Text.translatable("menu.savingLevel")));
        this.client.setScreen(new TitleScreen());
    }

    public boolean shouldCloseOnEsc() {
        return false;
    }

    private class ZeldaButton extends ButtonWidget {

        private final Color HOVER_COLOR = new Color(250, 201, 19, 100);


        protected ZeldaButton(int x, int y, int width, int height, Text message, PressAction onPress, NarrationSupplier narrationSupplier) {
            super(x, y, width, height, message, onPress, narrationSupplier);
        }

        @Override
        protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
            context.getMatrices().push();

            Leapfrog.NANOVG.beginRender();

            // outline
            Leapfrog.NANOVG.drawRectOutline(getX(), getY(), (float) getWidth(), getHeight(), new Color(126, 87, 66, (int) (90 * alpha)), 1.5f);

            if(this.isHovered()) {
                NanoVGRenderer.drawGlowingRectOutline(getX(), getY(), getWidth(), getHeight(), new Color(241, 222, 197, (int) (255 * alpha)), 1.5f, 5.5f);
            }

            Leapfrog.NANOVG.drawCenteredText(this.getMessage().getLiteralString(), getX() + ((float) getWidth() / 2), getY() + ((float) getHeight() / 2), 15, new Color(255, 255, 255, (int) (221 * alpha)));

            Leapfrog.NANOVG.endRender();

            context.getMatrices().pop();
        }

        @Override
        public boolean keyPressed(int keyCode, int scanCode, int modifiers) {

            return super.keyPressed(keyCode, scanCode, modifiers);
        }
    }

    private class ZeldaNarration implements ButtonWidget.NarrationSupplier {

        @Override
        public MutableText createNarrationMessage(Supplier<MutableText> textSupplier) {
            return Text.literal("");
        }
    }

}
