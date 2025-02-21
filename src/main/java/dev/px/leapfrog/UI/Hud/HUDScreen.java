package dev.px.leapfrog.UI.Hud;

import dev.px.leapfrog.UI.GUI.CSGOGUI.CSGOGUI;
import dev.px.leapfrog.Util.Render.Font.FontUtil;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/**
 * @author PX
 * @created 2025-02-21
 */
public class HUDScreen extends Screen {

    private static final int BUTTON_WIDTH = 40;
    private static final int BUTTON_HEIGHT = 20;
    private static final float BUTTON_RADIUS = 5.0f;
    private static final float BUTTON_ALPHA = 1.0f;
    private int buttonX;
    private int buttonY;

    public HUDScreen() {
        super(Text.literal("HUD"));
    }

    @Override
    protected void init() {
        super.init();
        buttonX = this.width / 2 - BUTTON_WIDTH / 2;
        buttonY = this.height / 2 - BUTTON_HEIGHT / 2;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        MatrixStack matrices = context.getMatrices();
        matrices.push();
        RenderUtil.drawRectShaderClientColor(
                matrices,
                buttonX,
                buttonY,
                BUTTON_WIDTH,
                BUTTON_HEIGHT,
                BUTTON_RADIUS,
                255 * BUTTON_ALPHA
        );

        // Center the text
        String text = "GUI";
        float textWidth = FontUtil.regular_bold24.getStringWidth(text);
        float textHeight = FontUtil.regular_bold24.getFontHeight(text);
        FontUtil.regular_bold24.drawString(
                context.getMatrices(),
                text,
                buttonX + (BUTTON_WIDTH - textWidth) / 2,
                buttonY + (BUTTON_HEIGHT - textHeight) / 2,
                -1
        );

        matrices.pop();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (isMouseOverButton(mouseX, mouseY)) {
            if (this.client != null) {
                this.client.setScreen(new CSGOGUI());
            }
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if(keyCode == GLFW.GLFW_KEY_ESCAPE) {
            if (this.client != null) {
                this.client.setScreen(new CSGOGUI());
            }
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private boolean isMouseOverButton(double mouseX, double mouseY) {
        return mouseX >= buttonX && mouseX <= buttonX + BUTTON_WIDTH &&
                mouseY >= buttonY && mouseY <= buttonY + BUTTON_HEIGHT;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return true;
    }

}
