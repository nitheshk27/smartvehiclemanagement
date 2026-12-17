package com.vehicle.model;

import java.text.NumberFormat;
import java.time.Year;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * // OOP CONCEPT: Static Utility Class & Static Methods
 * Provides reusable stateless utility operations across the Vehicle Management System.
 * Uses a private constructor to prevent instantiation.
 */
public final class VehicleUtils {

    // OOP CONCEPT: final static constant (compile-time & runtime immutability)
    public static final Pattern INDIAN_REG_PATTERN =
            Pattern.compile("^[A-Z]{2}[0-9]{1,2}[A-Z]{1,3}[0-9]{4}$");

    private VehicleUtils() {
        // Prevent instantiation of utility class
    }

    // OOP CONCEPT: Static method for registration number validation
    public static boolean isValidRegistrationNumber(String regNumber) {
        if (regNumber == null) {
            return false;
        }
        String normalized = normalizeRegistrationNumber(regNumber);
        return INDIAN_REG_PATTERN.matcher(normalized).matches();
    }

    // OOP CONCEPT: Static method for string normalization
    public static String normalizeRegistrationNumber(String regNumber) {
        if (regNumber == null) {
            return "";
        }
        return regNumber.replaceAll("[\\s-]+", "").toUpperCase(Locale.ROOT);
    }

    // OOP CONCEPT: Static method for formatted display of registration plate
    public static String formatRegistrationNumber(String regNumber) {
        String clean = normalizeRegistrationNumber(regNumber);
        if (clean.length() >= 9) {
            // Example: KA01AB1234 -> KA-01-AB-1234
            return clean.substring(0, 2) + "-" + clean.substring(2, 4) + "-"
                    + clean.substring(4, clean.length() - 4) + "-"
                    + clean.substring(clean.length() - 4);
        }
        return clean;
    }

    // OOP CONCEPT: Static method for calculating vehicle age in years
    public static int calculateVehicleAge(int manufactureYear) {
        int currentYear = Year.now().getValue();
        return Math.max(0, currentYear - manufactureYear);
    }

    // OOP CONCEPT: Static method for computing vehicle depreciation percentage
    public static double calculateDepreciationPercent(int manufactureYear) {
        int age = calculateVehicleAge(manufactureYear);
        if (age == 0) return 5.0;
        if (age == 1) return 15.0;
        if (age == 2) return 20.0;
        if (age == 3) return 30.0;
        if (age == 4) return 40.0;
        return Math.min(75.0, 50.0 + (age - 5) * 5.0);
    }

    // OOP CONCEPT: Static method for Indian Rupee currency formatting
    public static String formatCurrency(double amount) {
        NumberFormat formatter = NumberFormat.getCurrencyInstance(Locale.of("en", "IN"));
        return formatter.format(amount);
    }
}
