package com.vehicle.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/**
 * // OOP CONCEPT: Multilevel Inheritance (Level 3: Vehicle -> MotorVehicle -> FourWheeler -> Car)
 * Extends MotorVehicle and adds four-wheeler attributes (doors, seating, transmission).
 */
@Entity
@DiscriminatorValue("FOUR_WHEELER")
public class FourWheeler extends MotorVehicle {

    @Column(name = "number_of_doors")
    private Integer numberOfDoors = 4;

    @Column(name = "seating_capacity")
    private Integer seatingCapacity = 5;

    @Column(name = "transmission_type", length = 30)
    private String transmissionType = "Manual";

    public FourWheeler() {
        super();
        recordConstructorCall("3. FourWheeler() constructor executed");
    }

    // OOP CONCEPT: super() constructor call to MotorVehicle
    public FourWheeler(String registrationNumber, String brand, String model,
                       Integer manufactureYear, String color, Double purchasePrice, Double odometerKm,
                       Integer engineCapacityCc, String fuelType, Double mileageKmpl,
                       Integer numberOfDoors, Integer seatingCapacity, String transmissionType) {
        super(registrationNumber, brand, model, manufactureYear, color, purchasePrice, odometerKm,
                engineCapacityCc, fuelType, mileageKmpl);
        recordConstructorCall("3. FourWheeler(doors, seats, transmission) constructor executed");
        this.numberOfDoors = numberOfDoors != null ? numberOfDoors : 4;
        this.seatingCapacity = seatingCapacity != null ? seatingCapacity : 5;
        this.transmissionType = transmissionType != null ? transmissionType : "Manual";
    }

    // OOP CONCEPT: Method Overriding + super.variable usage
    @Override
    public double calculateMaintenanceCost() {
        double base = super.baseServiceCharge; // 2200.0 set in MotorVehicle
        int cc = getEngineCapacityCc() != null ? getEngineCapacityCc() : 1200;
        double transMultiplier = "Automatic".equalsIgnoreCase(transmissionType) ? 1.25 : 1.0;
        int age = VehicleUtils.calculateVehicleAge(getManufactureYear() != null ? getManufactureYear() : 2022);
        return Math.round(((base + cc * 1.8 + age * 400.0) * transMultiplier) * 100.0) / 100.0;
    }

    // OOP CONCEPT: Method Overriding + super.method() call
    @Override
    public String displayDetails() {
        return String.format("%s | FourWheeler: %s %s (%d, %d cc %s, %s, %d seats) | %s | Est. Maint: %s",
                getRegistrationBadge(), getBrand(), getModel(), getManufactureYear(),
                getEngineCapacityCc() != null ? getEngineCapacityCc() : 0,
                getFuelType() != null ? getFuelType() : "Petrol",
                transmissionType != null ? transmissionType : "Manual",
                seatingCapacity != null ? seatingCapacity : 5,
                super.getMaintenanceScheduleSummary(),
                VehicleUtils.formatCurrency(calculateMaintenanceCost()));
    }

    @Override
    public String getVehicleCategoryLabel() {
        return "Four-Wheeler";
    }

    @Override
    public double calculateAnnualPremium() {
        double price = getPurchasePrice() != null ? getPurchasePrice() : 800000.0;
        return Math.round((3500.0 + price * 0.024) * 100.0) / 100.0;
    }

    public Integer getNumberOfDoors() { return numberOfDoors; }
    public void setNumberOfDoors(Integer numberOfDoors) { this.numberOfDoors = numberOfDoors; }

    public Integer getSeatingCapacity() { return seatingCapacity; }
    public void setSeatingCapacity(Integer seatingCapacity) { this.seatingCapacity = seatingCapacity; }

    public String getTransmissionType() { return transmissionType; }
    public void setTransmissionType(String transmissionType) { this.transmissionType = transmissionType; }
}
