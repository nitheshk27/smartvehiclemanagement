package com.vehicle.repository;

import com.vehicle.model.InsuranceRecord;
import com.vehicle.model.InsuranceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface InsuranceRepository extends JpaRepository<InsuranceRecord, Long> {

    boolean existsByPolicyNumberIgnoreCase(String policyNumber);

    @Query("SELECT i FROM InsuranceRecord i JOIN FETCH i.vehicle v JOIN FETCH v.owner ORDER BY i.expiryDate ASC")
    List<InsuranceRecord> findAllDetailed();

    @Query("SELECT i FROM InsuranceRecord i JOIN FETCH i.vehicle v JOIN FETCH v.owner WHERE v.owner.id = :ownerId ORDER BY i.expiryDate ASC")
    List<InsuranceRecord> findAllDetailedByOwnerId(@Param("ownerId") Long ownerId);

    @Query("SELECT i FROM InsuranceRecord i JOIN FETCH i.vehicle v JOIN FETCH v.owner WHERE v.id = :vehicleId ORDER BY i.expiryDate DESC")
    List<InsuranceRecord> findByVehicleIdOrderByExpiryDateDesc(@Param("vehicleId") Long vehicleId);

    @Query("SELECT i FROM InsuranceRecord i JOIN FETCH i.vehicle v JOIN FETCH v.owner LEFT JOIN FETCH v.owner.user " +
           "WHERE i.expiryDate <= :thresholdDate ORDER BY i.expiryDate ASC")
    List<InsuranceRecord> findExpiringOnOrBefore(@Param("thresholdDate") LocalDate thresholdDate);

    long countByStatus(InsuranceStatus status);

    @Query("SELECT COUNT(i) FROM InsuranceRecord i WHERE i.vehicle.owner.id = :ownerId AND i.status = :status")
    long countByOwnerIdAndStatus(@Param("ownerId") Long ownerId, @Param("status") InsuranceStatus status);
}
