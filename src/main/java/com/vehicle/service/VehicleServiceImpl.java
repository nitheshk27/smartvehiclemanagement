package com.vehicle.service;

import com.vehicle.dto.VehicleRequest;
import com.vehicle.dto.VehicleResponse;
import com.vehicle.exception.DuplicateResourceException;
import com.vehicle.exception.InvalidOperationException;
import com.vehicle.exception.ResourceNotFoundException;
import com.vehicle.exception.UnauthorizedAccessException;
import com.vehicle.model.*;
import com.vehicle.repository.OwnerRepository;
import com.vehicle.repository.VehicleCategoryRepository;
import com.vehicle.repository.VehicleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * // OOP CONCEPT: Interface Implementation & Polymorphic Factory Pattern
 * Implements VehicleService and instantiates concrete subclasses (TwoWheeler, FourWheeler, Car,
 * ElectricVehicle, CommercialVehicle) handled uniformly through abstract `Vehicle` references.
 */
@Service
@Transactional
public class VehicleServiceImpl implements VehicleService {

    private final VehicleRepository vehicleRepository;
    private final OwnerRepository ownerRepository;
    private final VehicleCategoryRepository categoryRepository;
    private final FinalCompliancePolicy compliancePolicy = new FinalCompliancePolicy();

    public VehicleServiceImpl(VehicleRepository vehicleRepository,
                              OwnerRepository ownerRepository,
                              VehicleCategoryRepository categoryRepository) {
        this.vehicleRepository = vehicleRepository;
        this.ownerRepository = ownerRepository;
        this.categoryRepository = categoryRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehicleResponse> getVehicles(User currentUser, String search, String vehicleType, String status, Long categoryId) {
        Long ownerScopeId = resolveOwnerScope(currentUser);
        VehicleStatus parsedStatus = null;
        if (status != null && !status.isBlank()) {
            try {
                parsedStatus = VehicleStatus.valueOf(status.trim().toUpperCase());
            } catch (IllegalArgumentException ex) {
                throw new InvalidOperationException("Invalid vehicle status: " + status);
            }
        }
        String normalizedType = (vehicleType != null && !vehicleType.isBlank()) ? vehicleType.trim().toUpperCase() : null;
        String normalizedSearch = (search != null && !search.isBlank()) ? search.trim() : null;

        List<Vehicle> vehicles = vehicleRepository.searchVehicles(ownerScopeId, normalizedType, parsedStatus, categoryId, normalizedSearch);
        // OOP CONCEPT: Dynamic Method Dispatch via mapToResponse(Vehicle)
        return vehicles.stream().map(this::mapToResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public VehicleResponse getVehicleById(User currentUser, Long id) {
        Vehicle vehicle = vehicleRepository.findDetailedById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with ID: " + id));
        enforceAccess(currentUser, vehicle);
        return mapToResponse(vehicle);
    }

    @Override
    public VehicleResponse createVehicle(User currentUser, VehicleRequest request) {
        String normalizedReg = VehicleUtils.normalizeRegistrationNumber(request.getRegistrationNumber());
        if (!VehicleUtils.isValidRegistrationNumber(normalizedReg)) {
            throw new InvalidOperationException(
                    "Invalid registration number format. Expected RTO format like KA01AB1234 (got: " + request.getRegistrationNumber() + ")");
        }
        if (vehicleRepository.existsByRegistrationNumberIgnoreCase(normalizedReg)) {
            throw new DuplicateResourceException("A vehicle with registration number " + normalizedReg + " already exists.");
        }

        Owner owner = resolveTargetOwner(currentUser, request.getOwnerId());
        VehicleCategory category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + request.getCategoryId()));

        Vehicle vehicle = instantiateVehicleSubclass(request);
        vehicle.setOwner(owner);
        vehicle.setCategory(category);
        vehicle.setStatus(parseStatus(request.getStatus()));

        Vehicle saved = vehicleRepository.save(vehicle);
        return mapToResponse(saved);
    }

    @Override
    public VehicleResponse updateVehicle(User currentUser, Long id, VehicleRequest request) {
        Vehicle existing = vehicleRepository.findDetailedById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with ID: " + id));
        enforceAccess(currentUser, existing);

        String normalizedReg = VehicleUtils.normalizeRegistrationNumber(request.getRegistrationNumber());
        if (!VehicleUtils.isValidRegistrationNumber(normalizedReg)) {
            throw new InvalidOperationException("Invalid registration number format: " + request.getRegistrationNumber());
        }
        if (!existing.getRegistrationNumber().equalsIgnoreCase(normalizedReg)
                && vehicleRepository.existsByRegistrationNumberIgnoreCase(normalizedReg)) {
            throw new DuplicateResourceException("Registration number " + normalizedReg + " is already registered.");
        }

        if (currentUser.getRole() == Role.ADMIN && request.getOwnerId() != null) {
            Owner owner = ownerRepository.findById(request.getOwnerId())
                    .orElseThrow(() -> new ResourceNotFoundException("Owner not found with ID: " + request.getOwnerId()));
            existing.setOwner(owner);
        }

        VehicleCategory category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + request.getCategoryId()));

        existing.setRegistrationNumber(normalizedReg);
        existing.setBrand(request.getBrand().trim());
        existing.setModel(request.getModel().trim());
        existing.setManufactureYear(request.getManufactureYear());
        existing.setColor(request.getColor().trim());
        existing.setPurchasePrice(request.getPurchasePrice());
        existing.setOdometerKm(request.getOdometerKm() != null ? request.getOdometerKm() : existing.getOdometerKm());
        existing.setStatus(parseStatus(request.getStatus()));
        existing.setCategory(category);

        applySubtypeFields(existing, request);

        Vehicle saved = vehicleRepository.save(existing);
        return mapToResponse(saved);
    }

    @Override
    public void deleteVehicle(User currentUser, Long id) {
        Vehicle existing = vehicleRepository.findDetailedById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with ID: " + id));
        enforceAccess(currentUser, existing);
        vehicleRepository.delete(existing);
    }

    private Vehicle instantiateVehicleSubclass(VehicleRequest req) {
        String type = req.getVehicleType().trim().toUpperCase();
        Double odo = req.getOdometerKm() != null ? req.getOdometerKm() : 0.0;

        // OOP CONCEPT: Polymorphic instantiation returning concrete subclass as abstract `Vehicle`
        return switch (type) {
            case "TWO_WHEELER" -> new TwoWheeler(
                    req.getRegistrationNumber(), req.getBrand(), req.getModel(),
                    req.getManufactureYear(), req.getColor(), req.getPurchasePrice(), odo,
                    req.getHasGear(), req.getBikeType(), req.getTwoWheelerCc());
            case "FOUR_WHEELER" -> new FourWheeler(
                    req.getRegistrationNumber(), req.getBrand(), req.getModel(),
                    req.getManufactureYear(), req.getColor(), req.getPurchasePrice(), odo,
                    req.getEngineCapacityCc() != null ? req.getEngineCapacityCc() : 1200,
                    req.getFuelType() != null ? req.getFuelType() : "Petrol",
                    req.getMileageKmpl() != null ? req.getMileageKmpl() : 16.0,
                    req.getNumberOfDoors(), req.getSeatingCapacity(), req.getTransmissionType());
            case "CAR" -> new Car(
                    req.getRegistrationNumber(), req.getBrand(), req.getModel(),
                    req.getManufactureYear(), req.getColor(), req.getPurchasePrice(), odo,
                    req.getEngineCapacityCc() != null ? req.getEngineCapacityCc() : 1498,
                    req.getFuelType() != null ? req.getFuelType() : "Petrol",
                    req.getMileageKmpl() != null ? req.getMileageKmpl() : 18.0,
                    req.getNumberOfDoors(), req.getSeatingCapacity(), req.getTransmissionType(),
                    req.getBodyType(), req.getHasSunroof(), req.getAirbagCount());
            case "ELECTRIC_VEHICLE" -> new ElectricVehicle(
                    req.getRegistrationNumber(), req.getBrand(), req.getModel(),
                    req.getManufactureYear(), req.getColor(), req.getPurchasePrice(), odo,
                    req.getBatteryCapacityKwh(), req.getRangePerChargeKm(), req.getChargingTimeHours());
            case "COMMERCIAL_VEHICLE" -> new CommercialVehicle(
                    req.getRegistrationNumber(), req.getBrand(), req.getModel(),
                    req.getManufactureYear(), req.getColor(), req.getPurchasePrice(), odo,
                    req.getPayloadCapacityTons(), req.getAxleCount(), req.getPermitType());
            default -> throw new InvalidOperationException("Unsupported vehicle type: " + req.getVehicleType());
        };
    }

    private void applySubtypeFields(Vehicle v, VehicleRequest req) {
        if (v instanceof TwoWheeler tw) {
            if (req.getHasGear() != null) tw.setHasGear(req.getHasGear());
            if (req.getBikeType() != null) tw.setBikeType(req.getBikeType());
            if (req.getTwoWheelerCc() != null) tw.setTwoWheelerCc(req.getTwoWheelerCc());
        }
        if (v instanceof MotorVehicle mv) {
            if (req.getEngineCapacityCc() != null) mv.setEngineCapacityCc(req.getEngineCapacityCc());
            if (req.getFuelType() != null) mv.setFuelType(req.getFuelType());
            if (req.getMileageKmpl() != null) mv.setMileageKmpl(req.getMileageKmpl());
        }
        if (v instanceof FourWheeler fw) {
            if (req.getNumberOfDoors() != null) fw.setNumberOfDoors(req.getNumberOfDoors());
            if (req.getSeatingCapacity() != null) fw.setSeatingCapacity(req.getSeatingCapacity());
            if (req.getTransmissionType() != null) fw.setTransmissionType(req.getTransmissionType());
        }
        if (v instanceof Car car) {
            if (req.getBodyType() != null) car.setBodyType(req.getBodyType());
            if (req.getHasSunroof() != null) car.setHasSunroof(req.getHasSunroof());
            if (req.getAirbagCount() != null) car.setAirbagCount(req.getAirbagCount());
        }
        if (v instanceof ElectricVehicle ev) {
            if (req.getBatteryCapacityKwh() != null) ev.setBatteryCapacityKwh(req.getBatteryCapacityKwh());
            if (req.getRangePerChargeKm() != null) ev.setRangePerChargeKm(req.getRangePerChargeKm());
            if (req.getChargingTimeHours() != null) ev.setChargingTimeHours(req.getChargingTimeHours());
        }
        if (v instanceof CommercialVehicle cv) {
            if (req.getPayloadCapacityTons() != null) cv.setPayloadCapacityTons(req.getPayloadCapacityTons());
            if (req.getAxleCount() != null) cv.setAxleCount(req.getAxleCount());
            if (req.getPermitType() != null) cv.setPermitType(req.getPermitType());
        }
    }

    public VehicleResponse mapToResponse(Vehicle v) {
        VehicleResponse res = new VehicleResponse();
        res.setId(v.getId());
        res.setVehicleType(v.getVehicleType() != null ? v.getVehicleType() : resolveDiscriminator(v));
        // OOP CONCEPT: Dynamic Method Dispatch on abstract Vehicle methods
        res.setCategoryLabel(v.getVehicleCategoryLabel());
        res.setRegistrationNumber(v.getRegistrationNumber());
        res.setFormattedRegistration(VehicleUtils.formatRegistrationNumber(v.getRegistrationNumber()));
        res.setRegistrationBadge(v.getRegistrationBadge()); // final method
        res.setBrand(v.getBrand());
        res.setModel(v.getModel());
        res.setManufactureYear(v.getManufactureYear());
        res.setVehicleAgeYears(VehicleUtils.calculateVehicleAge(v.getManufactureYear()));
        res.setColor(v.getColor());
        res.setPurchasePrice(v.getPurchasePrice());
        res.setOdometerKm(v.getOdometerKm());
        res.setStatus(v.getStatus().name());

        if (v.getOwner() != null) {
            res.setOwnerId(v.getOwner().getId());
            res.setOwnerName(v.getOwner().getFullName());
            res.setOwnerEmail(v.getOwner().getEmail());
        }
        if (v.getCategory() != null) {
            res.setCategoryId(v.getCategory().getId());
            res.setCategoryName(v.getCategory().getName());
        }

        // OOP CONCEPT: Polymorphic dispatch of overridden & interface methods
        res.setEstimatedMaintenanceCost(v.calculateMaintenanceCost());
        res.setEstimatedAnnualPremium(v.calculateAnnualPremium());
        res.setZeroDepEligible(v.isEligibleForZeroDepreciation());
        res.setDisplayDetails(v.displayDetails());
        res.setMaintenanceScheduleSummary(v.getMaintenanceScheduleSummary());
        res.setComplianceStatus(compliancePolicy.evaluateCompliance(v));
        res.setCreatedAt(v.getCreatedAt());

        if (v instanceof TwoWheeler tw) {
            res.setHasGear(tw.getHasGear());
            res.setBikeType(tw.getBikeType());
            res.setTwoWheelerCc(tw.getTwoWheelerCc());
        }
        if (v instanceof MotorVehicle mv) {
            res.setEngineCapacityCc(mv.getEngineCapacityCc());
            res.setFuelType(mv.getFuelType());
            res.setMileageKmpl(mv.getMileageKmpl());
        }
        if (v instanceof FourWheeler fw) {
            res.setNumberOfDoors(fw.getNumberOfDoors());
            res.setSeatingCapacity(fw.getSeatingCapacity());
            res.setTransmissionType(fw.getTransmissionType());
        }
        if (v instanceof Car car) {
            res.setBodyType(car.getBodyType());
            res.setHasSunroof(car.getHasSunroof());
            res.setAirbagCount(car.getAirbagCount());
        }
        if (v instanceof ElectricVehicle ev) {
            res.setBatteryCapacityKwh(ev.getBatteryCapacityKwh());
            res.setRangePerChargeKm(ev.getRangePerChargeKm());
            res.setChargingTimeHours(ev.getChargingTimeHours());
        }
        if (v instanceof CommercialVehicle cv) {
            res.setPayloadCapacityTons(cv.getPayloadCapacityTons());
            res.setAxleCount(cv.getAxleCount());
            res.setPermitType(cv.getPermitType());
        }
        return res;
    }

    private String resolveDiscriminator(Vehicle v) {
        if (v instanceof Car) return "CAR";
        if (v instanceof FourWheeler) return "FOUR_WHEELER";
        if (v instanceof TwoWheeler) return "TWO_WHEELER";
        if (v instanceof ElectricVehicle) return "ELECTRIC_VEHICLE";
        if (v instanceof CommercialVehicle) return "COMMERCIAL_VEHICLE";
        return "VEHICLE";
    }

    private VehicleStatus parseStatus(String status) {
        if (status == null || status.isBlank()) return VehicleStatus.ACTIVE;
        try {
            return VehicleStatus.valueOf(status.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new InvalidOperationException("Invalid vehicle status: " + status);
        }
    }

    private Long resolveOwnerScope(User currentUser) {
        if (currentUser.getRole() == Role.ADMIN) {
            return null;
        }
        return ownerRepository.findByUserId(currentUser.getId())
                .map(Owner::getId)
                .orElseThrow(() -> new ResourceNotFoundException("Owner profile not found for user: " + currentUser.getUsername()));
    }

    private Owner resolveTargetOwner(User currentUser, Long requestedOwnerId) {
        if (currentUser.getRole() == Role.OWNER) {
            return ownerRepository.findByUserId(currentUser.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Owner profile not found for current user."));
        }
        if (requestedOwnerId == null) {
            throw new InvalidOperationException("Admin must specify an ownerId when creating a vehicle.");
        }
        return ownerRepository.findById(requestedOwnerId)
                .orElseThrow(() -> new ResourceNotFoundException("Owner not found with ID: " + requestedOwnerId));
    }

    private void enforceAccess(User currentUser, Vehicle vehicle) {
        if (currentUser.getRole() == Role.ADMIN) {
            return;
        }
        Long userId = vehicle.getOwner() != null && vehicle.getOwner().getUser() != null
                ? vehicle.getOwner().getUser().getId() : null;
        if (!currentUser.getId().equals(userId)) {
            throw new UnauthorizedAccessException("Access denied: you can only manage your own vehicles.");
        }
    }
}
