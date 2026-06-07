package Final;

import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class PasswordHasher {
    private static final int ITERATIONS = 100000;

    public static String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] passwordBytes = password.getBytes(StandardCharsets.UTF_8);
            byte[] hash = digest.digest(passwordBytes);

            for (int i = 0; i < ITERATIONS; i++) {
                digest.reset();
                hash = digest.digest(hash);
            }

            return Base64.getEncoder().encodeToString(hash);

        } catch (Exception e) {
            throw new RuntimeException("Password hashing failed.", e);
        }
    }

    public static boolean verifyPassword(String password, String storedHash) {
        String enteredHash = hashPassword(password);

        byte[] enteredBytes = Base64.getDecoder().decode(enteredHash);
        byte[] storedBytes = Base64.getDecoder().decode(storedHash);

        return MessageDigest.isEqual(enteredBytes, storedBytes);
    }
}