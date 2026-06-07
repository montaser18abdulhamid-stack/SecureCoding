package Final;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class FileManager {
    private static final String DATA_FOLDER = "data";
    private static final String USERS_FILE = DATA_FOLDER + File.separator + "users.txt";
    private static final String CREDENTIALS_FILE = DATA_FOLDER + File.separator + "credentials.txt";
    private static final String STATUS_FILE = DATA_FOLDER + File.separator + "account_status.txt";
    private static final String SHIPMENTS_FILE = DATA_FOLDER + File.separator + "shipments.txt";
    private static final String POLICY_FILE = DATA_FOLDER + File.separator + "password_policy.txt";

    public FileManager() {
        createDataFolder();
        createFileIfMissing(USERS_FILE);
        createFileIfMissing(CREDENTIALS_FILE);
        createFileIfMissing(STATUS_FILE);
        createFileIfMissing(SHIPMENTS_FILE);
        createFileIfMissing(POLICY_FILE);
    }

    private void createDataFolder() {
        File folder = new File(DATA_FOLDER);

        if (!folder.exists()) {
            folder.mkdirs();
        }
    }

    private void createFileIfMissing(String fileName) {
        try {
            File file = new File(fileName);

            if (!file.exists()) {
                file.createNewFile();
            }
        } catch (IOException e) {
            System.out.println("Could not create file: " + fileName);
        }
    }

    public Map<String, User> loadUsers() {
        Map<String, String> credentials = loadCredentials();
        Map<String, String[]> accountStatus = loadAccountStatus();
        Map<String, User> users = new HashMap<String, User>();

        try (BufferedReader reader = new BufferedReader(new FileReader(USERS_FILE))) {
            String line;

            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] parts = line.split("\\|", -1);

                /*
                 * users.txt format:
                 * username|name|idNumber|contactNumber|role
                 */
                if (parts.length == 5) {
                    String username = parts[0];
                    String name = parts[1];
                    String idNumber = parts[2];
                    String contactNumber = parts[3];
                    Role role = Role.valueOf(parts[4]);

                    String passwordHash = credentials.get(username);

                    if (passwordHash == null) {
                        continue;
                    }

                    int failedAttempts = 0;
                    boolean locked = false;

                    String[] statusParts = accountStatus.get(username);

                    if (statusParts != null) {
                        failedAttempts = Integer.parseInt(statusParts[0]);
                        locked = Boolean.parseBoolean(statusParts[1]);
                    }

                    User user = new User(
                            username,
                            name,
                            idNumber,
                            contactNumber,
                            role,
                            passwordHash,
                            failedAttempts,
                            locked
                    );

                    users.put(username, user);
                }
            }
        } catch (Exception e) {
            System.out.println("Could not read users file.");
        }

        return users;
    }

    private Map<String, String> loadCredentials() {
        Map<String, String> credentials = new HashMap<String, String>();

        try (BufferedReader reader = new BufferedReader(new FileReader(CREDENTIALS_FILE))) {
            String line;

            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }

                /*
                 * credentials.txt format:
                 * username|passwordHash
                 */
                String[] parts = line.split("\\|", -1);

                if (parts.length == 2) {
                    String username = parts[0];
                    String passwordHash = parts[1];

                    credentials.put(username, passwordHash);
                }
            }
        } catch (Exception e) {
            System.out.println("Could not read credentials file.");
        }

        return credentials;
    }

    private Map<String, String[]> loadAccountStatus() {
        Map<String, String[]> accountStatus = new HashMap<String, String[]>();

        try (BufferedReader reader = new BufferedReader(new FileReader(STATUS_FILE))) {
            String line;

            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }

                /*
                 * account_status.txt format:
                 * username|failedLoginAttempts|locked
                 */
                String[] parts = line.split("\\|", -1);

                if (parts.length == 3) {
                    String username = parts[0];
                    String failedLoginAttempts = parts[1];
                    String locked = parts[2];

                    accountStatus.put(username, new String[] { failedLoginAttempts, locked });
                }
            }
        } catch (Exception e) {
            System.out.println("Could not read account status file.");
        }

        return accountStatus;
    }

    public void saveUsers(Map<String, User> users) {
        saveUserProfiles(users);
        saveUserCredentials(users);
        saveAccountStatus(users);
    }

    private void saveUserProfiles(Map<String, User> users) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(USERS_FILE))) {
            for (User user : users.values()) {
                writer.write(clean(user.getUsername()) + "|" +
                        clean(user.getName()) + "|" +
                        clean(user.getIdNumber()) + "|" +
                        clean(user.getContactNumber()) + "|" +
                        user.getRole());

                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Could not save users file.");
        }
    }

    private void saveUserCredentials(Map<String, User> users) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(CREDENTIALS_FILE))) {
            for (User user : users.values()) {
                writer.write(clean(user.getUsername()) + "|" +
                        user.getPasswordHash());

                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Could not save credentials file.");
        }
    }

    private void saveAccountStatus(Map<String, User> users) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(STATUS_FILE))) {
            for (User user : users.values()) {
                writer.write(clean(user.getUsername()) + "|" +
                        user.getFailedLoginAttempts() + "|" +
                        user.isLocked());

                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Could not save account status file.");
        }
    }

    public Map<Integer, Shipment> loadShipments() {
        Map<Integer, Shipment> shipments = new HashMap<Integer, Shipment>();

        try (BufferedReader reader = new BufferedReader(new FileReader(SHIPMENTS_FILE))) {
            String line;

            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] parts = line.split("\\|", -1);

                if (parts.length != 7) {
                    continue;
                }

                int shipmentId = Integer.parseInt(parts[0]);
                String customerUsername = parts[1];
                String description = parts[2];
                String pickupAddress = parts[3];
                String deliveryAddress = parts[4];
                String assignedDriverUsername = parts[5];
                DeliveryStatus status = DeliveryStatus.valueOf(parts[6]);

                Shipment shipment = new Shipment(
                        shipmentId,
                        customerUsername,
                        description,
                        pickupAddress,
                        deliveryAddress,
                        assignedDriverUsername,
                        status
                );

                shipments.put(shipmentId, shipment);
            }
        } catch (Exception e) {
            System.out.println("Could not read shipments file.");
        }

        return shipments;
    }

    public void saveShipments(Map<Integer, Shipment> shipments) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(SHIPMENTS_FILE))) {
            for (Shipment shipment : shipments.values()) {
                writer.write(shipment.getShipmentId() + "|" +
                        clean(shipment.getCustomerUsername()) + "|" +
                        clean(shipment.getDescription()) + "|" +
                        clean(shipment.getPickupAddress()) + "|" +
                        clean(shipment.getDeliveryAddress()) + "|" +
                        clean(shipment.getAssignedDriverUsername()) + "|" +
                        shipment.getStatus());

                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Could not save shipments file.");
        }
    }

    public PasswordPolicy loadPasswordPolicy() {
        try (BufferedReader reader = new BufferedReader(new FileReader(POLICY_FILE))) {
            String line = reader.readLine();

            if (line == null || line.trim().isEmpty()) {
                PasswordPolicy defaultPolicy = new PasswordPolicy();
                savePasswordPolicy(defaultPolicy);
                return defaultPolicy;
            }

            String[] parts = line.split("\\|", -1);

            if (parts.length != 6) {
                PasswordPolicy defaultPolicy = new PasswordPolicy();
                savePasswordPolicy(defaultPolicy);
                return defaultPolicy;
            }

            int minLength = Integer.parseInt(parts[0]);
            int minUppercase = Integer.parseInt(parts[1]);
            int minLowercase = Integer.parseInt(parts[2]);
            int minDigits = Integer.parseInt(parts[3]);
            int minSpecial = Integer.parseInt(parts[4]);
            int maxLoginAttempts = Integer.parseInt(parts[5]);

            return new PasswordPolicy(
                    minLength,
                    minUppercase,
                    minLowercase,
                    minDigits,
                    minSpecial,
                    maxLoginAttempts
            );

        } catch (Exception e) {
            PasswordPolicy defaultPolicy = new PasswordPolicy();
            savePasswordPolicy(defaultPolicy);
            return defaultPolicy;
        }
    }

    public void savePasswordPolicy(PasswordPolicy policy) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(POLICY_FILE))) {
            writer.write(policy.getMinLength() + "|" +
                    policy.getMinUppercase() + "|" +
                    policy.getMinLowercase() + "|" +
                    policy.getMinDigits() + "|" +
                    policy.getMinSpecial() + "|" +
                    policy.getMaxLoginAttempts());
        } catch (IOException e) {
            System.out.println("Could not save password policy file.");
        }
    }

    private String clean(String value) {
        if (value == null) {
            return "";
        }

        return value.replace("|", " ").replace("\n", " ").replace("\r", " ");
    }
}