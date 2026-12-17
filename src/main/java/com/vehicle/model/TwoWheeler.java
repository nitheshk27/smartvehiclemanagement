package com.vehicle.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/**
 * // OOP CONCEPT: Single/Hierarchical Inheritance + Method Overriding
 * Concrete subclass extending abstract Vehicle for motorcycles and scooters.
 */
@Entity
@DiscriminatorValue("TWO_WHEELER")
public class TwoWheeler extends Vehicle {

    @Column(name = "has_gear")
    private Boolean hasGear = true;

    @Column(name = "bike_type", length = 30)
    private String bikeType = "Commuter";

    @Column(name = "two_wheeler_cc")
    private Integer twoWheelerCc = 150;

    public TwoWheeler() {
        super();
        recordConstructorCall("2. TwoWheeler() constructor executed");
    }

    // OOP CONCEPT: super() constructor call
    public TwoWheeler(String registrationNumber, String brand, String model,
                      Integer manufactureYear, String color, Double purchasePrice, Double odometerKm,
                      Boolean hasGear, String bikeType, Integer twoWheelerCc) {
        super(registrationNumber, brand, model, manufactureYear, color, purchasePrice, odometerKm);
        recordConstructorCall("2. TwoWheeler(hasGear, bikeType, cc) constructor executed");
        this.hasGear = hasGear != null ? hasGear : true;
        this.bikeType = bikeType != null ? bikeType : "Commuter";
        this.twoWheelerCc = twoWheelerCc != null ? twoWheelerCc : 150;
    }

    // OOP CONCEPT: Method Overriding (Runtime Polymorphism)
    @Override
    public double calculateMaintenanceCost() {
        // OOP CONCEPT: Accessing superclass variable using `super.baseServiceCharge`
        double base = super.baseServiceCharge * 0.55; // Two-wheelers have lower base fee
        int cc = twoWheelerCc != null ? twoWheelerCc : 125;
        double ccFactor = cc * 2.5;
        double gearFactor = Boolean.TRUE.equals(hasGear) ? 250.0 : 120.0;
        int age = VehicleUtils.calculateVehicleAge(getManufactureYear() != null ? getManufactureYear() : 2022);
        return Math.round((base + ccFactor + gearFactor + age * 150.0) * 100.0) / 100.0;
    }

    // OOP CONCEPT: Method Overriding
    @Override
    public String displayDetails() {
        return String.format("%s | TwoWheeler: %s %s (%d, %d cc, %s, %s) | Est. Maint: %s",
                getRegistrationBadge(), getBrand(), getModel(), getManufactureYear(),
                twoWheelerCc != null ? twoWheelerCc : 0,
                bikeType != null ? bikeType : "Standard",
                Boolean.TRUE.equals(hasGear) ? "Geared" : "Gearless",
                VehicleUtils.formatCurrency(calculateMaintenanceCost()));
    }

    @Override
    public String getVehicleCategoryLabel() {
        return "Two-Wheeler";
    }

    // OOP CONCEPT: Interface Insurable implementation overridden for TwoWheeler
    @Override
    public double calculateAnnualPremium() {
        double price = getPurchasePrice() != null ? getPurchasePrice() : 100000.0;
        return Math.round((1200.0 + price * 0.018) * 100.0) / 100.0;
    }

    public Boolean getHasGear() { return hasGear; }
    public void setHasGear(Boolean hasGear) { this.hasGear = hasGear; }

    public String getBikeType() { return bikeType; }
    public void setBikeType(String bikeType) { this.bikeType = bikeType; }

    public Integer getTwoWheelerCc() { return twoWheelerCc; }
    public void setTwoWheelerCc(Integer twoWheelerCc) { this.twoWheelerCc = twoWheelerCc; }
}
