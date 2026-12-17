package com.vehicle.service;

import com.vehicle.dto.MaintenanceRequest;
import com.vehicle.dto.MaintenanceResponse;
import com.vehicle.exception.InvalidOperationException;
import com.vehicle.exception.ResourceNotFoundException;
import com.vehicle.exception.UnauthorizedAccessException;
import com.vehicle.model.*;
import com.vehicle.repository.MaintenanceRepository;
import com.vehicle.repository.OwnerRepository;
import com.vehicle.repository.VehicleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class MaintenanceService {

    private final MaintenanceRepository maintenanceRepository;
    private final VehicleRepository vehicleRepository;
    private final OwnerRepository ownerRepository;

    public MaintenanceService(MaintenanceRepository maintenanceRepository,
                              VehicleRepository vehicleRepository,
                              OwnerRepository ownerRepository) {
        this.maintenanceRepository = maintenanceRepository;
        this.vehicleRepository = vehicleRepository;
        this.ownerRepository = ownerRepository;
    }

    @Transactional(readOnly = true)
    public List<MaintenanceResponse> getAllMaintenance(User currentUser) {
        List<MaintenanceRecord> records;
        if (currentUser.getRole() == Role.ADMIN) {
            records = maintenanceRepository.findAllDetailed();
        } else {
            Owner owner = ownerRepository.findByUserId(currentUser.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Owner profile not found."));
            records = maintenanceRepository.findAllDetailedByOwnerId(owner.getId());
        }
        return records.stream().map(this::mapToResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<MaintenanceResponse> getByVehicleId(User currentUser, Long vehicleId) {
        Vehicle vehicle = vehicleRepository.findDetailedById(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with ID: " + vehicleId));
        enforceVehicleAccess(currentUser, vehicle);
        return maintenanceRepository.findByVehicleIdOrderByServiceDateDesc(vehicleId)
                .stream().map(this::mapToResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<MaintenanceResponse> getUpcomingMaintenance(User currentUser) {
        LocalDate cutoff = LocalDate.now().plusDays(30);
        List<MaintenanceRecord> allUpcoming = maintenanceRepository.findUpcomingOrDue(
                List.of(MaintenanceStatus.SCHEDULED, MaintenanceStatus.IN_PROGRESS, MaintenanceStatus.OVERDUE),
                cutoff);
        if (currentUser.getRole() == Role.OWNER) {
            allUpcoming = allUpcoming.stream()
                    .filter(m -> m.getVehicle().getOwner().getUser() != null
                            && currentUser.getId().equals(m.getVehicle().getOwner().getUser().getId()))
                    .toList();
        }
        return allUpcoming.stream().map(this::mapToResponse).toList();
    }

    public MaintenanceResponse createMaintenance(User currentUser, MaintenanceRequest request) {
        Vehicle vehicle = vehicleRepository.findDetailedById(request.getVehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with ID: " + request.getVehicleId()));
        enforceVehicleAccess(currentUser, vehicle);

        MaintenanceStatus status = parseStatus(request.getStatus());

        MaintenanceRecord record = new MaintenanceRecord();
        record.setVehicle(vehicle);
        record.setServiceType(request.getServiceType().trim());
        record.setDescription(request.getDescription().trim());
        record.setServiceDate(request.getServiceDate());
        record.setNextServiceDate(request.getNextServiceDate());
        record.setCost(request.getCost());
        record.setServiceCenter(request.getServiceCenter().trim());
        record.setStatus(status);
        record.setOdometerAtService(request.getOdometerAtService() != null ? request.getOdometerAtService() : vehicle.getOdometerKm());

        if (status == MaintenanceStatus.IN_PROGRESS) {
            vehicle.setStatus(VehicleStatus.UNDER_MAINTENANCE);
            vehicleRepository.save(vehicle);
        } else if (status == MaintenanceStatus.COMPLETED && vehicle.getStatus() == VehicleStatus.UNDER_MAINTENANCE) {
            vehicle.setStatus(VehicleStatus.ACTIVE);
            vehicleRepository.save(vehicle);
        }

        return mapToResponse(maintenanceRepository.save(record));
    }

    public MaintenanceResponse updateMaintenance(User currentUser, Long id, MaintenanceRequest request) {
        MaintenanceRecord record = maintenanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance record not found with ID: " + id));
        enforceVehicleAccess(currentUser, record.getVehicle());

        MaintenanceStatus status = parseStatus(request.getStatus());
        record.setServiceType(request.getServiceType().trim());
        record.setDescription(request.getDescription().trim());
        record.setServiceDate(request.getServiceDate());
        record.setNextServiceDate(request.getNextServiceDate());
        record.setCost(request.getCost());
        record.setServiceCenter(request.getServiceCenter().trim());
        record.setStatus(status);
        if (request.getOdometerAtService() != null) {
            record.setOdometerAtService(request.getOdometerAtService());
        }

        Vehicle v = record.getVehicle();
        if (status == MaintenanceStatus.IN_PROGRESS) {
            v.setStatus(VehicleStatus.UNDER_MAINTENANCE);
            vehicleRepository.save(v);
        } else if (status == MaintenanceStatus.COMPLETED && v.getStatus() == VehicleStatus.UNDER_MAINTENANCE) {
            v.setStatus(VehicleStatus.ACTIVE);
            vehicleRepository.save(v);
        }

        return mapToResponse(maintenanceRepository.save(record));
    }

    public void deleteMaintenance(User currentUser, Long id) {
        MaintenanceRecord record = maintenanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance record not found with ID: " + id));
        enforceVehicleAccess(currentUser, record.getVehicle());
        maintenanceRepository.delete(record);
    }

    private MaintenanceStatus parseStatus(String status) {
        if (status == null || status.isBlank()) return MaintenanceStatus.SCHEDULED;
        try {
            return MaintenanceStatus.valueOf(status.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new InvalidOperationException("Invalid maintenance status: " + status);
        }
    }

    private void enforceVehicleAccess(User currentUser, Vehicle vehicle) {
        if (currentUser.getRole() == Role.ADMIN) return;
        Long ownerUserId = vehicle.getOwner() != null && vehicle.getOwner().getUser() != null
                ? vehicle.getOwner().getUser().getId() : null;
        if (!currentUser.getId().equals(ownerUserId)) {
            throw new UnauthorizedAccessException("Access denied: cannot access maintenance for another owner's vehicle.");
        }
    }

    private MaintenanceResponse mapToResponse(MaintenanceRecord m) {
        MaintenanceResponse res = new MaintenanceResponse();
        res.setId(m.getId());
        res.setVehicleId(m.getVehicle().getId());
        res.setRegistrationNumber(VehicleUtils.formatRegistrationNumber(m.getVehicle().getRegistrationNumber()));
        res.setVehicleLabel(m.getVehicle().getBrand() + " " + m.getVehicle().getModel());
        res.setOwnerName(m.getVehicle().getOwner() != null ? m.getVehicle().getOwner().getFullName() : "N/A");
        res.setServiceType(m.getServiceType());
        res.setDescription(m.getDescription());
        res.setServiceDate(m.getServiceDate());
        res.setNextServiceDate(m.getNextServiceDate());
        res.setCost(m.getCost());
        res.setServiceCenter(m.getServiceCenter());
        res.setStatus(m.getStatus().name());
        res.setOdometerAtService(m.getOdometerAtService());
        res.setCreatedAt(m.getCreatedAt());
        return res;
    }
}
