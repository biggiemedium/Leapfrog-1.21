package dev.px.leapfrog.UI.GUI.CSGOGUI.Display.impl;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.UI.Containers.AbstractComponent;
import dev.px.leapfrog.UI.Containers.Scroll;
import dev.px.leapfrog.UI.GUI.CSGOGUI.Components.Module.ElementButton;
import dev.px.leapfrog.UI.GUI.CSGOGUI.Display.DisplayHandler;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.gui.DrawContext;

import java.util.LinkedList;

public class ElementDisplayHandler extends DisplayHandler {

    private static final float ELEMENT_HEIGHT = 25f;
    private static final float ELEMENT_SPACING = 6f;
    private static final float START_Y_OFFSET = 5f;
    private static final float SIDE_PADDING = 2f;
    private static final float SCROLL_SPEED = 15f;
    private static final float EXTRA_SCROLL_PADDING = 50f;

    private final LinkedList<AbstractComponent> elements;
    public final Scroll scroll;
    private Element selectedElement;
    private double contentHeight;
    private Animation transitionAnimation;

    public ElementDisplayHandler(Vec2d position, Vec2d size) {
        super(position, size);
        this.elements = new LinkedList<>();
        this.scroll = new Scroll();
        this.transitionAnimation = new Animation(300f, false, Easing.SINE_IN_OUT);
        initElements();
    }

    public void initElements() {
        elements.clear();
        double currentY = getPosition().y + START_Y_OFFSET;
        float elementWidth = (float) getSize().x - 2 * SIDE_PADDING;

        for (Element element : Leapfrog.ELEMENT) {
            ElementButton button = new ElementButton(
                    new Vec2d(getPosition().x + SIDE_PADDING, currentY),
                    new Vec2d(elementWidth, ELEMENT_HEIGHT),
                    element,
                    this
            );
            elements.add(button);
            currentY += ELEMENT_HEIGHT + ELEMENT_SPACING;
        }

        updateContentHeight();
    }

    public void updateContentHeight() {
        double currentY = getPosition().y + START_Y_OFFSET;
        double totalHeight = 0;

        for (AbstractComponent component : elements) {
            if (component instanceof ElementButton elementButton) {
                elementButton.setPosition(new Vec2d(
                        elementButton.getPosition().x,
                        currentY
                ));

                double buttonTotalHeight = elementButton.getCurrentHeight() + ELEMENT_SPACING;
                currentY += buttonTotalHeight;
                totalHeight += buttonTotalHeight;
            }
        }

        contentHeight = totalHeight;
        double maxScroll = Math.min(0, -(contentHeight - getSize().y));

        scroll.setMaxScroll(0);
        scroll.setMinScroll(maxScroll);

        if (scroll.getScrollAmount() < maxScroll) {
            scroll.setScrollAmount(maxScroll);
        }
    }

    @Override
    public void render(DrawContext context, float mouseX, float mouseY, float delta) {
        scroll.updateScroll();
        updateContentHeight();

        context.getMatrices().push();
        RenderUtil.beginScissor(
                getPosition().x,
                getPosition().y,
                getPosition().x + getSize().x,
                getPosition().y + getSize().y
        );

        double scrollAmount = scroll.getScrollAmount();

        for (AbstractComponent component : elements) {
            if (component instanceof ElementButton elementButton) {
                Vec2d originalPos = elementButton.getPosition();
                elementButton.setPosition(new Vec2d(
                        originalPos.x,
                        originalPos.y + scrollAmount
                ));

                elementButton.draw(context, mouseX, mouseY, delta);
                elementButton.setPosition(originalPos);
            }
        }

        RenderUtil.endScissor();
        context.getMatrices().pop();
    }

    @Override
    public void onScroll(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (isMouseOver(mouseX, mouseY)) {
            double multiplier = SCROLL_SPEED * (contentHeight / getSize().y);
            scroll.onScroll(verticalAmount, multiplier);
            updateContentHeight();
        }
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        double scrollAmount = scroll.getScrollAmount();

        for (int i = elements.size() - 1; i >= 0; i--) {
            AbstractComponent component = elements.get(i);
            if (component instanceof ElementButton elementButton) {
                Vec2d renderedPos = new Vec2d(
                        elementButton.getPosition().x,
                        elementButton.getPosition().y + scrollAmount
                );

                double elementTop = renderedPos.y;
                double elementBottom = elementTop + elementButton.getCurrentHeight();

                if (mouseX >= renderedPos.x &&
                        mouseX <= renderedPos.x + elementButton.getSize().x &&
                        mouseY >= elementTop &&
                        mouseY <= elementBottom) {

                    Vec2d originalPos = elementButton.getPosition();
                    elementButton.setPosition(renderedPos);
                    elementButton.mouseClicked(mouseX, mouseY, button);
                    elementButton.setPosition(originalPos);
                    updateContentHeight();
                    return;
                }
            }
        }
    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {
        double scrollAmount = scroll.getScrollAmount();

        for (AbstractComponent component : elements) {
            if (component instanceof ElementButton elementButton) {
                Vec2d renderedPos = new Vec2d(
                        elementButton.getPosition().x,
                        elementButton.getPosition().y + scrollAmount
                );

                Vec2d originalPos = elementButton.getPosition();
                elementButton.setPosition(renderedPos);
                elementButton.mouseReleased(mouseX, mouseY, button);
                elementButton.setPosition(originalPos);
            }
        }
        updateContentHeight();
    }

    @Override
    public void onPress(int keyCode, int scanCode, int modifiers) {
        for (AbstractComponent component : elements) {
            component.onPress(keyCode, scanCode, modifiers);
        }
    }

    private boolean isMouseOver(double mouseX, double mouseY) {
        return mouseX >= getPosition().x &&
                mouseX <= getPosition().x + getSize().x &&
                mouseY >= getPosition().y &&
                mouseY <= getPosition().y + getSize().y;
    }

    @Override
    public void setPosition(Vec2d position) {
        Vec2d offset = new Vec2d(
                position.x - getPosition().x,
                position.y - getPosition().y
        );

        super.setPosition(position);

        for (AbstractComponent component : elements) {
            component.setPosition(new Vec2d(
                    component.getPosition().x + offset.x,
                    component.getPosition().y + offset.y
            ));
        }

        updateContentHeight();
    }

    public void setSelectedElement(Element element) {
        this.selectedElement = element;
        this.transitionAnimation.setState(true);
        this.transitionAnimation.resetToDefault();
    }

    public Element getSelectedElement() {
        return selectedElement;
    }

    public Scroll getScroll() {
        return scroll;
    }
}
