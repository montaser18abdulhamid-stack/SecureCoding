package Final;

public class Shipment {
    private int shipmentId;
    private String customerUsername;
    private String description;
    private String pickupAddress;
    private String deliveryAddress;
    private String assignedDriverUsername;
    private DeliveryStatus status;

    public Shipment(int shipmentId, String customerUsername, String description,
                    String pickupAddress, String deliveryAddress,
                    String assignedDriverUsername, DeliveryStatus status) {
        this.shipmentId = shipmentId;
        this.customerUsername = customerUsername;
        this.description = description;
        this.pickupAddress = pickupAddress;
        this.deliveryAddress = deliveryAddress;
        this.assignedDriverUsername = assignedDriverUsername;
        this.status = status;
    }

    public int getShipmentId() {
        return shipmentId;
    }

    public String getCustomerUsername() {
        return customerUsername;
    }

    public String getAssignedDriverUsername() {
        return assignedDriverUsername;
    }

    public DeliveryStatus getStatus() {
        return status;
    }

    public void setAssignedDriverUsername(String assignedDriverUsername) {
        this.assignedDriverUsername = assignedDriverUsername;
    }

    public void setStatus(DeliveryStatus status) {
        this.status = status;
    }

    public String getDescription() {
        return description;
    }

    public String getPickupAddress() {
        return pickupAddress;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public void display() {
        System.out.println("--------------------------------");
        System.out.println("Shipment ID: " + shipmentId);
        System.out.println("Customer: " + customerUsername);
        System.out.println("Description: " + description);
        System.out.println("Pickup Address: " + pickupAddress);
        System.out.println("Delivery Address: " + deliveryAddress);
        System.out.println("Assigned Driver: " +
                (assignedDriverUsername == null || assignedDriverUsername.isEmpty() ? "Not assigned" : assignedDriverUsername));
        System.out.println("Status: " + status);
        System.out.println("--------------------------------");
    }
}
