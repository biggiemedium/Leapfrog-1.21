package dev.px.leapfrog.Manager.Client;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Render.Render2DEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.UI.Hud.HUDScreen;
import dev.px.leapfrog.UI.Hud.Impl.*;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Release.Development;
import dev.px.leapfrog.Util.Release.Release;

import java.util.ArrayList;
import java.util.Collection;

/**
 * @author PX
 * @created 2025-02-22
 */
public class ElementManager extends ArrayList<Element> implements Global {

    public ElementManager() {
        Leapfrog.EVENT_BUS.register(this);

        register(new ArrayListElement());
        register(new CompassElement());
        register(new CrystalPVPElement());
        register(new CoordinateElement());
        register(new DateTimeElement());
        register(new FPSElement());
        register(new PingElement());
        register(new PotionsElement());
        //register(new RadarElement());
        register(new ServerElement());
        register(new SessionStatsElement());
        register(new SpotifyElement());
        register(new SpeedElement());
        register(new TargetHudElement());
        register(new WatermarkElement());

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
        Leapfrog.LOGGER.info("Registered element: " + element.getName());
    }

    @Subscribe
    public void onRender(Render2DEvent event) {
        if (mc.player == null || mc.world == null) return;
        if (mc.gameRenderer == null) return;
        if (mc.getDebugHud().shouldShowDebugHud()) return;
        if(mc.currentScreen instanceof HUDScreen) return;

        for (Element element : this) {
            if (!element.isToggled()) continue;

            element.renderWithScale(
                    event.getContext().getMatrices(),
                    mc.mouse.getX(),
                    mc.mouse.getY(),
                    event.getDelta()
            );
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

}