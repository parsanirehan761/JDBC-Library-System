package com.library.util;

import java.util.regex.Pattern;

public final class ValidationUtil {
    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private static final Pattern PHONE = Pattern.compile("^[+()0-9.\\-\\s]{7,30}$");

    private ValidationUtil() {
    }

    public static void requireText(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " is required.");
        }
    }

    public static void validateEmail(String email) {
        if (email == null || !EMAIL.matcher(email.trim()).matches()) {
            throw new IllegalArgumentException("Enter a valid email address.");
        }
    }

    public static void validatePhone(String phone) {
        if (phone == null || !PHONE.matcher(phone.trim()).matches()) {
            throw new IllegalArgumentException("Enter a valid phone number (7-30 characters).");
        }
    }

    public static void validateBookQuantities(int quantity, int availableQuantity) {
        if (quantity < 0 || availableQuantity < 0 || availableQuantity > quantity) {
            throw new IllegalArgumentException("Quantities must be non-negative and available copies cannot exceed total copies.");
        }
    }
}
