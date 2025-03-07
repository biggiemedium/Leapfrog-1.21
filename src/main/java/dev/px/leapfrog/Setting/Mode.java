package dev.px.leapfrog.Setting;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Interfaces.Toggleable;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Hazsi
 * @since 10/10/2022
 *
 * Yes im skidding im too lazy to write my own setting system what are you going to do
 */
public abstract class Mode<T> implements Global, Toggleable {

    private final String name;
    private final T parent;
    private final List<Setting<?>> settings = new ArrayList<>();

    /**
     * Constructs a new Mode with the given name and parent.
     *
     * @param name   The name of the mode.
     * @param parent The parent object or module associated with this mode.
     */
    public Mode(String name, T parent) {
        this.name = name;
        this.parent = parent;
    }

    /**
     * Registers this mode to the event bus and triggers the enable behavior.
     */
    public final void register() {
            Leapfrog.EVENT_BUS.register(this);
            onEnable();
    }

    /**
     * Unregisters this mode from the event bus and triggers the disable behavior.
     */
    public final void unregister() {
            Leapfrog.EVENT_BUS.unregister(this);
            onDisable();
    }

    /**
     * Toggles the mode. This method is a placeholder and can be overridden by subclasses.
     */
    @Override
    public void toggle() {
        // Default toggle behavior (no action). Subclasses can override this.
    }

    /**
     * Behavior to execute when the mode is enabled. Subclasses can override this method.
     */
    @Override
    public void onEnable() {
        // Default enable behavior (no action). Subclasses can override this.
    }

    /**
     * Behavior to execute when the mode is disabled. Subclasses can override this method.
     */
    @Override
    public void onDisable() {
        // Default disable behavior (no action). Subclasses can override this.
    }

    /**
     * Gets the name of the mode.
     *
     * @return The name of the mode.
     */
    public String getName() {
        return name;
    }

    /**
     * Gets the parent object or module associated with this mode.
     *
     * @return The parent object.
     */
    public T getParent() {
        return parent;
    }

    /**
     * Gets the list of values associated with this mode.
     *
     * @return The list of values.
     */
    public List<Setting<?>> getSettings() {
        return settings;
    }
}