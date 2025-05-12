package dev.px.leapfrog.UI.GUI.DropdownGUI;

import dev.px.leapfrog.Module.api.Type;

import java.util.Arrays;
import java.util.List;

/**
 * Defines the main sections of the dropdown GUI
 */
public enum TabSection {
    MODULES("Modules", Type.values()),
    HUD("HUD"),
    THEMES("Themes");

    private final String displayName;
    private final List<Type> types;

    TabSection(String displayName, Type... types) {
        this.displayName = displayName;
        this.types = Arrays.asList(types);
    }

    public String getDisplayName() {
        return displayName;
    }

    public List<Type> getTypes() {
        return types;
    }
}