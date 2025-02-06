package dev.px.leapfrog.Setting.Impl;

import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Setting.Mode;
import dev.px.leapfrog.Setting.Setting;
import dev.px.leapfrog.Util.ADT.Bind;

import java.util.List;
import java.util.function.BooleanSupplier;

public class BindSetting extends Setting<Bind> {

    public BindSetting(String name, Module parent, Bind defaultValue) {
        super(name, parent, defaultValue);
    }

    public BindSetting(String name, Mode<?> parent, Bind defaultValue) {
        super(name, parent, defaultValue);
    }

    public BindSetting(String name, Module parent, Bind defaultValue, BooleanSupplier hideIf) {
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
