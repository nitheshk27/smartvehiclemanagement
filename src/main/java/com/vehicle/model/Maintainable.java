package com.vehicle.model;

/**
 * // OOP CONCEPT: Interface (Abstraction & Multiple Inheritance of Type)
 * Defines the contract for any entity that incurs and reports maintenance costs.
 */
public interface Maintainable {

    double calculateMaintenanceCost();

    String getMaintenanceScheduleSummary();
}
