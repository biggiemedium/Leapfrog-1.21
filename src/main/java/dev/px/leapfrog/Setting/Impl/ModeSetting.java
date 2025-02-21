package dev.px.leapfrog.Setting.Impl;

import dev.px.leapfrog.Setting.Mode;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Setting.Setting;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.BooleanSupplier;

/**
 * @author Hazsi
 * @since 10/10/2022
 *
 * Yes im skidding im too lazy to write my own setting system what are you going to do
 */
public class ModeSetting extends ListSetting<Mode<?>> {

    private final List<Mode<?>> modes = new ArrayList<>();

    public ModeSetting(final String name, final Module parent) {
        super(name, parent);
    }

    public ModeSetting(final String name, final Mode<?> parent) {
        super(name, parent);
    }

    public ModeSetting(final String name, final Module parent, final BooleanSupplier hideIf) {
        super(name, parent, hideIf);
    }

    public ModeSetting(final String name, final Mode<?> parent, final BooleanSupplier hideIf) {
        super(name, parent, hideIf);
    }

    public void update(final Mode<?> value) {
        if (this.getParent() != null && this.getParent().isToggled()) {
            getValue().unregister();
            setValue(value);
            getValue().register();
        } else {
            setValue(value);
        }
    }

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

        modes.forEach(mode -> mode.getSettings().forEach(value -> value.setHideIf(() -> mode != this.getValue())));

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

}
