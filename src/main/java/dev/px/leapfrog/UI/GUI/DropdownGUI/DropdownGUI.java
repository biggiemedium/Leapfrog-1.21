package dev.px.leapfrog.UI.GUI.DropdownGUI;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.UI.GUI.DropdownGUI.DropdownGUI;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.UI.Hud.API.LayoutHandler;
import dev.px.leapfrog.Util.File.Impl.DropdownGUIConfig;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;

public class DropdownGUI extends Screen implements Global {

    public DropdownMasterContainer masterContainer;
    private Animation openAnimation;
    private boolean closing;

    private LayoutHandler layoutHandler;
    private boolean isDraggingElement = false;
    private Element draggedElement = null;
    private static final float SNAP_LINE_WIDTH = 1.0f;
    private static final int SNAP_LINE_COLOR = 0x4FFFFFFF;

    public DropdownGUI() {
        super(Text.of("Leapfrog UI"));
        this.openAnimation = new Animation(400, false, Easing.CUBIC_OUT);
        this.masterContainer = new DropdownMasterContainer(new Vec2d(25, 25));
        this.layoutHandler = new LayoutHandler();
    }

    @Override
    protected void init() {
        this.openAnimation.setState(true);
        this.closing = false;
        this.masterContainer.init();
        Leapfrog.CONFIG.getConfig(() -> DropdownGUIConfig.class).applyConfig();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        if(this.closing && this.openAnimation.getAnimationFactor() <= 0.01) {
            mc.setScreen(null);
            return;
        }

        renderGameOverlay(context, mouseX, mouseY, delta);

        Leapfrog.NANOVG.beginRender();

        double animProgress = this.openAnimation.getAnimationFactor();
        this.masterContainer.render(context, mouseX, mouseY, delta, animProgress);
        this.masterContainer.mouseMoved(mouseX, mouseY);

        Leapfrog.NANOVG.endRender();
    }

    /**
     * Renders HUD elements overlay when Elements tab is active
     */
    private void renderGameOverlay(DrawContext context, int mouseX, int mouseY, float delta) {
        if (!isElementsTabActive()) {
            return;
        }

        MatrixStack matrices = context.getMatrices();
        matrices.push();

        drawCenterLines(matrices);

        for (Element element : Leapfrog.ELEMENT) {
            if (!element.isToggled()) continue;

            if (element != draggedElement) {
                element.renderWithScale(matrices, mouseX, mouseY, delta);
                drawEditingRect(matrices, element);
            }
        }

        if (isDraggingElement && draggedElement != null && !draggedElement.isLocked()) {
            Vec2d snappedPos = layoutHandler.handleSnapping(draggedElement, Leapfrog.ELEMENT, mouseX, mouseY);
            draggedElement.setPosition(snappedPos);
            draggedElement.renderWithScale(matrices, mouseX, mouseY, delta);
            drawEditingRect(matrices, draggedElement);
            layoutHandler.renderSnapLines(matrices);
        }

        matrices.pop();
    }

    /**
     * Draws editing rectangle around element
     */
    private void drawEditingRect(MatrixStack matrices, Element element) {
        float x = (float) element.getPosition().x;
        float y = (float) element.getPosition().y;
        float width = (float) (element.getSize().x * element.getScale());
        float height = (float) (element.getSize().y * element.getScale());

        int borderColor = element.isLocked() ? 0xFFFF5050 : 0xFFFFFFFF;

        RenderUtil.drawRect(matrices, x - 2, y - 2, x + width + 2, y + height + 2, 0x1FFFFFFF);

        RenderUtil.drawLine(matrices, x - 2, y - 2, x + width + 2, y - 2, 1.0f, borderColor);
        RenderUtil.drawLine(matrices, x - 2, y + height + 2, x + width + 2, y + height + 2, 1.0f, borderColor);
        RenderUtil.drawLine(matrices, x - 2, y - 2, x - 2, y + height + 2, 1.0f, borderColor);
        RenderUtil.drawLine(matrices, x + width + 2, y - 2, x + width + 2, y + height + 2, 1.0f, borderColor);
    }

    /**
     * Draws center alignment lines
     */
    private void drawCenterLines(MatrixStack matrices) {
        RenderUtil.drawLine(matrices, 0, this.height / 2.0f, this.width, this.height / 2.0f, SNAP_LINE_WIDTH, SNAP_LINE_COLOR);
        RenderUtil.drawLine(matrices, this.width / 2.0f, 0, this.width / 2.0f, this.height, SNAP_LINE_WIDTH, SNAP_LINE_COLOR);
    }

    /**
     * Checks if Elements tab is currently active
     */
    private boolean isElementsTabActive() {
        return masterContainer.getActiveTabIndex() == 1;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (isElementsTabActive() && handleElementClick(mouseX, mouseY, button)) {
            return true;
        }

        this.masterContainer.mouseClicked(mouseX, mouseY, button);
        return super.mouseClicked(mouseX, mouseY, button);
    }

    /**
     * Handles clicking on HUD elements when Elements tab is active
     */
    private boolean handleElementClick(double mouseX, double mouseY, int button) {
        for (int i = Leapfrog.ELEMENT.size() - 1; i >= 0; i--) {
            Element element = Leapfrog.ELEMENT.get(i);
            if (!element.isToggled()) continue;

            if (element.isHovered(mouseX, mouseY)) {
                if (button == 0) {
                    if (element.isLocked()) {
                        return true;
                    }

                    isDraggingElement = true;
                    draggedElement = element;
                    element.getDrag().dragging = true;
                    element.getDrag().setDragPositions(new Vec2d(
                            mouseX - element.getPosition().x,
                            mouseY - element.getPosition().y
                    ));
                    return true;
                } else if (button == 1) {
                    element.toggle();
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (isDraggingElement && draggedElement != null && button == 0) {
            draggedElement.getDrag().dragging = false;
            isDraggingElement = false;
            draggedElement = null;
            layoutHandler.reset();
        }

        this.masterContainer.mouseReleased(mouseX, mouseY, button);
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (isDraggingElement && draggedElement != null && !draggedElement.isLocked()) {
            draggedElement.update(mouseX, mouseY);
            return true;
        }

        this.masterContainer.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (isElementsTabActive() && handleElementScroll(mouseX, mouseY, verticalAmount)) {
            return true;
        }

        this.masterContainer.onScroll(mouseX, mouseY, horizontalAmount, verticalAmount);
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    /**
     * Handles scroll wheel scaling for HUD elements
     */
    private boolean handleElementScroll(double mouseX, double mouseY, double verticalAmount) {
        for (int i = Leapfrog.ELEMENT.size() - 1; i >= 0; i--) {
            Element element = Leapfrog.ELEMENT.get(i);
            if (!element.isToggled() || element.isLocked()) continue;

            if (element.isHovered(mouseX, mouseY)) {
                element.handleScroll(verticalAmount);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        this.masterContainer.onCharTyped(chr, modifiers);
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (super.keyPressed(keyCode, scanCode, modifiers)) {
            return true;
        }

        this.masterContainer.onKeyPressed(keyCode, scanCode, modifiers);
        return true;
    }

    @Override
    public void close() {
        if (!closing) {
            this.closing = true;
            this.openAnimation.setState(false);
        }

        Leapfrog.CONFIG.saveAll();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return true;
    }

    public DropdownMasterContainer getMasterContainer() {
        return masterContainer;
    }
}