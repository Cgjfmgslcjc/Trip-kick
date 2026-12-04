package dev.tripkick.common;

/** Small immutable vector type used by loader-independent gameplay rules. */
public record Vec3(double x, double y, double z) {
    public static final Vec3 ZERO = new Vec3(0, 0, 0);

    public Vec3 add(Vec3 other) {
        return new Vec3(x + other.x, y + other.y, z + other.z);
    }

    public Vec3 subtract(Vec3 other) {
        return new Vec3(x - other.x, y - other.y, z - other.z);
    }

    public Vec3 scale(double factor) {
        return new Vec3(x * factor, y * factor, z * factor);
    }

    public double dot(Vec3 other) {
        return x * other.x + y * other.y + z * other.z;
    }

    public double lengthSquared() {
        return dot(this);
    }

    public double length() {
        return Math.sqrt(lengthSquared());
    }

    public Vec3 normalize() {
        double length = length();
        return length < 1.0e-9 ? ZERO : scale(1.0 / length);
    }

    public double horizontalLengthSquared() {
        return x * x + z * z;
    }

    public Vec3 horizontalNormalize() {
        double length = Math.sqrt(horizontalLengthSquared());
        return length < 1.0e-9 ? ZERO : new Vec3(x / length, 0, z / length);
    }
}
