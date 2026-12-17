package com.vehicle.service;

import com.vehicle.dto.OwnerRequest;
import com.vehicle.dto.OwnerResponse;
import com.vehicle.exception.DuplicateResourceException;
import com.vehicle.exception.ResourceNotFoundException;
import com.vehicle.exception.UnauthorizedAccessException;
import com.vehicle.model.Owner;
import com.vehicle.model.Role;
import com.vehicle.model.User;
import com.vehicle.repository.OwnerRepository;
import com.vehicle.repository.UserRepository;
import com.vehicle.repository.VehicleRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class OwnerService {

    private final OwnerRepository ownerRepository;
    private final UserRepository userRepository;
    private final VehicleRepository vehicleRepository;
    private final PasswordEncoder passwordEncoder;

    public OwnerService(OwnerRepository ownerRepository,
                        UserRepository userRepository,
                        VehicleRepository vehicleRepository,
                        PasswordEncoder passwordEncoder) {
        this.ownerRepository = ownerRepository;
        this.userRepository = userRepository;
        this.vehicleRepository = vehicleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<OwnerResponse> getOwners(User currentUser, String search) {
        if (currentUser.getRole() == Role.OWNER) {
            Owner own = ownerRepository.findByUserId(currentUser.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Owner profile not found."));
            return List.of(mapToResponse(own));
        }
        List<Owner> owners = (search != null && !search.isBlank())
                ? ownerRepository.findByFullNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrCityContainingIgnoreCase(
                        search.trim(), search.trim(), search.trim())
                : ownerRepository.findAll();
        return owners.stream().map(this::mapToResponse).toList();
    }

    @Transactional(readOnly = true)
    public OwnerResponse getOwnerById(User currentUser, Long id) {
        Owner owner = ownerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Owner not found with ID: " + id));
        enforceAccess(currentUser, owner);
        return mapToResponse(owner);
    }

    public OwnerResponse createOwner(User currentUser, OwnerRequest request) {
        if (currentUser.getRole() != Role.ADMIN) {
            throw new UnauthorizedAccessException("Only Admins can create new vehicle owners.");
        }
        String email = request.getEmail().trim().toLowerCase();
        String license = request.getLicenseNumber().trim().toUpperCase();

        if (ownerRepository.existsByEmail(email) || userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Email '" + email + "' already exists.");
        }
        if (ownerRepository.existsByLicenseNumber(license)) {
            throw new DuplicateResourceException("License number '" + license + "' already exists.");
        }

        String username = (request.getUsername() != null && !request.getUsername().isBlank())
                ? request.getUsername().trim()
                : email.split("@")[0];
        if (userRepository.existsByUsername(username)) {
            username = username + "_" + System.currentTimeMillis() % 1000;
        }
        String rawPassword = (request.getPassword() != null && !request.getPassword().isBlank())
                ? request.getPassword()
                : "Owner@123";

        User user = userRepository.save(new User(
                request.getFullName().trim(),
                email,
                username,
                passwordEncoder.encode(rawPassword),
                Role.OWNER,
                request.getPhone().trim()
        ));

        Owner owner = ownerRepository.save(new Owner(
                user,
                request.getFullName().trim(),
                email,
                request.getPhone().trim(),
                request.getAddress().trim(),
                license,
                request.getCity() != null ? request.getCity().trim() : "Bengaluru"
        ));

        return mapToResponse(owner);
    }

    public OwnerResponse updateOwner(User currentUser, Long id, OwnerRequest request) {
        Owner owner = ownerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Owner not found with ID: " + id));
        enforceAccess(currentUser, owner);

        String email = request.getEmail().trim().toLowerCase();
        String license = request.getLicenseNumber().trim().toUpperCase();
        if (!owner.getEmail().equalsIgnoreCase(email) && ownerRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Email '" + email + "' is already in use.");
        }
        if (!owner.getLicenseNumber().equalsIgnoreCase(license) && ownerRepository.existsByLicenseNumber(license)) {
            throw new DuplicateResourceException("License number '" + license + "' is already in use.");
        }

        owner.setFullName(request.getFullName().trim());
        owner.setEmail(email);
        owner.setPhone(request.getPhone().trim());
        owner.setAddress(request.getAddress().trim());
        owner.setLicenseNumber(license);
        if (request.getCity() != null) owner.setCity(request.getCity().trim());

        if (owner.getUser() != null) {
            User linked = owner.getUser();
            linked.setFullName(owner.getFullName());
            linked.setEmail(owner.getEmail());
            linked.setPhone(owner.getPhone());
            userRepository.save(linked);
        }

        return mapToResponse(ownerRepository.save(owner));
    }

    public void deleteOwner(User currentUser, Long id) {
        if (currentUser.getRole() != Role.ADMIN) {
            throw new UnauthorizedAccessException("Only Admins can delete owners.");
        }
        Owner owner = ownerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Owner not found with ID: " + id));
        ownerRepository.delete(owner);
    }

    private void enforceAccess(User currentUser, Owner owner) {
        if (currentUser.getRole() == Role.ADMIN) return;
        Long ownerUserId = owner.getUser() != null ? owner.getUser().getId() : null;
        if (!currentUser.getId().equals(ownerUserId)) {
            throw new UnauthorizedAccessException("Access denied: cannot view or modify another owner's profile.");
        }
    }

    private OwnerResponse mapToResponse(Owner o) {
        OwnerResponse res = new OwnerResponse();
        res.setId(o.getId());
        if (o.getUser() != null) {
            res.setUserId(o.getUser().getId());
            res.setUsername(o.getUser().getUsername());
        }
        res.setFullName(o.getFullName());
        res.setEmail(o.getEmail());
        res.setPhone(o.getPhone());
        res.setAddress(o.getAddress());
        res.setLicenseNumber(o.getLicenseNumber());
        res.setCity(o.getCity());
        res.setVehicleCount(vehicleRepository.countByOwnerId(o.getId()));
        res.setCreatedAt(o.getCreatedAt());
        return res;
    }
}
