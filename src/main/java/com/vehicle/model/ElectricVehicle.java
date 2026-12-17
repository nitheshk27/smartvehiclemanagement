package com.vehicle.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/**
 * // OOP CONCEPT: Inheritance + Polymorphism + Method Overriding
 * ElectricVehicle extends Vehicle directly and overrides maintenance & insurance calculations
 * (lower mechanical wear, battery health diagnostics).
 */
@Entity
@DiscriminatorValue("ELECTRIC_VEHICLE")
public class ElectricVehicle extends Vehicle {

    @Column(name = "battery_capacity_kwh")
    private Double batteryCapacityKwh = 40.5;

    @Column(name = "range_per_charge_km")
    private Integer rangePerChargeKm = 350;

    @Column(name = "charging_time_hours")
    private Double chargingTimeHours = 6.5;

    public ElectricVehicle() {
        super();
        recordConstructorCall("2. ElectricVehicle() constructor executed");
    }

    // OOP CONCEPT: super() constructor call
    public ElectricVehicle(String registrationNumber, String brand, String model,
                           Integer manufactureYear, String color, Double purchasePrice, Double odometerKm,
                           Double batteryCapacityKwh, Integer rangePerChargeKm, Double chargingTimeHours) {
        super(registrationNumber, brand, model, manufactureYear, color, purchasePrice, odometerKm);
        recordConstructorCall("2. ElectricVehicle(batteryKwh, rangeKm, chargeHrs) constructor executed");
        this.batteryCapacityKwh = batteryCapacityKwh != null ? batteryCapacityKwh : 40.0;
        this.rangePerChargeKm = rangePerChargeKm != null ? rangePerChargeKm : 350;
        this.chargingTimeHours = chargingTimeHours != null ? chargingTimeHours : 6.0;
    }

    // OOP CONCEPT: Method Overriding (EVs skip engine oil changes; battery thermal check applies)
    @Override
    public double calculateMaintenanceCost() {
        double base = super.baseServiceCharge * 0.70; // Fewer moving parts
        double kwh = batteryCapacityKwh != null ? batteryCapacityKwh : 40.0;
        double batteryDiagnostic = kwh * 32.0;
        int age = VehicleUtils.calculateVehicleAge(getManufactureYear() != null ? getManufactureYear() : 2023);
        return Math.round((base + batteryDiagnostic + age * 200.0) * 100.0) / 100.0;
    }

    // OOP CONCEPT: Method Overriding
    @Override
    public String displayDetails() {
        return String.format("%s | ElectricVehicle: %s %s (%d, %.1f kWh, %d km range, %.1f hr charge) | Est. Maint: %s",
                getRegistrationBadge(), getBrand(), getModel(), getManufactureYear(),
                batteryCapacityKwh != null ? batteryCapacityKwh : 0.0,
                rangePerChargeKm != null ? rangePerChargeKm : 0,
                chargingTimeHours != null ? chargingTimeHours : 0.0,
                VehicleUtils.formatCurrency(calculateMaintenanceCost()));
    }

    @Override
    public String getVehicleCategoryLabel() {
        return "Electric Vehicle";
    }

    @Override
    public String getMaintenanceScheduleSummary() {
        return "EV HV-Battery health scan & regenerative brake inspection every 15,000 km";
    }

    @Override
    public double calculateAnnualPremium() {
        double price = getPurchasePrice() != null ? getPurchasePrice() : 1400000.0;
        // Green EV rebate (15% lower base rate)
        return Math.round((2800.0 + price * 0.019) * 100.0) / 100.0;
    }

    public Double getBatteryCapacityKwh() { return batteryCapacityKwh; }
    public void setBatteryCapacityKwh(Double batteryCapacityKwh) { this.batteryCapacityKwh = batteryCapacityKwh; }

    public Integer getRangePerChargeKm() { return rangePerChargeKm; }
    public void setRangePerChargeKm(Integer rangePerChargeKm) { this.rangePerChargeKm = rangePerChargeKm; }

    public Double getChargingTimeHours() { return chargingTimeHours; }
    public void setChargingTimeHours(Double chargingTimeHours) { this.chargingTimeHours = chargingTimeHours; }
}
