package dev.px.leapfrog.Manager.Client;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Render.Render2DEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.UI.GUI.DropdownGUI.DropdownGUI;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.UI.Hud.API.HUDEditorSettings;
import dev.px.leapfrog.UI.Hud.HUDScreen;
import dev.px.leapfrog.UI.Hud.Impl.*;
import dev.px.leapfrog.Util.Global;

import java.util.ArrayList;
import java.util.Collection;
import java.util.function.Supplier;

/**
 * Manages all HUD elements and provides centralized access to HUD editor settings.
 *
 * @author PX
 * @created 2025-02-22
 */
public class ElementManager extends ArrayList<Element> implements Global {

    private final HUDEditorSettings hudEditorSettings;

    public ElementManager() {
        Leapfrog.EVENT_BUS.register(this);

        // Global settings
        this.hudEditorSettings = new HUDEditorSettings();

        register(new ArmorElement());
        register(new ArrayListElement());
        register(new CompassElement());
        register(new CrystalPVPElement());
        register(new EntityElement());
        register(new CoordinateElement());
        //register(new DateTimeElement());
        register(new FPSElement());
        register(new InventoryElement());
        //register(new GreetingElement());
        register(new PingElement());
        register(new PlayerListElement());
        register(new PlayerModelElement());
        register(new PotionsElement());
        register(new ServerElement());
        register(new SpeedElement());
        register(new SpotifyElement());
        //register(new TargetHudElement());
        register(new StorageElement());
        register(new TPSElement());
        register(new WatermarkElement());
    }

    public void register(Element element) {
        if (element == null) {
            throw new IllegalArgumentException("Element cannot be null.");
        }

        if (this.stream().anyMatch(m -> m.getName().equalsIgnoreCase(element.getName()))) {
            throw new IllegalArgumentException("Element already registered: " + element.getName());
        }

        if (!Leapfrog.RELEASE.shouldLoad(element.getClass())) {
            Leapfrog.LOGGER.info("Skipping development element: " + element.getName());
            return;
        }

        this.add(element);
        Leapfrog.LOGGER.info("Registered element: " + element.getName());
    }

    @Subscribe
    public void onRender(Render2DEvent event) {
        if (mc.player == null || mc.world == null) return;
        if (mc.gameRenderer == null) return;
        if (mc.getDebugHud().shouldShowDebugHud()) return;
        if (mc.currentScreen instanceof HUDScreen) return;
        if (mc.currentScreen instanceof DropdownGUI dropdownGUI && dropdownGUI.getMasterContainer().getActiveTabIndex() == 1) return;

        hudEditorSettings.updateGlobalSettings(); // Maybe get rid of this? Do we need to check this every frame? sounds taxing...
        Leapfrog.NANOVG.beginRender();
        try {
            for (Element element : this) {
                if (!element.isToggled()) continue;

                element.renderInGame(
                        event.getContext().getMatrices(),
                        mc.mouse.getX(),
                        mc.mouse.getY(),
                        event.getDelta(),
                        false
                );
            }
        } finally {
            // Always end the NanoVG frame, even if an exception occurs
            Leapfrog.NANOVG.endRender();
        }
    }

    /**
     * Gets the centralized HUD editor settings instance.
     * This provides access to all global HUD configuration options.
     *
     * @return The HUD editor settings instance
     */
    public HUDEditorSettings getHudEditorSettings() {
        return hudEditorSettings;
    }

    /**
     * Gets an element by its class.
     * @param <T> The type of element
     * @param clazz The class of the element
     * @return The element instance, or null if not found
     */
    public <T extends Element> Element getElement(Class<T> clazz) {
        return this.stream()
                .filter(element -> element.getClass() == clazz)
                .findFirst()
                .orElse(null);
    }

    /**
     * Gets an element by its class from a supplier.
     * @param <T> The type of element
     * @param clazz The supplier of the element class
     * @return The element instance, or null if not found
     */
    public <T extends Element> Element getElement(Supplier<Class<T>> clazz) {
        return this.stream()
                .filter(element -> element.getClass() == clazz.get())
                .findFirst()
                .orElse(null);
    }

    /**
     * Gets an element by its class and casts it to the specific type.
     * @param <T> The type of element
     * @param clazz The class of the element
     * @return The element instance cast to the proper type, or null if not found
     */
    public <T extends Element> T getElementByClass(Class<T> clazz) {
        for (Element element : this) {
            if (!clazz.isInstance(element)) continue;
            return (T) element;
        }
        return null;
    }

    /**
     * Gets an element by its class from a supplier and casts it to the specific type.
     * @param <T> The type of element
     * @param clazz The supplier of the element class
     * @return The element instance cast to the proper type, or null if not found
     */
    public <T extends Element> T getElementByClass(Supplier<Class<T>> clazz) {
        for (Element element : this) {
            if (!clazz.get().isInstance(element)) continue;
            return (T) element;
        }
        return null;
    }

    /**
     * Checks if an element is toggled by its class.
     * @param clazz The class of the element
     * @return True if the element is toggled, false otherwise
     */
    public boolean isElementToggled(Class<? extends Element> clazz) {
        Element element = this.stream()
                .filter(e -> e.getClass() == clazz)
                .findFirst()
                .orElse(null);
        return element != null && element.isToggled();
    }

    /**
     * Checks if an element is toggled by its class from a supplier.
     * @param clazz The supplier of the element class
     * @return True if the element is toggled, false otherwise
     */
    public boolean isElementToggled(Supplier<Class<? extends Element>> clazz) {
        Element element = this.stream()
                .filter(e -> e.getClass() == clazz.get())
                .findFirst()
                .orElse(null);
        return element != null && element.isToggled();
    }

    /**
     * Gets all elements.
     * @return A collection containing all elements
     */
    public Collection<Element> getAllElements() {
        return this;
    }
}