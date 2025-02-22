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
 * @created 2025-02-22
 */
public class ListSetting<T> extends Setting<T> {

    private final List<T> modes = new ArrayList<>();

    public ListSetting(final String name, final SettingHolder parent) {
        super(name, parent, null);
    }

    public ListSetting(final String name, final Mode<?> parent) {
        super(name, parent, null);
    }

    public ListSetting(final String name, final SettingHolder parent, final BooleanSupplier hideIf) {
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

    public List<T> getModes() {
        return modes;
    }
}