package com.vehicle.repository;

import com.vehicle.model.MaintenanceRecord;
import com.vehicle.model.MaintenanceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface MaintenanceRepository extends JpaRepository<MaintenanceRecord, Long> {

    @Query("SELECT m FROM MaintenanceRecord m JOIN FETCH m.vehicle v JOIN FETCH v.owner ORDER BY m.serviceDate DESC")
    List<MaintenanceRecord> findAllDetailed();

    @Query("SELECT m FROM MaintenanceRecord m JOIN FETCH m.vehicle v JOIN FETCH v.owner WHERE v.owner.id = :ownerId ORDER BY m.serviceDate DESC")
    List<MaintenanceRecord> findAllDetailedByOwnerId(@Param("ownerId") Long ownerId);

    @Query("SELECT m FROM MaintenanceRecord m JOIN FETCH m.vehicle v JOIN FETCH v.owner WHERE v.id = :vehicleId ORDER BY m.serviceDate DESC")
    List<MaintenanceRecord> findByVehicleIdOrderByServiceDateDesc(@Param("vehicleId") Long vehicleId);

    @Query("SELECT m FROM MaintenanceRecord m JOIN FETCH m.vehicle v JOIN FETCH v.owner " +
           "WHERE m.status IN :statuses OR (m.nextServiceDate IS NOT NULL AND m.nextServiceDate <= :cutoffDate) " +
           "ORDER BY m.serviceDate ASC")
    List<MaintenanceRecord> findUpcomingOrDue(@Param("statuses") List<MaintenanceStatus> statuses,
                                              @Param("cutoffDate") LocalDate cutoffDate);

    @Query("SELECT COALESCE(SUM(m.cost), 0) FROM MaintenanceRecord m")
    Double sumTotalMaintenanceCost();

    @Query("SELECT COALESCE(SUM(m.cost), 0) FROM MaintenanceRecord m WHERE m.vehicle.owner.id = :ownerId")
    Double sumTotalMaintenanceCostByOwner(@Param("ownerId") Long ownerId);
}
