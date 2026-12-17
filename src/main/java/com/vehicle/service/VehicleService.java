package com.vehicle.service;

import com.vehicle.dto.VehicleRequest;
import com.vehicle.dto.VehicleResponse;
import com.vehicle.model.User;

import java.util.List;

/**
 * // OOP CONCEPT: Interface Abstraction for Service Layer
 * Defines the contract for managing Vehicle entities and polymorphic queries.
 */
public interface VehicleService {

    List<VehicleResponse> getVehicles(User currentUser, String search, String vehicleType, String status, Long categoryId);

    VehicleResponse getVehicleById(User currentUser, Long id);

    VehicleResponse createVehicle(User currentUser, VehicleRequest request);

    VehicleResponse updateVehicle(User currentUser, Long id, VehicleRequest request);

    void deleteVehicle(User currentUser, Long id);
}
