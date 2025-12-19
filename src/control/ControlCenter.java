package control;

import drones.Drone;
import geographic.Map;
import geographic.Position;
import orders.Order;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class ControlCenter {
    private List<Drone> fleet;
    private List<Order> pendingOrders;
    private Position base;
    private Map map;
    private List<Order> processedOrders;
    private java.util.Map<Drone, Order> activeAssignments; // To track running deliveries

    // Global statistics
    public static int totalDeliveries = 0;
    public static double totalDistanceFleet = 0;
    public static double totalEnergyConsumed = 0;

    public ControlCenter(Position base, Map map) {
        this.base = base;
        this.map = map;
        this.fleet = new ArrayList<>();
        this.pendingOrders = new ArrayList<>();
        this.processedOrders = new ArrayList<>();
        this.activeAssignments = new HashMap<>();
    }

    public void addDrone(Drone drone) {
        fleet.add(drone);
    }

    public void addOrder(Order order) {
        pendingOrders.add(order);
    }

    public List<Drone> getFleet() {
        return fleet;
    }

    public List<Order> getPendingOrders() {
        return pendingOrders;
    }

    public List<Order> getProcessedOrders() {
        return processedOrders;
    }

    public java.util.Map<Drone, Order> getActiveAssignments() {
        return activeAssignments;
    }

    public Position getBase() {
        return base;
    }

    public Drone findDroneForOrder(Order order) {
        for (Drone drone : fleet) {
            String status = drone.getStatus();
            // Assuming "AVAILABLE" or "RETURN_TO_BASE" check? Spec says
            // AVAILABLE->IN_DELIVERY.
            // So logic checks only AVAILABLE.
            if (!status.equals("AVAILABLE"))
                continue;

            // Check capacity
            if (drone.getCapacity() < order.getDeliverable().getWeight())
                continue;

            // Check allowed destination
            Position dest = order.getDeliverable().getDestination();
            if (!map.isAllowed(dest))
                continue;

            // Check battery for round trip (Current -> Dest -> Base)
            double distanceToDest = drone.getPosition().distanceTo(dest);
            double distanceReturn = dest.distanceTo(base);
            double totalDist = distanceToDest + distanceReturn;

            double consumption = drone.calculateConsumption(totalDist);
            if (drone.getBattery() >= consumption) {
                return drone;
            }
        }
        return null;
    }

    public boolean assignOrder(Order order) {
        Drone drone = findDroneForOrder(order);
        if (drone != null) {
            double fee = calculateDeliveryCost(order, drone);
            order.setCost(fee);
            order.setStatus(Order.STATUS_IN_PROGRESS);
            drone.setStatus("IN_DELIVERY");

            pendingOrders.remove(order);
            processedOrders.add(order);
            activeAssignments.put(drone, order);

            return true;
        } else {
            if (!pendingOrders.contains(order)) {
                pendingOrders.add(order);
            }
            return false;
        }
    }

    public double calculateDeliveryCost(Order order, Drone drone) {
        double initialPrice = order.getCost();

        Position dest = order.getDeliverable().getDestination();
        double distOut = drone.getPosition().distanceTo(dest);
        double distRet = dest.distanceTo(base);
        double totalDist = distOut + distRet;

        double consumptionPct = drone.calculateConsumption(totalDist); // % needed

        double operationCost = (totalDist * 0.1) + (consumptionPct * 0.02) + 20.0;

        double insurance = Math.max(initialPrice * 0.02, 10.0);
        if (Order.URGENCY_EXPRESS.equals(order.getUrgency())) {
            insurance += 20.0;
        }

        return operationCost + insurance;
    }
}
