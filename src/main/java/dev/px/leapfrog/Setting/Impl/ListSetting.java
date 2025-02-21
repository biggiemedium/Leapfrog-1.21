package dev.px.leapfrog.Setting.Impl;

import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Setting.Mode;
import dev.px.leapfrog.Setting.Setting;

import java.lang.reflect.Array;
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
public class ListSetting<T> extends Setting<T> {

    private final List<T> modes = new ArrayList<>();

    public ListSetting(final String name, final Module parent) {
        super(name, parent, null);
    }

    public ListSetting(final String name, final Mode<?> parent) {
        super(name, parent, null);
    }

    public ListSetting(final String name, final Module parent, final BooleanSupplier hideIf) {
        super(name, parent, null, hideIf);
    }

    public ListSetting(final String name, final Mode<?> parent, final BooleanSupplier hideIf) {
        super(name, parent, null, hideIf);
    }

    public ListSetting<T> add(final T... modes) {
        if (modes == null) {
            return this;
        }

        this.modes.addAll(Arrays.asList(modes));
        return this;
    }

    public ListSetting<T> setDefault(final int index) {
        setValue(modes.get(index));
        return this;
    }

    public ListSetting<T> setDefault(final T mode) {
        setValue(mode);
        return this;
    }

    @Override
    public List<Setting<?>> getSubValues() {
        return null;
    }

}
