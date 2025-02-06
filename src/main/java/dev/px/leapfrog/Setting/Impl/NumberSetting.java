package dev.px.leapfrog.Setting.Impl;

import dev.px.leapfrog.Setting.Mode;
import dev.px.leapfrog.Setting.Setting;
import dev.px.leapfrog.Module.Module;

import java.util.List;
import java.util.function.BooleanSupplier;


public class NumberSetting extends Setting<Number> {

    private final Number min;
    private final Number max;
    private final Number decimalPlaces;

    public NumberSetting(final String name, final Module parent, final Number defaultValue,
                         final Number min, final Number max, final Number decimalPlaces) {
        super(name, parent, defaultValue);
        this.decimalPlaces = decimalPlaces;

        this.min = min;
        this.max = max;
    }

    public NumberSetting(final String name, final Mode<?> parent, final Number defaultValue,
                         final Number min, final Number max, final Number decimalPlaces) {
        super(name, parent, defaultValue);
        this.decimalPlaces = decimalPlaces;

        this.min = min;
        this.max = max;
    }

    public NumberSetting(final String name, final Module parent, final Number defaultValue,
                         final Number min, final Number max, final Number decimalPlaces, final BooleanSupplier hideIf) {
        super(name, parent, defaultValue, hideIf);
        this.decimalPlaces = decimalPlaces;

        this.min = min;
        this.max = max;
    }

    public NumberSetting(final String name, final Mode<?> parent, final Number defaultValue,
                         final Number min, final Number max, final Number decimalPlaces, final BooleanSupplier hideIf) {
        super(name, parent, defaultValue, hideIf);
        this.decimalPlaces = decimalPlaces;

        this.min = min;
        this.max = max;
    }

    @Override
    public List<Setting<?>> getSubValues() {
        return null;
    }

}
