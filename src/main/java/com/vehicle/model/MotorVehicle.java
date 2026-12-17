package com.vehicle.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;

/**
 * // OOP CONCEPT: Multilevel Inheritance (Level 2: Vehicle -> MotorVehicle -> FourWheeler -> Car)
 * Intermediate abstract class representing combustion-engine motor vehicles.
 */
@Entity
public abstract class MotorVehicle extends Vehicle {

    @Column(name = "engine_capacity_cc")
    private Integer engineCapacityCc;

    @Column(name = "fuel_type", length = 30)
    private String fuelType;

    @Column(name = "mileage_kmpl")
    private Double mileageKmpl;

    protected MotorVehicle() {
        super();
        recordConstructorCall("2. MotorVehicle() [Intermediate Abstract Class] constructor executed");
    }

    // OOP CONCEPT: super() constructor chaining from MotorVehicle to Vehicle
    protected MotorVehicle(String registrationNumber, String brand, String model,
                           Integer manufactureYear, String color, Double purchasePrice, Double odometerKm,
                           Integer engineCapacityCc, String fuelType, Double mileageKmpl) {
        super(registrationNumber, brand, model, manufactureYear, color, purchasePrice, odometerKm);
        recordConstructorCall("2. MotorVehicle(engineCc, fuelType, mileage) constructor executed");
        this.engineCapacityCc = engineCapacityCc;
        this.fuelType = fuelType;
        this.mileageKmpl = mileageKmpl;
        // OOP CONCEPT: Accessing superclass protected variable via `super`
        super.baseServiceCharge = 2200.0;
    }

    // OOP CONCEPT: Method Overriding + calling `super.getMaintenanceScheduleSummary()`
    @Override
    public String getMaintenanceScheduleSummary() {
        return super.getMaintenanceScheduleSummary()
                + " | Engine oil & filter service (" + (fuelType != null ? fuelType : "Fuel")
                + ", " + (engineCapacityCc != null ? engineCapacityCc : 0) + " cc)";
    }

    public Integer getEngineCapacityCc() { return engineCapacityCc; }
    public void setEngineCapacityCc(Integer engineCapacityCc) { this.engineCapacityCc = engineCapacityCc; }

    public String getFuelType() { return fuelType; }
    public void setFuelType(String fuelType) { this.fuelType = fuelType; }

    public Double getMileageKmpl() { return mileageKmpl; }
    public void setMileageKmpl(Double mileageKmpl) { this.mileageKmpl = mileageKmpl; }
}
