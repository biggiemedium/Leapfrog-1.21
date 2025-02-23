package dev.px.leapfrog.Setting.Impl;

import dev.px.leapfrog.Setting.Mode;
import dev.px.leapfrog.Setting.Setting;
import dev.px.leapfrog.Setting.SettingHolder;

import java.util.List;
import java.util.function.BooleanSupplier;

public class StringSetting extends Setting<String> {

    public StringSetting(final String name, final SettingHolder parent, final String defaultValue) {
        super(name, parent, defaultValue);
    }

    public StringSetting(final String name, final Mode<?> parent, final String defaultValue) {
        super(name, parent, defaultValue);
    }

    public StringSetting(final String name, final SettingHolder parent, final String defaultValue, final BooleanSupplier hideIf) {
        super(name, parent, defaultValue, hideIf);
    }

    public StringSetting(final String name, final Mode<?> parent, final String defaultValue, final BooleanSupplier hideIf) {
        super(name, parent, defaultValue, hideIf);
    }

    @Override
    public List<Setting<?>> getSubValues() {
        return null;
    }

}
