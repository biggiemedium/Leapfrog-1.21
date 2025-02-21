package dev.px.leapfrog.Setting.Impl;

import dev.px.leapfrog.Setting.Mode;
import dev.px.leapfrog.Setting.Setting;

import java.util.List;
import java.util.function.BooleanSupplier;
import dev.px.leapfrog.Module.Module;

/**
 * @author Hazsi
 * @since 10/10/2022
 *
 * Yes im skidding im too lazy to write my own setting system what are you going to do
 */
public class BooleanSetting extends Setting<Boolean> {

    private final Mode<?> mode;

    public BooleanSetting(final String name, final Module parent, final Boolean defaultValue) {
        super(name, parent, defaultValue);
        this.mode = null;
    }

    public BooleanSetting(final String name, final Mode<?> parent, final Boolean defaultValue) {
        super(name, parent, defaultValue);
        this.mode = null;
    }

    public BooleanSetting(final String name, final Module parent, final Boolean defaultValue, final BooleanSupplier hideIf) {
        super(name, parent, defaultValue, hideIf);
        this.mode = null;
    }

    public BooleanSetting(final String name, final Mode<?> parent, final Boolean defaultValue, final BooleanSupplier hideIf) {
        super(name, parent, defaultValue, hideIf);
        this.mode = null;
    }

    public BooleanSetting(final String name, final Module parent, final Boolean defaultValue, final Mode<?> mode) {
        super(name, parent, defaultValue);
        this.mode = mode;
        getMode().getSettings().forEach(value -> value.setHideIf(() -> !getValue()));
    }

    public BooleanSetting(final String name, final Mode<?> parent, final Boolean defaultValue, final Mode<?> mode) {
        super(name, parent, defaultValue);
        this.mode = mode;
    }

    public BooleanSetting(final String name, final Module parent, final Boolean defaultValue, final BooleanSupplier hideIf, final Mode<?> mode) {
        super(name, parent, defaultValue, hideIf);
        this.mode = mode;
    }

    public BooleanSetting(final String name, final Mode<?> parent, final Boolean defaultValue, final BooleanSupplier hideIf, final Mode<?> mode) {
        super(name, parent, defaultValue, hideIf);
        this.mode = mode;
    }

    @Override
    public void setValue(final Boolean value) {
        super.setValue(value);

        if (this.mode != null && this.getParent() != null) {
            if (this.getParent().isToggled()) {
                if (this.getValue()) {
                    this.mode.register();
                } else {
                    this.mode.unregister();
                }
            }
        }
    }

    public Mode<?> getMode() {
        return mode;
    }

    @Override
    public List<Setting<?>> getSubValues() {
        if (getMode() == null) return null;
        else return getMode().getSettings();
    }

    @Override
    public void setValueAsObject(final Object value) {
        super.setValueAsObject(value);

        if (this.mode != null && this.getParent() != null) {
            if (this.getParent().isToggled() && this.getValue()) {
                if (this.getValue()) this.mode.onEnable();
                else this.mode.onDisable();
            }
        }
    }

}
