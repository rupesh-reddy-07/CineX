package cinex.service;

import java.security.SecureRandom;
import java.util.regex.Pattern;

public final class ValidationService {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final Pattern EMAIL = Pattern.compile(
            "[A-Za-z0-9_%+\\-]+(?:\\.[A-Za-z0-9_%+\\-]+)*" + "@[A-Za-z0-9](?:[A-Za-z0-9\\-]*[A-Za-z0-9])?"
                    + "(?:\\.[A-Za-z0-9](?:[A-Za-z0-9\\-]*[A-Za-z0-9])?)+");
    private static final Pattern PHONE = Pattern.compile("[6-9][0-9]{9}");

    private ValidationService() {
    }

    public static boolean isValidEmail(String email) {
        return email != null && EMAIL.matcher(email).matches();
    }

    public static boolean isValidIndianPhone(String phone) {
        return phone != null && PHONE.matcher(phone).matches();
    }

    public static int generateOTP() {
        return RANDOM.nextInt(1000, 10000);
    }

    public static String getEmailError(String email) {
        return isValidEmail(email) ? null : "Enter a valid email address.";
    }

    public static String getPhoneError(String phone) {
        return isValidIndianPhone(phone) ? null : "Enter a 10-digit phone number starting with 6, 7, 8 or 9.";
    }
}
