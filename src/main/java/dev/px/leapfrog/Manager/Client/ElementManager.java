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



    @Subscribe
    public void onRender(Render2DEvent event) {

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
}