package geographic;

public abstract class GeoZone {
    protected Position center;
    protected double radius;

    public GeoZone(Position center, double radius) {
        this.center = center;
        this.radius = radius;
    }

    public boolean contains(Position p) {
        return center.distanceTo(p) <= radius;
    }

    public Position getCenter() {
        return center;
    }

    public double getRadius() {
        return radius;
    }

    @Override
    public String toString() {
        return String.format("Center: %s, Radius: %.2f km", center, radius);
    }
}
