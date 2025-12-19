package drones;

import geographic.Position;

public class HeavyDrone extends Drone {

    public HeavyDrone(Position initialPosition) {
        super("HeavyDrone", 20.0, 3.0, initialPosition);
    }

    @Override
    public double calculateConsumption(double distance) {
        return distance * 5.0;
    }

    @Override
    public double getSpeed() {
        if (this.battery < 20.0) {
            return 16.0;
        }
        return super.getSpeed();
    }
}
