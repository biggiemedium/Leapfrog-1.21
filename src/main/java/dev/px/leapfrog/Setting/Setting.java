package dev.px.leapfrog.Setting;


import dev.px.leapfrog.Module.Module;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/**
 * @author Hazsi
 * @since 10/10/2022
 *
 * Yes im skidding im too lazy to write my own what are you going to do
 */
public abstract class Setting<T> {

    private final String name;
    private BooleanSupplier hideIf;
    private T value;
    private boolean visible;
    private Module parent;
    private Consumer<T> valueChangeConsumer;
    private T defaultValue;

    public Setting(final String name, final dev.px.leapfrog.Module.Module parent, final T defaultValue) {
        this(name, parent, defaultValue, null);
    }


    public Setting(final String name, final Mode<?> parent, final T defaultValue) {
        this(name, parent, defaultValue, null);
    }

    public Setting(final String name, final dev.px.leapfrog.Module.Module parent, final T defaultValue, final BooleanSupplier hideIf) {
        this.name = name;
        this.hideIf = hideIf;
        this.parent = parent;
        this.defaultValue = defaultValue;
        this.setValue(defaultValue);
        parent.getSettings().add(this);
    }


    public Setting(final String name, final Mode<?> parent, final T defaultValue, final BooleanSupplier hideIf) {
        this.name = name;
        this.hideIf = hideIf;
        this.defaultValue = defaultValue;
        this.setValue(defaultValue);
        parent.getSettings().add(this);
    }

    public String getName() {
        return name;
    }

    public BooleanSupplier getHideIf() {
        return hideIf;
    }

    public void setHideIf(BooleanSupplier hideIf) {
        this.hideIf = hideIf;
    }

    public T getValue() {
        return value;
    }

    public void setValue(T value) {
        if (this.valueChangeConsumer != null) {
            this.valueChangeConsumer.accept(value);
        }
        this.value = value;
    }

    public void setValueAsObject(Object value) {
        if (this.valueChangeConsumer != null) {
            this.valueChangeConsumer.accept((T) value);
        }
        this.value = (T) value;
    }

    public boolean isVisible() {
        return visible;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    public dev.px.leapfrog.Module.Module getParent() {
        return parent;
    }

    public void setParent(dev.px.leapfrog.Module.Module parent) {
        this.parent = parent;
    }

    public Consumer<T> getValueChangeConsumer() {
        return valueChangeConsumer;
    }

    public void setValueChangeConsumer(Consumer<T> valueChangeConsumer) {
        this.valueChangeConsumer = valueChangeConsumer;
    }

    public T getDefaultValue() {
        return defaultValue;
    }

    public void setDefaultValue(T defaultValue) {
        this.defaultValue = defaultValue;
    }

    // Abstract method to be implemented by subclasses
    public abstract List<Setting<?>> getSubValues();
}