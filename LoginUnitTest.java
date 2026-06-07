package Final;
import static org.junit.jupiter.api.Assertions.*;

import java.io.File;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class LoginUnitTest {

    private FileManager fileManager;
    private UserService userService;

    @BeforeEach
    public void setup() {
        deleteDataFolder(new File("data"));

        fileManager = new FileManager();
        userService = new UserService(fileManager);
    }

    @Test
    public void testLoginSuccess() {
        userService.addUser(
                "customer",
                "Customer@123",
                "Montaser",
                "CUS-1001",
                "0790000000",
                Role.CUSTOMER
        );

        User user = userService.login("customer", "Customer@123");

        assertNotNull(user);
        assertEquals("customer", user.getUsername());
        assertEquals(Role.CUSTOMER, user.getRole());
    }

    @Test
    public void testLoginFailsWithWrongPassword() {
        userService.addUser(
                "customer",
                "Customer@123",
                "Montaser",
                "CUS-1001",
                "0790000000",
                Role.CUSTOMER
        );

        User user = userService.login("customer", "WrongPassword@123");

        assertNull(user);
    }

    @Test
    public void testAccountLocksAfterMaximumFailedAttempts() {
        userService.getPasswordPolicy().setMaxLoginAttempts(2);

        userService.addUser(
                "customer",
                "Customer@123",
                "Montaser",
                "CUS-1001",
                "0790000000",
                Role.CUSTOMER
        );

        userService.login("customer", "WrongPassword@123");
        userService.login("customer", "WrongPassword@123");

        User userAfterLock = userService.login("customer", "Customer@123");

        assertNull(userAfterLock);
        assertTrue(userService.getUser("customer").isLocked());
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