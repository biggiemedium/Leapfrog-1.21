package dev.px.leapfrog.Util.Math.Vector;

public abstract class Vector<T extends Number> {
    protected T x;
    protected T y;

    public Vector(T x, T y) {
        this.x = x;
        this.y = y;
    }

    public T getX() {
        return x;
    }

    public T getY() {
        return y;
    }

    public abstract Vector<T> add(Vector<T> other);
    public abstract Vector<T> subtract(Vector<T> other);
    public abstract double magnitude();
}
