package day13.javafx.customer_bank_relationship_system_ui.util;

/**
 * Input validation helpers used by both backend and controllers.
 */
public class Validator {

    private Validator() {}

    public static boolean isNullOrEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }

    public static boolean isValidEmail(String email) {
        if (isNullOrEmpty(email)) return false;
        return email.matches("^[\\w._%+\\-]+@[\\w.\\-]+\\.[a-zA-Z]{2,}$");
    }

    public static boolean isValidPhone(String phone) {
        if (isNullOrEmpty(phone)) return false;
        return phone.matches("^\\+?[0-9]{7,15}$");
    }

    public static boolean isPositiveAmount(double amount) {
        return amount > 0;
    }

    public static boolean isValidPassword(String password) {
        // At least 6 characters
        return password != null && password.length() >= 6;
    }

    public static boolean isValidUsername(String username) {
        // 3-20 alphanumeric or underscore
        return username != null && username.matches("^[a-zA-Z0-9_]{3,20}$");
    }
}
