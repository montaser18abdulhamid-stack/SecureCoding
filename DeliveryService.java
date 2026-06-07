package Final;
import java.util.HashMap;
import java.util.Map;

public class DeliveryService {
    private Map<Integer, Shipment> shipments;
    private FileManager fileManager;
    private int nextShipmentId;

    public DeliveryService(FileManager fileManager) {
        this.fileManager = fileManager;
        this.shipments = fileManager.loadShipments();
        this.nextShipmentId = calculateNextShipmentId();
    }

    private int calculateNextShipmentId() {
        int maxId = 0;

        for (Integer shipmentId : shipments.keySet()) {
            if (shipmentId > maxId) {
                maxId = shipmentId;
            }
        }

        return maxId + 1;
    }

    public Shipment createShipment(String customerUsername, String description,
            String pickupAddress, String deliveryAddress) {
Shipment shipment = new Shipment(
nextShipmentId,
customerUsername,
description,
pickupAddress,
deliveryAddress,
"",
DeliveryStatus.PENDING
);

shipments.put(nextShipmentId, shipment);
fileManager.saveShipments(shipments);

SystemLogger.logAction("SHIPMENT CREATED: ID [" + shipment.getShipmentId() + "] by Customer [" + customerUsername + "]");

nextShipmentId++;

return shipment;
}

    public boolean assignDelivery(int shipmentId, User driver) {
        Shipment shipment = shipments.get(shipmentId);

        if (shipment == null) {
            System.out.println("Shipment not found.");
            SystemLogger.logAction("DISPATCH ACTION FAILED: Shipment [" + shipmentId + "] not found");
            return false;
        }

        if (driver == null || driver.getRole() != Role.DELIVERY_PERSONNEL) {
            System.out.println("Invalid delivery personnel.");
            SystemLogger.logAction("DISPATCH ACTION FAILED: Invalid driver for shipment [" + shipmentId + "]");
            return false;
        }

        shipment.setAssignedDriverUsername(driver.getUsername());
        fileManager.saveShipments(shipments);

        SystemLogger.logAction("DISPATCH ACTION: Dispatcher assigned shipment [" + shipmentId + "] to Driver [" + driver.getUsername() + "]");

        return true;
    }

    public boolean updateStatus(User user, int shipmentId, String statusInput) {
        Shipment shipment = shipments.get(shipmentId);

        if (shipment == null) {
            System.out.println("Shipment not found.");
            SystemLogger.logAction("STATUS UPDATE FAILED: Shipment [" + shipmentId + "] not found");
            return false;
        }

        DeliveryStatus newStatus = convertStatus(statusInput);

        if (newStatus == null) {
            System.out.println("Invalid status.");
            SystemLogger.logAction("STATUS UPDATE FAILED: Invalid status [" + statusInput + "] for shipment [" + shipmentId + "]");
            return false;
        }

        if (user.getRole() == Role.DISPATCHER) {
            if (newStatus == DeliveryStatus.PENDING ||
                newStatus == DeliveryStatus.IN_TRANSIT ||
                newStatus == DeliveryStatus.DELIVERED) {

                shipment.setStatus(newStatus);
                fileManager.saveShipments(shipments);

                SystemLogger.logAction("STATUS UPDATE: Shipment [" + shipmentId + "] updated to [" + newStatus + "] by Dispatcher [" + user.getUsername() + "]");

                return true;
            }

            System.out.println("Dispatcher can only use pending, in transit, or delivered.");
            SystemLogger.logAction("STATUS UPDATE FAILED: Dispatcher [" + user.getUsername() + "] tried invalid status [" + newStatus + "]");
            return false;
        }

        if (user.getRole() == Role.DELIVERY_PERSONNEL) {
            if (shipment.getAssignedDriverUsername() == null ||
                !shipment.getAssignedDriverUsername().equals(user.getUsername())) {
                System.out.println("This delivery is not assigned to you.");
                SystemLogger.logAction("STATUS UPDATE FAILED: Driver [" + user.getUsername() + "] tried to update unassigned shipment [" + shipmentId + "]");
                return false;
            }

            if (newStatus == DeliveryStatus.PICKED_UP ||
                newStatus == DeliveryStatus.IN_TRANSIT ||
                newStatus == DeliveryStatus.DELIVERED) {

                shipment.setStatus(newStatus);
                fileManager.saveShipments(shipments);

                SystemLogger.logAction("STATUS UPDATE: Shipment [" + shipmentId + "] updated to [" + newStatus + "] by Driver [" + user.getUsername() + "]");

                return true;
            }

            System.out.println("Delivery personnel can only use picked up, in transit, or delivered.");
            SystemLogger.logAction("STATUS UPDATE FAILED: Driver [" + user.getUsername() + "] tried invalid status [" + newStatus + "]");
            return false;
        }

        System.out.println("You do not have permission to update delivery status.");
        SystemLogger.logAction("STATUS UPDATE FAILED: User [" + user.getUsername() + "] has no permission to update shipment [" + shipmentId + "]");

        return false;
    }

    private DeliveryStatus convertStatus(String statusInput) {
        statusInput = statusInput.trim().toUpperCase().replace(" ", "_");

        try {
            return DeliveryStatus.valueOf(statusInput);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    public void displayAllShipments() {
        if (shipments.isEmpty()) {
            System.out.println("No shipments found.");
            return;
        }

        for (Shipment shipment : shipments.values()) {
            shipment.display();
        }
    }

    public void displayCustomerShipments(String customerUsername) {
        boolean found = false;

        for (Shipment shipment : shipments.values()) {
            if (shipment.getCustomerUsername().equals(customerUsername)) {
                shipment.display();
                found = true;
            }
        }

        if (!found) {
            System.out.println("No shipments found for this customer.");
        }

        SystemLogger.logAction("DATA ACCESSED: Customer [" + customerUsername + "] viewed their package tracking records");
    }

    public void displayAssignedShipments(String driverUsername) {
        boolean found = false;

        for (Shipment shipment : shipments.values()) {
            if (driverUsername.equals(shipment.getAssignedDriverUsername())) {
                shipment.display();
                found = true;
            }
        }

        if (!found) {
            System.out.println("No deliveries assigned to you.");
        }

        SystemLogger.logAction("DATA ACCESSED: Delivery driver [" + driverUsername + "] viewed their assigned deliveries");
    }
}