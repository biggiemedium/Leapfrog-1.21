package dev.px.leapfrog.Setting.Impl;

import dev.px.leapfrog.Setting.Mode;
import dev.px.leapfrog.Setting.Setting;
import dev.px.leapfrog.Setting.SettingHolder;
import dev.px.leapfrog.Util.ADT.Bind;

import java.util.List;
import java.util.function.BooleanSupplier;

/**
 * @author Hazsi, modified by PX
 * @since 2025-02-22
 */
public class BindSetting extends Setting<Bind> {

    public BindSetting(String name, SettingHolder parent, Bind defaultValue) {
        super(name, parent, defaultValue);
    }

    public BindSetting(String name, Mode<?> parent, Bind defaultValue) {
        super(name, parent, defaultValue);
    }

    public BindSetting(String name, SettingHolder parent, Bind defaultValue, BooleanSupplier hideIf) {
        super(name, parent, defaultValue, hideIf);
    }

    public BindSetting(String name, Mode<?> parent, Bind defaultValue, BooleanSupplier hideIf) {
        super(name, parent, defaultValue, hideIf);
    }

    @Override
    public List<Setting<?>> getSubValues() {
        return null;
    }
}