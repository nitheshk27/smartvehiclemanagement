package com.vehicle.service;

import com.vehicle.dto.InsuranceRequest;
import com.vehicle.dto.InsuranceResponse;
import com.vehicle.exception.DuplicateResourceException;
import com.vehicle.exception.InvalidOperationException;
import com.vehicle.exception.ResourceNotFoundException;
import com.vehicle.exception.UnauthorizedAccessException;
import com.vehicle.model.*;
import com.vehicle.repository.InsuranceRepository;
import com.vehicle.repository.NotificationRepository;
import com.vehicle.repository.OwnerRepository;
import com.vehicle.repository.VehicleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@Transactional
public class InsuranceService {

    private static final Logger log = LoggerFactory.getLogger(InsuranceService.class);

    private final InsuranceRepository insuranceRepository;
    private final VehicleRepository vehicleRepository;
    private final OwnerRepository ownerRepository;
    private final NotificationRepository notificationRepository;

    public InsuranceService(InsuranceRepository insuranceRepository,
                            VehicleRepository vehicleRepository,
                            OwnerRepository ownerRepository,
                            NotificationRepository notificationRepository) {
        this.insuranceRepository = insuranceRepository;
        this.vehicleRepository = vehicleRepository;
        this.ownerRepository = ownerRepository;
        this.notificationRepository = notificationRepository;
    }

    @Transactional(readOnly = true)
    public List<InsuranceResponse> getAllInsurance(User currentUser) {
        List<InsuranceRecord> records;
        if (currentUser.getRole() == Role.ADMIN) {
            records = insuranceRepository.findAllDetailed();
        } else {
            Owner owner = ownerRepository.findByUserId(currentUser.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Owner profile not found."));
            records = insuranceRepository.findAllDetailedByOwnerId(owner.getId());
        }
        return records.stream().map(this::mapToResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<InsuranceResponse> getByVehicleId(User currentUser, Long vehicleId) {
        Vehicle vehicle = vehicleRepository.findDetailedById(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with ID: " + vehicleId));
        enforceVehicleAccess(currentUser, vehicle);
        return insuranceRepository.findByVehicleIdOrderByExpiryDateDesc(vehicleId)
                .stream().map(this::mapToResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<InsuranceResponse> getExpiringOrExpiredPolicies(User currentUser) {
        return getAllInsurance(currentUser).stream()
                .filter(i -> !"ACTIVE".equals(i.getStatus()))
                .toList();
    }

    public InsuranceResponse createInsurance(User currentUser, InsuranceRequest request) {
        Vehicle vehicle = vehicleRepository.findDetailedById(request.getVehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with ID: " + request.getVehicleId()));
        enforceVehicleAccess(currentUser, vehicle);

        if (request.getExpiryDate().isBefore(request.getStartDate())) {
            throw new InvalidOperationException("Expiry date cannot be before start date.");
        }
        String policyNo = request.getPolicyNumber().trim().toUpperCase();
        if (insuranceRepository.existsByPolicyNumberIgnoreCase(policyNo)) {
            throw new DuplicateResourceException("Policy number '" + policyNo + "' already exists.");
        }

        InsuranceRecord record = new InsuranceRecord();
        record.setVehicle(vehicle);
        record.setPolicyNumber(policyNo);
        record.setProviderName(request.getProviderName().trim());
        record.setPolicyType(request.getPolicyType().trim().toUpperCase());
        record.setPremiumAmount(request.getPremiumAmount());
        record.setCoverageAmount(request.getCoverageAmount());
        record.setStartDate(request.getStartDate());
        record.setExpiryDate(request.getExpiryDate());
        record.setStatus(computeStatus(request.getExpiryDate()));

        return mapToResponse(insuranceRepository.save(record));
    }

    public InsuranceResponse updateInsurance(User currentUser, Long id, InsuranceRequest request) {
        InsuranceRecord record = insuranceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Insurance record not found with ID: " + id));
        enforceVehicleAccess(currentUser, record.getVehicle());

        if (request.getExpiryDate().isBefore(request.getStartDate())) {
            throw new InvalidOperationException("Expiry date cannot be before start date.");
        }
        String policyNo = request.getPolicyNumber().trim().toUpperCase();
        if (!record.getPolicyNumber().equalsIgnoreCase(policyNo)
                && insuranceRepository.existsByPolicyNumberIgnoreCase(policyNo)) {
            throw new DuplicateResourceException("Policy number '" + policyNo + "' already exists.");
        }

        record.setPolicyNumber(policyNo);
        record.setProviderName(request.getProviderName().trim());
        record.setPolicyType(request.getPolicyType().trim().toUpperCase());
        record.setPremiumAmount(request.getPremiumAmount());
        record.setCoverageAmount(request.getCoverageAmount());
        record.setStartDate(request.getStartDate());
        record.setExpiryDate(request.getExpiryDate());
        record.setStatus(computeStatus(request.getExpiryDate()));

        return mapToResponse(insuranceRepository.save(record));
    }

    public void deleteInsurance(User currentUser, Long id) {
        InsuranceRecord record = insuranceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Insurance record not found with ID: " + id));
        enforceVehicleAccess(currentUser, record.getVehicle());
        insuranceRepository.delete(record);
    }

    /**
     * Scheduled job that checks all policies expiring within 30 days (or already expired)
     * and generates notifications for vehicle owners.
     */
    @Scheduled(fixedDelayString = "${app.scheduler.insurance-check-ms:3600000}", initialDelay = 15000)
    public int checkAndGenerateExpiryNotifications() {
        LocalDate today = LocalDate.now();
        LocalDate threshold = today.plusDays(30);
        List<InsuranceRecord> alerts = insuranceRepository.findExpiringOnOrBefore(threshold);
        int created = 0;

        for (InsuranceRecord rec : alerts) {
            InsuranceStatus computed = computeStatus(rec.getExpiryDate());
            if (rec.getStatus() != computed) {
                rec.setStatus(computed);
                insuranceRepository.save(rec);
            }

            Vehicle v = rec.getVehicle();
            User targetUser = (v.getOwner() != null) ? v.getOwner().getUser() : null;
            String regFormatted = VehicleUtils.formatRegistrationNumber(v.getRegistrationNumber());
            long daysLeft = ChronoUnit.DAYS.between(today, rec.getExpiryDate());

            String title = daysLeft < 0
                    ? "Insurance EXPIRED: " + regFormatted
                    : "Insurance Expiring Soon: " + regFormatted;

            if (!notificationRepository.existsByVehicleIdAndTypeAndTitle(v.getId(), NotificationType.INSURANCE_EXPIRY, title)) {
                String msg = daysLeft < 0
                        ? String.format("Policy %s (%s) expired %d day(s) ago on %s. Renew immediately.",
                        rec.getPolicyNumber(), rec.getProviderName(), Math.abs(daysLeft), rec.getExpiryDate())
                        : String.format("Policy %s (%s) expires in %d day(s) on %s. Please schedule renewal.",
                        rec.getPolicyNumber(), rec.getProviderName(), daysLeft, rec.getExpiryDate());

                notificationRepository.save(new Notification(targetUser, v, title, msg, NotificationType.INSURANCE_EXPIRY));
                created++;
            }
        }
        if (created > 0) {
            log.info("Insurance expiry scheduler generated {} new notifications.", created);
        }
        return created;
    }

    public static InsuranceStatus computeStatus(LocalDate expiryDate) {
        LocalDate today = LocalDate.now();
        if (expiryDate.isBefore(today)) {
            return InsuranceStatus.EXPIRED;
        }
        if (!expiryDate.isAfter(today.plusDays(30))) {
            return InsuranceStatus.EXPIRING_SOON;
        }
        return InsuranceStatus.ACTIVE;
    }

    private void enforceVehicleAccess(User currentUser, Vehicle vehicle) {
        if (currentUser.getRole() == Role.ADMIN) return;
        Long ownerUserId = vehicle.getOwner() != null && vehicle.getOwner().getUser() != null
                ? vehicle.getOwner().getUser().getId() : null;
        if (!currentUser.getId().equals(ownerUserId)) {
            throw new UnauthorizedAccessException("Access denied: cannot manage insurance for another owner's vehicle.");
        }
    }

    private InsuranceResponse mapToResponse(InsuranceRecord i) {
        InsuranceResponse res = new InsuranceResponse();
        res.setId(i.getId());
        res.setVehicleId(i.getVehicle().getId());
        res.setRegistrationNumber(VehicleUtils.formatRegistrationNumber(i.getVehicle().getRegistrationNumber()));
        res.setVehicleLabel(i.getVehicle().getBrand() + " " + i.getVehicle().getModel());
        res.setOwnerName(i.getVehicle().getOwner() != null ? i.getVehicle().getOwner().getFullName() : "N/A");
        res.setPolicyNumber(i.getPolicyNumber());
        res.setProviderName(i.getProviderName());
        res.setPolicyType(i.getPolicyType());
        res.setPremiumAmount(i.getPremiumAmount());
        res.setCoverageAmount(i.getCoverageAmount());
        res.setStartDate(i.getStartDate());
        res.setExpiryDate(i.getExpiryDate());
        res.setDaysRemaining(ChronoUnit.DAYS.between(LocalDate.now(), i.getExpiryDate()));
        res.setStatus(computeStatus(i.getExpiryDate()).name());
        res.setCreatedAt(i.getCreatedAt());
        return res;
    }
}
