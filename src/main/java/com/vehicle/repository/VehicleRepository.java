package com.vehicle.repository;

import com.vehicle.model.Vehicle;
import com.vehicle.model.VehicleStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    Optional<Vehicle> findByRegistrationNumberIgnoreCase(String registrationNumber);

    boolean existsByRegistrationNumberIgnoreCase(String registrationNumber);

    List<Vehicle> findByOwnerId(Long ownerId);

    long countByOwnerId(Long ownerId);

    long countByStatus(VehicleStatus status);

    long countByOwnerIdAndStatus(Long ownerId, VehicleStatus status);

    @Query("SELECT v FROM Vehicle v JOIN FETCH v.owner JOIN FETCH v.category " +
           "WHERE (:ownerId IS NULL OR v.owner.id = :ownerId) " +
           "AND (:vehicleType IS NULL OR v.vehicleType = :vehicleType) " +
           "AND (:status IS NULL OR v.status = :status) " +
           "AND (:categoryId IS NULL OR v.category.id = :categoryId) " +
           "AND (:search IS NULL OR LOWER(v.registrationNumber) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "     OR LOWER(v.brand) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "     OR LOWER(v.model) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "     OR LOWER(v.owner.fullName) LIKE LOWER(CONCAT('%', :search, '%'))) " +
           "ORDER BY v.id DESC")
    List<Vehicle> searchVehicles(@Param("ownerId") Long ownerId,
                                 @Param("vehicleType") String vehicleType,
                                 @Param("status") VehicleStatus status,
                                 @Param("categoryId") Long categoryId,
                                 @Param("search") String search);

    @Query("SELECT v FROM Vehicle v JOIN FETCH v.owner JOIN FETCH v.category WHERE v.id = :id")
    Optional<Vehicle> findDetailedById(@Param("id") Long id);

    @Query("SELECT v.vehicleType, COUNT(v) FROM Vehicle v GROUP BY v.vehicleType")
    List<Object[]> countGroupedByType();

    @Query("SELECT v.vehicleType, COUNT(v) FROM Vehicle v WHERE v.owner.id = :ownerId GROUP BY v.vehicleType")
    List<Object[]> countGroupedByTypeForOwner(@Param("ownerId") Long ownerId);
}
