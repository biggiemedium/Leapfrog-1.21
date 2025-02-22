package dev.px.leapfrog.Manager.Client;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Render.Render2DEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.UI.Hud.Impl.TestElement;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Release.Development;
import dev.px.leapfrog.Util.Release.Release;
import net.minecraft.client.util.math.MatrixStack;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Optional;

/**
 * @author PX
 * @created 2025-02-22
 */
public class ElementManager extends ArrayList<Element> implements Global {

    public ElementManager() {
        // Register your elements here
    }

    public void register(Element element) {
        if (element == null) {
            throw new IllegalArgumentException("Element cannot be null.");
        }

        if (this.stream().anyMatch(e -> e.getName().equalsIgnoreCase(element.getName()))) {
            throw new IllegalArgumentException("Element already registered: " + element.getName());
        }

        if (Leapfrog.RELEASE == Release.RELEASE) {
            if (element.getClass().isAnnotationPresent(Development.class)) {
                Leapfrog.LOGGER.info("Skipping development element: " + element.getName());
                return;
            }
        }

        this.add(element);
        Leapfrog.LOGGER.info("Registered element: " + element.getName());
    }

    @Subscribe
    public void onRender(Render2DEvent event) {
        if (mc.currentScreen == null) {
            MatrixStack matrices = event.getMatrixStack();
            matrices.push();
            for (Element element : this) {
                if (element.isToggled()) {
                    element.render(event.getMatrixStack(), event.getPartialTicks());
                }
            }
            matrices.pop();
        }
    }

    public Element getElementByName(String name) {
        return this.stream()
                .filter(e -> e.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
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

    public Optional<Element> getElementAt(Vec2d position) {
        return this.stream()
                .filter(element -> {
                    Vec2d elementPos = element.getPosition();
                    Vec2d elementSize = element.getSize();
                    float scale = element.getScale();
                    return position.getX() >= elementPos.getX() &&
                            position.getX() <= elementPos.getX() + elementSize.getX() * scale &&
                            position.getY() >= elementPos.getY() &&
                            position.getY() <= elementPos.getY() + elementSize.getY() * scale;
                })
                .findFirst();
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
}