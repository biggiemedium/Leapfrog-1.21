package dev.px.leapfrog.Util.Math.Vector.Mutable;

import dev.px.leapfrog.Util.Math.Vector.Vector;

public class Vec2D<T extends Number> extends Vector<T> {

    public Vec2D(T x, T y) {
        super(x, y);
    }

    @Override
    public Vec2D<T> add(Vector<T> other) {
        if (other instanceof Vec2D) {
            Vec2D<T> o = (Vec2D<T>) other;
            return new Vec2D<>(addNumbers(this.x, o.x), addNumbers(this.y, o.y));
        } else {
            throw new IllegalArgumentException("Cannot add Vec2D with non-Vect2D");
        }
    }

    @Override
    public Vec2D<T> subtract(Vector<T> other) {
        if (other instanceof Vec2D) {
            Vec2D<T> o = (Vec2D<T>) other;
            return new Vec2D<>(subtractNumbers(this.x, o.x), subtractNumbers(this.y, o.y));
        } else {
            throw new IllegalArgumentException("Cannot subtract Vec2D with non-Vect2D");
        }
    }

    @Override
    public double magnitude() {
        return Math.sqrt(toDouble(x) * toDouble(x) + toDouble(y) * toDouble(y));
    }

    private double toDouble(T number) {
        return number.doubleValue();
    }

    private T addNumbers(T a, T b) {
        return (T) Double.valueOf(toDouble(a) + toDouble(b));
    }

    private T subtractNumbers(T a, T b) {
        return (T) Double.valueOf(toDouble(a) - toDouble(b));
    }
}
