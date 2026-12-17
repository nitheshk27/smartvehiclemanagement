package com.vehicle.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * // OOP CONCEPT: Abstract Base Class + Inheritance + Polymorphism + final keyword
 * Root abstract entity in the Smart Vehicle Management hierarchy.
 * Uses JPA SINGLE_TABLE inheritance with `vehicle_type` discriminator column.
 *
 * Hierarchy:
 *   Vehicle (abstract)
 *     ├── TwoWheeler
 *     ├── ElectricVehicle
 *     ├── CommercialVehicle
 *     └── MotorVehicle (abstract)
 *           └── FourWheeler
 *                 └── Car  (Multilevel Inheritance: Vehicle -> MotorVehicle -> FourWheeler -> Car)
 */
@Entity
@Table(name = "vehicles")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "vehicle_type", discriminatorType = DiscriminatorType.STRING, length = 30)
public abstract class Vehicle implements Maintainable, Insurable {

    // OOP CONCEPT: final static constant variable
    public static final int MAX_SPEED_LIMIT_KMH = 120;

    // Thread-local trace used by OopDemo to capture live JVM constructor execution order
    private static final ThreadLocal<List<String>> CONSTRUCTOR_TRACE = new ThreadLocal<>();

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "vehicle_type", insertable = false, updatable = false, length = 30)
    private String vehicleType;

    @Column(name = "registration_number", nullable = false, unique = true, length = 20)
    private String registrationNumber;

    @Column(nullable = false, length = 60)
    private String brand;

    @Column(nullable = false, length = 80)
    private String model;

    @Column(name = "manufacture_year", nullable = false)
    private Integer manufactureYear;

    @Column(nullable = false, length = 40)
    private String color;

    @Column(name = "purchase_price", nullable = false)
    private Double purchasePrice;

    @Column(name = "odometer_km", nullable = false)
    private Double odometerKm = 0.0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 25)
    private VehicleStatus status = VehicleStatus.ACTIVE;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private Owner owner;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private VehicleCategory category;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    // OOP CONCEPT: protected variable accessed via `super.baseServiceCharge` in child classes
    @Transient
    protected double baseServiceCharge = 1500.0;

    // OOP CONCEPT: final instance variable (cannot be reassigned after initialization)
    @Transient
    protected final String registrySystemCode = "VTU-SVM-2026";

    protected Vehicle() {
        recordConstructorCall("1. Vehicle() [Abstract Base Class] constructor executed");
    }

    // OOP CONCEPT: Parameterized Superclass Constructor invoked via `super(...)` by subclasses
    protected Vehicle(String registrationNumber, String brand, String model,
                      Integer manufactureYear, String color, Double purchasePrice, Double odometerKm) {
        recordConstructorCall("1. Vehicle(reg, brand, model, ...) [Abstract Base Class] constructor executed");
        this.registrationNumber = VehicleUtils.normalizeRegistrationNumber(registrationNumber);
        this.brand = brand;
        this.model = model;
        this.manufactureYear = manufactureYear;
        this.color = color;
        this.purchasePrice = purchasePrice;
        this.odometerKm = odometerKm != null ? odometerKm : 0.0;
        this.status = VehicleStatus.ACTIVE;
        this.createdAt = LocalDateTime.now();
    }

    public static void startConstructorTrace() {
        CONSTRUCTOR_TRACE.set(new ArrayList<>());
    }

    public static List<String> stopConstructorTrace() {
        List<String> steps = CONSTRUCTOR_TRACE.get();
        CONSTRUCTOR_TRACE.remove();
        return steps != null ? steps : List.of();
    }

    protected static void recordConstructorCall(String message) {
        List<String> steps = CONSTRUCTOR_TRACE.get();
        if (steps != null) {
            steps.add(message);
        }
    }

    // OOP CONCEPT: Abstract Methods (must be overridden by concrete subclasses)
    @Override
    public abstract double calculateMaintenanceCost();

    public abstract String displayDetails();

    public abstract String getVehicleCategoryLabel();

    // OOP CONCEPT: final Method (cannot be overridden by any subclass)
    public final String getRegistrationBadge() {
        return "[" + registrySystemCode + "] " + VehicleUtils.formatRegistrationNumber(registrationNumber);
    }

    @Override
    public String getMaintenanceScheduleSummary() {
        return "Standard inspection every 10,000 km or 6 months (Base fee: "
                + VehicleUtils.formatCurrency(baseServiceCharge) + ")";
    }

    @Override
    public boolean isEligibleForZeroDepreciation() {
        return VehicleUtils.calculateVehicleAge(manufactureYear != null ? manufactureYear : 2020) <= 5;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getVehicleType() { return vehicleType; }
    public void setVehicleType(String vehicleType) { this.vehicleType = vehicleType; }

    public String getRegistrationNumber() { return registrationNumber; }
    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = VehicleUtils.normalizeRegistrationNumber(registrationNumber);
    }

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

    public VehicleStatus getStatus() { return status; }
    public void setStatus(VehicleStatus status) { this.status = status; }

    public Owner getOwner() { return owner; }
    public void setOwner(Owner owner) { this.owner = owner; }

    public VehicleCategory getCategory() { return category; }
    public void setCategory(VehicleCategory category) { this.category = category; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
