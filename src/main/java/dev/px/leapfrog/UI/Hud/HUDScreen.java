package dev.px.leapfrog.UI.Hud;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.UI.GUI.CSGOGUI.CSGOGUI;
import dev.px.leapfrog.UI.Hud.API.Element;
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
    private static final float SNAP_LINE_WIDTH = 1.0f;
    private static final int SNAP_LINE_COLOR = 0x4FFFFFFF; // Semi-transparent white
    private int buttonX;
    private int buttonY;
    private boolean isDragging = false;
    private Element draggedElement = null;
    private final LayoutHandler layoutHandler;

    public HUDScreen() {
        super(Text.literal("HUD Editor"));
        this.layoutHandler = new LayoutHandler();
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

        // Draw center snap lines
        drawCenterLines(matrices);

        // Draw GUI button
        RenderUtil.drawRectShaderClientColor(
                matrices,
                buttonX,
                buttonY,
                BUTTON_WIDTH,
                BUTTON_HEIGHT,
                BUTTON_RADIUS,
                255 * BUTTON_ALPHA
        );

        // GUI button text
        String text = "GUI";
        float textWidth = FontUtil.regular_bold24.getStringWidth(text);
        float textHeight = FontUtil.regular_bold24.getFontHeight(text);
        float textX = buttonX + (BUTTON_WIDTH - textWidth) / 2;
        float textY = buttonY + (BUTTON_HEIGHT - textHeight) / 2;
        FontUtil.regular_bold24.drawString(matrices, text, Math.round(textX), Math.round(textY), -1);

        // Render non-dragged elements
        for (Element element : Leapfrog.ELEMENT) {
            if (element.isToggled() && element != draggedElement) {
                element.renderWithScale(matrices, mouseX, mouseY, delta);
            }
        }

        // Handle and render dragged element
        if (isDragging && draggedElement != null && !draggedElement.isLocked()) {
            Vec2d snappedPos = layoutHandler.handleSnapping(draggedElement, Leapfrog.ELEMENT, mouseX, mouseY);
            draggedElement.setPosition(snappedPos);
            draggedElement.renderWithScale(matrices, mouseX, mouseY, delta);

            // Render snap lines
            layoutHandler.renderSnapLines(matrices);
        }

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

        // Check elements in reverse order (top to bottom)
        for (int i = Leapfrog.ELEMENT.size() - 1; i >= 0; i--) {
            Element element = Leapfrog.ELEMENT.get(i);
            if (element.isToggled() && element.isHovered(mouseX, mouseY)) {
                if (button == 0) { // Left click
                    if (element.isLocked()) {
                        return true;
                    }

                    isDragging = true;
                    draggedElement = element;
                    element.getDrag().dragging = true;
                    element.getDrag().setDragPositions(new Vec2d(
                            mouseX - element.getPosition().x,
                            mouseY - element.getPosition().y
                    ));
                    return true;
                } else if (button == 1) { // Right click
                    // Allow toggling even for locked elements
                    element.toggle();
                    return true;
                }
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (isDragging && draggedElement != null && button == 0) {
            draggedElement.getDrag().dragging = false;
            isDragging = false;
            draggedElement = null;
            layoutHandler.reset(); // Reset the layout handler
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        // Not needed as we handle dragging in render
        super.mouseMoved(mouseX, mouseY);
    }

    private void drawCenterLines(MatrixStack matrices) {
        RenderUtil.drawLine(
                matrices,
                0,
                this.height / 2.0f,
                this.width,
                this.height / 2.0f,
                SNAP_LINE_WIDTH,
                SNAP_LINE_COLOR
        );

        RenderUtil.drawLine(
                matrices,
                this.width / 2.0f,
                0,
                this.width / 2.0f,
                this.height,
                SNAP_LINE_WIDTH,
                SNAP_LINE_COLOR
        );
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (isDragging && draggedElement != null && !draggedElement.isLocked()) {
            draggedElement.update(mouseX, mouseY);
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

    private boolean isMouseOverButton(double mouseX, double mouseY) {
        return mouseX >= buttonX && mouseX <= buttonX + BUTTON_WIDTH &&
                mouseY >= buttonY && mouseY <= buttonY + BUTTON_HEIGHT;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        // Check elements in reverse order (top to bottom)
        for (int i = Leapfrog.ELEMENT.size() - 1; i >= 0; i--) {
            Element element = Leapfrog.ELEMENT.get(i);
            if (element.isToggled() && !element.isLocked() && element.isHovered(mouseX, mouseY)) {
                element.handleScroll(verticalAmount);
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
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