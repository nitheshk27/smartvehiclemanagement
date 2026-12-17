package com.vehicle.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/**
 * // OOP CONCEPT: Inheritance + Method Overriding
 * CommercialVehicle extends Vehicle for heavy-duty trucks, vans, and fleet carriers.
 */
@Entity
@DiscriminatorValue("COMMERCIAL_VEHICLE")
public class CommercialVehicle extends Vehicle {

    @Column(name = "payload_capacity_tons")
    private Double payloadCapacityTons = 5.0;

    @Column(name = "axle_count")
    private Integer axleCount = 2;

    @Column(name = "permit_type", length = 40)
    private String permitType = "National Permit";

    public CommercialVehicle() {
        super();
        recordConstructorCall("2. CommercialVehicle() constructor executed");
    }

    // OOP CONCEPT: super() constructor call
    public CommercialVehicle(String registrationNumber, String brand, String model,
                             Integer manufactureYear, String color, Double purchasePrice, Double odometerKm,
                             Double payloadCapacityTons, Integer axleCount, String permitType) {
        super(registrationNumber, brand, model, manufactureYear, color, purchasePrice, odometerKm);
        recordConstructorCall("2. CommercialVehicle(payloadTons, axles, permit) constructor executed");
        this.payloadCapacityTons = payloadCapacityTons != null ? payloadCapacityTons : 5.0;
        this.axleCount = axleCount != null ? axleCount : 2;
        this.permitType = permitType != null ? permitType : "National Permit";
    }

    // OOP CONCEPT: Method Overriding (Heavy payload & multi-axle wear calculation)
    @Override
    public double calculateMaintenanceCost() {
        double base = super.baseServiceCharge * 2.5;
        double payload = payloadCapacityTons != null ? payloadCapacityTons : 3.0;
        int axles = axleCount != null ? axleCount : 2;
        double odoFactor = (getOdometerKm() != null ? getOdometerKm() : 0.0) * 0.04;
        return Math.round((base + payload * 750.0 + axles * 900.0 + Math.min(4000.0, odoFactor)) * 100.0) / 100.0;
    }

    // OOP CONCEPT: Method Overriding
    @Override
    public String displayDetails() {
        return String.format("%s | CommercialVehicle: %s %s (%d, %.1fT payload, %d axles, %s) | Est. Maint: %s",
                getRegistrationBadge(), getBrand(), getModel(), getManufactureYear(),
                payloadCapacityTons != null ? payloadCapacityTons : 0.0,
                axleCount != null ? axleCount : 2,
                permitType != null ? permitType : "State",
                VehicleUtils.formatCurrency(calculateMaintenanceCost()));
    }

    @Override
    public String getVehicleCategoryLabel() {
        return "Commercial Vehicle";
    }

    @Override
    public double calculateAnnualPremium() {
        double price = getPurchasePrice() != null ? getPurchasePrice() : 1800000.0;
        double payload = payloadCapacityTons != null ? payloadCapacityTons : 5.0;
        return Math.round((6500.0 + price * 0.028 + payload * 450.0) * 100.0) / 100.0;
    }

    @Override
    public boolean isEligibleForZeroDepreciation() {
        // Commercial vehicles have stricter 3-year zero-dep threshold
        return VehicleUtils.calculateVehicleAge(getManufactureYear() != null ? getManufactureYear() : 2020) <= 3;
    }

    public Double getPayloadCapacityTons() { return payloadCapacityTons; }
    public void setPayloadCapacityTons(Double payloadCapacityTons) { this.payloadCapacityTons = payloadCapacityTons; }

    public Integer getAxleCount() { return axleCount; }
    public void setAxleCount(Integer axleCount) { this.axleCount = axleCount; }

    public String getPermitType() { return permitType; }
    public void setPermitType(String permitType) { this.permitType = permitType; }
}
