package com.vehicle.dto;

import java.time.LocalDateTime;

public class VehicleResponse {
    private Long id;
    private String vehicleType;
    private String categoryLabel;
    private String registrationNumber;
    private String formattedRegistration;
    private String registrationBadge;
    private String brand;
    private String model;
    private Integer manufactureYear;
    private Integer vehicleAgeYears;
    private String color;
    private Double purchasePrice;
    private Double odometerKm;
    private String status;
    private Long ownerId;
    private String ownerName;
    private String ownerEmail;
    private Long categoryId;
    private String categoryName;
    private Double estimatedMaintenanceCost;
    private Double estimatedAnnualPremium;
    private Boolean zeroDepEligible;
    private String displayDetails;
    private String maintenanceScheduleSummary;
    private String complianceStatus;
    private LocalDateTime createdAt;

    // Subclass attributes
    private Integer engineCapacityCc;
    private String fuelType;
    private Double mileageKmpl;
    private Boolean hasGear;
    private String bikeType;
    private Integer twoWheelerCc;
    private Integer numberOfDoors;
    private Integer seatingCapacity;
    private String transmissionType;
    private String bodyType;
    private Boolean hasSunroof;
    private Integer airbagCount;
    private Double batteryCapacityKwh;
    private Integer rangePerChargeKm;
    private Double chargingTimeHours;
    private Double payloadCapacityTons;
    private Integer axleCount;
    private String permitType;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getVehicleType() { return vehicleType; }
    public void setVehicleType(String vehicleType) { this.vehicleType = vehicleType; }
    public String getCategoryLabel() { return categoryLabel; }
    public void setCategoryLabel(String categoryLabel) { this.categoryLabel = categoryLabel; }
    public String getRegistrationNumber() { return registrationNumber; }
    public void setRegistrationNumber(String registrationNumber) { this.registrationNumber = registrationNumber; }
    public String getFormattedRegistration() { return formattedRegistration; }
    public void setFormattedRegistration(String formattedRegistration) { this.formattedRegistration = formattedRegistration; }
    public String getRegistrationBadge() { return registrationBadge; }
    public void setRegistrationBadge(String registrationBadge) { this.registrationBadge = registrationBadge; }
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public Integer getManufactureYear() { return manufactureYear; }
    public void setManufactureYear(Integer manufactureYear) { this.manufactureYear = manufactureYear; }
    public Integer getVehicleAgeYears() { return vehicleAgeYears; }
    public void setVehicleAgeYears(Integer vehicleAgeYears) { this.vehicleAgeYears = vehicleAgeYears; }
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
    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }
    public String getOwnerEmail() { return ownerEmail; }
    public void setOwnerEmail(String ownerEmail) { this.ownerEmail = ownerEmail; }
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public Double getEstimatedMaintenanceCost() { return estimatedMaintenanceCost; }
    public void setEstimatedMaintenanceCost(Double estimatedMaintenanceCost) { this.estimatedMaintenanceCost = estimatedMaintenanceCost; }
    public Double getEstimatedAnnualPremium() { return estimatedAnnualPremium; }
    public void setEstimatedAnnualPremium(Double estimatedAnnualPremium) { this.estimatedAnnualPremium = estimatedAnnualPremium; }
    public Boolean getZeroDepEligible() { return zeroDepEligible; }
    public void setZeroDepEligible(Boolean zeroDepEligible) { this.zeroDepEligible = zeroDepEligible; }
    public String getDisplayDetails() { return displayDetails; }
    public void setDisplayDetails(String displayDetails) { this.displayDetails = displayDetails; }
    public String getMaintenanceScheduleSummary() { return maintenanceScheduleSummary; }
    public void setMaintenanceScheduleSummary(String maintenanceScheduleSummary) { this.maintenanceScheduleSummary = maintenanceScheduleSummary; }
    public String getComplianceStatus() { return complianceStatus; }
    public void setComplianceStatus(String complianceStatus) { this.complianceStatus = complianceStatus; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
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
