package dev.px.leapfrog.Setting.Impl;

import dev.px.leapfrog.Setting.Mode;
import dev.px.leapfrog.Setting.Setting;
import dev.px.leapfrog.Setting.SettingHolder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.BooleanSupplier;

/**
 * @author Hazsi, modified by PX
 * @created 2025-02-22 19:05:23
 */
public class ModeSetting extends ListSetting<Mode<?>> {

    private final List<Mode<?>> modes = new ArrayList<>();

    public ModeSetting(final String name, final SettingHolder parent) {
        super(name, parent);
    }

    public ModeSetting(final String name, final Mode<?> parent) {
        super(name, parent);
    }

    public ModeSetting(final String name, final SettingHolder parent, final BooleanSupplier hideIf) {
        super(name, parent, hideIf);
    }

    public ModeSetting(final String name, final Mode<?> parent, final BooleanSupplier hideIf) {
        super(name, parent, hideIf);
    }

    public void update(final Mode<?> value) {
        if (this.getParent() != null && this.getParent().isToggled()) {
            Mode<?> currentMode = getValue();
            if (currentMode != null) {
                currentMode.unregister();
            }

            super.setValue(value);

            if (value != null) {
                value.register();
            }
        } else {
            super.setValue(value);
        }
    }

    @Override
    public void setValue(Mode<?> value) {
        update(value);
    }

    @Override
    public ModeSetting add(final Mode<?>... modes) {
        if (modes == null) {
            return this;
        }

        this.modes.addAll(Arrays.asList(modes));
        return this;
    }

    public ModeSetting setDefault(final String name) {
        setValue(modes.stream()
                .filter(mode -> mode.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(modes.get(0))
        );

        setDefaultValue(getValue());

        modes.forEach(mode -> mode.getSettings().forEach(value ->
                value.setHideIf(() -> mode != this.getValue())
        ));

        return this;
    }

    @Override
    public List<Setting<?>> getSubValues() {
        ArrayList<Setting<?>> allValues = new ArrayList<>();

        for (Mode<?> mode : modes) {
            allValues.addAll(mode.getSettings());
        }

        return allValues;
    }

    public List<Mode<?>> getModes() {
        return modes;
    }
}