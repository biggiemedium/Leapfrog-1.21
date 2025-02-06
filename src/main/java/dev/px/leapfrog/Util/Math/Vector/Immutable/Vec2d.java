package dev.px.leapfrog.Util.Math.Vector.Immutable;

public class Vec2d {

    public double x;
    public double y;

    public Vec2d(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public Vec2d(Vec2d vec) {
        this(vec.x, vec.y);
    }

    public static Vec2d of(Vec2d vec) {
        return new Vec2d(vec.x, vec.y);
    }

    public static Vec2d of(double x, double y) {
        return new Vec2d(x, y);
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public Vec2d add(Vec2d other) {
        return new Vec2d(this.x + other.x, this.y + other.y);
    }

    public Vec2d subtract(Vec2d other) {
        return new Vec2d(this.x - other.x, this.y - other.y);
    }

    public Vec2d scale(double scalar) {
        return new Vec2d(this.x * scalar, this.y * scalar);
    }

    public double dot(Vec2d other) {
        return this.x * other.x + this.y * other.y;
    }

    public double magnitude() {
        return Math.sqrt(this.x * this.x + this.y * this.y);
    }

    public Vec2d normalize() {
        double mag = this.magnitude();
        if (mag == 0) return new Vec2d(0, 0);
        return this.scale(1 / mag);
    }

    public Vec2d rotate(double angleRadians) {
        double cos = Math.cos(angleRadians);
        double sin = Math.sin(angleRadians);
        return new Vec2d(
                this.x * cos - this.y * sin,
                this.x * sin + this.y * cos
        );
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Vec2d vec2d = (Vec2d) obj;
        return Double.compare(vec2d.x, x) == 0 &&
                Double.compare(vec2d.y, y) == 0;
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(x, y);
    }

    @Override
    public String toString() {
        return "Vec2d{" + "x=" + x + ", y=" + y + '}';
    }


}
