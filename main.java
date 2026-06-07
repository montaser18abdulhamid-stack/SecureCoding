package Final;
import java.util.Scanner;

public class main {
    private static Scanner input = new Scanner(System.in);
    private static FileManager fileManager = new FileManager();
    private static UserService userService = new UserService(fileManager);
    private static DeliveryService deliveryService = new DeliveryService(fileManager);

    public static void main(String[] args) {
        System.out.println("=================================");
        System.out.println(" Welcome to ShipTrack System");
        System.out.println(" Multi-file Eclipse Version");
        System.out.println("=================================");

        setupFirstAdminIfNeeded();

        while (true) {
            System.out.println("\nMain Menu");
            System.out.println("1. Login");
            System.out.println("2. Register as Customer");
            System.out.println("0. Exit");

            String choice = prompt("Choose: ");

            switch (choice) {
                case "1":
                    loginMenu();
                    break;
                case "2":
                    registerCustomer();
                    break;
                case "0":
                    System.out.println("Goodbye.");
                    SystemLogger.logAction("SYSTEM EXIT: Application closed");
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private static void setupFirstAdminIfNeeded() {
        if (userService.hasSystemAdmin()) {
            return;
        }

        System.out.println("\nNo system admin found.");
        System.out.println("Create the first system admin account.");

        boolean created = false;

        while (!created) {
            String username = prompt("Admin username: ");
            String password = prompt("Admin password: ");

            if (!userService.isPasswordValid(password)) {
                System.out.println("Please try again.");
                continue;
            }

            String name = prompt("Admin name: ");

            String idNumber = userService.generateNextId(Role.SYSTEM_ADMIN);
            System.out.println("Generated Admin ID: " + idNumber);

            String contactNumber = prompt("Admin contact number: ");

            created = userService.addUser(username, password, name, idNumber, contactNumber, Role.SYSTEM_ADMIN);

            if (!created) {
                System.out.println("Please try again.");
            }
        }

        System.out.println("First system admin created and saved to file.");
    }

    private static void loginMenu() {
        String username = prompt("Username: ");
        String password = prompt("Password: ");

        User user = userService.login(username, password);

        if (user == null) {
            return;
        }

        switch (user.getRole()) {
            case SYSTEM_ADMIN:
                adminMenu(user);
                break;
            case DISPATCHER:
                dispatcherMenu(user);
                break;
            case CUSTOMER:
                customerMenu(user);
                break;
            case DELIVERY_PERSONNEL:
                deliveryPersonnelMenu(user);
                break;
        }
    }

    private static void registerCustomer() {
        System.out.println("\nCustomer Registration");

        String username = prompt("Username: ");
        String password = prompt("Password: ");

        if (!userService.isPasswordValid(password)) {
            System.out.println("Customer registration cancelled. Please try again.");
            return;
        }

        String name = prompt("Name: ");

        String idNumber = userService.generateNextId(Role.CUSTOMER);
        System.out.println("Generated Customer ID: " + idNumber);

        String contactNumber = prompt("Contact Number: ");

        boolean success = userService.addUser(username, password, name, idNumber, contactNumber, Role.CUSTOMER);

        if (success) {
            System.out.println("Customer registered successfully and saved to file.");
        }
    }

    private static void adminMenu(User admin) {
        while (true) {
            System.out.println("\nSystem Admin Menu");
            System.out.println("1. Register Dispatcher");
            System.out.println("2. Remove Dispatcher or Delivery Personnel");
            System.out.println("3. Define Password Strength Requirements");
            System.out.println("4. Define Maximum Login Attempts");
            System.out.println("5. Lock User Account");
            System.out.println("6. Unlock User Account");
            System.out.println("7. View All Users");
            System.out.println("8. Update My Personal Information");
            System.out.println("9. View Password Policy");
            System.out.println("0. Logout");

            String choice = prompt("Choose: ");

            switch (choice) {
                case "1":
                    registerUserByRole(Role.DISPATCHER);
                    break;
                case "2":
                    removeStaffUser();
                    break;
                case "3":
                    updatePasswordPolicy();
                    break;
                case "4":
                    updateMaxLoginAttempts();
                    break;
                case "5":
                    lockUser();
                    break;
                case "6":
                    unlockUser();
                    break;
                case "7":
                    userService.displayAllUsers();
                    break;
                case "8":
                    updatePersonalInformation(admin);
                    break;
                case "9":
                    userService.getPasswordPolicy().display();
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private static void dispatcherMenu(User dispatcher) {
        while (true) {
            System.out.println("\nDispatcher Menu");
            System.out.println("1. Register Delivery Personnel");
            System.out.println("2. Assign Delivery to Driver");
            System.out.println("3. View All Shipments");
            System.out.println("4. Update Delivery Status");
            System.out.println("5. Update My Personal Information");
            System.out.println("6. View Delivery Personnel");
            System.out.println("0. Logout");

            String choice = prompt("Choose: ");

            switch (choice) {
                case "1":
                    registerUserByRole(Role.DELIVERY_PERSONNEL);
                    break;
                case "2":
                    assignDelivery();
                    break;
                case "3":
                    deliveryService.displayAllShipments();
                    break;
                case "4":
                    updateDeliveryStatus(dispatcher);
                    break;
                case "5":
                    updatePersonalInformation(dispatcher);
                    break;
                case "6":
                    userService.displayDrivers();
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private static void customerMenu(User customer) {
        while (true) {
            System.out.println("\nCustomer Menu");
            System.out.println("1. Create Shipment Request");
            System.out.println("2. Track My Packages");
            System.out.println("3. View My Personal Information");
            System.out.println("4. Update My Personal Information");
            System.out.println("0. Logout");

            String choice = prompt("Choose: ");

            switch (choice) {
                case "1":
                    createShipment(customer);
                    break;
                case "2":
                    deliveryService.displayCustomerShipments(customer.getUsername());
                    break;
                case "3":
                    viewPersonalInformation(customer);
                    break;
                case "4":
                    updatePersonalInformation(customer);
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private static void deliveryPersonnelMenu(User driver) {
        while (true) {
            System.out.println("\nDelivery Personnel Menu");
            System.out.println("1. View Assigned Deliveries");
            System.out.println("2. Update Delivery Status");
            System.out.println("3. View My Personal Information");
            System.out.println("4. Update My Personal Information");
            System.out.println("0. Logout");

            String choice = prompt("Choose: ");

            switch (choice) {
                case "1":
                    deliveryService.displayAssignedShipments(driver.getUsername());
                    break;
                case "2":
                    updateDeliveryStatus(driver);
                    break;
                case "3":
                    viewPersonalInformation(driver);
                    break;
                case "4":
                    updatePersonalInformation(driver);
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private static void registerUserByRole(Role role) {
        System.out.println("\nRegister " + role);

        String username = prompt("Username: ");
        String password = prompt("Password: ");

        if (!userService.isPasswordValid(password)) {
            System.out.println(role + " registration cancelled. Please try again.");
            return;
        }

        String name = prompt("Name: ");

        String idNumber = userService.generateNextId(role);
        System.out.println("Generated ID: " + idNumber);

        String contactNumber = prompt("Contact Number: ");

        boolean success = userService.addUser(username, password, name, idNumber, contactNumber, role);

        if (success) {
            System.out.println(role + " registered successfully and saved to file.");
        }
    }

    private static void removeStaffUser() {
        String username = prompt("Enter username to remove: ");

        boolean success = userService.removeDispatcherOrDeliveryPersonnel(username);

        if (success) {
            System.out.println("User removed successfully and file updated.");
        } else {
            System.out.println("User cannot be removed or does not exist.");
        }
    }

    private static void updatePasswordPolicy() {
        System.out.println("\nUpdate Password Strength Requirements");

        int minLength = readInt("Minimum number of characters: ");
        int minUppercase = readInt("Minimum uppercase letters: ");
        int minLowercase = readInt("Minimum lowercase letters: ");
        int minDigits = readInt("Minimum digits: ");
        int minSpecial = readInt("Minimum special characters: ");

        userService.getPasswordPolicy().setMinLength(minLength);
        userService.getPasswordPolicy().setMinUppercase(minUppercase);
        userService.getPasswordPolicy().setMinLowercase(minLowercase);
        userService.getPasswordPolicy().setMinDigits(minDigits);
        userService.getPasswordPolicy().setMinSpecial(minSpecial);
        userService.savePasswordPolicy();

        System.out.println("Password policy updated and saved to file.");
        SystemLogger.logAction("ADMIN ACTION: Password policy was updated");
    }

    private static void updateMaxLoginAttempts() {
        int attempts = readInt("Maximum login attempts: ");
        userService.getPasswordPolicy().setMaxLoginAttempts(attempts);
        userService.savePasswordPolicy();

        System.out.println("Maximum login attempts updated and saved to file.");
        SystemLogger.logAction("ADMIN ACTION: Maximum login attempts was updated to [" + attempts + "]");
    }

    private static void lockUser() {
        String username = prompt("Username to lock: ");

        if (userService.lockAccount(username)) {
            System.out.println("Account locked successfully and file updated.");
        } else {
            System.out.println("User not found.");
        }
    }

    private static void unlockUser() {
        String username = prompt("Username to unlock: ");

        if (userService.unlockAccount(username)) {
            System.out.println("Account unlocked successfully and file updated.");
        } else {
            System.out.println("User not found.");
        }
    }

    private static void viewPersonalInformation(User user) {
        System.out.println("\nMy Personal Information");
        user.display();

        SystemLogger.logAction("PROFILE VIEW: User [" + user.getUsername() + "] viewed their personal information");
    }

    private static void updatePersonalInformation(User user) {
        System.out.println("\nUpdate Personal Information");

        String name = prompt("New name: ");
        String contactNumber = prompt("New contact number: ");

        userService.updatePersonalInformation(user, name, contactNumber);

        System.out.println("Personal information updated and saved to file.");
    }

    private static void createShipment(User customer) {
        System.out.println("\nCreate Shipment Request");

        String description = prompt("Package description: ");
        String pickupAddress = prompt("Pickup address: ");
        String deliveryAddress = prompt("Delivery address: ");

        Shipment shipment = deliveryService.createShipment(
                customer.getUsername(),
                description,
                pickupAddress,
                deliveryAddress
        );

        System.out.println("Shipment created successfully and saved to file.");
        System.out.println("Tracking ID: " + shipment.getShipmentId());
    }

    private static void assignDelivery() {
        int shipmentId = readInt("Shipment ID: ");
        String driverUsername = prompt("Driver username: ");

        User driver = userService.getUser(driverUsername);

        boolean success = deliveryService.assignDelivery(shipmentId, driver);

        if (success) {
            System.out.println("Delivery assigned successfully and file updated.");
        } else {
            System.out.println("Failed to assign delivery.");
        }
    }

    private static void updateDeliveryStatus(User user) {
        int shipmentId = readInt("Shipment ID: ");

        System.out.println("Available statuses:");
        System.out.println("- pending");
        System.out.println("- picked up");
        System.out.println("- in transit");
        System.out.println("- delivered");

        String status = prompt("New status: ");

        boolean success = deliveryService.updateStatus(user, shipmentId, status);

        if (success) {
            System.out.println("Delivery status updated successfully and file updated.");
        } else {
            System.out.println("Failed to update status.");
        }
    }

    private static String prompt(String message) {
        System.out.print(message);
        return input.nextLine().trim();
    }

    private static int readInt(String message) {
        while (true) {
            try {
                System.out.print(message);
                return Integer.parseInt(input.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }
}