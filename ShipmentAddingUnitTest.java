package Final;
import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class ShipmentAddingUnitTest {

    private FileManager fileManager;
    private DeliveryService deliveryService;

    @BeforeEach
    public void setup() {
        deleteDataFolder(new File("data"));

        fileManager = new FileManager();
        deliveryService = new DeliveryService(fileManager);
    }

    @Test
    public void testCreateShipmentSuccessfully() {
        Shipment shipment = deliveryService.createShipment(
                "customer",
                "Laptop package",
                "Amman",
                "Zarqa"
        );

        assertNotNull(shipment);
        assertEquals(1, shipment.getShipmentId());
        assertEquals("customer", shipment.getCustomerUsername());
        assertEquals("Laptop package", shipment.getDescription());
        assertEquals("Amman", shipment.getPickupAddress());
        assertEquals("Zarqa", shipment.getDeliveryAddress());
        assertEquals(DeliveryStatus.PENDING, shipment.getStatus());
    }

    @Test
    public void testShipmentIsSavedToFile() throws Exception {
        deliveryService.createShipment(
                "customer",
                "Phone package",
                "Irbid",
                "Amman"
        );

        Path shipmentFile = Path.of("data", "shipments.txt");

        assertTrue(Files.exists(shipmentFile));

        String fileContent = Files.readString(shipmentFile);

        assertTrue(fileContent.contains("customer"));
        assertTrue(fileContent.contains("Phone package"));
        assertTrue(fileContent.contains("Irbid"));
        assertTrue(fileContent.contains("Amman"));
        assertTrue(fileContent.contains("PENDING"));
    }

    @Test
    public void testMultipleShipmentsGetDifferentIds() {
        Shipment shipment1 = deliveryService.createShipment(
                "customer1",
                "Package 1",
                "Amman",
                "Zarqa"
        );

        Shipment shipment2 = deliveryService.createShipment(
                "customer2",
                "Package 2",
                "Irbid",
                "Aqaba"
        );

        assertEquals(1, shipment1.getShipmentId());
        assertEquals(2, shipment2.getShipmentId());
        assertNotEquals(shipment1.getShipmentId(), shipment2.getShipmentId());
    }

    @Test
    public void testNewShipmentHasNoAssignedDriverAtStart() {
        Shipment shipment = deliveryService.createShipment(
                "customer",
                "Book package",
                "Madaba",
                "Salt"
        );

        assertTrue(
                shipment.getAssignedDriverUsername() == null ||
                shipment.getAssignedDriverUsername().isEmpty()
        );
    }

    private void deleteDataFolder(File file) {
        if (!file.exists()) {
            return;
        }

        if (file.isDirectory()) {
            File[] files = file.listFiles();

            if (files != null) {
                for (File child : files) {
                    deleteDataFolder(child);
                }
            }
        }

        file.delete();
    }
}