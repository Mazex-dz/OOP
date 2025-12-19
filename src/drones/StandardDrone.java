package drones;

import geographic.Position;

public class StandardDrone extends Drone {

    public StandardDrone(Position initialPosition) {
        super("StandardDrone", 30.0, 1.0, initialPosition);
    }

    @Override
    public double calculateConsumption(double distance) {
        return distance * 3.0;
    }
}
