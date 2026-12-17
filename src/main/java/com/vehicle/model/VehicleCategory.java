package com.vehicle.model;

import jakarta.persistence.*;

@Entity
@Table(name = "vehicle_categories")
public class VehicleCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 80)
    private String name;

    @Column(length = 255)
    private String description;

    @Column(name = "base_maintenance_rate", nullable = false)
    private Double baseMaintenanceRate = 1500.0;

    @Column(nullable = false)
    private boolean active = true;

    public VehicleCategory() {
    }

    public VehicleCategory(String name, String description, Double baseMaintenanceRate) {
        this.name = name;
        this.description = description;
        this.baseMaintenanceRate = baseMaintenanceRate;
        this.active = true;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Double getBaseMaintenanceRate() { return baseMaintenanceRate; }
    public void setBaseMaintenanceRate(Double baseMaintenanceRate) { this.baseMaintenanceRate = baseMaintenanceRate; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
