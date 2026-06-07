package Final;
public class User {
    private String username;
    private String name;
    private String idNumber;
    private String contactNumber;
    private Role role;
    private String passwordHash;
    private int failedLoginAttempts;
    private boolean locked;

    public User(String username, String name, String idNumber, String contactNumber,
                Role role, String passwordHash,
                int failedLoginAttempts, boolean locked) {
        this.username = username;
        this.name = name;
        this.idNumber = idNumber;
        this.contactNumber = contactNumber;
        this.role = role;
        this.passwordHash = passwordHash;
        this.failedLoginAttempts = failedLoginAttempts;
        this.locked = locked;
    }

    public String getUsername() {
        return username;
    }

    public String getName() {
        return name;
    }

    public String getIdNumber() {
        return idNumber;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public Role getRole() {
        return role;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public int getFailedLoginAttempts() {
        return failedLoginAttempts;
    }

    public boolean isLocked() {
        return locked;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }

    public void increaseFailedAttempts() {
        failedLoginAttempts++;
    }

    public void resetFailedAttempts() {
        failedLoginAttempts = 0;
    }

    public void setLocked(boolean locked) {
        this.locked = locked;
    }

    public void display() {
        System.out.println("--------------------------------");
        System.out.println("Username: " + username);
        System.out.println("Name: " + name);
        System.out.println("ID Number: " + idNumber);
        System.out.println("Contact Number: " + contactNumber);
        System.out.println("Role: " + role);
        System.out.println("--------------------------------");
    }
}