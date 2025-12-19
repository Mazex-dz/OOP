package drones;

import geographic.Position;

public class ExpressDrone extends Drone {

    public ExpressDrone(Position initialPosition) {
        super("ExpressDrone", 45.0, 1.0, initialPosition);
    }

    @Override
    public double calculateConsumption(double distance) {
        return distance * 4.0;
    }
}
