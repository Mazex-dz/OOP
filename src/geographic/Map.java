package geographic;

import java.util.ArrayList;
import java.util.List;

public class Map {
    private List<DeliveryZone> deliveryZones;
    private List<NoFlyZone> noFlyZones;

    public Map() {
        this.deliveryZones = new ArrayList<>();
        this.noFlyZones = new ArrayList<>();
    }

    public void addDeliveryZone(DeliveryZone zone) {
        deliveryZones.add(zone);
    }

    public void addNoFlyZone(NoFlyZone zone) {
        noFlyZones.add(zone);
    }

    public boolean isAllowed(Position p) {
        return !isForbidden(p);
    }

    public boolean isForbidden(Position p) {
        for (NoFlyZone zone : noFlyZones) {
            if (zone.contains(p)) {
                return true;
            }
        }
        return false;
    }

    public List<DeliveryZone> getDeliveryZones() {
        return deliveryZones;
    }

    public List<NoFlyZone> getNoFlyZones() {
        return noFlyZones;
    }
}
