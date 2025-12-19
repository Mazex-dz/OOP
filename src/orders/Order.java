package orders;

import java.util.Objects;

public class Order {
    private static int idCounter = 1;

    private int id;
    private String client;
    private Deliverable deliverable;
    private double cost; // Initial price, then delivery fee
    private String urgency; // NORMAL or EXPRESS
    private String status; // PENDING, IN PROGRESS, DELIVERED, FAILED

    public static final String URGENCY_NORMAL = "NORMAL";
    public static final String URGENCY_EXPRESS = "EXPRESS";

    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_IN_PROGRESS = "IN PROGRESS";
    public static final String STATUS_DELIVERED = "DELIVERED";
    public static final String STATUS_FAILED = "FAILED";

    public Order(String client, Deliverable deliverable, String urgency, double cost) {
        this.id = idCounter++;
        this.client = client;
        this.deliverable = deliverable;
        this.urgency = urgency;
        this.cost = cost;
        this.status = STATUS_PENDING;
    }

    public int getId() {
        return id;
    }

    public String getClient() {
        return client;
    }

    public Deliverable getDeliverable() {
        return deliverable;
    }

    public double getCost() {
        return cost;
    }

    public void setCost(double cost) {
        this.cost = cost;
    }

    public String getUrgency() {
        return urgency;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return String.format("Order %d [Client: %s, Status: %s, Cost: %.2f, Urgency: %s]", id, client, status, cost,
                urgency);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Order))
            return false;
        Order order = (Order) o;
        return id == order.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
