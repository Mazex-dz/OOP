package orders;

import geographic.Position;

public interface Deliverable {
    double getWeight();

    Position getDestination();
}
