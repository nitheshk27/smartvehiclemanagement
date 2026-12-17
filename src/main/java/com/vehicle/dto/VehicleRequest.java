package com.vehicle.dto;

import jakarta.validation.constraints.*;

public class VehicleRequest {
    @NotBlank(message = "Vehicle type is required (TWO_WHEELER, FOUR_WHEELER, CAR, ELECTRIC_VEHICLE, COMMERCIAL_VEHICLE)")
    private String vehicleType;

    @NotBlank(message = "Registration number is required")
    private String registrationNumber;

    @NotBlank(message = "Brand is required")
    private String brand;

    @NotBlank(message = "Model is required")
    private String model;

    @NotNull(message = "Manufacture year is required")
    @Min(value = 1980, message = "Manufacture year must be 1980 or later")
    @Max(value = 2030, message = "Manufacture year is invalid")
    private Integer manufactureYear;

    @NotBlank(message = "Color is required")
    private String color;

    @NotNull(message = "Purchase price is required")
    @Positive(message = "Purchase price must be positive")
    private Double purchasePrice;

    @Min(value = 0, message = "Odometer cannot be negative")
    private Double odometerKm = 0.0;

    private String status = "ACTIVE";

    private Long ownerId;

    @NotNull(message = "Category ID is required")
    private Long categoryId;

    // MotorVehicle fields
    private Integer engineCapacityCc;
    private String fuelType;
    private Double mileageKmpl;

    // TwoWheeler fields
    private Boolean hasGear;
    private String bikeType;
    private Integer twoWheelerCc;

    // FourWheeler fields
    private Integer numberOfDoors;
    private Integer seatingCapacity;
    private String transmissionType;

    // Car fields
    private String bodyType;
    private Boolean hasSunroof;
    private Integer airbagCount;

    // ElectricVehicle fields
    private Double batteryCapacityKwh;
    private Integer rangePerChargeKm;
    private Double chargingTimeHours;

    // CommercialVehicle fields
    private Double payloadCapacityTons;
    private Integer axleCount;
    private String permitType;

    public String getVehicleType() { return vehicleType; }
    public void setVehicleType(String vehicleType) { this.vehicleType = vehicleType; }
    public String getRegistrationNumber() { return registrationNumber; }
    public void setRegistrationNumber(String registrationNumber) { this.registrationNumber = registrationNumber; }
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public Integer getManufactureYear() { return manufactureYear; }
    public void setManufactureYear(Integer manufactureYear) { this.manufactureYear = manufactureYear; }
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
    public Double getPurchasePrice() { return purchasePrice; }
    public void setPurchasePrice(Double purchasePrice) { this.purchasePrice = purchasePrice; }
    public Double getOdometerKm() { return odometerKm; }
    public void setOdometerKm(Double odometerKm) { this.odometerKm = odometerKm; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Long getOwnerId() { return ownerId; }
    public void setOwnerId(Long ownerId) { this.ownerId = ownerId; }
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    public Integer getEngineCapacityCc() { return engineCapacityCc; }
    public void setEngineCapacityCc(Integer engineCapacityCc) { this.engineCapacityCc = engineCapacityCc; }
    public String getFuelType() { return fuelType; }
    public void setFuelType(String fuelType) { this.fuelType = fuelType; }
    public Double getMileageKmpl() { return mileageKmpl; }
    public void setMileageKmpl(Double mileageKmpl) { this.mileageKmpl = mileageKmpl; }
    public Boolean getHasGear() { return hasGear; }
    public void setHasGear(Boolean hasGear) { this.hasGear = hasGear; }
    public String getBikeType() { return bikeType; }
    public void setBikeType(String bikeType) { this.bikeType = bikeType; }
    public Integer getTwoWheelerCc() { return twoWheelerCc; }
    public void setTwoWheelerCc(Integer twoWheelerCc) { this.twoWheelerCc = twoWheelerCc; }
    public Integer getNumberOfDoors() { return numberOfDoors; }
    public void setNumberOfDoors(Integer numberOfDoors) { this.numberOfDoors = numberOfDoors; }
    public Integer getSeatingCapacity() { return seatingCapacity; }
    public void setSeatingCapacity(Integer seatingCapacity) { this.seatingCapacity = seatingCapacity; }
    public String getTransmissionType() { return transmissionType; }
    public void setTransmissionType(String transmissionType) { this.transmissionType = transmissionType; }
    public String getBodyType() { return bodyType; }
    public void setBodyType(String bodyType) { this.bodyType = bodyType; }
    public Boolean getHasSunroof() { return hasSunroof; }
    public void setHasSunroof(Boolean hasSunroof) { this.hasSunroof = hasSunroof; }
    public Integer getAirbagCount() { return airbagCount; }
    public void setAirbagCount(Integer airbagCount) { this.airbagCount = airbagCount; }
    public Double getBatteryCapacityKwh() { return batteryCapacityKwh; }
    public void setBatteryCapacityKwh(Double batteryCapacityKwh) { this.batteryCapacityKwh = batteryCapacityKwh; }
    public Integer getRangePerChargeKm() { return rangePerChargeKm; }
    public void setRangePerChargeKm(Integer rangePerChargeKm) { this.rangePerChargeKm = rangePerChargeKm; }
    public Double getChargingTimeHours() { return chargingTimeHours; }
    public void setChargingTimeHours(Double chargingTimeHours) { this.chargingTimeHours = chargingTimeHours; }
    public Double getPayloadCapacityTons() { return payloadCapacityTons; }
    public void setPayloadCapacityTons(Double payloadCapacityTons) { this.payloadCapacityTons = payloadCapacityTons; }
    public Integer getAxleCount() { return axleCount; }
    public void setAxleCount(Integer axleCount) { this.axleCount = axleCount; }
    public String getPermitType() { return permitType; }
    public void setPermitType(String permitType) { this.permitType = permitType; }
}
