package com.vehicle.model;

/**
 * // OOP CONCEPT: final Class, final Method, and final Variable
 * A final class cannot be subclassed (attempting `class CustomPolicy extends FinalCompliancePolicy`
 * causes a compile-time error in Java). Used for immutable regulatory & safety compliance rules.
 */
public final class FinalCompliancePolicy {

    // OOP CONCEPT: final constant variables
    public static final int MAX_COMMERCIAL_AGE_YEARS = 15;
    public static final int MAX_PASSENGER_AGE_YEARS = 20;
    public static final double MINIMUM_COVERAGE_INR = 500000.0;

    private final String policyVersion = "RTO-KA-2026-v1";

    // OOP CONCEPT: final method (cannot be overridden even if class were non-final)
    public final String evaluateCompliance(Vehicle vehicle) {
        int age = VehicleUtils.calculateVehicleAge(vehicle.getManufactureYear());
        int limit = (vehicle instanceof CommercialVehicle)
                ? MAX_COMMERCIAL_AGE_YEARS
                : MAX_PASSENGER_AGE_YEARS;

        if (age > limit) {
            return String.format("[%s] NON-COMPLIANT: Age %d yrs exceeds %d-yr RTO limit.",
                    policyVersion, age, limit);
        }
        return String.format("[%s] COMPLIANT: %s (%d yrs old, within %d-yr limit).",
                policyVersion, VehicleUtils.formatRegistrationNumber(vehicle.getRegistrationNumber()),
                age, limit);
    }

    public String getPolicyVersion() {
        return policyVersion;
    }
}
