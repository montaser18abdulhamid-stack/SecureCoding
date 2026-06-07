package Final;

import java.util.ArrayList;
import java.util.List;

public class PasswordPolicy {
    private int minLength;
    private int minUppercase;
    private int minLowercase;
    private int minDigits;
    private int minSpecial;
    private int maxLoginAttempts;

    public PasswordPolicy() {
        this.minLength = 8;
        this.minUppercase = 1;
        this.minLowercase = 1;
        this.minDigits = 1;
        this.minSpecial = 1;
        this.maxLoginAttempts = 3;
    }

    public PasswordPolicy(int minLength, int minUppercase, int minLowercase,
                          int minDigits, int minSpecial, int maxLoginAttempts) {
        this.minLength = minLength;
        this.minUppercase = minUppercase;
        this.minLowercase = minLowercase;
        this.minDigits = minDigits;
        this.minSpecial = minSpecial;
        this.maxLoginAttempts = maxLoginAttempts;
    }

    public List<String> validate(String password) {
        List<String> errors = new ArrayList<String>();

        int uppercase = 0;
        int lowercase = 0;
        int digits = 0;
        int special = 0;

        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) {
                uppercase++;
            } else if (Character.isLowerCase(c)) {
                lowercase++;
            } else if (Character.isDigit(c)) {
                digits++;
            } else {
                special++;
            }
        }

        if (password.length() < minLength) {
            errors.add("Password must contain at least " + minLength + " characters.");
        }

        if (uppercase < minUppercase) {
            errors.add("Password must contain at least " + minUppercase + " uppercase letters.");
        }

        if (lowercase < minLowercase) {
            errors.add("Password must contain at least " + minLowercase + " lowercase letters.");
        }

        if (digits < minDigits) {
            errors.add("Password must contain at least " + minDigits + " digits.");
        }

        if (special < minSpecial) {
            errors.add("Password must contain at least " + minSpecial + " special characters.");
        }

        return errors;
    }

    public int getMinLength() {
        return minLength;
    }

    public int getMinUppercase() {
        return minUppercase;
    }

    public int getMinLowercase() {
        return minLowercase;
    }

    public int getMinDigits() {
        return minDigits;
    }

    public int getMinSpecial() {
        return minSpecial;
    }

    public int getMaxLoginAttempts() {
        return maxLoginAttempts;
    }

    public void setMinLength(int minLength) {
        this.minLength = minLength;
    }

    public void setMinUppercase(int minUppercase) {
        this.minUppercase = minUppercase;
    }

    public void setMinLowercase(int minLowercase) {
        this.minLowercase = minLowercase;
    }

    public void setMinDigits(int minDigits) {
        this.minDigits = minDigits;
    }

    public void setMinSpecial(int minSpecial) {
        this.minSpecial = minSpecial;
    }

    public void setMaxLoginAttempts(int maxLoginAttempts) {
        this.maxLoginAttempts = maxLoginAttempts;
    }

    public void display() {
        System.out.println("Password Policy");
        System.out.println("Minimum Length: " + minLength);
        System.out.println("Minimum Uppercase: " + minUppercase);
        System.out.println("Minimum Lowercase: " + minLowercase);
        System.out.println("Minimum Digits: " + minDigits);
        System.out.println("Minimum Special Characters: " + minSpecial);
        System.out.println("Maximum Login Attempts: " + maxLoginAttempts);
    }
}
