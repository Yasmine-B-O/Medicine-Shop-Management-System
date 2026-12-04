package util;
import model.User;
import java.util.*;
import java.util.regex.Pattern;


public final class UserValidator {
    private static final Pattern EMAIL = Pattern.compile(
            "^[A-Za-z0-9]+([._%+-][A-Za-z0-9]+)*@([A-Za-z0-9]+(-[A-Za-z0-9]+)*\\.)+[A-Za-z]{2,}$");

    private static final Pattern MOBILE = Pattern.compile("^[0-9]{10}$");
    private static final Pattern DIGITS = Pattern.compile("^[0-9]+$");

    private UserValidator() { }

    public static boolean isValidEmail(String email) {
        return email != null && EMAIL.matcher(email).matches();
    }

    public static boolean isValidMobile(String mobile) {
        return mobile != null && MOBILE.matcher(mobile).matches();
    }

    public static boolean isAllDigits(String s) {
        return s != null && DIGITS.matcher(s).matches();
    }

    public static List<String> validateForInsert(User u) {
        List<String> errors = new ArrayList<>();
        if (isBlank(u.getName()))        errors.add("Name is required.");
        if (isBlank(u.getDob())) {
            errors.add("Date of Birth is required.");
        } else if (DateUtil.parseDob(u.getDob()) == null) {
            errors.add("Date of Birth must be a valid date (dd-MM-yyyy).");
        }        if (isBlank(u.getMobileNumber())) {
            errors.add("Mobile Number is required.");
        } else if (!isValidMobile(u.getMobileNumber())) {
            errors.add("Mobile Number must be 10 digits.");
        }
        if (isBlank(u.getEmail())) {
            errors.add("Email is required.");
        } else if (!isValidEmail(u.getEmail())) {
            errors.add("Email is invalid.");
        }
        if (isBlank(u.getUsername()))    errors.add("Username is required.");
        if (isBlank(u.getPassword()))    errors.add("Password is required.");
        if (isBlank(u.getAddress()))     errors.add("Address is required.");
        if (isBlank(u.getUserRole()))    errors.add("User Role is required.");
        return errors;
    }

    public static List<String> validateForProfileUpdate(User u) {
        List<String> errors = new ArrayList<>();
        if (isBlank(u.getName()))        errors.add("Name is required.");
        if (isBlank(u.getMobileNumber())) {
            errors.add("Mobile Number is required.");
        } else if (!isValidMobile(u.getMobileNumber())) {
            errors.add("Mobile Number must be 10 digits.");
        }
        if (isBlank(u.getEmail())) {
            errors.add("Email is required.");
        } else if (!isValidEmail(u.getEmail())) {
            errors.add("Email is invalid.");
        }
        if (isBlank(u.getAddress()))     errors.add("Address is required.");
        return errors;
    }
    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

}
