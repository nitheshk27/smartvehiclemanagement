package com.vehicle.repository;

import com.vehicle.model.VehicleCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VehicleCategoryRepository extends JpaRepository<VehicleCategory, Long> {
    Optional<VehicleCategory> findByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCase(String name);
}
