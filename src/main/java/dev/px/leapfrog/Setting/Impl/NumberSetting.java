package dev.px.leapfrog.Setting.Impl;

import dev.px.leapfrog.Setting.Mode;
import dev.px.leapfrog.Setting.Setting;
import dev.px.leapfrog.Setting.SettingHolder;

import java.util.List;
import java.util.function.BooleanSupplier;

/**
 * @author Hazsi, modified by PX
 * @created 2025-02-22
 */
public class NumberSetting extends Setting<Number> {

    private final Number min;
    private final Number max;
    private final Number decimalPlaces;

    public NumberSetting(final String name, final SettingHolder parent, final Number defaultValue,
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

    public NumberSetting(final String name, final SettingHolder parent, final Number defaultValue,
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

    public Number getMin() {
        return min;
    }

    public Number getMax() {
        return max;
    }

    public Number getDecimalPlaces() {
        return decimalPlaces;
    }
}