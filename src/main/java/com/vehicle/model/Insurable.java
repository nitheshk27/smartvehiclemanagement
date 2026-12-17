package com.vehicle.model;

/**
 * // OOP CONCEPT: Interface (Contract for Insurance Computation)
 * Defines the insurance premium and zero-depreciation eligibility contract.
 */
public interface Insurable {

    double calculateAnnualPremium();

    boolean isEligibleForZeroDepreciation();
}
