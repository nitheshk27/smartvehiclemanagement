package com.vehicle.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/**
 * // OOP CONCEPT: Multilevel Inheritance (Level 4: Vehicle -> MotorVehicle -> FourWheeler -> Car)
 * Demonstrates full 4-level constructor chaining via `super()`, `super.calculateMaintenanceCost()`,
 * and `super.displayDetails()`.
 */
@Entity
@DiscriminatorValue("CAR")
public class Car extends FourWheeler {

    @Column(name = "body_type", length = 30)
    private String bodyType = "Sedan";

    @Column(name = "has_sunroof")
    private Boolean hasSunroof = false;

    @Column(name = "airbag_count")
    private Integer airbagCount = 6;

    public Car() {
        super();
        recordConstructorCall("4. Car() [Level 4 Subclass] constructor executed");
    }

    // OOP CONCEPT: super() chaining through Car -> FourWheeler -> MotorVehicle -> Vehicle
    public Car(String registrationNumber, String brand, String model,
               Integer manufactureYear, String color, Double purchasePrice, Double odometerKm,
               Integer engineCapacityCc, String fuelType, Double mileageKmpl,
               Integer numberOfDoors, Integer seatingCapacity, String transmissionType,
               String bodyType, Boolean hasSunroof, Integer airbagCount) {
        super(registrationNumber, brand, model, manufactureYear, color, purchasePrice, odometerKm,
                engineCapacityCc, fuelType, mileageKmpl, numberOfDoors, seatingCapacity, transmissionType);
        recordConstructorCall("4. Car(bodyType, sunroof, airbags) [Level 4 Subclass] constructor executed");
        this.bodyType = bodyType != null ? bodyType : "Sedan";
        this.hasSunroof = hasSunroof != null ? hasSunroof : false;
        this.airbagCount = airbagCount != null ? airbagCount : 6;
    }

    // OOP CONCEPT: Method Overriding calling `super.calculateMaintenanceCost()`
    @Override
    public double calculateMaintenanceCost() {
        double parentCost = super.calculateMaintenanceCost();
        double sunroofInspection = Boolean.TRUE.equals(hasSunroof) ? 650.0 : 0.0;
        double bodySurcharge = "SUV".equalsIgnoreCase(bodyType) ? 850.0 : 300.0;
        return Math.round((parentCost + sunroofInspection + bodySurcharge) * 100.0) / 100.0;
    }

    // OOP CONCEPT: Method Overriding calling `super.displayDetails()`
    @Override
    public String displayDetails() {
        return super.displayDetails() + String.format(" | Car Specs: [%s, Sunroof=%s, Airbags=%d]",
                bodyType != null ? bodyType : "Sedan",
                Boolean.TRUE.equals(hasSunroof) ? "Yes" : "No",
                airbagCount != null ? airbagCount : 2);
    }

    @Override
    public String getVehicleCategoryLabel() {
        return "Passenger Car";
    }

    @Override
    public double calculateAnnualPremium() {
        double base = super.calculateAnnualPremium();
        // Safety discount for 6+ airbags
        double safetyDiscount = (airbagCount != null && airbagCount >= 6) ? 0.92 : 1.0;
        return Math.round((base * safetyDiscount) * 100.0) / 100.0;
    }

    public String getBodyType() { return bodyType; }
    public void setBodyType(String bodyType) { this.bodyType = bodyType; }

    public Boolean getHasSunroof() { return hasSunroof; }
    public void setHasSunroof(Boolean hasSunroof) { this.hasSunroof = hasSunroof; }

    public Integer getAirbagCount() { return airbagCount; }
    public void setAirbagCount(Integer airbagCount) { this.airbagCount = airbagCount; }
}
