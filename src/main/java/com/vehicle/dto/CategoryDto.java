package com.vehicle.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public class CategoryDto {
    private Long id;

    @NotBlank(message = "Category name is required")
    private String name;

    private String description;

    @Positive(message = "Base maintenance rate must be positive")
    private Double baseMaintenanceRate = 1500.0;

    private boolean active = true;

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
