package com.vehicle.service;

import com.vehicle.dto.DashboardStatsResponse;
import com.vehicle.model.*;
import com.vehicle.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final VehicleRepository vehicleRepository;
    private final OwnerRepository ownerRepository;
    private final MaintenanceRepository maintenanceRepository;
    private final InsuranceRepository insuranceRepository;
    private final NotificationRepository notificationRepository;

    public DashboardService(VehicleRepository vehicleRepository,
                            OwnerRepository ownerRepository,
                            MaintenanceRepository maintenanceRepository,
                            InsuranceRepository insuranceRepository,
                            NotificationRepository notificationRepository) {
        this.vehicleRepository = vehicleRepository;
        this.ownerRepository = ownerRepository;
        this.maintenanceRepository = maintenanceRepository;
        this.insuranceRepository = insuranceRepository;
        this.notificationRepository = notificationRepository;
    }

    public DashboardStatsResponse getStats(User currentUser) {
        DashboardStatsResponse stats = new DashboardStatsResponse();
        boolean isAdmin = currentUser.getRole() == Role.ADMIN;
        Long ownerId = isAdmin ? null : ownerRepository.findByUserId(currentUser.getId()).map(Owner::getId).orElse(-1L);

        if (isAdmin) {
            stats.setTotalVehicles(vehicleRepository.count());
            stats.setActiveVehicles(vehicleRepository.countByStatus(VehicleStatus.ACTIVE));
            stats.setInactiveVehicles(vehicleRepository.countByStatus(VehicleStatus.INACTIVE));
            stats.setUnderMaintenanceVehicles(vehicleRepository.countByStatus(VehicleStatus.UNDER_MAINTENANCE));
            stats.setTotalOwners(ownerRepository.count());
            stats.setInsuranceAlerts(
                    insuranceRepository.countByStatus(InsuranceStatus.EXPIRING_SOON)
                    + insuranceRepository.countByStatus(InsuranceStatus.EXPIRED));
            stats.setUnreadNotifications(notificationRepository.countByIsReadFalse());
            stats.setTotalMaintenanceSpend(maintenanceRepository.sumTotalMaintenanceCost());
        } else {
            stats.setTotalVehicles(vehicleRepository.countByOwnerId(ownerId));
            stats.setActiveVehicles(vehicleRepository.countByOwnerIdAndStatus(ownerId, VehicleStatus.ACTIVE));
            stats.setInactiveVehicles(vehicleRepository.countByOwnerIdAndStatus(ownerId, VehicleStatus.INACTIVE));
            stats.setUnderMaintenanceVehicles(vehicleRepository.countByOwnerIdAndStatus(ownerId, VehicleStatus.UNDER_MAINTENANCE));
            stats.setTotalOwners(1);
            stats.setInsuranceAlerts(
                    insuranceRepository.countByOwnerIdAndStatus(ownerId, InsuranceStatus.EXPIRING_SOON)
                    + insuranceRepository.countByOwnerIdAndStatus(ownerId, InsuranceStatus.EXPIRED));
            stats.setUnreadNotifications(notificationRepository.countByUserIdAndIsReadFalse(currentUser.getId()));
            stats.setTotalMaintenanceSpend(maintenanceRepository.sumTotalMaintenanceCostByOwner(ownerId));
        }

        // Upcoming maintenance count
        List<MaintenanceRecord> upcoming = maintenanceRepository.findUpcomingOrDue(
                List.of(MaintenanceStatus.SCHEDULED, MaintenanceStatus.IN_PROGRESS, MaintenanceStatus.OVERDUE),
                LocalDate.now().plusDays(30));
        if (!isAdmin) {
            upcoming = upcoming.stream()
                    .filter(m -> m.getVehicle().getOwner().getId().equals(ownerId))
                    .toList();
        }
        stats.setUpcomingMaintenanceCount(upcoming.size());

        // Vehicles by Type
        Map<String, Long> byType = new LinkedHashMap<>();
        List<Object[]> typeRows = isAdmin
                ? vehicleRepository.countGroupedByType()
                : vehicleRepository.countGroupedByTypeForOwner(ownerId);
        for (Object[] row : typeRows) {
            byType.put(String.valueOf(row[0]), ((Number) row[1]).longValue());
        }
        stats.setVehiclesByType(byType);

        // Vehicles by Status
        Map<String, Long> byStatus = new LinkedHashMap<>();
        byStatus.put("ACTIVE", stats.getActiveVehicles());
        byStatus.put("UNDER_MAINTENANCE", stats.getUnderMaintenanceVehicles());
        byStatus.put("INACTIVE", stats.getInactiveVehicles());
        stats.setVehiclesByStatus(byStatus);

        // Monthly maintenance cost (grouped by YYYY-MM)
        List<MaintenanceRecord> maintRecords = isAdmin
                ? maintenanceRepository.findAllDetailed()
                : maintenanceRepository.findAllDetailedByOwnerId(ownerId);
        Map<String, Double> monthly = new LinkedHashMap<>();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMM yyyy");
        maintRecords.stream()
                .sorted((a, b) -> a.getServiceDate().compareTo(b.getServiceDate()))
                .forEach(m -> {
                    String key = m.getServiceDate().format(fmt);
                    monthly.merge(key, m.getCost() != null ? m.getCost() : 0.0, Double::sum);
                });
        stats.setMonthlyMaintenanceCost(monthly);

        return stats;
    }
}
