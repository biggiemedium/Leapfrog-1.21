package dev.px.leapfrog.UI.Hud;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.UI.GUI.CSGOGUI.CSGOGUI;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.UI.Hud.API.HUDEditor;
import dev.px.leapfrog.UI.Hud.API.LayoutHandler;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Font.FontUtil;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class HUDScreen extends Screen implements Global {

    private static final int BUTTON_WIDTH = 40;
    private static final int BUTTON_HEIGHT = 20;
    private static final float BUTTON_RADIUS = 5.0f;
    private static final float BUTTON_ALPHA = 1.0f;

    private int buttonX;
    private int buttonY;
    private HUDEditor hudEditor;

    public HUDScreen() {
        super(Text.literal("HUD Editor"));
        this.hudEditor = new HUDEditor();
    }

    @Override
    protected void init() {
        super.init();
        buttonX = this.width / 2 - BUTTON_WIDTH / 2;
        buttonY = this.height / 2 - BUTTON_HEIGHT / 2;
        hudEditor.setParent(this);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        /**
         * Let the HUD editor handle all element rendering and editing functionality
         */
        hudEditor.onRender(context, mouseX, mouseY, delta, true);

        MatrixStack matrices = context.getMatrices();
        matrices.push();

        /**
         * Draw the GUI navigation button over the HUD elements
         */
        RenderUtil.drawRoundedRectShaderClientColor(
                matrices,
                buttonX,
                buttonY,
                BUTTON_WIDTH,
                BUTTON_HEIGHT,
                BUTTON_RADIUS,
                255 * BUTTON_ALPHA
        );

        String text = "GUI";
        float textWidth = FontUtil.regular_bold24.getStringWidth(text);
        float textHeight = FontUtil.regular_bold24.getFontHeight(text);
        float textX = buttonX + (BUTTON_WIDTH - textWidth) / 2;
        float textY = buttonY + (BUTTON_HEIGHT - textHeight) / 2;
        FontUtil.regular_bold24.drawString(matrices, text, Math.round(textX), Math.round(textY), -1);

        matrices.pop();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        /**
         * Check if the GUI navigation button was clicked first
         */
        if (isMouseOverButton(mouseX, mouseY)) {
            if (this.client != null) {
                this.client.setScreen(new CSGOGUI());
            }
            return true;
        }

        /**
         * Otherwise delegate to the HUD editor for element interactions
         */
        if (hudEditor.onMouseClicked(mouseX, mouseY, button, true)) {
            return true;
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (hudEditor.onMouseReleased(mouseX, mouseY, button, true)) {
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (hudEditor.onMouseDragged(mouseX, mouseY, button, deltaX, deltaY, true)) {
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            if (this.client != null) {
                this.client.setScreen(new CSGOGUI());
            }
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (hudEditor.onMouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount, true)) {
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    /**
     * Determines if the mouse cursor is positioned over the GUI navigation button
     */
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

    /**
     * Provides access to the embedded HUD editor for external integrations
     */
    public HUDEditor getHudEditor() {
        return hudEditor;
    }
}