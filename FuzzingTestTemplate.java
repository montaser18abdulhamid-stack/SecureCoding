package Final;
import com.code_intelligence.jazzer.api.FuzzedDataProvider;
import com.code_intelligence.jazzer.api.FuzzerSecurityIssueLow;
import com.code_intelligence.jazzer.api.FuzzerSecurityIssueMedium;

import java.io.File;
import java.io.OutputStream;
import java.io.PrintStream;
import java.util.List;
import java.util.Map;

public class FuzzingTestTemplate {

    public static void fuzzerTestOneInput(FuzzedDataProvider data) {
        runSilently(() -> {
            int target = data.consumeInt(1, 3);

            switch (target) {
                case 1:
                    fuzzLoginAndLockout(data);
                    break;
                case 2:
                    fuzzShipmentAdding(data);
                    break;
                case 3:
                    fuzzPasswordPolicy(data);
                    break;
            }
        });
    }

    // Login and Lockout Fuzzing
    private static void fuzzLoginAndLockout(FuzzedDataProvider data) {
        deleteDataFolder(new File("data"));

        FileManager fileManager = new FileManager();
        UserService userService = new UserService(fileManager);

        String fuzzUsername = data.consumeString(20).trim().toLowerCase();
        String fuzzName = data.consumeString(30);
        String fuzzContact = data.consumeString(20);
        String fuzzPassword = data.consumeString(40);
        String fuzzWrongPassword = data.consumeString(40);

        if (fuzzUsername.isEmpty()) {
            return;
        }

        if (fuzzPassword.equals(fuzzWrongPassword)) {
            return;
        }

        String generatedId = userService.generateNextId(Role.CUSTOMER);

        try {
            boolean created = userService.addUser(
                    fuzzUsername,
                    fuzzPassword,
                    fuzzName,
                    generatedId,
                    fuzzContact,
                    Role.CUSTOMER
            );

            if (!created) {
                return;
            }

            User loginResult = userService.login(fuzzUsername, fuzzPassword);

            if (loginResult == null) {
                throw new FuzzerSecurityIssueMedium("Login Error: registered user could not login with correct password");
            }

            if (!loginResult.getUsername().equals(fuzzUsername)) {
                throw new FuzzerSecurityIssueMedium("Login Error: login returned the wrong user");
            }

            int maxAttempts = userService.getPasswordPolicy().getMaxLoginAttempts();

            for (int i = 0; i < maxAttempts; i++) {
                userService.login(fuzzUsername, fuzzWrongPassword);
            }

            User lockedLoginResult = userService.login(fuzzUsername, fuzzPassword);

            if (lockedLoginResult != null) {
                throw new FuzzerSecurityIssueMedium("Lockout Error: account was not locked after failed attempts");
            }

            User storedUser = userService.getUser(fuzzUsername);

            if (storedUser == null) {
                throw new FuzzerSecurityIssueMedium("Login Error: user disappeared after fuzzing");
            }

            if (!storedUser.isLocked()) {
                throw new FuzzerSecurityIssueMedium("Lockout Error: locked flag was not set");
            }

        } catch (FuzzerSecurityIssueLow | FuzzerSecurityIssueMedium e) {
            throw e;
        } catch (Exception e) {
            throw new FuzzerSecurityIssueMedium("Login and lockout function crashed with fuzzed input");
        }
    }

    // Shipment Adding Fuzzing
    private static void fuzzShipmentAdding(FuzzedDataProvider data) {
        deleteDataFolder(new File("data"));

        FileManager fileManager = new FileManager();
        DeliveryService deliveryService = new DeliveryService(fileManager);

        String fuzzCustomerUsername = data.consumeString(30);
        String fuzzDescription = data.consumeString(50);
        String fuzzPickupAddress = data.consumeString(50);
        String fuzzDeliveryAddress = data.consumeString(50);

        try {
            Shipment shipment = deliveryService.createShipment(
                    fuzzCustomerUsername,
                    fuzzDescription,
                    fuzzPickupAddress,
                    fuzzDeliveryAddress
            );

            if (shipment == null) {
                throw new FuzzerSecurityIssueMedium("Shipment Error: shipment was not created");
            }

            if (shipment.getShipmentId() <= 0) {
                throw new FuzzerSecurityIssueMedium("Shipment Error: invalid shipment ID");
            }

            if (!shipment.getCustomerUsername().equals(fuzzCustomerUsername)) {
                throw new FuzzerSecurityIssueMedium("Shipment Error: customer username was not saved correctly");
            }

            if (!shipment.getDescription().equals(fuzzDescription)) {
                throw new FuzzerSecurityIssueMedium("Shipment Error: description was not saved correctly");
            }

            if (!shipment.getPickupAddress().equals(fuzzPickupAddress)) {
                throw new FuzzerSecurityIssueMedium("Shipment Error: pickup address was not saved correctly");
            }

            if (!shipment.getDeliveryAddress().equals(fuzzDeliveryAddress)) {
                throw new FuzzerSecurityIssueMedium("Shipment Error: delivery address was not saved correctly");
            }

            if (shipment.getStatus() != DeliveryStatus.PENDING) {
                throw new FuzzerSecurityIssueMedium("Shipment Error: new shipment did not start as PENDING");
            }

            Map<Integer, Shipment> loadedShipments = fileManager.loadShipments();

            if (!loadedShipments.containsKey(shipment.getShipmentId())) {
                throw new FuzzerSecurityIssueMedium("Shipment Error: shipment was not saved to file");
            }

        } catch (FuzzerSecurityIssueLow | FuzzerSecurityIssueMedium e) {
            throw e;
        } catch (Exception e) {
            throw new FuzzerSecurityIssueMedium("Shipment adding crashed with fuzzed input");
        }
    }

    // Password Policy Fuzzing
    private static void fuzzPasswordPolicy(FuzzedDataProvider data) {
        deleteDataFolder(new File("data"));

        FileManager fileManager = new FileManager();
        UserService userService = new UserService(fileManager);

        String fuzzPassword = data.consumeString(50);

        int minLength = data.consumeInt(1, 30);
        int minUppercase = data.consumeInt(0, 5);
        int minLowercase = data.consumeInt(0, 5);
        int minDigits = data.consumeInt(0, 5);
        int minSpecial = data.consumeInt(0, 5);

        try {
            PasswordPolicy policy = userService.getPasswordPolicy();

            policy.setMinLength(minLength);
            policy.setMinUppercase(minUppercase);
            policy.setMinLowercase(minLowercase);
            policy.setMinDigits(minDigits);
            policy.setMinSpecial(minSpecial);

            List<String> errors = policy.validate(fuzzPassword);

            if (errors == null) {
                throw new FuzzerSecurityIssueMedium("Password Policy Error: validate returned null");
            }

            boolean valid = userService.isPasswordValid(fuzzPassword);

            if (valid) {
                if (fuzzPassword.length() < minLength) {
                    throw new FuzzerSecurityIssueMedium("Password Policy Error: password shorter than minimum length was accepted");
                }

                validateCharacterRequirements(
                        fuzzPassword,
                        minUppercase,
                        minLowercase,
                        minDigits,
                        minSpecial
                );
            }

        } catch (FuzzerSecurityIssueLow | FuzzerSecurityIssueMedium e) {
            throw e;
        } catch (Exception e) {
            throw new FuzzerSecurityIssueMedium("Password policy crashed with fuzzed input");
        }
    }

    private static void validateCharacterRequirements(String password,
                                                      int minUppercase,
                                                      int minLowercase,
                                                      int minDigits,
                                                      int minSpecial) {
        int uppercaseCount = 0;
        int lowercaseCount = 0;
        int digitCount = 0;
        int specialCount = 0;

        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) {
                uppercaseCount++;
            } else if (Character.isLowerCase(c)) {
                lowercaseCount++;
            } else if (Character.isDigit(c)) {
                digitCount++;
            } else {
                specialCount++;
            }
        }

        if (uppercaseCount < minUppercase ||
            lowercaseCount < minLowercase ||
            digitCount < minDigits ||
            specialCount < minSpecial) {
            throw new FuzzerSecurityIssueMedium("Password Policy Error: valid password is missing required characters");
        }
    }

    private static void runSilently(Runnable testCode) {
        PrintStream originalOut = System.out;
        PrintStream originalErr = System.err;

        PrintStream silentStream = new PrintStream(new OutputStream() {
            public void write(int b) {
                // Ignore normal program output
            }
        });

        try {
            System.setOut(silentStream);
            System.setErr(silentStream);

            testCode.run();

        } finally {
            System.setOut(originalOut);
            System.setErr(originalErr);
            silentStream.close();
        }
    }

    private static void deleteDataFolder(File file) {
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