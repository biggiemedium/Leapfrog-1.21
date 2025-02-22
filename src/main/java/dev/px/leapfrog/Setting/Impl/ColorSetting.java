package dev.px.leapfrog.Setting.Impl;

import dev.px.leapfrog.Setting.Mode;
import dev.px.leapfrog.Setting.Setting;
import dev.px.leapfrog.Setting.SettingHolder;

import java.awt.Color;
import java.util.List;
import java.util.function.BooleanSupplier;

/**
 * @author biggiemedium
 * @created 2025-02-22
 */
public class ColorSetting extends Setting<Color> {

    public ColorSetting(final String name, final SettingHolder parent, final Color defaultValue) {
        super(name, parent, defaultValue);
    }

    public ColorSetting(final String name, final Mode<?> parent, final Color defaultValue) {
        super(name, parent, defaultValue);
    }

    public ColorSetting(final String name, final SettingHolder parent, final Color defaultValue, final BooleanSupplier hideIf) {
        super(name, parent, defaultValue, hideIf);
    }

    public ColorSetting(final String name, final Mode<?> parent, final Color defaultValue, final BooleanSupplier hideIf) {
        super(name, parent, defaultValue, hideIf);
    }

    @Override
    public List<Setting<?>> getSubValues() {
        return null;
    }
}