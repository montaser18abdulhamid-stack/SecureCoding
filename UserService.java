package Final;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class UserService {
    private Map<String, User> users;
    private PasswordPolicy passwordPolicy;
    private FileManager fileManager;

    public UserService(FileManager fileManager) {
        this.fileManager = fileManager;
        this.users = fileManager.loadUsers();
        this.passwordPolicy = fileManager.loadPasswordPolicy();
    }

    public boolean hasSystemAdmin() {
        for (User user : users.values()) {
            if (user.getRole() == Role.SYSTEM_ADMIN) {
                return true;
            }
        }

        return false;
    }

    public String generateNextId(Role role) {
        String prefix = getRolePrefix(role);
        int maxNumber = 1000;

        for (User user : users.values()) {
            String currentId = user.getIdNumber();

            if (currentId != null && currentId.startsWith(prefix + "-")) {
                try {
                    String numberPart = currentId.substring((prefix + "-").length());
                    int number = Integer.parseInt(numberPart);

                    if (number > maxNumber) {
                        maxNumber = number;
                    }
                } catch (NumberFormatException e) {
                    // Ignore invalid old ID formats
                }
            }
        }

        return prefix + "-" + (maxNumber + 1);
    }

    private String getRolePrefix(Role role) {
        switch (role) {
            case SYSTEM_ADMIN:
                return "ADM";
            case DISPATCHER:
                return "DSP";
            case DELIVERY_PERSONNEL:
                return "DRV";
            case CUSTOMER:
                return "CUS";
            default:
                return "USR";
        }
    }

    public boolean isPasswordValid(String password) {
        List<String> errors = passwordPolicy.validate(password);

        if (!errors.isEmpty()) {
            System.out.println("Password does not meet the requirements:");
            for (String error : errors) {
                System.out.println("- " + error);
            }
            return false;
        }

        return true;
    }

    public PasswordPolicy getPasswordPolicy() {
        return passwordPolicy;
    }

    public void savePasswordPolicy() {
        fileManager.savePasswordPolicy(passwordPolicy);
    }

    public boolean addUser(String username, String password, String name,
                           String idNumber, String contactNumber, Role role) {
        username = username.toLowerCase().trim();

        if (username.isEmpty()) {
            System.out.println("Username cannot be empty.");
            return false;
        }

        if (users.containsKey(username)) {
            System.out.println("Username already exists.");
            return false;
        }

        List<String> errors = passwordPolicy.validate(password);

        if (!errors.isEmpty()) {
            System.out.println("Password does not meet the requirements:");
            for (String error : errors) {
                System.out.println("- " + error);
            }
            return false;
        }

        String passwordHash = PasswordHasher.hashPassword(password);

        User user = new User(
                username,
                name,
                idNumber,
                contactNumber,
                role,
                passwordHash,
                0,
                false
        );

        users.put(username, user);
        fileManager.saveUsers(users);

        SystemLogger.logAction("ACCOUNT CREATED: Role [" + role + "] Username [" + username + "]");

        return true;
    }

    public User login(String username, String password) {
        username = username.toLowerCase().trim();

        User user = users.get(username);

        if (user == null) {
            System.out.println("Invalid username or password.");
            SystemLogger.logAction("LOGIN FAILED: Unknown username [" + username + "]");
            return null;
        }

        if (user.isLocked()) {
            System.out.println("This account is locked. Contact the system admin.");
            SystemLogger.logAction("LOGIN BLOCKED: Locked account [" + username + "]");
            return null;
        }

        boolean valid = PasswordHasher.verifyPassword(
                password,
                user.getPasswordHash()
        );

        if (valid) {
            user.resetFailedAttempts();
            fileManager.saveUsers(users);

            System.out.println("Login successful. Welcome, " + user.getName() + ".");
            SystemLogger.logAction("LOGIN SUCCESS: User [" + username + "]");

            return user;
        }

        user.increaseFailedAttempts();
        System.out.println("Invalid username or password.");

        SystemLogger.logAction("LOGIN FAILED: User [" + username + "]");

        if (user.getFailedLoginAttempts() >= passwordPolicy.getMaxLoginAttempts()) {
            user.setLocked(true);
            System.out.println("Account locked due to too many failed login attempts.");
            SystemLogger.logAction("ACCOUNT LOCKED: User [" + username + "] after failed login attempts");
        }

        fileManager.saveUsers(users);
        return null;
    }

    public User getUser(String username) {
        if (username == null) {
            return null;
        }

        return users.get(username.toLowerCase().trim());
    }

    public boolean removeDispatcherOrDeliveryPersonnel(String username) {
        username = username.toLowerCase().trim();

        User user = users.get(username);

        if (user == null) {
            return false;
        }

        if (user.getRole() == Role.DISPATCHER || user.getRole() == Role.DELIVERY_PERSONNEL) {
            users.remove(username);
            fileManager.saveUsers(users);

            SystemLogger.logAction("ADMIN ACTION: Removed user [" + username + "] from the system");

            return true;
        }

        return false;
    }

    public boolean lockAccount(String username) {
        User user = getUser(username);

        if (user == null) {
            return false;
        }

        user.setLocked(true);
        fileManager.saveUsers(users);

        SystemLogger.logAction("ADMIN ACTION: Locked user [" + user.getUsername() + "]");

        return true;
    }

    public boolean unlockAccount(String username) {
        User user = getUser(username);

        if (user == null) {
            return false;
        }

        user.setLocked(false);
        user.resetFailedAttempts();
        fileManager.saveUsers(users);

        SystemLogger.logAction("ADMIN ACTION: Unlocked user [" + user.getUsername() + "]");

        return true;
    }

    public void updatePersonalInformation(User user, String name, String contactNumber) {
        user.setName(name);
        user.setContactNumber(contactNumber);
        fileManager.saveUsers(users);

        SystemLogger.logAction("PROFILE UPDATE: User [" + user.getUsername() + "] modified their personal information");
    }

    public List<User> getDeliveryPersonnel() {
        List<User> drivers = new ArrayList<User>();

        for (User user : users.values()) {
            if (user.getRole() == Role.DELIVERY_PERSONNEL) {
                drivers.add(user);
            }
        }

        return drivers;
    }

    public void displayAllUsers() {
        if (users.isEmpty()) {
            System.out.println("No users found.");
            return;
        }

        for (User user : users.values()) {
            user.display();
        }
    }

    public void displayDrivers() {
        boolean found = false;

        for (User user : users.values()) {
            if (user.getRole() == Role.DELIVERY_PERSONNEL) {
                user.display();
                found = true;
            }
        }

        if (!found) {
            System.out.println("No delivery personnel found.");
        }
    }
}