package dev.px.leapfrog.Setting;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/**
 * @author Hazsi, modified by PX
 * @since 2025-02-22
 */
public abstract class Setting<T> {

    private final String name;
    private BooleanSupplier hideIf;
    private T value;
    private boolean visible;
    private SettingHolder parent;
    private Consumer<T> valueChangeConsumer;
    private T defaultValue;

    public Setting(final String name, final SettingHolder parent, final T defaultValue) {
        this(name, parent, defaultValue, null);
    }

    public Setting(final String name, final Mode<?> parent, final T defaultValue) {
        this(name, parent, defaultValue, null);
    }

    public Setting(final String name, final SettingHolder parent, final T defaultValue, final BooleanSupplier hideIf) {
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

    public SettingHolder getParent() {
        return parent;
    }

    public void setParent(SettingHolder parent) {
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

    public abstract List<Setting<?>> getSubValues();
}