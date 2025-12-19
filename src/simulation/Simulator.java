package simulation;

import control.ControlCenter;
import drones.*;
import geographic.*;
import orders.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Simulator {
    public static void main(String[] args) {
        // 1. Setup Environment
        Position basePosition = new Position(0, 0);
        Map map = new Map();

        // Add zones
        map.addDeliveryZone(new DeliveryZone(new Position(0, 0), 10.0)); // Central zone
        map.addNoFlyZone(new NoFlyZone(new Position(5, 5), 1.0)); // Some obstacle

        ControlCenter controlCenter = new ControlCenter(basePosition, map);

        // 2. Setup Fleet
        controlCenter.addDrone(new StandardDrone(new Position(0, 0)));
        controlCenter.addDrone(new StandardDrone(new Position(0, 0)));
        controlCenter.addDrone(new ExpressDrone(new Position(0, 0)));
        controlCenter.addDrone(new HeavyDrone(new Position(0, 0)));

        // 3. Setup Orders (Mock data)
        // Some initial orders
        controlCenter.addOrder(
                new Order("Client A", new StandardPackage(0.5, new Position(3, 4)), Order.URGENCY_NORMAL, 100)); // Dist
                                                                                                                 // ~5
        controlCenter.addOrder(
                new Order("Client B", new StandardPackage(0.8, new Position(-2, 2)), Order.URGENCY_EXPRESS, 150));
        controlCenter.addOrder(
                new Order("Client C", new StandardPackage(2.5, new Position(6, 6)), Order.URGENCY_NORMAL, 200)); // Might
                                                                                                                 // interact
                                                                                                                 // with
                                                                                                                 // NoFlyZone
                                                                                                                 // at
                                                                                                                 // 5,5?

        // Simulation Loop: 480 minutes (8 hours)
        System.out.println("Starting Simulation (480 minutes)...");

        for (int minute = 1; minute <= 480; minute++) {
            // Every so often, maybe add new orders?
            // For simplicity, let's just process the initial batch or add random ones.
            if (minute == 60) {
                controlCenter.addOrder(new Order("Client D", new StandardPackage(1.0, new Position(1, -5)),
                        Order.URGENCY_NORMAL, 120));
            }

            // 1. Assign Orders
            List<Order> pending = new ArrayList<>(controlCenter.getPendingOrders()); // Copy to avoid concurrent mod
            for (Order order : pending) {
                boolean assigned = controlCenter.assignOrder(order);
                if (assigned) {
                    System.out.printf("[Min %d] Assigned Order %d to a drone.%n", minute, order.getId());
                }
            }

            // 2. Move Drones
            for (Drone drone : controlCenter.getFleet()) {
                String status = drone.getStatus();

                if (status.equals("IN_DELIVERY")) {
                    Order order = controlCenter.getActiveAssignments().get(drone);
                    if (order != null) {
                        Position dest = order.getDeliverable().getDestination();

                        // Check if reached destination
                        if (drone.getPosition().distanceTo(dest) < 0.1) { // Threshold
                            // Deliver
                            System.out.printf("[Min %d] Drone %d delivered Order %d at %s%n", minute, drone.getId(),
                                    order.getId(), drone.getPosition());
                            order.setStatus(Order.STATUS_DELIVERED);
                            drone.setStatus("RETURN_TO_BASE");

                            // Update Stats
                            ControlCenter.totalDeliveries++;
                            // Remove from active assignments?
                            // We should probably keep it in history or simpler just remove key if we only
                            // track active.
                            // But wait, if I remove it, I lose the reference for "RETURN_TO_BASE" if I
                            // needed it.
                            // But returning to base assumes going to 'basePosition' which is in
                            // ControlCenter.
                            controlCenter.getActiveAssignments().remove(drone);
                        } else {
                            drone.flyTo(dest);
                        }
                    }
                } else if (status.equals("RETURN_TO_BASE")) {
                    if (drone.getPosition().distanceTo(basePosition) < 0.1) {
                        System.out.printf("[Min %d] Drone %d returned to base.%n", minute, drone.getId());
                        drone.setStatus("AVAILABLE");
                        drone.recharge(100); // Instant recharge or gradual? Spec doesn't detail recharge speed. Assume
                                             // instant or simple.
                        // "void recharge(double percentage)"
                        // Let's recharge fully for simplicity or add gradual logic?
                        // Spec doesn't mention recharge station logic, just the method.
                        // I'll instant recharge to keep it simple.
                    } else {
                        drone.flyTo(basePosition);
                    }
                }

                // Track stats
                ControlCenter.totalDistanceFleet += (drone.getSpeed() / 60.0); // Rough estimate or accumulated in
                                                                               // drone?
                // Actually drone tracks its own totalDistance.
            }
        }

        // Final Stats
        System.out.println("\n=== Final Statistics ===");
        System.out.println("Total Deliveries: " + ControlCenter.totalDeliveries);

        double totalDist = 0;
        Drone mostActive = null;
        double maxDist = -1;

        for (Drone d : controlCenter.getFleet()) {
            System.out.println(d);
            totalDist += d.getTotalDistance();
            if (d.getTotalDistance() > maxDist) {
                maxDist = d.getTotalDistance();
                mostActive = d;
            }
        }

        System.out.println("Total Fleet Distance: " + String.format("%.2f km", totalDist));
        if (mostActive != null) {
            System.out.printf("Most Active Drone: Drone %d (%s) with %.2f km%n", mostActive.getId(),
                    mostActive.getModel(), mostActive.getTotalDistance());
        }
    }
}
