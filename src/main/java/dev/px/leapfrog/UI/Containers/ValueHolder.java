package dev.px.leapfrog.UI.Containers;

public class ValueHolder<T extends Number & Comparable<T>> {

    private T value;
    private T minValue;
    private T maxValue;

    public ValueHolder(T value) {
        this.value = value;
        this.minValue = value;
        this.maxValue = value;
    }

    public ValueHolder(T initialValue, T minValue, T maxValue) {
        if (minValue.compareTo(maxValue) > 0) {
            throw new IllegalArgumentException("minValue cannot be greater than maxValue");
        }
        this.minValue = minValue;
        this.maxValue = maxValue;
        this.value = clamp(initialValue);
    }

    public T getValue() {
        return value;
    }

    public void setValue(T value) {
        this.value = clamp(value);
    }

    public void increment(Number amount) {
        this.value = clamp(add(this.value, amount));
    }

    public void decrement(Number amount) {
        this.value = clamp(subtract(this.value, amount));
    }

    private T clamp(T value) {
        if (value.compareTo(minValue) < 0) return minValue;
        if (value.compareTo(maxValue) > 0) return maxValue;
        return value;
    }

    private T add(T num, Number amount) {
        if (num instanceof Integer) {
            return (T) Integer.valueOf(num.intValue() + amount.intValue());
        } else if (num instanceof Double) {
            return (T) Double.valueOf(num.doubleValue() + amount.doubleValue());
        } else if (num instanceof Float) {
            return (T) Float.valueOf(num.floatValue() + amount.floatValue());
        } else if (num instanceof Long) {
            return (T) Long.valueOf(num.longValue() + amount.longValue());
        }
        throw new UnsupportedOperationException("Unsupported number type: " + num.getClass());
    }

    private T subtract(T num, Number amount) {
        if (num instanceof Integer) {
            return (T) Integer.valueOf(num.intValue() - amount.intValue());
        } else if (num instanceof Double) {
            return (T) Double.valueOf(num.doubleValue() - amount.doubleValue());
        } else if (num instanceof Float) {
            return (T) Float.valueOf(num.floatValue() - amount.floatValue());
        } else if (num instanceof Long) {
            return (T) Long.valueOf(num.longValue() - amount.longValue());
        }
        throw new UnsupportedOperationException("Unsupported number type: " + num.getClass());
    }

    @Override
    public String toString() {
        return "NumberBox{value=" + value + ", minValue=" + minValue + ", maxValue=" + maxValue + "}";
    }

}
