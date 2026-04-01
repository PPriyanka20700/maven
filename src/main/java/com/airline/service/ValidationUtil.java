package com.airline.service;

import java.util.regex.Pattern;

/**
 * Small validation helpers for emails, phones and payment identifiers.
 */
public class ValidationUtil {
    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE = Pattern.compile("^[0-9]{10}$");
    private static final Pattern PAYMENT = Pattern.compile("^(CARD|PAYPAL|[0-9]{12,19})$");

    public static boolean isValidEmail(String email) {
        if (email == null) return false;
        return EMAIL.matcher(email.trim()).matches();
    }

    public static boolean isValidPhone(String phone) {
        if (phone == null) return false;
        return PHONE.matcher(phone.trim()).matches();
    }

    public static boolean isValidPaymentMethod(String method) {
        if (method == null) return false;
        return PAYMENT.matcher(method.trim().toUpperCase()).matches();
    }
}
