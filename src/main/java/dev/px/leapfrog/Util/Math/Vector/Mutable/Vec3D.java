package dev.px.leapfrog.Util.Math.Vector.Mutable;

import dev.px.leapfrog.Util.Math.Vector.Vector;

public class Vec3D<T extends Number> extends Vec2D<T> {
    private T z;

    public Vec3D(T x, T y, T z) {
        super(x, y);
        this.z = z;
    }

    public T getZ() {
        return z;
    }

    @Override
    public Vec3D<T> add(Vector<T> other) {
        if (other instanceof Vec3D) {
            Vec3D<T> o = (Vec3D<T>) other;
            return new Vec3D<>(addNumbers(this.x, o.x), addNumbers(this.y, o.y), addNumbers(this.z, o.z));
        } else {
            throw new IllegalArgumentException("Cannot add Vec3D with non-Vect3D");
        }
    }

    @Override
    public Vec3D<T> subtract(Vector<T> other) {
        if (other instanceof Vec3D) {
            Vec3D<T> o = (Vec3D<T>) other;
            return new Vec3D<>(subtractNumbers(this.x, o.x), subtractNumbers(this.y, o.y), subtractNumbers(this.z, o.z));
        } else {
            throw new IllegalArgumentException("Cannot subtract Vec3D with non-Vect3D");
        }
    }

    @Override
    public double magnitude() {
        return Math.sqrt(toDouble(x) * toDouble(x) + toDouble(y) * toDouble(y) + toDouble(z) * toDouble(z));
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
