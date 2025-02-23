package dev.px.leapfrog.Manager.Client;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Render.Render2DEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.UI.Hud.API.LayoutHandler;
import dev.px.leapfrog.UI.Hud.Impl.TestElement;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Release.Development;
import dev.px.leapfrog.Util.Release.Release;

import java.util.ArrayList;
import java.util.Collection;

/**
 * @author PX
 * @created 2025-02-22
 */
public class ElementManager extends ArrayList<Element> implements Global {

    private final LayoutHandler layoutHandler;

    public ElementManager() {
        this.layoutHandler = new LayoutHandler();

        register(new TestElement());

    }

    public void register(Element element) {
        if (element == null) {
            throw new IllegalArgumentException("Element cannot be null.");
        }

        if (this.stream().anyMatch(m -> m.getName().equalsIgnoreCase(element.getName()))) {
            throw new IllegalArgumentException("Element already registered: " + element.getName());
        }

        if (Leapfrog.RELEASE == Release.RELEASE) {
            if (element.getClass().isAnnotationPresent(Development.class)) {
                Leapfrog.LOGGER.info("Skipping development element: " + element.getName());
                return;
            }
        }

        this.add(element);
        layoutHandler.addElement(element);
        Leapfrog.LOGGER.info("Registered element: " + element.getName());
    }

    @Subscribe
    public void onRender(Render2DEvent event) {
        Vec2d mousePos = event.getMousePosition();
        for (Element element : this) {
            if (element.isToggled()) {
                element.render(event.getMatrixStack(), mousePos.x, mousePos.y, event.getPartialTicks());
                element.updatePosition(mousePos.x, mousePos.y);
            }
        }
    }

    public void mouseClicked(double mouseX, double mouseY, int button) {
        for (int i = size() - 1; i >= 0; i--) {
            Element element = get(i);
            if (element.isToggled() && element.isHovered(mouseX, mouseY)) {
                element.mouseClicked(mouseX, mouseY, button);
                if (element.isDragging()) {
                    remove(i);
                    add(element);
                }
                break;
            }
        }
    }

    public void mouseReleased(double mouseX, double mouseY, int button) {
        for (Element element : this) {
            if (element.isToggled()) {
                element.mouseReleased(mouseX, mouseY, button);
            }
        }
    }

    public <T extends Element> Element getElement(Class<T> clazz) {
        return this.stream()
                .filter(element -> element.getClass() == clazz)
                .findFirst()
                .orElse(null);
    }

    public <T extends Element> T getElementByClass(Class<T> clazz) {
        for (Element element : this) {
            if (!clazz.isInstance(element)) continue;
            return (T) element;
        }
        return null;
    }

    public boolean isElementToggled(Class<? extends Element> clazz) {
        Element element = this.stream()
                .filter(e -> e.getClass() == clazz)
                .findFirst()
                .orElse(null);
        return element != null && element.isToggled();
    }

    public Collection<Element> getAllElements() {
        return this;
    }

    public LayoutHandler getLayoutHandler() {
        return layoutHandler;
    }
}