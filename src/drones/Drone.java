package drones;

import geographic.Position;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public abstract class Drone {
    private static int idCounter = 1;

    protected int id;
    protected Position position;
    protected double battery; // 0-100%
    protected String model;
    protected double speed; // km/h
    protected double capacity; // kg
    protected String status; // AVAILABLE, IN_DELIVERY, RETURN_TO_BASE
    protected double totalDistance;
    protected List<Position> positionHistory;

    public Drone(String model, double speed, double capacity, Position initialPosition) {
        this.id = idCounter++;
        this.model = model;
        this.speed = speed;
        this.capacity = capacity;
        this.position = initialPosition;
        this.battery = 100.0;
        this.status = "AVAILABLE";
        this.totalDistance = 0.0;
        this.positionHistory = new ArrayList<>();
        this.positionHistory.add(initialPosition);
    }

    public abstract double calculateConsumption(double distance);

    public boolean canFlyTo(Position destination) {
        double distance = this.position.distanceTo(destination);
        // Round trip assumption for availability check
        double consumption = calculateConsumption(distance * 2);
        return battery >= consumption;
    }

    public void flyTo(Position destination) {
        // Updates position, battery, and history for one simulation step (1 minute)
        double step = getSpeed() / 60.0;
        Position previousPosition = new Position(position.getX(), position.getY());

        position.moveTo(destination, step);

        double traveled = previousPosition.distanceTo(position);
        totalDistance += traveled;
        double consumed = calculateConsumption(traveled);
        battery -= consumed;
        if (battery < 0)
            battery = 0;

        positionHistory.add(new Position(position.getX(), position.getY()));
    }

    public void recharge(double percentage) {
        this.battery += percentage;
        if (this.battery > 100)
            this.battery = 100;
    }

    public int getId() {
        return id;
    }

    public Position getPosition() {
        return position;
    }

    public double getBattery() {
        return battery;
    }

    public String getModel() {
        return model;
    }

    public double getSpeed() {
        return speed;
    }

    public double getCapacity() {
        return capacity;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public double getTotalDistance() {
        return totalDistance;
    }

    public List<Position> getPositionHistory() {
        return positionHistory;
    }

    @Override
    public String toString() {
        return String.format("Drone %d [%s] Status: %s, Battery: %.1f%%, Pos: %s", id, model, status, battery,
                position);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Drone))
            return false;
        Drone drone = (Drone) o;
        return id == drone.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
